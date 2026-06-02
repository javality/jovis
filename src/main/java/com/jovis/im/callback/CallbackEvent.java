package com.jovis.im.callback;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class CallbackEvent {

    private CallbackType type;
    private String timestamp;
    private Map<String, Object> data;

    public CallbackEvent(CallbackType type, Map<String, Object> data) {
        this.type = type;
        this.timestamp = LocalDateTime.now().toString();
        this.data = data;
    }
}
