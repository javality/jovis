package com.jovis.im.common;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SUCCESS(0, "success"),
    PARAM_ERROR(400, "参数错误"),
    NOT_FOUND(404, "资源不存在"),
    SERVER_ERROR(500, "服务器内部错误"),

    ACCOUNT_NOT_EXIST(1001, "账号不存在"),
    ACCOUNT_ALREADY_EXIST(1002, "账号已存在"),

    FRIEND_ALREADY_EXIST(2001, "好友已存在"),
    FRIEND_NOT_EXIST(2002, "好友不存在"),
    BLACKLIST_ALREADY_EXIST(2003, "黑名单已存在"),

    GROUP_NOT_EXIST(3001, "群组不存在"),
    NOT_GROUP_MEMBER(3002, "不是群成员"),
    GROUP_MEMBER_MUTED(3003, "群成员已被禁言"),

    MESSAGE_NOT_EXIST(4001, "消息不存在"),
    MESSAGE_ALREADY_REVOKED(4002, "消息已撤回");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
