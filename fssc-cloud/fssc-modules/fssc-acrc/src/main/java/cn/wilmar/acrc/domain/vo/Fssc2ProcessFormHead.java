package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: EPM2.0流程表单表头
 * @date 2025/8/18 13:39
 */
@Data
public class Fssc2ProcessFormHead implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 原系统唯一的单据号
     */
    private String billNo;
    /**
     * 源系统类型
     */
    private String billType;
    /**
     * EPM流程类型(固定值，由EPM提供)
     */
    private String procType;
    /**
     * EPM业务类型(固定值，由EPM提供)
     */
    private String businessType;
    /**
     * 公司代码
     */
    private String companyCode;
    /**
     * 公司名称
     */
    private String companyTxt;
    /**
     * HR部门ID
     */
    private String department;
    /**
     * HR部门名称
     */
    private String departmentTxt;
    /**
     * 申请人域账号
     */
    private String applicantAd;
    /**
     * 申请人HR工号
     */
    private String applicant;
    /**
     * 申请人姓名
     */
    private String applicantTxt;
    /**
     * 提单人
     */
    private String createBy;
    /**
     * 提单人姓名
     */
    private String createByTxt;
    /**
     * 本次付款金额
     */
    private BigDecimal paymentAmount;
    /**
     * 期望付款日
     */
    private String expectPayDate;
    /**
     * 付款方式(不传值默认T 银行转账)
     */
    private String paymentMethod;
    /**
     * 报销事由
     */
    private String description;
    /**
     * 成本中心
     */
    private String costCenter;
    /**
     * 成本中心描述
     */
    private String costCenterTxt;
    /**
     * 币种(不传值默认CNY)
     */
    private String currency;
    /**
     * 币种描述
     */
    private String currencyTxt;
}
