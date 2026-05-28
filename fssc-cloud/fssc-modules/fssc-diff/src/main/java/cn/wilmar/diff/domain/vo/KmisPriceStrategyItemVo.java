package cn.wilmar.diff.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * @Description: KMIS价策单行项目数据
 * @Author: xinpu
 * @Date: 2024-01-26 16:14
 * @Version: v1.0
 **/
@ApiModel(value = "KmisPriceStrategyItemVo", description = "KMIS价策单行项目数据")
@Data
public class KmisPriceStrategyItemVo extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "销售组织", required = true)
    private String salesOrg;

    @ApiModelProperty(value = "申请人", required = true)
    private String applicant;

    @ApiModelProperty(value = "申请单号", required = true)
    private String applyNo;

    @ApiModelProperty(value = "零售商系统代码")
    private String dealerCode;

    @ApiModelProperty(value = "零售商名称")
    private String dealerName;

    @ApiModelProperty(value = "客户代码")
    private String customerCode;

    @ApiModelProperty(value = "客户名称")
    private String customerName;

    @ApiModelProperty(value = "送达方代码")
    private String shiptoCode;

    @ApiModelProperty(value = "送达方名称")
    private String shiptoName;

    @ApiModelProperty(value = "开始时间", example = "2023-11-21 00:00:01", required = true)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Timestamp startDate;

    @ApiModelProperty(value = "结束时间", example = "2023-12-31 23:59:59", required = true)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Timestamp endDate;

    @ApiModelProperty(value = "产品sap代码", required = true)
    private String materialCode;

    @ApiModelProperty(value = "产品名称", required = true)
    private String materialName;

    @ApiModelProperty(value = "限量")
    private BigDecimal limit;

    @ApiModelProperty(value = "基准KA价（箱）")
    private BigDecimal kaBasePriceBox;

    @ApiModelProperty(value = "基准KA价（瓶）")
    private BigDecimal kaBasePriceBottle;

    @ApiModelProperty(value = "特供KA价（箱）")
    private BigDecimal kaSpecialPriceBox;

    @ApiModelProperty(value = "特供KA价（瓶）")
    private BigDecimal kaSpecialPriceBottle;

    @ApiModelProperty(value = "分公司承担（Y601)")
    private BigDecimal priceY601;

    @ApiModelProperty(value = "工厂承担（kD18）")
    private BigDecimal priceKD18;

    @ApiModelProperty(value = "溢价承担")
    private BigDecimal premium;

    @ApiModelProperty(value = "产品线编码")
    private String prodlineId;

    @ApiModelProperty(value = "产品线名称")
    private String prodlineName;

    @ApiModelProperty(value = "费用投入中类编码")
    private String middleClassId;

    @ApiModelProperty(value = "费用投入中类名称")
    private String middleClassName;

    @ApiModelProperty(value = "费用投入小类编码")
    private String littleClassId;

    @ApiModelProperty(value = "费用投入小类名称")
    private String littleClassName;

    @ApiModelProperty(value = "最小可卖单位系数")
    private BigDecimal minimumSellUnit;

    @ApiModelProperty(value = "特价金额")
    private BigDecimal specialPriceAmount;

    @ApiModelProperty(value = "价策申请时间", example = "2023-11-19 14:33:28")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Timestamp applicationDate;

    @ApiModelProperty(value = "业态")
    private String custSubset;

    @ApiModelProperty(value = "特价指引加价力度")
    private BigDecimal pmStrength;

    @ApiModelProperty(value = "是否限量")
    private String isLimitQuantity;
}