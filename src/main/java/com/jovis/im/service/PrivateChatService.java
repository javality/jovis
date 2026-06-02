package com.jovis.im.service;

import com.jovis.im.model.dto.SendMessageDto;
import com.jovis.im.model.vo.MessageVo;

import java.util.List;

public interface PrivateChatService {

    MessageVo sendMessage(SendMessageDto dto);

    List<MessageVo> getMessages(String userId, String oppositeId, Long lastMsgId, Integer limit);

    void revokeMessage(String operatorId, Long msgId);
}
