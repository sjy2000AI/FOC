package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.format.NumberFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 合同条款扣费记录表Dto
 * @Author: xinpu
 * @Date: 2025-12-24 15:40
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "合同条款扣费记录表Dto", description = "合同条款扣费记录表Dto")
public class ContractDeductionDto {
    @ApiModelProperty("销售组织：代码-描述")
    @Excel(name = "销售组织")
    private String salesOrg;

    @ApiModelProperty("系统：代码-描述")
    @Excel(name = "系统")
    private String sys;

    @ApiModelProperty("合同条款编号")
    @Excel(name = "合同条款编号")
    private String contractTermsId;

    @ApiModelProperty("合同条款附加编号")
    @Excel(name = "合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty("内部审批编号")
    @Excel(name = "内部审批编号")
    private String orderId;

    @ApiModelProperty("合同条款内容")
    @Excel(name = "合同条款内容")
    private String contractTermsType;

    @ApiModelProperty("合同约定条款")
    @Excel(name = "合同约定条款")
    private String contractTermsTxt;

    @ApiModelProperty("扣费方式")
    @Excel(name = "扣费方式")
    private String contractCostType;

    @ApiModelProperty("扣款方式编码")
    @JsonIgnore
    private String deductionMethod;

    @ApiModelProperty("扣款方式")
    @Excel(name = "扣款方式")
    private String deductionMethodTxt;

    @ApiModelProperty("本期达成比例")
    @Excel(name = "本期达成比例")
    private BigDecimal achievementRate;

    @ApiModelProperty("计提金额累计")
    @Excel(name = "计提金额累计")
    @NumberFormat("#,##0.00")
    private BigDecimal accruedAmount;

    @ApiModelProperty("扣费金额累计")
    @Excel(name = "扣费金额累计")
    @NumberFormat("#,##0.00")
    private BigDecimal deductionAmount;

    @ApiModelProperty("剩余可扣金额：实时计算= 计提金额累计-扣费金额累计")
    @Excel(name = "剩余可扣金额")
    @NumberFormat("#,##0.00")
    private BigDecimal remainingDeductionAmount;

    @ApiModelProperty("生效日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期", dateFormat = "yyyy-MM-dd")
    private Date startDate;

    @ApiModelProperty("结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束日期", dateFormat = "yyyy-MM-dd")
    private Date endDate;

    @ApiModelProperty("达成条件是否需人工确认")
    @Excel(name = "达成条件是否需人工确认")
    private String rebateNeedConfirm;
}