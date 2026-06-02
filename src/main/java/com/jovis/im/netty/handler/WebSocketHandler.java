package com.jovis.im.netty.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.jovis.im.netty.session.SessionManager;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class WebSocketHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    private final MessageDispatcher messageDispatcher;
    private final SessionManager sessionManager;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame frame) {
        String text = frame.text();
        try {
            JSONObject message = JSONUtil.parseObj(text);
            messageDispatcher.dispatch(ctx, message);
        } catch (Exception e) {
            log.error("消息解析失败: {}", text, e);
        }
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        log.info("WebSocket 连接建立: {}", ctx.channel().id().asShortText());
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) {
        String userId = sessionManager.getChannelUserId(ctx.channel());
        if (userId != null) {
            sessionManager.unbind(userId);
            log.info("用户 {} 连接断开，会话已清理", userId);
        }
        log.info("WebSocket 连接移除: {}", ctx.channel().id().asShortText());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        String userId = sessionManager.getChannelUserId(ctx.channel());
        log.error("WebSocket 异常, userId={}: {}", userId, cause.getMessage());
        sessionManager.unbind(userId);
        ctx.close();
    }
}
