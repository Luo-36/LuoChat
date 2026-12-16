// JWT握手拦截器（检查器）
package io.github.luo36.luochat.security;


import io.github.luo36.luochat.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;
    public JwtHandshakeInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }


    // WS握手前的鉴权
    @Override
    public boolean beforeHandshake (ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) {

        // 1.从URL里取Token
        String token = null;
        if (request instanceof ServletServerHttpRequest servletReq) {
            token = servletReq.getServletRequest().getParameter("token");
        }

        // 2.没带token 返回401，拒绝握手
        if(token == null || token.isBlank()) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
        // 3.校验token：合法就放行，存下用户信息：非法抛异常
        try {
            Claims claims = jwtUtil.parse(token);   // 解析token
            Long userId = Long.valueOf(claims.getSubject());    // 获得用户信息头
            String username = claims.get("username", String.class); // 获取用户名

            attributes.put("userId", userId);
            attributes.put("username", username);
            return true;
        } catch(Exception e) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
    }

    // 握手后完成回调
    @Override
    public void afterHandshake (ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler wsHandler,
                               Exception exception) {

    }


}
