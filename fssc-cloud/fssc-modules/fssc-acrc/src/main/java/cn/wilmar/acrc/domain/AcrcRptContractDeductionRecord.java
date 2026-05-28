package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 合同条款扣费记录表
 * @TableName acrc_rpt_contract_deduction_record
 */
@TableName(value ="acrc_rpt_contract_deduction_record")
@ApiModel(value = "合同条款扣费记录表", description = "合同条款扣费记录表")
@Data
public class AcrcRptContractDeductionRecord extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "合同条款编号", notes = "合同条款编号")
    private String contractTermsId;

    @ApiModelProperty(value = "合同条款附加编号", notes = "合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty(value = "内部审批编号", notes = "内部审批编号")
    private String orderId;

    @ApiModelProperty(value = "本期达成比例", notes = "本期达成比例")
    private BigDecimal achievementRate;

    @ApiModelProperty(value = "计提金额", notes = "计提金额")
    private BigDecimal accruedAmount;

    @ApiModelProperty(value = "实扣金额", notes = "实扣金额")
    private BigDecimal deductionAmount;

    @ApiModelProperty(value = "开始日期", notes = "开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    @ApiModelProperty(value = "结束日期", notes = "结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;
    
    @ApiModelProperty("销售组织")
    private String vkorg;
    
    @ApiModelProperty("所属系统代码")
    private String kdgrp;
    
    @ApiModelProperty("所属系统名称")
    private String ktext;
    
    @ApiModelProperty("合同条款内容")
    private String contractTermsType;
    
    @ApiModelProperty("合同约定条款")
    private String contractTermsTxt;
    
    @ApiModelProperty("合同扣费方式")
    private String costType;
    
    @ApiModelProperty("合同扣费方式描述")
    private String costTypeTxt;
    
    @ApiModelProperty("扣款方式")
    private String deductType;
    
    @ApiModelProperty("扣款方式描述")
    private String deductTypeTxt;
    
    @ApiModelProperty("达成条件是否需人工确认：01 是")
    private String rebateNeedConfirm;
    
    @ApiModelProperty("百分比/单位金额 扣费方式：01 有条件返利的都是计提比例，已经是百分比直接用")
    private BigDecimal amountUnits;
    
    @ApiModelProperty("达成坎级1")
    private BigDecimal rebateTier1;
    
    @ApiModelProperty("达成比例1已经是百分比直接用")
    private BigDecimal rebateRate1;
    
    @ApiModelProperty("达成坎级2")
    private BigDecimal rebateTier2;
    
    @ApiModelProperty("达成比例2已经是百分比直接用")
    private BigDecimal rebateRate2;
    
    @ApiModelProperty("达成坎级3")
    private BigDecimal rebateTier3;
    
    @ApiModelProperty("达成比例3已经是百分比直接用")
    private BigDecimal rebateRate3;
    
    @ApiModelProperty("达成坎级4")
    private BigDecimal rebateTier4;
    
    @ApiModelProperty("达成比例4已经是百分比直接用")
    private BigDecimal rebateRate4;
    
    @ApiModelProperty("达成坎级5")
    private BigDecimal rebateTier5;
    
    @ApiModelProperty("达成比例5已经是百分比直接用")
    private BigDecimal rebateRate5;
}