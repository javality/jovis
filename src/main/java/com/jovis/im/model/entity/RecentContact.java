package com.jovis.im.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("im_recent_contact")
public class RecentContact {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;

    private String contactId;

    private Integer contactType;

    private LocalDateTime lastMsgTime;

    private String lastMsgContent;
}
