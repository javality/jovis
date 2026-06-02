package com.jovis.im.model.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ProfileSetDto {

    private String userId;

    private String nickname;

    private String avatar;

    private Integer gender;

    private String signature;

    private String email;

    private String phone;

    private LocalDate birthday;
}
