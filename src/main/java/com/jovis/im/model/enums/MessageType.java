package com.jovis.im.model.enums;

import lombok.Getter;

@Getter
public enum MessageType {

    TEXT(1, "文本"),
    IMAGE(2, "图片"),
    FILE(3, "文件"),
    AUDIO(4, "语音"),
    VIDEO(5, "视频"),
    LOCATION(6, "定位消息"),
    SHARE(7, "分享消息");

    private final Integer value;
    private final String desc;

    MessageType(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
