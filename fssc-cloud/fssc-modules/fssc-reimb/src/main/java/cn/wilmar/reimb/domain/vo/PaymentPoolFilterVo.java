package cn.wilmar.reimb.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.reimb.domain.vo
 * @ClassName: PaymentPoolFilterVo
 * @Description: 支付任务池查询条件
 * @Author: zhouming
 * @CreateAt: 2024年12月31日 10:39
 * @Comments: 支付任务池查询条件VO
 * @version: V1.0
 */
@Data
public class PaymentPoolFilterVo {
    private Date paymentDateFrom;

    private Date paymentDateTo;

    private Date createAtFrom;

    private Date createAtTo;

    private String applicant;

    private String applicantId;

    private String businessId;

    private String department;

    private String paymentMethod;

    private String companyCode;

    private BigDecimal paymentAmountFrom;

    private BigDecimal paymentAmountTo;

    private String processType;

    private String status;

    private String accountType;

    private String paymentType;

    private String empId;

    private String erpInsId;

    private Date actualPayDate;

    private Date actualPayDateTo;

    private String vendorTxt;

    private String isOverDraft;
    //修改来源(如：付款日期、付款金额) zhoum 2021年8月23日 15:41
    private String modifySource;
    //资金方 zhoum 2021年8月23日 15:41
    private String fundingParty;
    //关联方标识
    private String glfFlg;

}
