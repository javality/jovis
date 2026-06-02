package com.jovis.im.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FriendVo {

    private String userId;

    private String friendId;

    private String remark;

    private String nickname;

    private LocalDateTime addTime;
}
