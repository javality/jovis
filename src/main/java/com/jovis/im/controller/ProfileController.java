package com.jovis.im.controller;

import com.jovis.im.common.Result;
import com.jovis.im.model.dto.ProfileSetDto;
import com.jovis.im.model.vo.ProfileVo;
import com.jovis.im.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/set")
    public Result<Void> setProfile(@RequestBody ProfileSetDto dto) {
        profileService.setProfile(dto);
        return Result.ok();
    }

    @GetMapping("/{userId}")
    public Result<ProfileVo> getProfile(@PathVariable String userId) {
        ProfileVo vo = profileService.getProfile(userId);
        return Result.ok(vo);
    }
}
