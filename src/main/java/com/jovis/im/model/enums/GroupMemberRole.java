package com.jovis.im.model.enums;

import lombok.Getter;

@Getter
public enum GroupMemberRole {

    OWNER(1, "群主"),
    ADMIN(2, "管理员"),
    MEMBER(3, "普通成员");

    private final Integer value;
    private final String desc;

    GroupMemberRole(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
