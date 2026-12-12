// 当前登录用户对象
package io.github.luo36.luochat.security;

import java.security.Principal; // 让当前用户对象提供稳定的身份名称

public class LoginUser implements Principal {

    private final Long id;
    private final String username;

    public LoginUser(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }

    @Override   // 提供一个身份名称
    public String getName() {
        return  String.valueOf(username + "(" + id.toString() + ")");    // 用ID + 用户名当身份名称
    }

}
