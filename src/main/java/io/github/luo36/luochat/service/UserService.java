// user业务类
package io.github.luo36.luochat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.luo36.luochat.entity.User;
import io.github.luo36.luochat.exception.BusinessException;
import io.github.luo36.luochat.mapper.UserMapper;
import io.github.luo36.luochat.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

// 负责传输数据和密码加密
// 负责登录的判断

@Service
public class UserService {
    // DI(依赖注入：让spring来创建对象)
    // 创建这些对象
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;  // 用来签发校验token
    private final OnlineUserService onlineUserService;

    public UserService(UserMapper userMapper,
                       JwtUtil jwtUtil,
                       OnlineUserService onlineUserService
    ) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.onlineUserService = onlineUserService;
    }


    // 注册函数
    public User register(String username, String password, String nickname) {
        // 查询用户名的相同条数
        Long count = userMapper.selectCount(
                // 等价SQL:SELECT count(username) FROM users WHERE username = username（传入的用户名）;
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count != null && count > 0) {   //
            throw new BusinessException("用户名已存在！");
        }

        // 这些set方法由lombok提供，用以建立这个User对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); //
        user.setNickname(nickname);
        user.setStatus(1);
        userMapper.insert(user);    // 把这个用户数据插入到数据库里
        return user;
    }

    // 登录函数
    public String login(String username, String password) {
        User user = userMapper.selectOne(   // 只能查出一条，查出多条抛异常
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));    // 用传进来的用户名查询一条记录
        if (user==null || !passwordEncoder.matches(password, user.getPassword())) { // 明文密码和密文密码比较
            // 用户不存在或密码错误
            throw new BusinessException("用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername()); // 校验通过，用id+username签发token返回
        onlineUserService.markOnline(user.getId());
        return token;
    }

    

    // 修改密码(未启用)
    public void rePassword(String username, String oldPWD, String newPWD) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));    // 用户名查询确定要改密码的用户
        // 拿到用户对象，比对旧密码
        if(user==null || !passwordEncoder.matches(oldPWD, user.getPassword())) {
            throw new BusinessException("用户不存在或旧密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPWD));
        userMapper.updateById(user);
    }



}
