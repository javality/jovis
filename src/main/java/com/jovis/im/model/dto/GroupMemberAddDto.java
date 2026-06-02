package com.jovis.im.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class GroupMemberAddDto {

    private String groupId;

    private List<String> memberList;
}
