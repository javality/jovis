package com.jovis.im.netty;

import com.jovis.im.config.NettyConfig;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NettyServer implements CommandLineRunner {

    private final NettyConfig nettyConfig;
    private final NettyServerInitializer nettyServerInitializer;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    @Override
    public void run(String... args) {
        // 在新线程中启动 Netty，不阻塞 SpringBoot 主线程
        new Thread(this::start, "netty-server").start();
    }

    private void start() {
        bossGroup = new NioEventLoopGroup(1);
        int workerThreads = nettyConfig.getWorkerThreads();
        workerGroup = workerThreads > 0
                ? new NioEventLoopGroup(workerThreads)
                : new NioEventLoopGroup();

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(nettyServerInitializer)
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true);

            ChannelFuture future = bootstrap.bind(nettyConfig.getPort()).sync();
            log.info("Netty WebSocket 服务启动成功，端口: {}，路径: {}", nettyConfig.getPort(), nettyConfig.getPath());

            future.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            log.error("Netty 服务被中断", e);
            Thread.currentThread().interrupt();
        } finally {
            destroy();
        }
    }

    @PreDestroy
    public void destroy() {
        log.info("正在关闭 Netty 服务...");
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        log.info("Netty 服务已关闭");
    }
}
