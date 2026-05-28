package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: ContractTermDetailDTO
 * @Description: 合同条款明细DTO
 * @Author: yangmingrui
 * @CreateAt: 2025-07-15 17:19
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-07-15 17:19
 * @Comments: 合同条款明细DTO
 * @version: V1.0
 */
@Data
@ApiModel("合同条款明细")
public class ContractTermDetailConfirmDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务编号")
    private String businessId;

    @ApiModelProperty(value = "所属系统")
    private String kdgrp;

    @ApiModelProperty(value = "合同编号")
    private String contractId;

    @ApiModelProperty(value = "内部审批单号")
    private String orderid;

    @ApiModelProperty(value = "审批单年份")
    private String appyear;

    @ApiModelProperty(value = "厂编描述")
    private String cbtxt;

    @ApiModelProperty(value = "合同条款编号")
    private String contractTermsId;

    @ApiModelProperty(value = "合同条款内容")
    private String contractTermsType;

    @ApiModelProperty(value = "扣费方式", notes = "01-有条件返利;02-无条件返利;03-固定单价;04-固定金额")
    private String costType;

    @ApiModelProperty(value = "扣费方式描述")
    private String costTypeTxt;

    @ApiModelProperty(value = "执行区域")
    private String exeArea;

    @ApiModelProperty(value = "合同约定条款")
    private String contractTermsTxt;

    @ApiModelProperty(value = "扣款方式")
    private String deductType;

    @ApiModelProperty(value = "扣款频次")
    private String deductFreq;

    @ApiModelProperty(value = "是否含税扣除")
    private String includeTaxDeduct;

    @ApiModelProperty(value = "计算基础是否含税")
    private String includeTaxCaclu;

    @ApiModelProperty(value = "费用计算期间")
    private String calcuSection;

    @ApiModelProperty(value = "费用计算规则")
    private String calcuRule;

    @ApiModelProperty(value = "是否简化流程，费用分类")
    private String simplify;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty(value = "是否需要BI计提")
    private String isBiAccrue;

    @ApiModelProperty(value = "费用类型", notes = "01-返利费用;02-直销费用;03-营销费用")
    private String costCategory;

    @ApiModelProperty(value = "费用投入小类")
    private String costSubtype;

    @ApiModelProperty(value = "是否物料折扣前")
    private String isMatnrDiscount;

    @ApiModelProperty(value = "数据来源")
    private String dataSource;

    @ApiModelProperty(value = "百分比/单位金额")
    private String amountUnits;

    @ApiModelProperty(value = "固定金额")
    private BigDecimal fixedAmount;

    @ApiModelProperty(value = "生效日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private java.sql.Date startDate;

    @ApiModelProperty(value = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private java.sql.Date endDate;

    @ApiModelProperty(value = "厂编名称")
    private String csText;

    @ApiModelProperty(value = "厂编编码")
    private String csCode;

    @ApiModelProperty(value = "是否包含售达方")
    private String containKunnr;

    @ApiModelProperty(value = "售达方")
    private String kunnr;

    @ApiModelProperty(value = "售达方名称")
    private String kunnrTxt;

    @ApiModelProperty(value = "是否包含送达方")
    private String containKunwe;

    @ApiModelProperty(value = "送达方")
    private String kunwe;

    @ApiModelProperty(value = "送达方名称")
    private String kunweTxt;

    @ApiModelProperty(value = "是否包含订单类型")
    private String containOrderType;

    @ApiModelProperty(value = "订单类型")
    private String orderType;

    @ApiModelProperty(value = "订单类型描述")
    private String orderTypeDesc;

    @ApiModelProperty(value = "是否包含订单原因")
    private String containOrderCause;

    @ApiModelProperty(value = "订单原因")
    private String orderCause;

    @ApiModelProperty(value = "订单原因描述")
    private String orderCauseDesc;

    @ApiModelProperty(value = "是否包含品牌")
    private String containBrand;

    @ApiModelProperty(value = "品牌")
    private String brand;

    @ApiModelProperty(value = "物料中类")
    private String xilei;

    @ApiModelProperty(value = "物料中类描述")
    private String xicht;

    @ApiModelProperty(value = "是否包含小类")
    private String containXxlei;

    @ApiModelProperty(value = "物料小类")
    private String xxlei;

    @ApiModelProperty(value = "物料小类描述")
    private String xxtxt;

    @ApiModelProperty(value = "是否包含小小类")
    private String containXxlei2;

    @ApiModelProperty(value = "物料小小类")
    private String xxlei2;

    @ApiModelProperty(value = "物料小小类描述")
    private String xxtxt2;

    @ApiModelProperty(value = "计算方式")
    private String calculateMode;

    @ApiModelProperty(value = "计算方式描述")
    private String calculateModeDesc;

    @ApiModelProperty(value = "层级1")
    private String level1;

    @ApiModelProperty(value = "层级1限额")
    private BigDecimal level1Amount;

    @ApiModelProperty(value = "层级2")
    private String level2;

    @ApiModelProperty(value = "层级2限额")
    private BigDecimal level2Amount;

    @ApiModelProperty(value = "关联合同编号")
    private String relationContractId;

    @ApiModelProperty(value = "关联的合同条款编号")
    private String relationTermsId;

    @ApiModelProperty(value = "品牌描述")
    private String brandTxt;

    @ApiModelProperty(value = "返利达成条件")
    private String rebateConditions;

    @ApiModelProperty(value = "返利达成金额")
    private BigDecimal rebateAmount;

    @ApiModelProperty(value = "不计提原因")
    private String noAccrueReason;

    @ApiModelProperty(value = "是否需要人工确认")
    private String rebateNeedConfirm;

    @ApiModelProperty(value = "达成条件计算依据来源")
    private String rebateCalcBasis;

    @ApiModelProperty(value = "达成条件取数字段")
    private String rebateCalcField;

    @ApiModelProperty(value = "达成坎级1")
    private BigDecimal rebateTier1;
    @ApiModelProperty(value = "达成比例1")
    private BigDecimal rebateRate1;

    @ApiModelProperty(value = "达成坎级2")
    private BigDecimal rebateTier2;
    @ApiModelProperty(value = "达成比例2")
    private BigDecimal rebateRate2;

    @ApiModelProperty(value = "达成坎级3")
    private BigDecimal rebateTier3;
    @ApiModelProperty(value = "达成比例3")
    private BigDecimal rebateRate3;

    @ApiModelProperty(value = "达成坎级4")
    private BigDecimal rebateTier4;
    @ApiModelProperty(value = "达成比例4")
    private BigDecimal rebateRate4;

    @ApiModelProperty(value = "达成坎级5")
    private BigDecimal rebateTier5;
    @ApiModelProperty(value = "达成比例5")
    private BigDecimal rebateRate5;
}
