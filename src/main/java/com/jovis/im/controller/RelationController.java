package com.jovis.im.controller;

import com.jovis.im.common.Result;
import com.jovis.im.model.dto.FriendAddDto;
import com.jovis.im.model.vo.FriendVo;
import com.jovis.im.service.RelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/relation")
public class RelationController {

    @Autowired
    private RelationService relationService;

    @PostMapping("/friend/add")
    public Result<Void> addFriend(@RequestBody FriendAddDto dto) {
        relationService.addFriend(dto);
        return Result.ok();
    }

    @DeleteMapping("/friend/delete")
    public Result<Void> deleteFriend(@RequestParam String userId, @RequestParam String friendId) {
        relationService.deleteFriend(userId, friendId);
        return Result.ok();
    }

    @GetMapping("/friend/list/{userId}")
    public Result<List<FriendVo>> getFriendList(@PathVariable String userId) {
        return Result.ok(relationService.getFriendList(userId));
    }

    @PostMapping("/blacklist/add")
    public Result<Void> addBlacklist(@RequestParam String userId, @RequestParam String blockId) {
        relationService.addBlacklist(userId, blockId);
        return Result.ok();
    }

    @DeleteMapping("/blacklist/delete")
    public Result<Void> deleteBlacklist(@RequestParam String userId, @RequestParam String blockId) {
        relationService.deleteBlacklist(userId, blockId);
        return Result.ok();
    }

    @GetMapping("/blacklist/list/{userId}")
    public Result<List<String>> getBlacklist(@PathVariable String userId) {
        return Result.ok(relationService.getBlacklist(userId));
    }
}
