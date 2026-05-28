package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 业务单查询请求参数
 *
 * @author Lingma
 * @date 2025/01/09
 */
@Data
public class InvoiceRuleReq extends BaseReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 购方税号
     */
    @NotBlank(message = "购方税号不能为空")
    private String purchaserTaxNo;

    /**
     * 销方税号
     */
    @NotBlank(message = "销方税号不能为空")
    private String sellerTaxNo;

    /**
     * 销方组织代码
     */
    @NotBlank(message = "销方组织代码不能为空")
    private String sellerOrgCode;

    /**
     * 事业部代码
     */
    @NotBlank(message = "事业部代码不能为空")
    private String businessCode;

    /**
     * 购方编号
     */
    private String purchaserNo;

    /**
     * 销方编号
     */
    private String sellerNo;

    /**
     * 业务单类型
     */
    private String orderType;

    /**
     * 邮箱
     */
    private String emails;

    /**
     * 短信
     */
    private String sms;

    /**
     * 是否人工修改开票0否、1-是
     */
    private String isManualModifyInvoice;

    /**
     * 是否月底借项单独开票0否、1-是
     */
    private String isMonthEndDebitSeparateInvoice;

    /**
     * 开票类型ce、se
     */
    private String invoiceType;
}
