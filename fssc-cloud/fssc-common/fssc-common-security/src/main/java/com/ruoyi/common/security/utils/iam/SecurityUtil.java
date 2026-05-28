package com.ruoyi.common.security.utils.iam;

import com.ruoyi.common.core.exception.CustomException;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * AES加密解密
 *
 * @author wd
 */
public class SecurityUtil {

    private SecurityUtil() {
    }

    /**
     * AES加密
     *
     * @param content 明文
     * @return 密文
     */
    public static String encryptAES(String content, String secretKey) {
        //AES加密
        return encrypt(content, secretKey);
    }

    /**
     * AES解密
     *
     * @param encryptResultStr 密文
     * @return 明文
     */
    public static String decryptAES(String encryptResultStr, String secretKey) {
        try {
            // BASE64位解密
            byte[] decryptFrom = Base64.getDecoder().decode(encryptResultStr);

            //AES解密
            byte[] decryptResult = decrypt(decryptFrom, secretKey);
            return new String(decryptResult);
        } catch (Exception e) {
            // 当密文不规范时会报错，可忽略，但调用的地方需要考虑
            throw e;
        }
    }


    /**
     * 加密
     *
     * @param content   需要加密的内容
     * @param secretKey 加密密钥
     * @return
     */
    private static String encrypt(String content, String secretKey) {
        try {
            byte[] raw = secretKey.getBytes(StandardCharsets.UTF_8);
            SecretKeySpec keySpec = new SecretKeySpec(raw, "AES");
            // NOCA:ECB加密模式(与外部系统约定的加密方式，不能修改)
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");//NOSONAR  sonar扫描忽略这段代码
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] bytes = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new CustomException("IAM body encrypt failed!");
        }
    }


    /**
     * 解密
     *
     * @param content   待解密内容
     * @param secretKey 解密密钥
     * @return
     */
    private static byte[] decrypt(byte[] content, String secretKey) {
        try {
            byte[] raw = secretKey.getBytes(StandardCharsets.UTF_8);
            SecretKeySpec keySpec = new SecretKeySpec(raw, "AES");
            // NOCA:ECB加密模式(与外部系统约定的加密方式，不能修改)
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");//NOSONAR  sonar扫描忽略这段代码
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            return cipher.doFinal(content);
        } catch (Exception e) {
            throw new CustomException("解密失败!");
        }
    }

}
