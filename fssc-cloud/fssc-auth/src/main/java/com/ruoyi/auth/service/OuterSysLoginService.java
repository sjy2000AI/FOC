package com.ruoyi.auth.service;

import com.ruoyi.common.core.exception.CustomException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 外部系统单点登录的service
 * @date 2026/3/18 17:31
 */
@Slf4j
@Service
public class OuterSysLoginService {

    @Value("${sso.aesSecret.itportal}")
    private String itPortalSecret;

    public String decryptTicket(String ssoTicket) {
        byte[] dataKeyBytes = Base64.getDecoder().decode(itPortalSecret);
        return decryptWithDataKey(ssoTicket, dataKeyBytes);
    }

    private String decryptWithDataKey(String ciphertext, byte[] dataKey) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(dataKey, "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);

            byte[] encryptedBytes = Base64.getDecoder().decode(ciphertext);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("数据解密失败", e);
            throw new CustomException("数据解密失败", e);
        }
    }
}
