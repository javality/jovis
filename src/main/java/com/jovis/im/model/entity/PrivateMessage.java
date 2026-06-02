package com.jovis.im.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("im_private_message")
public class PrivateMessage {

    @TableId
    private Long msgId;

    private String fromId;

    private String toId;

    private String content;

    private String extra;  // 消息附加信息(JSON)

    private Integer msgType;

    private Integer status;

    private LocalDateTime sendTime;
}
