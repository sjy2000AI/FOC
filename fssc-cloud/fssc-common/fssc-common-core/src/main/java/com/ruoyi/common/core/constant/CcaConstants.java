package com.ruoyi.common.core.constant;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 支付安全用到的常量类
 * @date 2024/5/9 11:52
 */
public class CcaConstants {
    /**
     * 增加支付安全的常量
     */
    //由于SVS服务器异常，允许签名值为空的标识
    public static final String NATURE_NULL_FLAG = "01";
    public static final String MANUAL_NULL_FLAG = "02";
    //加签成功、失败
    public static final String CCA_SIGN_S = "0";
    public static final String CCA_SIGN_E = "1";
    public static final String CCA_AES256_KEY = "qxQWBmZMQ6F2ZntErMywR+HB8xjqOsSv";
}
