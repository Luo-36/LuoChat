// 用户在线状态业务函数
package io.github.luo36.luochat.service;


import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OnlineUserService {

    // ===== 在线状态 key 统一在这里生成，写入/读取/删除都用同一来源，避免手写字符串对不上 =====
    private static final String GLOBAL = "online:users";                              // 全局在线用户集合
    private String roomKey(Object roomId) { return "online:room:" + roomId; }         // 某房间在线用户集合
    private String userRoomsKey(Object userId) { return "online:user:rooms:" + userId; } // 某用户所在房间集合

    private final StringRedisTemplate redis;    // spring自动配好Redis操作模板
    public OnlineUserService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    // 对于全局在线状态
    public void markOnline(Long userId) {   // 登录成功时调用，标记为在线
        redis.opsForSet().add(GLOBAL, String.valueOf(userId));
    }   // 把用户加入全局在线的集合里

    public void markOffline(Long userId) {  // 断线时调用
        String uid = String.valueOf(userId);
        redis.opsForSet().remove(GLOBAL, uid);  // 从全局在线集合移除
        Set<String> rooms = redis.opsForSet().members(userRoomsKey(uid)); // 找到该用户进过的所有房间
        if (rooms != null) {    // 如果有房间存在
            for (String roomId : rooms) { // 遍历所有房间, 逐个把该用户的在线状态移除
                redis.opsForSet().remove(roomKey(roomId), uid);
            }
            redis.delete(userRoomsKey(uid));   // 清掉"用户所在房间"集合
        }
    }

    // 对于房间
    public void joinRoom(Long roomId, Long userId) {    //传入要加入的房间Id和用户Id
        String rid = String.valueOf(roomId), uid = String.valueOf(userId);
        redis.opsForSet().add(roomKey(rid), uid);        // 房间在线集合 加该用户
        redis.opsForSet().add(userRoomsKey(uid), rid);   // 用户所在房间集合 加该房间
    }

    public void leaveRoom(Long roomId, Long userId) {   // 退房间
        String rid = String.valueOf(roomId), uid = String.valueOf(userId);
        redis.opsForSet().remove(roomKey(rid), uid);        // 房间在线集合 移除该用户
        redis.opsForSet().remove(userRoomsKey(uid), rid);   // 用户所在房间集合 移除该房间
    }
    
    // 查询
    public boolean isOnline(Long userId) {
        return Boolean.TRUE.equals(redis.opsForSet().isMember(GLOBAL, String.valueOf(userId)));
    }

    public Set<String> onlineUsersInRoom(Long roomId) {
        return redis.opsForSet().members(roomKey(roomId));
    }

    public Set<String> userRooms(Long userId) {
        return redis.opsForSet().members(userRoomsKey(userId));
    }

}
