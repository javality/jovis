package com.jovis.im.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "netty.websocket")
public class NettyConfig {

    /**
     * WebSocket 端口
     */
    private int port = 9090;

    /**
     * WebSocket 路径
     */
    private String path = "/ws";

    /**
     * Worker 线程数，0 表示使用默认值（CPU核心数*2）
     */
    private int workerThreads = 0;
}
