package com.jovis.im.netty.handler;

import com.jovis.im.netty.session.SessionManager;
import com.jovis.im.service.CallbackService;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class HeartBeatHandler extends ChannelInboundHandlerAdapter {

    private final SessionManager sessionManager;
    private final CallbackService callbackService;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent event) {
            switch (event.state()) {
                case READER_IDLE -> {
                    String userId = sessionManager.getChannelUserId(ctx.channel());
                    log.warn("用户 {} 读超时，关闭连接", userId);
                    callbackService.onHeartbeatTimeout(userId);
                    sessionManager.unbind(userId);
                    ctx.close();
                }
                case WRITER_IDLE -> log.debug("写空闲触发");
                case ALL_IDLE -> log.debug("全空闲触发");
            }
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }
}
