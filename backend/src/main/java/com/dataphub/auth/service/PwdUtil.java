package com.dataphub.auth.service;

import cn.hutool.crypto.digest.BCrypt;

/**
 * BCrypt 密码工具（基于 hutool）
 */
public class PwdUtil {

    public static String hash(String raw) {
        return BCrypt.hashpw(raw, BCrypt.gensalt(10));
    }

    public static boolean check(String raw, String encoded) {
        try {
            return BCrypt.checkpw(raw, encoded);
        } catch (Exception e) {
            return false;
        }
    }
}
