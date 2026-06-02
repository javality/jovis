package com.jovis.im.controller;

import com.jovis.im.callback.CallbackEvent;
import com.jovis.im.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/callback")
@Slf4j
public class CallbackController {

    @PostMapping("/receive")
    public Result<Void> receiveCallback(@RequestBody CallbackEvent event) {
        log.info("Received callback: type={}, timestamp={}, data={}",
                event.getType(), event.getTimestamp(), event.getData());
        return Result.ok();
    }
}
