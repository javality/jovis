package com.jovis.im.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GroupMemberVo {

    private String userId;

    private Integer role;

    private String nickname;

    private String avatar;

    private LocalDateTime joinTime;

    private LocalDateTime muteUntil;
}
