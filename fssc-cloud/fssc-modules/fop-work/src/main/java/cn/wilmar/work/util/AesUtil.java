package cn.wilmar.work.util;

import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;


public class AesUtil {
    private static final String SECRET_KEY = "34f313c14ea64efe96d41c2da8305f81";

    private static final String ALGORITHM = "AES";

    public static String encrypt(String data) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY.getBytes(), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encrypted = cipher.doFinal(data.getBytes());
        String replace = Base64.getEncoder().encodeToString(encrypted).replace("=", "");
        return replace;
    }
}
