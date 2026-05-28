package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 收款人信息
 * @date 2025/8/18 13:58
 */
@Data
public class Fssc2ProcessPayment implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 收款人SAP供应商或者客户号
     */
    private String payee;
    /**
     * 收款人名称
     */
    private String payeeTxt;
    /**
     * 开户行
     */
    private String bank;
    /**
     * 联行号
     */
    private String cnaps;
    /**
     * 银行账号
     */
    private String account;
    /**
     * 账户名
     */
    private String accountName;
    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;
    /**
     * 账户属性：0-对公；1-对私
     */
    private String accountAttr;
    /**
     * 账户组
     */
    private String accountGroup;
    /**
     * 银行备注
     */
    private String bankComments;
    /**
     * 顺序号
     */
    private String SeqNo;
}
