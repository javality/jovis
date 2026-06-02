package com.jovis.im.service;

import com.jovis.im.model.dto.ProfileSetDto;
import com.jovis.im.model.vo.ProfileVo;

public interface ProfileService {

    void setProfile(ProfileSetDto dto);

    ProfileVo getProfile(String userId);
}
