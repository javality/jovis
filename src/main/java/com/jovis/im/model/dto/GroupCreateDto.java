package com.jovis.im.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class GroupCreateDto {

    private String name;

    private String ownerId;

    private List<String> memberList;

    private String announcement;

    private Integer maxMember;
}
