package io.github.luo36.luochat.controller;

import io.github.luo36.luochat.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        LoginUser user = (LoginUser) authentication.getPrincipal(); // 取出当前用户
        return Map.of("id", user.getId(), "username", user.getUsername());
    }

}
