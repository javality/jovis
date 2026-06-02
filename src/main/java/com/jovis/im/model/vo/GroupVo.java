package com.jovis.im.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GroupVo {

    private String groupId;

    private String name;

    private String ownerId;

    private String announcement;

    private Integer maxMember;

    private Integer memberCount;

    private LocalDateTime createTime;
}
