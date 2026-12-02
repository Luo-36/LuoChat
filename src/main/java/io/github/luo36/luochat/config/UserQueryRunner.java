package io.github.luo36.luochat.config;


import io.github.luo36.luochat.entity.User;
import io.github.luo36.luochat.mapper.UserMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// 测试和users表的连接

@Component
public class UserQueryRunner implements ApplicationRunner {
    private final UserMapper userMapper;

    public UserQueryRunner(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<User> users = userMapper.selectList(null); // 查询全部
        System.out.println("ORM查询users，记录数："+ users.size());
        users.forEach(u -> System.out.println("User{id="+u.getId()+",username:"+u.getUsername()+",nickname:"+u.getNickname()+"}") );
    }
}
