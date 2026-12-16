// WS配置类（配置握手端点和消息订阅）
package io.github.luo36.luochat.config;

import io.github.luo36.luochat.security.JwtHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// STOMP（Simple/Streaming Text Oriented Messaging Protocol，简单文本定向消息协议）
// 是应用层的消息协议，用来做发布订阅、消息队列；它跑在 TCP / WebSocket 上面，不是传输层

@Configuration  // 注册为配置类
@EnableWebSocketMessageBroker   // 开启STOMP消息代理（WebSocket+订阅发布），让 `@MessageMapping`、`@SendTo` 这类 WebSocket 控制器注解生效
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;

    public WebSocketConfig(JwtHandshakeInterceptor jwtHandshakeInterceptor) {
        this.jwtHandshakeInterceptor = jwtHandshakeInterceptor;
    }

    /*
    * WebSocket 是基于 HTTP 升级而来的：
    * 1. 前端先发一个 HTTP 请求到 `/ws`，请求头带 `Upgrade: websocket`
    * 2. 服务端同意后，协议升级为 WebSocket，建立长连接
    * 3. 这个 `/ws` 就叫**握手端点**
    * */

    // 配置WS握手端点
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .addInterceptors(jwtHandshakeInterceptor)   // 握手拦截器挂到ws
                .setAllowedOriginPatterns("*"); //允许跨域握手
    }


    // 配置消息代理和与目的地前缀
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // topic：广播     queue：点对点私聊
        registry.enableSimpleBroker("/topic", "/queue");    // 开启简单消息代理，处理这两个前缀的目的地信息
        registry.setApplicationDestinationPrefixes("/app"); // 应用层目的地前缀，以/app开头路由到@MessageMapping控制
        registry.setUserDestinationPrefix("/user"); // 用户目的地前缀，用于点对点私聊
    }



}
