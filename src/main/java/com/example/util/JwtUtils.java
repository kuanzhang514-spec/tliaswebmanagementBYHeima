package com.example.util;

// 导入 JWT 相关类
/*

 * 这是一个工具类，功能：
 * 1.生成token
 * 2.校验token
 *
 *
 * */

import io.jsonwebtoken.Claims; // 用于获取 JWT 的负载（payload）内容
import io.jsonwebtoken.Jwts;   // 提供构建和解析 JWT 的方法
import io.jsonwebtoken.SignatureAlgorithm; // 签名算法类型

// 导入 Java 工具类
import java.util.Map;
import java.util.Date;

/**
 * JWT 工具类，用于生成和解析 JWT 令牌
 */
public class JwtUtils {

    // 签名密钥（签名时使用的密钥，必须保密）
    private static String signKey = "SVRIRUlNQQ==";

    // 过期时间，单位是毫秒（例如：43200000L 表示 12 小时）
    private static Long expire = 43200000L;

    /**
     * 生成 JWT 令牌
     *
     * @param claims 负载数据（即你想在 JWT 中存储的信息）
     * @return 返回生成的 JWT 字符串
     */
    public static String generateJwt(Map<String, Object> claims) {
        // 使用 Jwts.builder() 构建 JWT
        String jwt = Jwts.builder()
                // 添加自定义负载（claims），可以包含用户信息、角色等
                .addClaims(claims)
                // 设置签名算法和签名密钥
                .signWith(SignatureAlgorithm.HS256, signKey)
                // 设置过期时间（当前时间 + 过期毫秒数）
                .setExpiration(new Date(System.currentTimeMillis() + expire))
                // 最终生成 JWT 字符串
                .compact();
        return jwt;
    }

    /**
     * 解析 JWT 令牌
     *
     * @param jwt JWT 令牌字符串
     * @return 返回 Claims 对象，里面包含 JWT 的负载内容（payload）
     */
    public static Claims parseJWT(String jwt) {
        // 使用 Jwts.parser() 解析 JWT
        Claims claims = Jwts.parser()
                // 设置签名密钥，用于验证签名是否合法
                .setSigningKey(signKey)
                // 解析 JWT 字符串为 JWS（JSON Web Signature）对象，并提取其 body 部分（即 payload）
                .parseClaimsJws(jwt)
                // 获取负载部分（body）
                .getBody();
        return claims;
    }
}
/*
1.生成 JWT 示例：
*
Map<String, Object> claims = new HashMap<>();
claims.put("userId", 1);
claims.put("username", "zhangsan");

String token = JwtUtils.generateJwt(claims);
System.out.println(token); // 输出生成的 JWT 字符串
*


2.解析 JWT 示例：
*
String token = "xxx.yyy.zzz"; // 上面生成的 token
Claims claims = JwtUtils.parseJWT(token); //这是在校验，如果没有抛出异常，则说明合格
System.out.println(claims.get("userId"));   // 输出: 1
System.out.println(claims.get("username")); // 输出: zhangsan
*
*
* */
