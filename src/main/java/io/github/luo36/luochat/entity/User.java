// 数据库users表实体，提供和数据库表交互的对象
package io.github.luo36.luochat.entity;

/*
* @Data：通过lombok获得getter和setter
* @TableName：用来连接表
* @TableId：用来指定表的主键
* */

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("users") // 连接对应表的名字
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatarUrl;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
