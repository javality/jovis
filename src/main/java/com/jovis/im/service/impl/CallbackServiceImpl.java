package com.jovis.im.service.impl;

import com.jovis.im.callback.CallbackDispatcher;
import com.jovis.im.callback.CallbackType;
import com.jovis.im.service.CallbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CallbackServiceImpl implements CallbackService {

    private final CallbackDispatcher callbackDispatcher;

    @Override
    public void onUserOnline(String userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        callbackDispatcher.dispatch(CallbackType.USER_ONLINE, data);
    }

    @Override
    public void onUserOffline(String userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        callbackDispatcher.dispatch(CallbackType.USER_OFFLINE, data);
    }

    @Override
    public void onHeartbeatTimeout(String userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        callbackDispatcher.dispatch(CallbackType.HEARTBEAT_TIMEOUT, data);
    }

    @Override
    public void onFriendAdded(String userId, String friendId) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        data.put("friendId", friendId);
        callbackDispatcher.dispatch(CallbackType.FRIEND_ADDED, data);
    }

    @Override
    public void onBlacklistAdded(String userId, String blockId) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        data.put("blockId", blockId);
        callbackDispatcher.dispatch(CallbackType.BLACKLIST_ADDED, data);
    }

    @Override
    public void onPrivateMessageSent(String fromId, String toId, Long msgId, String content) {
        Map<String, Object> data = new HashMap<>();
        data.put("fromId", fromId);
        data.put("toId", toId);
        data.put("msgId", msgId);
        data.put("content", content);
        callbackDispatcher.dispatch(CallbackType.PRIVATE_MESSAGE_SENT, data);
    }

    @Override
    public void onGroupCreated(String groupId, String ownerId, String groupName) {
        Map<String, Object> data = new HashMap<>();
        data.put("groupId", groupId);
        data.put("ownerId", ownerId);
        data.put("groupName", groupName);
        callbackDispatcher.dispatch(CallbackType.GROUP_CREATED, data);
    }

    @Override
    public void onGroupMemberJoined(String groupId, String userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("groupId", groupId);
        data.put("userId", userId);
        callbackDispatcher.dispatch(CallbackType.GROUP_MEMBER_JOINED, data);
    }

    @Override
    public void onGroupMemberLeft(String groupId, String userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("groupId", groupId);
        data.put("userId", userId);
        callbackDispatcher.dispatch(CallbackType.GROUP_MEMBER_LEFT, data);
    }

    @Override
    public void onGroupMessageSent(String groupId, String fromId, Long msgId, String content) {
        Map<String, Object> data = new HashMap<>();
        data.put("groupId", groupId);
        data.put("fromId", fromId);
        data.put("msgId", msgId);
        data.put("content", content);
        callbackDispatcher.dispatch(CallbackType.GROUP_MESSAGE_SENT, data);
    }

    @Override
    public void onGroupDismissed(String groupId, String operatorId) {
        Map<String, Object> data = new HashMap<>();
        data.put("groupId", groupId);
        data.put("operatorId", operatorId);
        callbackDispatcher.dispatch(CallbackType.GROUP_DISMISSED, data);
    }
}
