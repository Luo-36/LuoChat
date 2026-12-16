// STOMP的事件监听
package io.github.luo36.luochat.listener;

import io.github.luo36.luochat.security.LoginUser;
import io.github.luo36.luochat.service.OnlineUserService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import java.security.Principal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class StompSessionListener {
    // 保存本机的活动连接
    // 用Map来存session（），<userId, set<String>>，set<String>存sessions（会话id的集合），实现接口用HashMap自动去重，保证每个用户只有一个键值对
    private final Map<Long, Set<String>> activeSessions = new HashMap<>();
    private final OnlineUserService onlineUserService;  // 用于更新Redis
    public StompSessionListener(OnlineUserService onlineUserService) {
        this.onlineUserService = onlineUserService;
    }

    // 监听STOMP连接事件
    @EventListener  // 使其可以监听应用事件，STOMP连接成功SPring会调用
    public void onConnected (SessionConnectedEvent event) {     //
        // 从事件读取当前连接的Principal
        Principal user = event.getUser();

        // 拿到数据库的用户id
        Long userId  = resolveUserId(user);

        if(userId == null) {
            // 如果Principal为空则记录null，否则记录实际类型
            String principalType = user == null ? "null" : user.getClass().getName();
            System.out.println("[STOMP DIAG] Principal 类型=" + principalType);
        }

        // Principal可能为空，做一个兜底
        String userName = user == null ? "anonymous" : user.getName();  // 如果为空，用anonymous代替

        // 连接事件没有直接的getSessionId(),需要从STOMP消息头取
        String sessionId = SimpMessageHeaderAccessor
                .wrap(event.getMessage())   // 把event的Message包装成
                .getSessionId();

        if(userId == null || sessionId == null) { return; }

        // print
        System.out.println("[STOMP CONNECT] user= " + userName
                + ", userId = " + userId
                + ",sessionId=" + sessionId);

        // 加互斥锁,来标记在线
        synchronized (activeSessions) {
            //computeIfAbsent：userId 不存在时调用函数创建一个 空的HashSet 并放入 Map；已存在时直接返回已有值。
            Set<String> sessions = activeSessions.computeIfAbsent(
                    userId,
                    ignored -> new HashSet<>()
            );

            boolean added = sessions.add(sessionId);    // 把添加sessionId加入Set<String>

            if(added && sessions.size()==1) {   // 如果增加新会话，且只有一个会话就标记在线
                onlineUserService.markOnline(userId);
                System.out.println(userName + userId + "已上线！");
            }

        }



    }

    // 监听STOMP断开事件
    @EventListener
    public void onDisconnected (SessionDisconnectEvent event) {
        // 断开事件专门提供了getSessionId，可以从断开事件获取sessionId
        String sessionId = event.getSessionId();

        // 拿到断开对应的Principal
        Principal user = event.getUser();

        // 拿到数据库的用户id
        Long userId  = resolveUserId(user);

        if(userId == null) {
            // 如果Principal为空则记录null，否则记录实际类型
            String principalType = user == null ? "null" : user.getClass().getName();
            System.out.println("[STOMP DIAG] Principal 类型=" + principalType);
        }

        if(userId == null || sessionId ==null){ return; }

        // 防空处理
        String userName = user == null ? "anonymous" : user.getName();

        // 获取结束状态码
        int closeStatues = event.getCloseStatus().getCode();    // getCloseStatus()返回对象，getCode返回int

        // print
        System.out.println("[STOMP DISCONNECT] user = " + userName
                + ", sessionId =" + sessionId
                + ", userId = " + userId
                + ", closeStatus: " + closeStatues);

        synchronized (activeSessions) {
            Set<String> sessions = activeSessions.get(userId);  // 取出当前用户id
            if(sessions == null || !sessions.remove(sessionId)) { return; }

            if(sessions.isEmpty()) {    // 如果一个会话都没有则标记为离线
                activeSessions.remove(userId);
                onlineUserService.markOffline(userId);
                System.out.println(userName + userId + "已下线！");
            }
        }

    }

    // 从事件给出的身份对象中安全地取出数据库 userId
    private Long resolveUserId(Principal user) {
        // JWT 过滤器把 LoginUser 包在 Authentication 里；先确认外层类型，保证getPrincipal()可用
        if(user instanceof Authentication authentication) {
            Object principal = authentication.getPrincipal();

            // 再确认内部对象确实是本项目的 LoginUser
            if(principal instanceof LoginUser loginUser) {
                return loginUser.getId();   // 返回数据库用户ID，=
            }
        }
        // 缺失时返回空值
        return null;
    }


}
