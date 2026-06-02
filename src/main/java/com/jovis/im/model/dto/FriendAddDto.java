package com.jovis.im.model.dto;

import lombok.Data;

@Data
public class FriendAddDto {

    private String userId;

    private String friendId;

    private String remark;
}
