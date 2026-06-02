package com.jovis.im.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("im_friend")
public class Friend {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;

    private String friendId;

    private String remark;

    private LocalDateTime addTime;
}
