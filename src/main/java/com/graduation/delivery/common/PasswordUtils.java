package com.graduation.delivery.common;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 密码加密工具类
 */
public class PasswordUtils {

    /**
     * MD5 加密
     * @param password 明文密码
     * @return 密文
     */
    public static String encrypt(String password) {
        if (password == null) {
            return null;
        }
        return DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 密码校验
     * @param rawPassword 明文密码
     * @param encryptedPassword 数据库存储的密文
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encryptedPassword) {
        if (rawPassword == null || encryptedPassword == null) {
            return false;
        }
        return encrypt(rawPassword).equals(encryptedPassword);
    }
}
