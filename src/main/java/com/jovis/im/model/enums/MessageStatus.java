package com.jovis.im.model.enums;

import lombok.Getter;

@Getter
public enum MessageStatus {

    NORMAL(0, "正常"),
    REVOKED(1, "已撤回"),
    DELETED(2, "已删除");

    private final Integer value;
    private final String desc;

    MessageStatus(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
