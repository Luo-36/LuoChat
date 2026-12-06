package io.github.luo36.luochat.service;


import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OnlineUserService {

    private final StringRedisTemplate redis;    // spring自动配好Redis操作模板
    public OnlineUserService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    // 对于全局在线状态
    public void markOnline(Long userId) {   // 登录成功时调用，标记为在线
        redis.opsForSet().add("online:users", String.valueOf(userId));
    }

    public void markOffline(Long userId) {  // 断线时调用
        String uid = String.valueOf(userId);
        redis.opsForSet().remove("online:user", uid);
        Set<String> rooms = redis.opsForSet().members("online:user:room" + uid);
        if (rooms != null) {    // 如果有房间存在
            for(String roomId: rooms) { // 遍历所有房间,逐个把该用户的在线状态移除
                redis.opsForSet().remove("online:room" + roomId, uid);
            }
            redis.delete("online:user:rooms:" + uid);
        }
    }

    // 对于房间
    public void joinRoom(Long roomId, Long userId) {    //传入要加入的房间Id和用户Id
        String rid = String.valueOf(roomId), uid=String.valueOf(userId);
        redis.opsForSet().add("online:room" + rid, uid);
        redis.opsForSet().add("online:user:rooms"+ uid, rid);
    }

    public void leaveRoom(Long roomId, Long userId) {   // 退房间
        String rid = String.valueOf(roomId),uid = String.valueOf(userId);
        redis.opsForSet().remove("online:room:"+ rid, uid);
        redis.opsForSet().remove("online:user:rooms:"+ uid, rid);

    }


    // 查询
    public boolean isOnline(Long userId) {
        return Boolean.TRUE.equals(redis.opsForSet().isMember("online:users", String.valueOf(userId)));
    }

    public Set<String> onlineUsersInRoom(Long roomId) {
        return redis.opsForSet().members("online:room:"+roomId);
    }

    public Set<String> userRooms(Long userId) {
        return redis.opsForSet().members("online:user:rooms" + userId);
    }




}
