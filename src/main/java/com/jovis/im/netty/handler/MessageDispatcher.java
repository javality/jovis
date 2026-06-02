package com.jovis.im.netty.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.jovis.im.netty.session.SessionManager;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageDispatcher {

    private final SessionManager sessionManager;

    /**
     * 根据消息 type 字段分发处理
     */
    public void dispatch(io.netty.channel.ChannelHandlerContext ctx, JSONObject message) {
        String type = message.getStr("type");
        if (type == null) {
            log.warn("消息缺少 type 字段: {}", message);
            return;
        }

        switch (type) {
            case "auth" -> handleAuth(ctx, message);
            case "chat" -> handleChat(ctx, message);
            case "group_chat" -> handleGroupChat(ctx, message);
            case "heartbeat" -> handleHeartbeat(ctx);
            default -> log.warn("未知消息类型: {}", type);
        }
    }

    /**
     * 认证：绑定 userId 和 Channel
     */
    private void handleAuth(io.netty.channel.ChannelHandlerContext ctx, JSONObject message) {
        String userId = message.getStr("userId");
        if (userId == null || userId.isEmpty()) {
            log.warn("auth 消息缺少 userId");
            sendToChannel(ctx.channel(), "{\"type\":\"auth_resp\",\"status\":\"failed\",\"reason\":\"userId is required\"}");
            return;
        }

        sessionManager.bind(userId, ctx.channel());
        sendToChannel(ctx.channel(), "{\"type\":\"auth_resp\",\"status\":\"ok\"}");
        log.info("用户 {} 认证成功", userId);
    }

    /**
     * 单聊消息转发：查找对方 Channel 推送，若不在线则暂存（此处仅做在线推送）
     */
    private void handleChat(io.netty.channel.ChannelHandlerContext ctx, JSONObject message) {
        String fromId = message.getStr("fromId");
        String toId = message.getStr("toId");
        String content = message.getStr("content");
        Integer msgType = message.getInt("msgType");

        if (fromId == null || toId == null || content == null) {
            log.warn("chat 消息字段不完整: {}", message);
            return;
        }

        // 构建推送消息
        JSONObject pushMsg = new JSONObject();
        pushMsg.set("type", "chat");
        pushMsg.set("fromId", fromId);
        pushMsg.set("toId", toId);
        pushMsg.set("content", content);
        pushMsg.set("msgType", msgType != null ? msgType : 1);

        Channel targetChannel = sessionManager.getChannel(toId);
        if (targetChannel != null && targetChannel.isActive()) {
            sendToChannel(targetChannel, pushMsg.toString());
            log.debug("单聊消息转发: {} -> {}", fromId, toId);
        } else {
            // 对方不在线，消息持久化由 REST 接口负责，此处仅记录
            log.info("用户 {} 不在线，消息将由 REST 接口拉取", toId);
        }
    }

    /**
     * 群聊消息广播给在线群成员
     */
    private void handleGroupChat(io.netty.channel.ChannelHandlerContext ctx, JSONObject message) {
        String groupId = message.getStr("groupId");
        String fromId = message.getStr("fromId");
        String content = message.getStr("content");
        Integer msgType = message.getInt("msgType");

        if (groupId == null || fromId == null || content == null) {
            log.warn("group_chat 消息字段不完整: {}", message);
            return;
        }

        // TODO: 后续从数据库或缓存中查询群成员列表，此处仅做消息格式化
        JSONObject pushMsg = new JSONObject();
        pushMsg.set("type", "group_chat");
        pushMsg.set("groupId", groupId);
        pushMsg.set("fromId", fromId);
        pushMsg.set("content", content);
        pushMsg.set("msgType", msgType != null ? msgType : 1);

        // 当前实现：群成员列表需后续从 GroupMember 服务获取并遍历推送
        log.info("群聊消息 groupId={}, fromId={}, 待广播给在线群成员", groupId, fromId);
    }

    /**
     * 心跳：刷新 Redis 在线状态过期时间
     */
    private void handleHeartbeat(io.netty.channel.ChannelHandlerContext ctx) {
        String userId = sessionManager.getChannelUserId(ctx.channel());
        if (userId != null) {
            sessionManager.refreshOnline(userId);
        }
        sendToChannel(ctx.channel(), "{\"type\":\"heartbeat_resp\"}");
    }

    /**
     * 向 Channel 发送文本帧
     */
    private void sendToChannel(Channel channel, String text) {
        if (channel != null && channel.isActive()) {
            channel.writeAndFlush(new TextWebSocketFrame(text));
        }
    }
}
