package com.jovis.im.model.enums;

import lombok.Getter;

@Getter
public enum AccountStatus {

    NORMAL(0, "正常"),
    DISABLED(1, "禁用");

    private final Integer value;
    private final String desc;

    AccountStatus(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
