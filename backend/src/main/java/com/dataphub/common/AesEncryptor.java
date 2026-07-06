package com.dataphub.common;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AesEncryptor {

    private static String AES_KEY;

    @Value("${datahub.aes-key:please-change-aes-key-to-your-own-32chars}")
    public void setAesKey(String aesKey) {
        AES_KEY = aesKey;
    }

    private static AES getAes() {
        byte[] key = SecureUtil.generateKey("AES", AES_KEY.getBytes()).getEncoded();
        return SecureUtil.aes(key);
    }

    public static String encrypt(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        return getAes().encryptBase64(content);
    }

    public static String decrypt(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        return getAes().decryptStr(content);
    }

}
