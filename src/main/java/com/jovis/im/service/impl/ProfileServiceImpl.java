package com.jovis.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.jovis.im.common.ErrorCode;
import com.jovis.im.common.exception.BusinessException;
import com.jovis.im.mapper.AccountMapper;
import com.jovis.im.mapper.ProfileMapper;
import com.jovis.im.model.dto.ProfileSetDto;
import com.jovis.im.model.entity.Account;
import com.jovis.im.model.entity.Profile;
import com.jovis.im.model.vo.ProfileVo;
import com.jovis.im.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileMapper profileMapper;
    private final AccountMapper accountMapper;

    @Override
    public void setProfile(ProfileSetDto dto) {
        // 检查账号是否存在
        Account account = accountMapper.selectById(dto.getUserId());
        if (account == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }

        // 根据userId更新Profile记录，只更新非null字段
        Profile profile = new Profile();
        BeanUtils.copyProperties(dto, profile);
        profile.setUpdateTime(LocalDateTime.now());

        UpdateWrapper<Profile> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("user_id", dto.getUserId());
        updateWrapper.set("update_time", LocalDateTime.now());

        if (profile.getNickname() != null) {
            updateWrapper.set("nickname", profile.getNickname());
        }
        if (profile.getAvatar() != null) {
            updateWrapper.set("avatar", profile.getAvatar());
        }
        if (profile.getGender() != null) {
            updateWrapper.set("gender", profile.getGender());
        }
        if (profile.getSignature() != null) {
            updateWrapper.set("signature", profile.getSignature());
        }
        if (profile.getEmail() != null) {
            updateWrapper.set("email", profile.getEmail());
        }
        if (profile.getPhone() != null) {
            updateWrapper.set("phone", profile.getPhone());
        }
        if (profile.getBirthday() != null) {
            updateWrapper.set("birthday", profile.getBirthday());
        }

        profileMapper.update(null, updateWrapper);
    }

    @Override
    public ProfileVo getProfile(String userId) {
        Profile profile = profileMapper.selectById(userId);
        if (profile == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }
        ProfileVo vo = new ProfileVo();
        BeanUtils.copyProperties(profile, vo);
        return vo;
    }
}
