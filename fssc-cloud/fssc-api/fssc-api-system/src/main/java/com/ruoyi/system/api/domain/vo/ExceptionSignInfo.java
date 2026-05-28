package com.ruoyi.system.api.domain.vo;

import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 异常签名类
 * @date 2024/5/8 15:28
 */
@Data
public class ExceptionSignInfo {
    /**
     * 空标识(01:自然空; 02:其他情况)
     */
    private String flag;
    /**
     * 时间戳
     */
    private String time;
    /**
     * FLAG的加密后的字符串
     */
    private String secret;
    /**
     * 对方开户行类型
     */
    private String bvtyp;
}
