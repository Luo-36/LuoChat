// 暴露注册接口
package io.github.luo36.luochat.controller;


import io.github.luo36.luochat.dto.LoginRequest;
import io.github.luo36.luochat.dto.RegisterRequest;
import io.github.luo36.luochat.entity.User;
import io.github.luo36.luochat.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController // 标记web接口类，返回值自动转json
@RequestMapping("/api/auth")
public class AuthController {
    // DI
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // 接收POST请求，接口url 是 RequestMapping + PostMapping 拼起来
    // 也就是映射 POST /api/auth/register
    @PostMapping("/register")
    // @RequestBody: 把前端发过来的请求体 JSON 反序列化成 RegisterRequest 对象
    public Map<String, Object> register(@RequestBody RegisterRequest req) {
        // 从http请求里拿到传入的数据
        // 接收到前端请求后，调用业务函数
        User user = userService.register(req.getUsername(), req.getPassword(), req.getNickname());
        // 等业务函数处理完，返回一个对象给前端
        return Map.of("id",user.getId(), "username", user.getUsername(), "nickname", user.getNickname());   // 把这三个键值对返回给前端
    }

    // 映射： /api/auth/register
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {
        // 调用登录函数，从前端获取 用户名和密码 传入登录函数
        String token = userService.login(req.getUsername(), req.getPassword());
        return Map.of("token", token);
    }




}
