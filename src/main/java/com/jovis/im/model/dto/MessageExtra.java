package com.jovis.im.model.dto;

import lombok.Data;

@Data
public class MessageExtra {

    // 图片消息
    private String imageUrl;        // 图片URL
    private String thumbnailUrl;    // 缩略图URL
    private Integer imageWidth;     // 图片宽度
    private Integer imageHeight;    // 图片高度
    private Long fileSize;          // 文件大小(字节)

    // 音频消息
    private String audioUrl;        // 音频URL
    private Integer duration;       // 音频时长(秒)

    // 定位消息
    private Double latitude;        // 纬度
    private Double longitude;       // 经度
    private String address;         // 地址描述
    private String poiName;         // POI名称

    // 分享消息
    private String shareTitle;      // 分享标题
    private String shareDesc;       // 分享描述
    private String shareUrl;        // 分享链接
    private String shareThumbUrl;   // 分享缩略图
}