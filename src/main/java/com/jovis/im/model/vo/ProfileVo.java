package com.jovis.im.model.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProfileVo {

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
