package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 红字发票账扣明细表
 * @author xinpu
 * @TableName stac_form_credit_invoice_deduction
 */
@ApiModel(value = "StacFormCreditInvoiceDeduction", description = "红字发票账扣明细表")
@TableName(value = "stac_form_credit_invoice_deduction")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormCreditInvoiceDeduction extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id-主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("单据号")
    @Excel(name = "单据号")
    private String businessId;
    
    @ApiModelProperty("行项目编码")
    @Excel(name = "行项目编码")
    private Integer itemNum;

    @ApiModelProperty("账单扣费名称")
    @NotBlank(message = "账单扣费名称不能为空")
    @Excel(name = "账单扣费名称")
    private String billingDeductionName;

    @ApiModelProperty("扣费金额（含税）")
    @NotNull(message = "扣费金额（含税）不能为空")
    @Excel(name = "扣费金额（含税）")
    private BigDecimal deductionAmountInclTax;

    @ApiModelProperty("账扣单号")
    @NotBlank(message = "账扣单号不能为空")
    @Excel(name = "账扣单号")
    private String deductionBillNo;

    @ApiModelProperty("结算单号")
    @NotBlank(message = "结算单号不能为空")
    @Excel(name = "结算单号")
    private String settlementNo;

    @ApiModelProperty("账扣备注")
    @Excel(name = "账扣备注")
    private String deductionRemarks;

    @ApiModelProperty("厂编编码")
    @Excel(name = "厂编编码")
    private String csCode;

    @ApiModelProperty("厂编描述")
    @Excel(name = "厂编描述")
    private String csText;

    @ApiModelProperty("物料号")
    @Excel(name = "物料号")
    private String mrtl;

    @ApiModelProperty("物料描述")
    @Excel(name = "物料描述")
    private String mrtlTxt;

    @ApiModelProperty("费用报销单号")
    @Excel(name = "费用报销单号")
    private String expenseOrder;

    @ApiModelProperty("费用类型")
    @Excel(name = "费用类型")
    private String costType;

    @ApiModelProperty("合同条款编号")
    @Excel(name = "合同条款编号")
    private String contractTermsId;

    @ApiModelProperty("合同条款编号")
    @Excel(name = "合同条款编号")
    private String contractFeePeriod;

    @ApiModelProperty("记账日期")
    @Excel(name = "记账日期")
    private Date postingDate;

    @ApiModelProperty("冲销直销预提凭证")
    @Excel(name = "冲销直销预提凭证")
    private String cxytBelnr;

    @ApiModelProperty("冲销直销预提凭证处理消息")
    @Excel(name = "冲销直销预提凭证处理消息")
    private String cxytMsg;

    @ApiModelProperty("账扣清账凭证")
    @Excel(name = "账扣清账凭证")
    private String zkqzBelnr;

    @ApiModelProperty("账扣清账凭证处理消息")
    @Excel(name = "账扣清账凭证处理消息")
    private String zkqzMsg;

    @ApiModelProperty("直销预提清账凭证")
    @Excel(name = "直销预提清账凭证")
    private String zxytBelnr;

    @ApiModelProperty("直销预提清账凭证处理消息")
    @Excel(name = "直销预提清账凭证处理消息")
    private String zxytMsg;

    @ApiModelProperty("信贷范围")
    @Excel(name = "信贷范围")
    private String kkber;

    @ApiModelProperty("会计凭证号")
    @Excel(name = "会计凭证号")
    private String kjBelnr;

    @ApiModelProperty("会计凭证行项目")
    @Excel(name = "会计凭证行项目")
    private String kjItem;

    @ApiModelProperty("直销预提凭证")
    @Excel(name = "直销预提凭证")
    private String zxtytBelnr;

    @ApiModelProperty("直销预提凭证行项目")
    @Excel(name = "直销预提凭证行项目")
    private String zxtytItem;

    @ApiModelProperty("费用投入小类")
    @Excel(name = "费用投入小类")
    private String littleBudgetId;

    @ApiModelProperty("费用投入小类名称")
    @Excel(name = "费用投入小类名称")
    private String littleBudgetTxt;

    @ApiModelProperty("合同条款附加编号")
    @Excel(name = "合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty("内部审批单号")
    @Excel(name = "内部审批单号")
    private String contractOrderId;

    @ApiModelProperty(value = "业务原因编码")
    @Excel(name = "业务原因编码")
    private String busiReason;

    @ApiModelProperty(value = "业务原因描述")
    @Excel(name = "业务原因描述")
    private String busiReasonTxt;

    @ApiModelProperty(value = "SAP订单原因")
    @Excel(name = "SAP订单原因")
    private String orderReason;

    @ApiModelProperty(value = "SAP订单原因描述")
    @Excel(name = "SAP订单原因描述")
    private String orderReasonTxt;
}