package com.jovis.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jovis.im.model.entity.Profile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProfileMapper extends BaseMapper<Profile> {
}
