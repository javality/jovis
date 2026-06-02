package com.jovis.im.netty.session;

import com.jovis.im.service.CallbackService;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class SessionManager {

    private final StringRedisTemplate stringRedisTemplate;
    private final CallbackService callbackService;

    private static final String ONLINE_KEY_PREFIX = "im:online:";
    private static final long ONLINE_TTL_SECONDS = 90;

    /**
     * Channel 属性 Key，用于存储 userId
     */
    public static final AttributeKey<String> USER_ID_ATTR = AttributeKey.valueOf("userId");

    /**
     * 本地 userId -> Channel 映射
     */
    private final ConcurrentHashMap<String, Channel> channelMap = new ConcurrentHashMap<>();

    /**
     * 绑定用户和 Channel，设置 Redis 在线状态
     */
    public void bind(String userId, Channel channel) {
        // 如果该用户已有旧连接，先关闭旧连接
        Channel oldChannel = channelMap.put(userId, channel);
        if (oldChannel != null && oldChannel.isActive()) {
            oldChannel.attr(USER_ID_ATTR).set(null);
            oldChannel.close();
            log.info("用户 {} 旧连接被替换并关闭", userId);
        }

        // 在 Channel 上绑定 userId
        channel.attr(USER_ID_ATTR).set(userId);

        // 设置 Redis 在线状态
        stringRedisTemplate.opsForValue().set(ONLINE_KEY_PREFIX + userId, "1", java.time.Duration.ofSeconds(ONLINE_TTL_SECONDS));

        callbackService.onUserOnline(userId);
        log.info("用户 {} 绑定连接 {}", userId, channel.id().asShortText());
    }

    /**
     * 移除映射，删除 Redis key
     */
    public void unbind(String userId) {
        if (userId == null) {
            return;
        }
        Channel channel = channelMap.remove(userId);
        if (channel != null) {
            channel.attr(USER_ID_ATTR).set(null);
        }
        stringRedisTemplate.delete(ONLINE_KEY_PREFIX + userId);
        callbackService.onUserOffline(userId);
        log.info("用户 {} 解绑连接", userId);
    }

    /**
     * 获取本地 Channel
     */
    public Channel getChannel(String userId) {
        return channelMap.get(userId);
    }

    /**
     * 查询 Redis 判断是否在线
     */
    public boolean isOnline(String userId) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(ONLINE_KEY_PREFIX + userId));
    }

    /**
     * 刷新 Redis TTL
     */
    public void refreshOnline(String userId) {
        if (userId != null && channelMap.containsKey(userId)) {
            stringRedisTemplate.expire(ONLINE_KEY_PREFIX + userId, java.time.Duration.ofSeconds(ONLINE_TTL_SECONDS));
        }
    }

    /**
     * 从 Channel attr 获取 userId
     */
    public String getChannelUserId(Channel channel) {
        return channel.attr(USER_ID_ATTR).get();
    }
}
