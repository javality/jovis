package com.jovis.im.service;

public interface CallbackService {

    void onUserOnline(String userId);

    void onUserOffline(String userId);

    void onHeartbeatTimeout(String userId);

    void onFriendAdded(String userId, String friendId);

    void onBlacklistAdded(String userId, String blockId);

    void onPrivateMessageSent(String fromId, String toId, Long msgId, String content);

    void onGroupCreated(String groupId, String ownerId, String groupName);

    void onGroupMemberJoined(String groupId, String userId);

    void onGroupMemberLeft(String groupId, String userId);

    void onGroupMessageSent(String groupId, String fromId, Long msgId, String content);

    void onGroupDismissed(String groupId, String operatorId);
}
