package com.ruoyi.common.core.utils;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Security;

/**
 * @author kongjie
 * @version 1.0
 * @description: 加密工具类
 * @date 2024/1/30 8:56
 */
public class EncryptUtils {
    public static final String AESCBCNoPadding = "AES/CBC/NoPadding";
    public static final String AESCBCPKCS5Padding = "AES/CBC/PKCS5Padding";
    public static final String AESCBCPKCS7Padding = "AES/CBC/PKCS7Padding";

    public static final String IV_SPEC_STR = "FSSC2.0AES128IV0";


    /**
     * AES加密方法
     *
     * @param content    待加密的内容
     * @param encryptKey 加密密钥
     * @return 加密后的String
     * @author kongjie
     */
    public static String aesEncryptToBytes(String content, String encryptKey) throws Exception {
        KeyGenerator kgen = KeyGenerator.getInstance("AES");
        kgen.init(128);
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        Cipher cipher = Cipher.getInstance(AESCBCPKCS5Padding);
        byte[] ivByte = IV_SPEC_STR.getBytes();
        IvParameterSpec iv = new IvParameterSpec(ivByte);
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptKey.getBytes(), "AES"), iv);
        byte[] bytes = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
        //EPM方需要两次base64加密
        return byte2Base64(byte2Base64(bytes).getBytes());
    }

    /**
     * AES 解密操作
     *
     * @param content
     * @param encryptKey
     * @return
     */
    public static String decrypt(String content, String encryptKey) throws Exception {
        //实例化
        Cipher cipher = Cipher.getInstance(AESCBCPKCS5Padding);
        //使用密钥初始化，设置为解密模式
        byte[] ivByte = IV_SPEC_STR.getBytes();
        IvParameterSpec iv = new IvParameterSpec(ivByte);
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(encryptKey.getBytes(), "AES"), iv);
        //执行操作
        byte[] result = cipher.doFinal(base642Byte(content));
        return new String(result, StandardCharsets.UTF_8);
    }

    /**
     * @MethodName: aesEncrypt
     * @Description: 使用AES算法对数据进行加密
     * @Author: yangmingrui
     * @Date: 2025/1/14 15:03
     * @param: data 待加密数据
     * @param: encryptionKey 加密秘钥
     * @param: encryptionMode 加密方式
     * @param: encryptionVector 加密向量
     * @return: java.lang.String 加密后的数据
     */
    public static String aesEncrypt(String data, String encryptionKey, String encryptionMode, String encryptionVector) throws Exception{
        KeyGenerator kgen = KeyGenerator.getInstance("AES");
        kgen.init(128);
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        Cipher cipher = Cipher.getInstance(encryptionMode);
        byte[] ivByte = encryptionVector.getBytes();
        IvParameterSpec iv = new IvParameterSpec(ivByte);
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptionKey.getBytes(), "AES"), iv);
        byte[] bytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        //EPM方需要两次base64加密
        return byte2Base64(byte2Base64(bytes).getBytes());
    }

    /**
     * 字节数组转Base64编码
     *
     * @param bytes
     * @return
     */
    public static String byte2Base64(byte[] bytes) {
        return Base64.encodeBase64String(bytes);
    }

    /**
     * Base64编码转字节数组
     *
     * @param base64Key
     * @return
     * @throws IOException
     */
    public static byte[] base642Byte(String base64Key) throws IOException {
        return Base64.decodeBase64(base64Key);
    }

}
