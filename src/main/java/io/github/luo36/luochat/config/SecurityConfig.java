// 安全过滤链
package io.github.luo36.luochat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration  // 声明这是一个配置类
@EnableWebSecurity  // 开启web安全功能
public class SecurityConfig {

    // 注入过滤器
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // @Bean 是 Spring 框架中一个方法级别的注解。它的作用是告诉 Spring 容器：请执行这个方法，并将该方法返回的对象注册为一个由 Spring IoC 容器管理的 Bean。

    // 配置一条 Spring Security 的安全过滤链
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {    // HttpSecurity http：Spring 给我们的配置构造器，用来拼装安全规则。
        http
                .csrf(AbstractHttpConfigurer::disable)  // 关闭CSRF防护CSRF（Cross-Site Request Forgery，跨站请求伪造）
                // 因为用了Jwt，是无状态服务，可以不开
                .sessionManagement(sm ->    // 设置成无状态会话，每次都会清空会话上下文
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()    // 如果路径匹配则放行
                        .requestMatchers("/ws/**","/ws","/ws-test.html").permitAll()    // 放行WS和测试页
                        .anyRequest().authenticated()   // 其他所有请求都必须“已认证才能进”
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);  // 把jwt过滤添加到用户密码过滤器之前
        return http.build();    // 构建并返回这条过滤链
    }
}


/* HttpSecurity http可以配置
* 是否启用 CSRF 防护。
* 是否使用 Session。
* 哪些接口允许匿名访问。
* 哪些接口必须登录。
* 是否添加自定义 JWT 过滤器。
* 如何处理登录失败和权限不足。*/