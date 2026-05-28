package com.ruoyi.common.security.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.symmetric.AES;

import java.nio.charset.StandardCharsets;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: AES加密
 * @date 2025/4/2 15:30
 */
public class AESUtil {

    private static final String KEY_STR = "XEpsSlMYVa+Q8hxnEF1/p4zX55VLZ9cD";

    private static final AES aes;

    static {
        aes = new AES(Mode.ECB, Padding.PKCS5Padding, KEY_STR.getBytes(StandardCharsets.UTF_8));
    }

    public static String encrypt(String rawText) {
        return aes.encryptBase64(rawText);
    }

    public static String decrypt(String encodeText) {
        return aes.decryptStr(Base64.decode(encodeText));
    }

}
