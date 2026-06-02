package com.jovis.im.model.enums;

import lombok.Getter;

@Getter
public enum ContactType {

    PRIVATE(1, "私聊"),
    GROUP(2, "群聊");

    private final Integer value;
    private final String desc;

    ContactType(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
