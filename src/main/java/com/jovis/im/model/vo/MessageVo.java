package com.jovis.im.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long msgId;

    private String fromId;

    private String toId;

    private String content;

    private Integer msgType;

    private Integer status;

    private LocalDateTime sendTime;

    private String extra;  // 消息附加信息(JSON)

    private String senderName;  // 发送者昵称
}
