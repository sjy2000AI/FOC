package com.ruoyi.system.api.domain.vo;

import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户银行签名信息
 * @date 2024/5/8 15:26
 */
@Data
public class SignatureInfo {
    /**
     * 对方开户行类型
     */
    private String bvtyp;
    /**
     * 签名值1
     */
    private String zsignature;
}
