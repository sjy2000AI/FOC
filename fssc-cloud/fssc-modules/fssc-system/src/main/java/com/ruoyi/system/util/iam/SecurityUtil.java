package com.ruoyi.system.util.iam;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.constant.IamConstants;
import com.ruoyi.system.constant.IamErrorCode;

import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * @author zhoum
 * @version 1.0
 * @description iam提供加解密的工具类
 * @date 2024年8月2日 15:28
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
        checkParam(content, secretKey);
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
        checkParam(encryptResultStr, secretKey);
        try {
            // BASE64位解密
            byte[] decryptFrom = Base64.getDecoder().decode(encryptResultStr);

            //AES解密
            byte[] decryptResult = decrypt(decryptFrom, secretKey);
            return new String(decryptResult);
        } catch (Exception e) {
            // 当密文不规范时会报错，可忽略，但调用的地方需要考虑
            IamErrorCode errorCode = IamErrorCode.CONTENT_EMPTY_ERROR;
            throw new ServiceException(errorCode.getMsg(), errorCode.getCode());
        }
    }

    /**
     * 校验参数
     */
    private static void checkParam(String encryptResultStr, String secretKey) {
        if (!StringUtils.hasText(encryptResultStr)) {
            IamErrorCode errorCode = IamErrorCode.CONTENT_EMPTY_ERROR;
            throw new ServiceException(errorCode.getMsg(), errorCode.getCode());
        }

        if (!secretKey.matches(IamConstants.SECRET_KEY_REGEX)) {
            IamErrorCode errorCode = IamErrorCode.SECRET_KEY_ERROR;
            throw new ServiceException(errorCode.getMsg(), errorCode.getCode());
        }
    }

    /**
     * 加密
     *
     * @param content 需要加密的内容
     * @param secretKey  加密密钥
     * @return
     */
    private static String encrypt(String content, String secretKey) {
        try {
            byte[] raw = secretKey.getBytes(IamConstants.SECRET_KEY_ENCODING);
            SecretKeySpec keySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");//NOSONAR  sonar扫描忽略这段代码
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] bytes = cipher.doFinal(content.getBytes(IamConstants.SECRET_KEY_ENCODING));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            IamErrorCode errorCode = IamErrorCode.CONTENT_ENCODE_ERROR;
            throw new ServiceException(errorCode.getMsg(), errorCode.getCode());
        }
    }

    /**
     * 解密
     *
     * @param content 待解密内容
     * @param secretKey  解密密钥
     * @return
     */
    private static byte[] decrypt(byte[] content, String secretKey) {
        try {
            byte[] raw = secretKey.getBytes(IamConstants.SECRET_KEY_ENCODING);
            SecretKeySpec keySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");//NOSONAR  sonar扫描忽略这段代码
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            return cipher.doFinal(content);
        } catch (Exception e) {
            IamErrorCode errorCode = IamErrorCode.SECRET_DECODE_ERROR;
            throw new ServiceException(errorCode.getMsg(), errorCode.getCode());
        }
    }

}
