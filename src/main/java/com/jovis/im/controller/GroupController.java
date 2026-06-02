package com.jovis.im.controller;

import com.jovis.im.common.Result;
import com.jovis.im.model.dto.GroupCreateDto;
import com.jovis.im.model.dto.GroupMemberAddDto;
import com.jovis.im.model.dto.GroupMessageSendDto;
import com.jovis.im.model.vo.GroupMemberVo;
import com.jovis.im.model.vo.GroupVo;
import com.jovis.im.model.vo.MessageVo;
import com.jovis.im.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/group")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    /**
     * 获取所有群组
     */
    @GetMapping("/all")
    public Result<List<GroupVo>> getAllGroups() {
        return Result.ok(groupService.getAllGroups());
    }

    /**
     * 创建群组
     */
    @PostMapping("/create")
    public Result<GroupVo> createGroup(@RequestBody GroupCreateDto dto) {
        return Result.ok(groupService.createGroup(dto));
    }

    /**
     * 获取群详细资料
     */
    @GetMapping("/{groupId}")
    public Result<GroupVo> getGroupDetail(@PathVariable String groupId) {
        return Result.ok(groupService.getGroupDetail(groupId));
    }

    /**
     * 获取群成员详细资料
     */
    @GetMapping("/{groupId}/members")
    public Result<List<GroupMemberVo>> getGroupMembers(@PathVariable String groupId) {
        return Result.ok(groupService.getGroupMembers(groupId));
    }

    /**
     * 修改群基础资料
     */
    @PutMapping("/{groupId}/update")
    public Result<Void> updateGroup(
            @PathVariable String groupId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String announcement,
            @RequestParam(required = false) Integer maxMember) {
        groupService.updateGroup(groupId, name, announcement, maxMember);
        return Result.ok();
    }

    /**
     * 增加群成员
     */
    @PostMapping("/members/add")
    public Result<Void> addMembers(@RequestBody GroupMemberAddDto dto) {
        groupService.addMembers(dto);
        return Result.ok();
    }

    /**
     * 删除群成员
     */
    @PostMapping("/members/remove")
    public Result<Void> removeMembers(
            @RequestParam String groupId,
            @RequestBody List<String> userIds) {
        groupService.removeMembers(groupId, userIds);
        return Result.ok();
    }

    /**
     * 修改群成员资料
     */
    @PutMapping("/members/update")
    public Result<Void> updateMemberInfo(
            @RequestParam String groupId,
            @RequestParam String userId,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer role) {
        groupService.updateMemberInfo(groupId, userId, nickname, role);
        return Result.ok();
    }

    /**
     * 解散群组
     */
    @PostMapping("/{groupId}/dismiss")
    public Result<Void> dismissGroup(
            @PathVariable String groupId,
            @RequestParam String operatorId) {
        groupService.dismissGroup(groupId, operatorId);
        return Result.ok();
    }

    /**
     * 获取用户所加入的群组
     */
    @GetMapping("/user/{userId}/groups")
    public Result<List<GroupVo>> getUserGroups(@PathVariable String userId) {
        return Result.ok(groupService.getUserGroups(userId));
    }

    /**
     * 查询用户在群组中的身份
     */
    @GetMapping("/{groupId}/user/{userId}/role")
    public Result<GroupMemberVo> getUserRoleInGroup(
            @PathVariable String groupId,
            @PathVariable String userId) {
        return Result.ok(groupService.getUserRoleInGroup(groupId, userId));
    }

    /**
     * 批量禁言
     */
    @PostMapping("/{groupId}/mute")
    public Result<Void> muteMembers(
            @PathVariable String groupId,
            @RequestBody List<String> userIds,
            @RequestParam long muteMinutes) {
        groupService.muteMembers(groupId, userIds, muteMinutes);
        return Result.ok();
    }

    /**
     * 取消禁言
     */
    @PostMapping("/{groupId}/unmute")
    public Result<Void> unmuteMembers(
            @PathVariable String groupId,
            @RequestBody List<String> userIds) {
        groupService.unmuteMembers(groupId, userIds);
        return Result.ok();
    }

    /**
     * 获取被禁言群成员列表
     */
    @GetMapping("/{groupId}/muted-members")
    public Result<List<GroupMemberVo>> getMutedMembers(@PathVariable String groupId) {
        return Result.ok(groupService.getMutedMembers(groupId));
    }

    /**
     * 发送群消息
     */
    @PostMapping("/message/send")
    public Result<MessageVo> sendGroupMessage(@RequestBody GroupMessageSendDto dto) {
        return Result.ok(groupService.sendGroupMessage(dto));
    }

    /**
     * 撤回群消息
     */
    @PostMapping("/message/revoke")
    public Result<Void> revokeGroupMessage(
            @RequestParam String operatorId,
            @RequestParam Long msgId) {
        groupService.revokeGroupMessage(operatorId, msgId);
        return Result.ok();
    }

    /**
     * 删除指定用户的消息
     */
    @DeleteMapping("/message/delete-user-messages")
    public Result<Void> deleteUserMessages(
            @RequestParam String groupId,
            @RequestParam String userId) {
        groupService.deleteUserMessages(groupId, userId);
        return Result.ok();
    }

    /**
     * 拉取群历史消息
     */
    @GetMapping("/{groupId}/messages")
    public Result<List<MessageVo>> getGroupHistory(
            @PathVariable String groupId,
            @RequestParam(required = false) Long lastMsgId,
            @RequestParam(defaultValue = "15") Integer limit) {
        return Result.ok(groupService.getGroupHistory(groupId, lastMsgId, limit));
    }
}
