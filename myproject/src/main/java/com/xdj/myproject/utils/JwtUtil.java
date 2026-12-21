package com.xdj.myproject.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;

import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * JWT 工具类
 */
@Slf4j
public class JwtUtil {

    /**
     * 密钥
     */
    private static final String SECRET = "889556654";

    /**
     * token 有效期（分钟）
     */
    private static final int EXPIRE_MINUTES = 120;

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_ROLES = "roles";

    private JwtUtil() {
    }

    /**
     * 生成 token，携带用户ID、用户名和角色编码
     */
    public static String createToken(Integer userId, String username, List<String> roles) {
        Calendar nowTime = Calendar.getInstance();
        nowTime.add(Calendar.MINUTE, EXPIRE_MINUTES);
        String roleStr = (roles == null || roles.isEmpty()) ? "" : String.join(",", roles);
        return JWT.create()
                .withClaim(CLAIM_USER_ID, userId)
                .withClaim(CLAIM_USERNAME, username)
                .withClaim(CLAIM_ROLES, roleStr)
                .withIssuedAt(new Date())
                .withExpiresAt(nowTime.getTime())
                .sign(algorithm());
    }

    /**
     * 校验 token 的签名与有效期，校验不通过会抛出异常
     */
    public static void verify(String token) {
        JWTVerifier verifier = JWT.require(algorithm()).build();
        verifier.verify(token);
    }

    private static Algorithm algorithm() {
        try {
            return Algorithm.HMAC256(SECRET);
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("JWT 密钥编码异常", e);
        }
    }

    public static DecodedJWT decode(String token) {
        return JWT.decode(token);
    }

    public static Integer getUserId(String token) {
        return decode(token).getClaim(CLAIM_USER_ID).asInt();
    }

    public static String getUsername(String token) {
        return decode(token).getClaim(CLAIM_USERNAME).asString();
    }

    /**
     * 获取 token 中的角色编码
     */
    public static List<String> getRoles(String token) {
        String roles = decode(token).getClaim(CLAIM_ROLES).asString();
        return RoleUtil.split(roles);
    }

    public static Date getExpiration(String token) {
        return decode(token).getExpiresAt();
    }

    /**
     * token 是否过期
     *
     * @return true：已过期
     */
    public static boolean isTokenExpired(Date expiration) {
        return expiration == null || expiration.before(new Date());
    }

    /**
     * 通过载荷名字获取载荷的值
     */
    public static String getClaim(String token, String name) {
        return decode(token).getClaim(name).asString();
    }
}
