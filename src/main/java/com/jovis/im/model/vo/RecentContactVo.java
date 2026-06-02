package com.jovis.im.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecentContactVo {

    private String contactId;

    private Integer contactType;

    private LocalDateTime lastMsgTime;

    private String lastMsgContent;

    private String nickname;

    private String avatar;
}
