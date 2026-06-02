package com.jovis.im.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("im_profile")
public class Profile {

    @TableId
    private String userId;

    private String nickname;

    private String avatar;

    private Integer gender;

    private String signature;

    private String email;

    private String phone;

    private LocalDate birthday;

    private LocalDateTime updateTime;
}
