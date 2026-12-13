// STOMP的事件监听
package io.github.luo36.luochat.listener;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;

@Component
public class StompSessionListener {


    // 监听STOMP连接事件
    @EventListener  // 使其可以监听应用事件，STOMP连接成功SPring会调用
    public void onConnected (SessionConnectedEvent event) {     //
        // 从事件读取当前连接的Principal
        Principal user = event.getUser();

        // Principal可能为空，做一个兜底
        String userName = user == null ? "anonymous" : user.getName();  // 如果为空，用anonymous代替

        // 连接事件没有直接的getSessionId(),需要从STOMP消息头取
        String sessionId = SimpMessageHeaderAccessor
                .wrap(event.getMessage())   // 把event的Message包装成
                .getSessionId();

        // print
        System.out.println("[STOMP CONNECT] user= " + userName + ",sessionId=" + sessionId);

    }

    // 监听STOMP断开事件
    @EventListener
    public void onDisconnected (SessionDisconnectEvent event) {
        // 断开事件专门提供了getSessionId，可以从断开事件获取sessionId
        String sessionId = event.getSessionId();

        // 拿到断开对应的Principal
        Principal user = event.getUser();

        // 防空处理
        String userName = user == null ? "anonymous" : user.getName();

        // 获取结束状态码
        int closeStatues = event.getCloseStatus().getCode();    // getCloseStatus()返回对象，getCode返回int

        // print
        System.out.println("[STOMP DISCONNECT] user = " + userName + ", sessionId =" + sessionId + ", closeStatus: " + closeStatues);
    }


}
