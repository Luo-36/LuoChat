// 测试WS连通
package io.github.luo36.luochat.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class TestWsController {

    // hello测试
    @MessageMapping("/hello")
    @SendTo("/topic/hello")
    public String hello(String msg) {
        return " get" + msg;
    }

    // 回声测试
    @MessageMapping("/echo")
    @SendTo("/topic/echo")
    public String echo(String msg) { return " echo " + msg; }

    // 测试principal
    @MessageMapping("/whoami")
    @SendToUser("/queue/whoami")
    public String whoAmI(Principal principal) {
        return "当前用户："+principal.getName();
    }

    // 广播聊天
    @MessageMapping("/message")
    @SendTo("/topic/message")
    public String message(String msg, Principal principal) {
        return principal.getName()+ ":" + msg;
    }

    // profile（练习用）
    @MessageMapping("/profile")
    @SendToUser("/queue/profile")   // 下面这个principal由Spring提供
    public String profile(String msg, Principal principal) {
        return principal.getName()+ ":" + msg;
    }


}

