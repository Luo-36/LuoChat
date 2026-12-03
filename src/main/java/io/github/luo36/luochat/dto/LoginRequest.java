package io.github.luo36.luochat.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;    // 前端传来的用户名
    private String password;    // 前端传来的明文密码
}
