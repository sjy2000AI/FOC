package com.ruoyi.common.security.utils.iam;

import java.io.IOException;
import java.nio.charset.StandardCharsets;


/**
 * 请求body和返回data加密工具
 */
public class BodyDataEncryptUtils {

    private static final String NATIONAL = "NATIONAL";

    /**
     * Utility classes should not have public constructors
     */
    private BodyDataEncryptUtils() {
    }

    /**
     * 加密
     *
     * @param s
     * @param secret
     * @param encryptConfig
     * @return
     * @throws IOException
     */
    public static String encryptData(String s, String secret, String encryptConfig) throws IOException {
        secret = MD5Util.getMD5String(secret);
        if (NATIONAL.equals(encryptConfig)) {
            byte[] bytes = Algorithm.encryptSMS4PCS5Padding(s.getBytes(StandardCharsets.UTF_8), secret.getBytes(StandardCharsets.UTF_8));
            // 将加密后的字节数组转化为 16进制字符串返回
            return DatatypeConverter.bytesToHex(bytes);
        } else {
            //取md5前8位
            //s = EncryptionUtil.encryptDES(s,secret.substring(0,8));
            s = SecurityUtil.encryptAES(s, secret);
        }
        return s;
    }

    /**
     * 加密
     *
     * @param s
     * @param secret
     * @param encryptConfig
     * @return
     * @throws IOException
     */
    public static String encryptDataNew(String s, String secret, String encryptConfig) throws IOException {
//        secret = MD5Util.getMD5String(secret);
        if (NATIONAL.equals(encryptConfig)) {
            byte[] bytes = Algorithm.encryptSMS4PCS5Padding(s.getBytes(StandardCharsets.UTF_8), secret.getBytes(StandardCharsets.UTF_8));
            // 将加密后的字节数组转化为 16进制字符串返回

            return DatatypeConverter.bytesToHex(bytes);
        } else {
            secret = MD5Util.getMD5String(secret);
            //取md5前8位
            //s = EncryptionUtil.encryptDES(s,secret.substring(0,8));
            s = SecurityUtil.encryptAES(s, secret);
        }
        return s;
    }

    /**
     * 解密
     *
     * @param data
     * @param secret
     * @param encryptConfig
     * @return
     * @throws IOException
     */
    public static String decryptData(String data, String secret, String encryptConfig) throws IOException {
        String md5String = MD5Util.getMD5String(secret);
        if (NATIONAL.equals(encryptConfig)) {
            // 将需要解密的16进制字符串转化为字节数组
            byte[] dataBytes = DatatypeConverter.hexToBytes(data);
            //密钥md5
            byte[] bytes = Algorithm.decryptSMS4PCS5Padding(dataBytes, md5String.getBytes(StandardCharsets.UTF_8));
            return new String(bytes, StandardCharsets.UTF_8);
        } else {
            //String s = EncryptionUtil.decryptDES(data, md5String.substring(0, 8));
            String s = SecurityUtil.decryptAES(data, md5String);
            return s;
        }
    }

    /**
     * 解密
     *
     * @param data
     * @param secret
     * @param encryptConfig
     * @return
     * @throws IOException
     */
    public static String decryptDataNew(String data, String secret, String encryptConfig) throws IOException {
//        String md5String = MD5Util.getMD5String(secret);
        if (NATIONAL.equals(encryptConfig)) {
            // 将需要解密的16进制字符串转化为字节数组
            byte[] dataBytes = DatatypeConverter.hexToBytes(data);
            //密钥md5
            byte[] bytes = Algorithm.decryptSMS4PCS5Padding(dataBytes, secret.getBytes(StandardCharsets.UTF_8));
            return new String(bytes, StandardCharsets.UTF_8);
        } else {
            String md5String = MD5Util.getMD5String(secret);
            //String s = EncryptionUtil.decryptDES(data, md5String.substring(0, 8));
            String s = SecurityUtil.decryptAES(data, md5String);
            return s;
        }
    }

}
