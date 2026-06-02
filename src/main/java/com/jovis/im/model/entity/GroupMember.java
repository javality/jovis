package com.jovis.im.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("im_group_member")
public class GroupMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String groupId;

    private String userId;

    private Integer role;

    private String nickname;

    private LocalDateTime joinTime;

    private LocalDateTime muteUntil;
}
