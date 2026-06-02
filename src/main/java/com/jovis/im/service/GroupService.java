package com.jovis.im.service;

import com.jovis.im.model.dto.GroupCreateDto;
import com.jovis.im.model.dto.GroupMemberAddDto;
import com.jovis.im.model.dto.GroupMessageSendDto;
import com.jovis.im.model.vo.GroupMemberVo;
import com.jovis.im.model.vo.GroupVo;
import com.jovis.im.model.vo.MessageVo;

import java.util.List;

public interface GroupService {

    List<GroupVo> getAllGroups();

    GroupVo createGroup(GroupCreateDto dto);

    GroupVo getGroupDetail(String groupId);

    List<GroupMemberVo> getGroupMembers(String groupId);

    void updateGroup(String groupId, String name, String announcement, Integer maxMember);

    void addMembers(GroupMemberAddDto dto);

    void removeMembers(String groupId, List<String> userIds);

    void updateMemberInfo(String groupId, String userId, String nickname, Integer role);

    void dismissGroup(String groupId, String operatorId);

    List<GroupVo> getUserGroups(String userId);

    GroupMemberVo getUserRoleInGroup(String groupId, String userId);

    void muteMembers(String groupId, List<String> userIds, long muteMinutes);

    void unmuteMembers(String groupId, List<String> userIds);

    List<GroupMemberVo> getMutedMembers(String groupId);

    MessageVo sendGroupMessage(GroupMessageSendDto dto);

    void revokeGroupMessage(String operatorId, Long msgId);

    void deleteUserMessages(String groupId, String userId);

    List<MessageVo> getGroupHistory(String groupId, Long lastMsgId, Integer limit);
}
