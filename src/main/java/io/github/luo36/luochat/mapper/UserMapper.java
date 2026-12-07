package io.github.luo36.luochat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.luo36.luochat.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper // Spring会找到这个接口并实现
public interface UserMapper extends BaseMapper<User> {
    // MyBatis 底层自动生成这个接口的代理实现对象，交给 Spring IOC 容器管理，变成一个 Bean
    // 继承BaseMapper<User>这个接口之后会自动获得CRUD功能
}
