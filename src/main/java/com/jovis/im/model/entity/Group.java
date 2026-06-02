package com.jovis.im.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("im_group")
public class Group {

    @TableId
    private String groupId;

    private String name;

    private String ownerId;

    private String announcement;

    private Integer maxMember;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
