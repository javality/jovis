package com.jovis.im.callback;

import lombok.Getter;

@Getter
public enum CallbackType {

    USER_ONLINE("用户上线"),
    USER_OFFLINE("用户下线"),
    HEARTBEAT_TIMEOUT("心跳超时"),
    FRIEND_ADDED("添加好友之后"),
    BLACKLIST_ADDED("添加黑名单之后"),
    PRIVATE_MESSAGE_SENT("发单聊消息之后"),
    GROUP_CREATED("创建群组之后"),
    GROUP_MEMBER_JOINED("新成员入群之后"),
    GROUP_MEMBER_LEFT("群成员离开之后"),
    GROUP_MESSAGE_SENT("群内发言之后"),
    GROUP_DISMISSED("群组解散之后");

    private final String description;

    CallbackType(String description) {
        this.description = description;
    }
}
