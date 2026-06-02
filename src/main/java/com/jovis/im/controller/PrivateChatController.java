package com.jovis.im.controller;

import com.jovis.im.common.Result;
import com.jovis.im.model.dto.SendMessageDto;
import com.jovis.im.model.vo.MessageVo;
import com.jovis.im.service.PrivateChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/private-chat")
public class PrivateChatController {

    @Autowired
    private PrivateChatService privateChatService;

    @PostMapping("/send")
    public Result<MessageVo> sendMessage(@RequestBody SendMessageDto dto) {
        return Result.ok(privateChatService.sendMessage(dto));
    }

    @GetMapping("/messages")
    public Result<List<MessageVo>> getMessages(
            @RequestParam String userId,
            @RequestParam String oppositeId,
            @RequestParam(required = false) Long lastMsgId,
            @RequestParam(defaultValue = "15") Integer limit) {
        return Result.ok(privateChatService.getMessages(userId, oppositeId, lastMsgId, limit));
    }

    @PostMapping("/revoke")
    public Result<Void> revokeMessage(
            @RequestParam String operatorId,
            @RequestParam Long msgId) {
        privateChatService.revokeMessage(operatorId, msgId);
        return Result.ok();
    }
}
