// 生成和解析JWT
package io.github.luo36.luochat.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/*
* 关于JWT
* JWT： json web token
* JWT 就是一个经过base64编码的、自带用户信息的“身份令牌”，服务端不用存 Session，直接验签即可认证。
* 主要功能是防篡改，而不是加密
*/


/*
* 用户登录成功后，服务器不能每次请求都去查数据库验证密码。
* 服务器会生成一个 Token（令牌） 发给客户端（浏览器/APP）。
* 以后客户端每次请求带上这个 Token，服务器只要验证 Token 的签名是否合法、是否过期即可。
* 这个类就是负责“生成 Token”和“解析 Token”的。
* */


@Component
public class JwtUtil {

    // @Vaule注解可以从配置文件读值（比如yaml文件之类的）
    @Value("${jwt.secret}") // 从jwt配置里拿到secret
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    // 把字符串变成HMAC用的SecretKey（密钥）
    // HMAC（Hash-based Message Authentication Code，基于散列的消息认证码） 是一种用于验证消息完整性和真实性的加密技术。
    // 这里把字符串转为字节数组，然后包装成 JWT 底层需要的 SecretKey 对象。
    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // 生成JWT
    public String generateToken(Long userId, String username) {
        Date now = new Date();  // 记录当前时间，用来计算有效时间是否过期
        return Jwts.builder()   // 开始构建一个token
                .subject(String.valueOf(userId))    // 声明放用户id
                .claim("username", username) // claim就是往信息里面加内容
                .issuedAt(now)  // 签发时间
                .expiration(new Date(now.getTime() + expiration))   // 签发过期时间：当前时间+有效期
                .signWith(key())    // 用密钥签名
                .compact(); //打包拼接成最终字符串 header.payload.signature
    }

    // 解析JWT
    public Claims parse(String token) {
        return Jwts.parser()    //调用解析方法
                .verifyWith(key())  // 用密钥验证
                .build()    // 生成可用的parser
                .parseSignedClaims(token)   // 生成带签名的token
                .getPayload();  // 取回payload
    } // 最后返回一个claims

}
