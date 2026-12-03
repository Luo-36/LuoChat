// 用来传递注册数据
package io.github.luo36.luochat.dto;

import lombok.Data;


@Data
public class RegisterRequest {  // 注册函数
    private String username;
    private String password;
    private String nickname;
}
