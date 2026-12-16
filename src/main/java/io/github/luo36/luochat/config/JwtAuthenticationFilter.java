// Jwt认证过滤器（校验JWT，创建Authentication，放入SecurityContext）
package io.github.luo36.luochat.config;

import io.github.luo36.luochat.security.LoginUser;
import io.github.luo36.luochat.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component  // 交给spring管理，为了注入到SecurityConfig
public class JwtAuthenticationFilter extends OncePerRequestFilter { // OncePerRequestFilter 保证一个请求只过滤一遍
    // DI
    private final JwtUtil jwtUtil;
    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    // 实行过滤
    @Override
    protected void doFilterInternal(HttpServletRequest request, // http请求
                                    HttpServletResponse response,   // http返回
                                    FilterChain filterChain)    // 过滤链
    throws ServletException, IOException {

        String token = resolveToken(request);   // 处理的请求后获取Token

        // 有token，且没认证过才解析（在Context里找有没有已有的认证）
        if(token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                // 解析JWT
                Claims claims = jwtUtil.parse(token);
                Long userId = Long.valueOf(claims.getSubject());    // get userId
                String username = claims.get("username", String.class); // get custom field

                LoginUser loginUser = new LoginUser(userId, username);  // 把当前用户打包为一个对象

                // 生成Authentication,放入SecurityContext
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        loginUser,  // 当前用户对象
                        null,   // JWT不用密码
                        AuthorityUtils.NO_AUTHORITIES); // 暂不细分角色
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));  // 标记此人已认证

                SecurityContextHolder.getContext().setAuthentication(authentication); // 标记“已认证”
            } catch(Exception e) {
                SecurityContextHolder.clearContext();   // token无效，当作未认证拦下
            }
        }
        filterChain.doFilter(request, response);    // 放行到下一个过滤器
    }

    // 处理请求，返回Token
    private String resolveToken(HttpServletRequest request) {
        // 方法1：
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7); // 跳过Bearer的前缀
        }
        // 方法2：走websocket用
        String tokenParam = request.getParameter("token");
        if(tokenParam != null && !tokenParam.isBlank()) {
            return tokenParam;
        }
        // 都没有
        return null;
    }


}
