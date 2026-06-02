package com.jovis.im.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AccountVo {

    private String userId;

    private String nickname;

    private Integer status;

    private LocalDateTime createTime;
}
