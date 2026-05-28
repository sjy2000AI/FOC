package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 红字发票特殊流程表头数据
 * @author xinpu
 * @TableName stac_form_credit_invoice_head
 */
@ApiModel(value = "StacFormCreditInvoiceHead", description = "红字发票特殊流程表头数据")
@TableName(value ="stac_form_credit_invoice_head")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormCreditInvoiceHead extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    
    @ApiModelProperty("id-主键")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @ApiModelProperty("单据号")
    private String businessId;
    
    @ApiModelProperty("账扣金额合计")
    private BigDecimal deductionTotalAmount;
    
    @ApiModelProperty("红冲金额合计")
    private BigDecimal reversalTotalAmount;
    
    @ApiModelProperty("借贷项金额合计")
    private BigDecimal loanTotalAmount;
    
    @ApiModelProperty("合同费用记账金额合计")
    private BigDecimal contractTotalAmount;
    
    @ApiModelProperty("借贷项记账凭证号")
    private String jdxjzBelnr;

    @ApiModelProperty(value = "是否销方申请红字确认单", notes = "0-false, 1-true")
    private Integer sellerApplyCreditInvoice;

    @ApiModelProperty(value = "选择红冲物料及金额是否成功", notes = "1=是，0=否")
    private Integer selectMaterialSuccessFlag;

    @ApiModelProperty(value = "借贷项数据是否完整", notes = "0-false,1-true")
    private Integer loanIntegrityFlag;

    @ApiModelProperty(value = "借贷项是否创建完成", notes = "0-false, 1-true")
    private Integer completeLoanFlag;

    @ApiModelProperty("申请红字确认结果标识 0-false, 1-true")
    @TableField("apply_credit_invoice_result_flag")
    private Integer applyCreditInvoiceResultFlag;

    @ApiModelProperty("确认红字确认单结果标识 0-false, 1-true")
    @TableField("confirm_invoice_result_flag")
    private Integer confirmInvoiceResultFlag;

    @ApiModelProperty("开票结果标识 0-false, 1-true")
    @TableField("invoice_result_flag")
    private Integer invoiceResultFlag;

    @ApiModelProperty(value = "凭证是否生成成功", notes = "1=是，0=否")
    private Integer voucherSuccessFlag;

    @ApiModelProperty(value = "清账是否成功", notes = "1=是，0=否")
    private Integer clearSuccessFlag;

    @ApiModelProperty("销方税号")
    private String sellerTaxNo;

    @ApiModelProperty("购方税号")
    private String buyerTaxNo;
}