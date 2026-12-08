// 当前登录用户对象
package io.github.luo36.luochat.security;

public class LoginUser {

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

}
