package com.jovis.im.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@Slf4j
public class CallbackDispatcher {

    @Value("${im.callback.enabled}")
    private boolean enabled;

    @Value("${im.callback.url}")
    private String callbackUrl;

    private final RestTemplate restTemplate;
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    public CallbackDispatcher() {
        this.restTemplate = new RestTemplate();
    }

    public void dispatch(CallbackType type, Map<String, Object> data) {
        if (!enabled) return;
        CallbackEvent event = new CallbackEvent(type, data);
        executor.submit(() -> {
            try {
                restTemplate.postForObject(callbackUrl, event, String.class);
                log.info("Callback dispatched: type={}, data={}", type, data);
            } catch (Exception e) {
                log.error("Callback dispatch failed: type={}, error={}", type, e.getMessage());
            }
        });
    }
}
