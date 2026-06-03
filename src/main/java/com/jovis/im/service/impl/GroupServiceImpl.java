package com.jovis.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jovis.im.common.ErrorCode;
import com.jovis.im.common.exception.BusinessException;
import com.jovis.im.mapper.AccountMapper;
import com.jovis.im.mapper.GroupMapper;
import com.jovis.im.mapper.GroupMemberMapper;
import com.jovis.im.mapper.GroupMessageMapper;
import com.jovis.im.mapper.ProfileMapper;
import com.jovis.im.model.dto.GroupCreateDto;
import com.jovis.im.model.dto.GroupMemberAddDto;
import com.jovis.im.model.dto.GroupMessageSendDto;
import com.jovis.im.model.dto.MessageExtra;
import com.jovis.im.model.entity.Account;
import com.jovis.im.model.entity.Group;
import com.jovis.im.model.entity.GroupMember;
import com.jovis.im.model.entity.GroupMessage;
import com.jovis.im.model.enums.GroupMemberRole;
import com.jovis.im.model.enums.MessageStatus;
import com.jovis.im.model.enums.MessageType;
import com.jovis.im.model.vo.GroupMemberVo;
import com.jovis.im.model.vo.GroupVo;
import com.jovis.im.model.vo.MessageVo;
import com.jovis.im.netty.session.SessionManager;
import com.jovis.im.service.GroupService;
import com.jovis.im.service.RecentContactService;
import com.jovis.im.util.SnowflakeIdGenerator;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {

    private final GroupMapper groupMapper;
    private final GroupMemberMapper groupMemberMapper;
    private final GroupMessageMapper groupMessageMapper;
    private final AccountMapper accountMapper;
    private final ProfileMapper profileMapper;
    private final SessionManager sessionManager;
    private final RecentContactService recentContactService;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    // ======================== 群组基础管理 ========================

    @Override
    public List<GroupVo> getAllGroups() {
        List<Group> groups = groupMapper.selectList(null);
        return groups.stream().map(this::toGroupVo).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public GroupVo createGroup(GroupCreateDto dto) {
        String groupId = "group_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);
        LocalDateTime now = LocalDateTime.now();

        Group group = new Group();
        group.setGroupId(groupId);
        group.setName(dto.getName());
        group.setOwnerId(dto.getOwnerId());
        group.setAnnouncement(dto.getAnnouncement());
        group.setMaxMember(dto.getMaxMember() != null ? dto.getMaxMember() : 500);
        group.setCreateTime(now);
        group.setUpdateTime(now);
        groupMapper.insert(group);

        // 群主加入
        GroupMember ownerMember = new GroupMember();
        ownerMember.setGroupId(groupId);
        ownerMember.setUserId(dto.getOwnerId());
        ownerMember.setRole(GroupMemberRole.OWNER.getValue());
        ownerMember.setJoinTime(now);
        groupMemberMapper.insert(ownerMember);

        // 其他成员加入
        if (dto.getMemberList() != null) {
            for (String userId : dto.getMemberList()) {
                if (!userId.equals(dto.getOwnerId())) {
                    GroupMember member = new GroupMember();
                    member.setGroupId(groupId);
                    member.setUserId(userId);
                    member.setRole(GroupMemberRole.MEMBER.getValue());
                    member.setJoinTime(now);
                    groupMemberMapper.insert(member);
                }
            }
        }

        return toGroupVo(group);
    }

    @Override
    public GroupVo getGroupDetail(String groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_EXIST);
        }
        return toGroupVo(group);
    }

    @Override
    public List<GroupMemberVo> getGroupMembers(String groupId) {
        List<GroupMember> members = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId)
        );
        // 批量查询Account昵称作为备选
        Set<String> userIds = members.stream().map(GroupMember::getUserId).collect(Collectors.toSet());
        Map<String, String> nicknameMap = new java.util.HashMap<>();
        Map<String, String> avatarMap = new java.util.HashMap<>();
        if (!userIds.isEmpty()) {
            List<Account> accounts = accountMapper.selectList(
                    new LambdaQueryWrapper<Account>().in(Account::getUserId, userIds)
            );
            accounts.forEach(a -> nicknameMap.put(a.getUserId(), a.getNickname()));
            // 批量查询Profile头像
            List<com.jovis.im.model.entity.Profile> profiles = profileMapper.selectList(
                    new LambdaQueryWrapper<com.jovis.im.model.entity.Profile>().in(com.jovis.im.model.entity.Profile::getUserId, userIds)
            );
            profiles.forEach(p -> { if (p.getAvatar() != null) avatarMap.put(p.getUserId(), p.getAvatar()); });
        }
        return members.stream().map(m -> {
            GroupMemberVo vo = toGroupMemberVo(m);
            // 如果群内昵称为空，使用Account昵称
            if (vo.getNickname() == null || vo.getNickname().isBlank()) {
                vo.setNickname(nicknameMap.getOrDefault(m.getUserId(), m.getUserId()));
            }
            vo.setAvatar(avatarMap.get(m.getUserId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateGroup(String groupId, String name, String announcement, Integer maxMember) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_EXIST);
        }
        LambdaUpdateWrapper<Group> wrapper = new LambdaUpdateWrapper<Group>().eq(Group::getGroupId, groupId);
        if (name != null) {
            wrapper.set(Group::getName, name);
        }
        if (announcement != null) {
            wrapper.set(Group::getAnnouncement, announcement);
        }
        if (maxMember != null) {
            wrapper.set(Group::getMaxMember, maxMember);
        }
        wrapper.set(Group::getUpdateTime, LocalDateTime.now());
        groupMapper.update(null, wrapper);
    }

    // ======================== 群成员管理 ========================

    @Override
    @Transactional
    public void addMembers(GroupMemberAddDto dto) {
        Group group = groupMapper.selectById(dto.getGroupId());
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_EXIST);
        }
        // 已有成员集合
        List<GroupMember> existing = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, dto.getGroupId())
        );
        Set<String> existingIds = existing.stream().map(GroupMember::getUserId).collect(Collectors.toSet());

        LocalDateTime now = LocalDateTime.now();
        for (String userId : dto.getMemberList()) {
            if (!existingIds.contains(userId)) {
                GroupMember member = new GroupMember();
                member.setGroupId(dto.getGroupId());
                member.setUserId(userId);
                member.setRole(GroupMemberRole.MEMBER.getValue());
                member.setJoinTime(now);
                groupMemberMapper.insert(member);
                // 为新成员创建最近联系人记录，使群出现在其会话列表
                recentContactService.updateRecentContact(userId, dto.getGroupId(), 2, "你已加入群聊");
            }
        }
    }

    @Override
    @Transactional
    public void removeMembers(String groupId, List<String> userIds) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_EXIST);
        }
        // 不能删除群主
        List<String> toRemove = userIds.stream()
                .filter(uid -> !uid.equals(group.getOwnerId()))
                .collect(Collectors.toList());
        if (!toRemove.isEmpty()) {
            groupMemberMapper.delete(
                    new LambdaQueryWrapper<GroupMember>()
                            .eq(GroupMember::getGroupId, groupId)
                            .in(GroupMember::getUserId, toRemove)
            );
        }
    }

    @Override
    @Transactional
    public void updateMemberInfo(String groupId, String userId, String nickname, Integer role) {
        LambdaUpdateWrapper<GroupMember> wrapper = new LambdaUpdateWrapper<GroupMember>()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId);
        if (nickname != null) {
            wrapper.set(GroupMember::getNickname, nickname);
        }
        if (role != null) {
            wrapper.set(GroupMember::getRole, role);
        }
        groupMemberMapper.update(null, wrapper);
    }

    @Override
    @Transactional
    public void dismissGroup(String groupId, String operatorId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_EXIST);
        }
        if (!group.getOwnerId().equals(operatorId)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "只有群主才能解散群组");
        }
        groupMapper.deleteById(groupId);
        groupMemberMapper.delete(new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId));
        groupMessageMapper.delete(new LambdaQueryWrapper<GroupMessage>().eq(GroupMessage::getGroupId, groupId));
    }

    @Override
    public List<GroupVo> getUserGroups(String userId) {
        List<GroupMember> memberships = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getUserId, userId)
        );
        if (memberships.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> groupIds = memberships.stream().map(GroupMember::getGroupId).collect(Collectors.toList());
        List<Group> groups = groupMapper.selectBatchIds(groupIds);
        return groups.stream().map(this::toGroupVo).collect(Collectors.toList());
    }

    @Override
    public GroupMemberVo getUserRoleInGroup(String groupId, String userId) {
        GroupMember member = groupMemberMapper.selectOne(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId)
        );
        if (member == null) {
            throw new BusinessException(ErrorCode.NOT_GROUP_MEMBER);
        }
        return toGroupMemberVo(member);
    }

    // ======================== 禁言管理 ========================

    @Override
    @Transactional
    public void muteMembers(String groupId, List<String> userIds, long muteMinutes) {
        LocalDateTime muteUntil = LocalDateTime.now().plusMinutes(muteMinutes);
        groupMemberMapper.update(null,
                new LambdaUpdateWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .in(GroupMember::getUserId, userIds)
                        .set(GroupMember::getMuteUntil, muteUntil)
        );
    }

    @Override
    @Transactional
    public void unmuteMembers(String groupId, List<String> userIds) {
        groupMemberMapper.update(null,
                new LambdaUpdateWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .in(GroupMember::getUserId, userIds)
                        .set(GroupMember::getMuteUntil, null)
        );
    }

    @Override
    public List<GroupMemberVo> getMutedMembers(String groupId) {
        List<GroupMember> mutedMembers = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .gt(GroupMember::getMuteUntil, LocalDateTime.now())
        );
        return mutedMembers.stream().map(this::toGroupMemberVo).collect(Collectors.toList());
    }

    // ======================== 消息管理 ========================

    @Override
    @Transactional
    public MessageVo sendGroupMessage(GroupMessageSendDto dto) {
        // 检查是否为群成员
        GroupMember senderMember = groupMemberMapper.selectOne(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, dto.getGroupId())
                        .eq(GroupMember::getUserId, dto.getFromId())
        );
        if (senderMember == null) {
            throw new BusinessException(ErrorCode.NOT_GROUP_MEMBER);
        }

        // 检查是否被禁言
        if (senderMember.getMuteUntil() != null && senderMember.getMuteUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.GROUP_MEMBER_MUTED);
        }

        // 生成消息
        long msgId = snowflakeIdGenerator.nextId();
        LocalDateTime now = LocalDateTime.now();

        GroupMessage message = new GroupMessage();
        message.setMsgId(msgId);
        message.setGroupId(dto.getGroupId());
        message.setFromId(dto.getFromId());
        message.setContent(dto.getContent());
        message.setMsgType(dto.getMsgType());
        // 直接存储extra JSON字符串
        if (dto.getExtra() != null) {
            message.setExtra(dto.getExtra());
        }
        message.setStatus(MessageStatus.NORMAL.getValue());
        message.setSendTime(now);
        groupMessageMapper.insert(message);

        // 更新发送者最近联系人 (contactType=2 群组)
        String lastMsgContent = dto.getContent();
        // 对于非文本消息，content字段用于最近联系人列表展示
        if (dto.getMsgType() != null && dto.getMsgType() == MessageType.IMAGE.getValue()) {
            lastMsgContent = "[图片]";
        } else if (dto.getMsgType() != null && dto.getMsgType() == MessageType.AUDIO.getValue()) {
            lastMsgContent = "[语音]";
        } else if (dto.getMsgType() != null && dto.getMsgType() == MessageType.LOCATION.getValue()) {
            lastMsgContent = "[位置]";
        } else if (dto.getMsgType() != null && dto.getMsgType() == MessageType.SHARE.getValue()) {
            String shareTitle = "[分享]";
            if (dto.getExtra() != null) {
                try {
                    com.fasterxml.jackson.databind.JsonNode node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(dto.getExtra());
                    if (node.has("shareTitle")) shareTitle = node.get("shareTitle").asText("[分享]");
                } catch (Exception ignored) {}
            }
            lastMsgContent = shareTitle;
        }
        recentContactService.updateRecentContact(dto.getFromId(), dto.getGroupId(), 2, lastMsgContent);

        // 推送给在线群成员
        List<GroupMember> allMembers = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, dto.getGroupId())
        );

        // 为所有群成员更新最近联系人
        final String msgContentForRecent = lastMsgContent;
        for (GroupMember m : allMembers) {
            if (!m.getUserId().equals(dto.getFromId())) {
                recentContactService.updateRecentContact(m.getUserId(), dto.getGroupId(), 2, msgContentForRecent);
            }
        }

        Map<String, Object> pushMsg = new LinkedHashMap<>();
        pushMsg.put("type", "group_chat");
        pushMsg.put("msgId", String.valueOf(msgId));
        pushMsg.put("groupId", dto.getGroupId());
        pushMsg.put("fromId", dto.getFromId());
        pushMsg.put("content", dto.getContent());
        pushMsg.put("msgType", dto.getMsgType());
        pushMsg.put("sendTime", now.toString());
        // 发送者昵称
        Account senderAccount = accountMapper.selectById(dto.getFromId());
        pushMsg.put("senderName", senderAccount != null ? senderAccount.getNickname() : dto.getFromId());
        // 群名（用于前端会话列表显示）
        Group group = groupMapper.selectById(dto.getGroupId());
        if (group != null) {
            pushMsg.put("groupName", group.getName());
        }
        // 推送extra字段
        if (dto.getExtra() != null) {
            pushMsg.put("extra", dto.getExtra());
        }

        String pushJson = toJson(pushMsg);
        for (GroupMember m : allMembers) {
            Channel ch = sessionManager.getChannel(m.getUserId());
            if (ch != null && ch.isActive()) {
                ch.writeAndFlush(new TextWebSocketFrame(pushJson));
            }
        }

        // 构建返回VO
        MessageVo vo = new MessageVo();
        vo.setMsgId(msgId);
        vo.setFromId(dto.getFromId());
        vo.setToId(dto.getGroupId());
        vo.setContent(dto.getContent());
        vo.setMsgType(dto.getMsgType());
        vo.setStatus(MessageStatus.NORMAL.getValue());
        vo.setSendTime(now);
        vo.setExtra(message.getExtra());
        vo.setSenderName(senderAccount != null ? senderAccount.getNickname() : dto.getFromId());
        return vo;
    }

    @Override
    @Transactional
    public void revokeGroupMessage(String operatorId, Long msgId) {
        GroupMessage message = groupMessageMapper.selectById(msgId);
        if (message == null) {
            throw new BusinessException(ErrorCode.MESSAGE_NOT_EXIST);
        }
        if (message.getStatus().equals(MessageStatus.REVOKED.getValue())) {
            throw new BusinessException(ErrorCode.MESSAGE_ALREADY_REVOKED);
        }

        // 权限检查：发送者或群主/管理员
        if (!message.getFromId().equals(operatorId)) {
            GroupMember operatorMember = groupMemberMapper.selectOne(
                    new LambdaQueryWrapper<GroupMember>()
                            .eq(GroupMember::getGroupId, message.getGroupId())
                            .eq(GroupMember::getUserId, operatorId)
            );
            if (operatorMember == null ||
                    operatorMember.getRole().equals(GroupMemberRole.MEMBER.getValue())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "无权撤回该消息");
            }
        }

        // 更新状态
        groupMessageMapper.update(null,
                new LambdaUpdateWrapper<GroupMessage>()
                        .eq(GroupMessage::getMsgId, msgId)
                        .set(GroupMessage::getStatus, MessageStatus.REVOKED.getValue())
        );

        // 推送撤回通知
        List<GroupMember> allMembers = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, message.getGroupId())
        );

        Map<String, Object> revokeMsg = new LinkedHashMap<>();
        revokeMsg.put("type", "group_revoke");
        revokeMsg.put("msgId", String.valueOf(msgId));
        revokeMsg.put("groupId", message.getGroupId());
        revokeMsg.put("operatorId", operatorId);

        String revokeJson = toJson(revokeMsg);
        for (GroupMember m : allMembers) {
            Channel ch = sessionManager.getChannel(m.getUserId());
            if (ch != null && ch.isActive()) {
                ch.writeAndFlush(new TextWebSocketFrame(revokeJson));
            }
        }
    }

    @Override
    @Transactional
    public void deleteUserMessages(String groupId, String userId) {
        groupMessageMapper.update(null,
                new LambdaUpdateWrapper<GroupMessage>()
                        .eq(GroupMessage::getGroupId, groupId)
                        .eq(GroupMessage::getFromId, userId)
                        .set(GroupMessage::getStatus, MessageStatus.DELETED.getValue())
        );
    }

    @Override
    public List<MessageVo> getGroupHistory(String groupId, Long lastMsgId, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 15;
        }
        if (limit > 100) {
            limit = 100;
        }

        LambdaQueryWrapper<GroupMessage> wrapper = new LambdaQueryWrapper<GroupMessage>()
                .eq(GroupMessage::getGroupId, groupId)
                .ne(GroupMessage::getStatus, MessageStatus.DELETED.getValue())
                .orderByDesc(GroupMessage::getSendTime)
                .last("LIMIT " + limit);

        if (lastMsgId != null) {
            // 查出lastMsgId对应的sendTime作为游标
            GroupMessage lastMsg = groupMessageMapper.selectById(lastMsgId);
            if (lastMsg != null) {
                wrapper.lt(GroupMessage::getMsgId, lastMsgId);
            }
        }

        List<GroupMessage> messages = groupMessageMapper.selectList(wrapper);

        // 批量查询发送者昵称
        Set<String> fromIds = messages.stream().map(GroupMessage::getFromId).collect(Collectors.toSet());
        Map<String, String> nicknameMap = new java.util.HashMap<>();
        if (!fromIds.isEmpty()) {
            List<Account> accounts = accountMapper.selectList(
                    new LambdaQueryWrapper<Account>().in(Account::getUserId, fromIds)
            );
            accounts.forEach(a -> nicknameMap.put(a.getUserId(), a.getNickname()));
        }

        return messages.stream().map(msg -> {
            MessageVo vo = new MessageVo();
            vo.setMsgId(msg.getMsgId());
            vo.setFromId(msg.getFromId());
            vo.setToId(msg.getGroupId());
            vo.setContent(msg.getContent());
            vo.setMsgType(msg.getMsgType());
            vo.setStatus(msg.getStatus());
            vo.setSendTime(msg.getSendTime());
            vo.setExtra(msg.getExtra());
            vo.setSenderName(nicknameMap.getOrDefault(msg.getFromId(), msg.getFromId()));
            return vo;
        }).collect(Collectors.toList());
    }

    // ======================== 工具方法 ========================

    private GroupVo toGroupVo(Group group) {
        GroupVo vo = new GroupVo();
        vo.setGroupId(group.getGroupId());
        vo.setName(group.getName());
        vo.setOwnerId(group.getOwnerId());
        vo.setAnnouncement(group.getAnnouncement());
        vo.setMaxMember(group.getMaxMember());
        vo.setCreateTime(group.getCreateTime());
        Long count = groupMemberMapper.selectCount(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, group.getGroupId())
        );
        vo.setMemberCount(count.intValue());
        return vo;
    }

    private GroupMemberVo toGroupMemberVo(GroupMember member) {
        GroupMemberVo vo = new GroupMemberVo();
        vo.setUserId(member.getUserId());
        vo.setRole(member.getRole());
        vo.setNickname(member.getNickname());
        vo.setJoinTime(member.getJoinTime());
        vo.setMuteUntil(member.getMuteUntil());
        return vo;
    }

    private String toJson(Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JSON序列化失败", e);
            return "{}";
        }
    }
}
