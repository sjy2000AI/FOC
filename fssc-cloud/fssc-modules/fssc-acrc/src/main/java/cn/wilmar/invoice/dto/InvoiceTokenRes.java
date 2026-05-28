package cn.wilmar.invoice.dto;


import lombok.Data;

/**
 * 业务订单信息类
 */
@Data
public class InvoiceTokenRes {
    /**
     * token
     */
    private String accessToken;
    /**
     * 过期时间
     */
    private String expire;
}
