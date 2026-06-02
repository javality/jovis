package com.jovis.im.model.dto;

import lombok.Data;

@Data
public class GroupMessageSendDto {

    private String groupId;

    private String fromId;

    private String content;

    private Integer msgType;

    private String extra;  // 消息附加信息(JSON字符串)
}
