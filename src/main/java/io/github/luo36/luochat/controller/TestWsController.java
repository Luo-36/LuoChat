// 测试WS连通
package io.github.luo36.luochat.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

@Controller
public class TestWsController {

    @MessageMapping("/hello")
    @SendTo("/topic/hello")
    public String hello(String msg) {
        return "get" + msg;
    }

}

