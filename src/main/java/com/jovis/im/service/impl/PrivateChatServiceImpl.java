package com.jovis.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jovis.im.common.ErrorCode;
import com.jovis.im.common.exception.BusinessException;
import com.jovis.im.mapper.AccountMapper;
import com.jovis.im.mapper.BlacklistMapper;
import com.jovis.im.mapper.PrivateMessageMapper;
import com.jovis.im.model.dto.MessageExtra;
import com.jovis.im.model.dto.SendMessageDto;
import com.jovis.im.model.entity.Account;
import com.jovis.im.model.entity.Blacklist;
import com.jovis.im.model.entity.PrivateMessage;
import com.jovis.im.model.enums.MessageStatus;
import com.jovis.im.model.enums.MessageType;
import com.jovis.im.model.vo.MessageVo;
import com.jovis.im.netty.session.SessionManager;
import com.jovis.im.service.PrivateChatService;
import com.jovis.im.service.RecentContactService;
import com.jovis.im.util.SnowflakeIdGenerator;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PrivateChatServiceImpl implements PrivateChatService {

    @Autowired
    private PrivateMessageMapper privateMessageMapper;

    @Autowired
    private SessionManager sessionManager;

    @Autowired
    private RecentContactService recentContactService;

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private BlacklistMapper blacklistMapper;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public MessageVo sendMessage(SendMessageDto dto) {
        // 1. 校验发送者和接收者账号存在
        Account fromAccount = accountMapper.selectById(dto.getFromId());
        if (fromAccount == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }
        Account toAccount = accountMapper.selectById(dto.getToId());
        if (toAccount == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }

        // 2. 检查接收者是否将发送者加入黑名单
        LambdaQueryWrapper<Blacklist> blacklistWrapper = new LambdaQueryWrapper<>();
        blacklistWrapper.eq(Blacklist::getUserId, dto.getToId())
                .eq(Blacklist::getBlockId, dto.getFromId());
        if (blacklistMapper.selectCount(blacklistWrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "对方已将你加入黑名单，无法发送消息");
        }

        // 3. 生成msgId
        long msgId = snowflakeIdGenerator.nextId();

        // 4. 创建PrivateMessage实体
        PrivateMessage message = new PrivateMessage();
        message.setMsgId(msgId);
        message.setFromId(dto.getFromId());
        message.setToId(dto.getToId());
        message.setContent(dto.getContent());
        message.setMsgType(dto.getMsgType());
        // 直接存储extra JSON字符串
        if (dto.getExtra() != null) {
            message.setExtra(dto.getExtra());
        }
        message.setStatus(MessageStatus.NORMAL.getValue());
        message.setSendTime(LocalDateTime.now());

        // 5. 插入数据库
        privateMessageMapper.insert(message);

        // 6. 更新双方的最近联系人
        String lastMsgContent = dto.getContent();
        // 对于非文本消息，content字段用于最近联系人列表展示
        if (dto.getMsgType() != null && dto.getMsgType() == MessageType.IMAGE.getValue()) {
            lastMsgContent = "[图片]";
        } else if (dto.getMsgType() != null && dto.getMsgType() == MessageType.AUDIO.getValue()) {
            lastMsgContent = "[语音]";
        } else if (dto.getMsgType() != null && dto.getMsgType() == MessageType.LOCATION.getValue()) {
            lastMsgContent = "[位置]";
        } else if (dto.getMsgType() != null && dto.getMsgType() == MessageType.SHARE.getValue()) {
            // 从extra JSON字符串中提取分享标题
            String shareTitle = "[分享]";
            if (dto.getExtra() != null) {
                try {
                    com.fasterxml.jackson.databind.JsonNode node = objectMapper.readTree(dto.getExtra());
                    if (node.has("shareTitle")) shareTitle = node.get("shareTitle").asText("[分享]");
                } catch (Exception ignored) {}
            }
            lastMsgContent = shareTitle;
        }
        recentContactService.updateRecentContact(dto.getFromId(), dto.getToId(), 1, lastMsgContent);
        recentContactService.updateRecentContact(dto.getToId(), dto.getFromId(), 1, lastMsgContent);

        // 7. 通过SessionManager推送消息给对方
        Channel channel = sessionManager.getChannel(dto.getToId());
        if (channel != null && channel.isActive()) {
            try {
                Map<String, Object> pushData = new HashMap<>();
                pushData.put("type", "chat");
                pushData.put("msgId", String.valueOf(msgId));
                pushData.put("fromId", dto.getFromId());
                pushData.put("toId", dto.getToId());
                pushData.put("content", dto.getContent());
                pushData.put("msgType", dto.getMsgType());
                pushData.put("sendTime", message.getSendTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                // 推送extra字段(已是JSON字符串，直接放入)
                if (dto.getExtra() != null) {
                    pushData.put("extra", dto.getExtra());
                }
                String json = objectMapper.writeValueAsString(pushData);
                channel.writeAndFlush(new TextWebSocketFrame(json));
            } catch (Exception e) {
                log.error("推送消息给用户{}失败", dto.getToId(), e);
            }
        }

        // 8. 返回MessageVo
        return toMessageVo(message);
    }

    @Override
    public List<MessageVo> getMessages(String userId, String oppositeId, Long lastMsgId, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 15;
        }
        if (limit > 100) {
            limit = 100;
        }

        // 查询两人之间的消息记录
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .eq(PrivateMessage::getFromId, userId).eq(PrivateMessage::getToId, oppositeId)
                .or()
                .eq(PrivateMessage::getFromId, oppositeId).eq(PrivateMessage::getToId, userId)
        );

        // 如果lastMsgId不为null，只查询msgId小于lastMsgId的消息
        if (lastMsgId != null) {
            wrapper.lt(PrivateMessage::getMsgId, lastMsgId);
        }

        // 按sendTime降序
        wrapper.orderByDesc(PrivateMessage::getSendTime);
        wrapper.last("LIMIT " + limit);

        List<PrivateMessage> messages = privateMessageMapper.selectList(wrapper);
        return messages.stream().map(this::toMessageVo).collect(Collectors.toList());
    }

    @Override
    public void revokeMessage(String operatorId, Long msgId) {
        // 1. 根据msgId查询消息
        PrivateMessage message = privateMessageMapper.selectById(msgId);
        if (message == null) {
            throw new BusinessException(ErrorCode.MESSAGE_NOT_EXIST);
        }

        // 2. 检查operatorId是否为消息发送者
        if (!message.getFromId().equals(operatorId)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "只能撤回自己发送的消息");
        }

        // 3. 检查消息状态是否已撤回
        if (MessageStatus.REVOKED.getValue().equals(message.getStatus())) {
            throw new BusinessException(ErrorCode.MESSAGE_ALREADY_REVOKED);
        }

        // 4. 更新消息status为REVOKED
        LambdaUpdateWrapper<PrivateMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PrivateMessage::getMsgId, msgId)
                .set(PrivateMessage::getStatus, MessageStatus.REVOKED.getValue());
        privateMessageMapper.update(null, updateWrapper);

        // 5. 若对方在线，推送撤回通知
        Channel channel = sessionManager.getChannel(message.getToId());
        if (channel != null && channel.isActive()) {
            try {
                Map<String, Object> pushData = new HashMap<>();
                pushData.put("type", "revoke");
                pushData.put("msgId", String.valueOf(msgId));
                pushData.put("fromId", message.getFromId());
                pushData.put("toId", message.getToId());
                String json = objectMapper.writeValueAsString(pushData);
                channel.writeAndFlush(new TextWebSocketFrame(json));
            } catch (Exception e) {
                log.error("推送撤回通知给用户{}失败", message.getToId(), e);
            }
        }
    }

    private MessageVo toMessageVo(PrivateMessage message) {
        MessageVo vo = new MessageVo();
        vo.setMsgId(message.getMsgId());
        vo.setFromId(message.getFromId());
        vo.setToId(message.getToId());
        vo.setContent(message.getContent());
        vo.setMsgType(message.getMsgType());
        vo.setStatus(message.getStatus());
        vo.setSendTime(message.getSendTime());
        vo.setExtra(message.getExtra());
        return vo;
    }
}
