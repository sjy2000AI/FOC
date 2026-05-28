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

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 红字发票合同费用明细表
 * @author xinpu
 * @TableName stac_form_credit_invoice_contract_fee
 */
@ApiModel(value = "StacFormCreditInvoiceContractFee", description = "红字发票合同费用明细表")
@TableName(value = "stac_form_credit_invoice_contract_fee")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormCreditInvoiceContractFee extends BaseEntity implements Serializable {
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

    @ApiModelProperty("产线")
    @Excel(name = "产线")
    private String prodLine;

    @ApiModelProperty("物料大类")
    @Excel(name = "物料大类")
    private String mrtlBigClss;

    @ApiModelProperty("物料大类名称")
    @Excel(name = "物料大类名称")
    private String mrtlBigClssName;

    @ApiModelProperty("物料中类")
    @Excel(name = "物料中类")
    private String mrtlMidClss;

    @ApiModelProperty("物料中类名称")
    @Excel(name = "物料中类名称")
    private String mrtlMidClssName;

    @ApiModelProperty("物料小小类")
    @Excel(name = "物料小小类")
    private String mrtlSubClss;

    @ApiModelProperty("物料小小类名称")
    @Excel(name = "物料小小类名称")
    private String mrtlSubClssName;

    @ApiModelProperty("品牌")
    @Excel(name = "品牌")
    private String brand;

    @ApiModelProperty("冲销金额")
    @Excel(name = "冲销金额")
    private BigDecimal cxAmount;

    @ApiModelProperty("合同条款编号")
    @Excel(name = "合同条款编号")
    private String contractTermsId;

    @ApiModelProperty("合同条款附加编号")
    @Excel(name = "合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty("内部审批单号")
    @Excel(name = "内部审批单号")
    private String contractOrderId;

    @ApiModelProperty("合同费用记账凭证号")
    @Excel(name = "合同费用记账凭证号")
    private String jzBelnr;

    @ApiModelProperty("合同费用记账凭证处理消息")
    @Excel(name = "合同费用记账凭证处理消息")
    private String jzMsg;

    @ApiModelProperty("成本中心")
    @Excel(name = "成本中心")
    private String costCenter;

    @ApiModelProperty("成本中心描述")
    @Excel(name = "成本中心描述")
    private String costCenterTxt;

}