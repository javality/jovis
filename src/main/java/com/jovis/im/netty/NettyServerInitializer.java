package com.jovis.im.netty;

import com.jovis.im.netty.handler.HeartBeatHandler;
import com.jovis.im.netty.handler.MessageDispatcher;
import com.jovis.im.netty.handler.WebSocketHandler;
import com.jovis.im.netty.session.SessionManager;
import com.jovis.im.service.CallbackService;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class NettyServerInitializer extends ChannelInitializer<SocketChannel> {

    private final MessageDispatcher messageDispatcher;
    private final SessionManager sessionManager;
    private final com.jovis.im.config.NettyConfig nettyConfig;
    private final CallbackService callbackService;

    @Override
    protected void initChannel(SocketChannel ch) {
        ch.pipeline()
                // HTTP 编解码
                .addLast(new HttpServerCodec())
                // HTTP 消息聚合，最大内容长度 65536
                .addLast(new HttpObjectAggregator(65536))
                // 大文件写入支持
                .addLast(new ChunkedWriteHandler())
                // 空闲检测：读超时 60s
                .addLast(new IdleStateHandler(60, 0, 0, TimeUnit.SECONDS))
                // WebSocket 协议处理，路径从配置读取
                .addLast(new WebSocketServerProtocolHandler(nettyConfig.getPath()))
                // 心跳超时处理
                .addLast(new HeartBeatHandler(sessionManager, callbackService))
                // 业务消息处理
                .addLast(new WebSocketHandler(messageDispatcher, sessionManager));
    }
}
