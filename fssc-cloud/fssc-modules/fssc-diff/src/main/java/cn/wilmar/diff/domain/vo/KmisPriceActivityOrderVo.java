package cn.wilmar.diff.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: KMIS价策活动单数据
 * @Author: xinpu
 * @Date: 2024-01-26 16:32
 * @Version: v1.0
 **/
@ApiModel(value = "KmisPriceActivityOrderVo", description = "KMIS价策活动单数据")
@Data
public class KmisPriceActivityOrderVo extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "活动单ID", required = true)
    private int bgActapplyId;

    @ApiModelProperty(value = "活动单编号", required = true)

    private String bgActapplyNo;

    @ApiModelProperty(value = "明细ID")
    private int detailId;

    @ApiModelProperty(value = "明细编号")
    private String detailNo;

    @ApiModelProperty(value = "销售组织", required = true)
    private String orgCodeSap;

    @ApiModelProperty(value = "零售商系统代码：所属系统")
    private String systemCode;

    @ApiModelProperty(value = "所属系统名称")
    private String systemName;

    @ApiModelProperty(value = "客户编码")
    private String custSapCode;

    @ApiModelProperty(value = "客户名称")
    private String custName;

    @ApiModelProperty(value = "物料编码", required = true)
    private String prodCode;

    @ApiModelProperty(value = "物料名称")
    private String prodName;

    @ApiModelProperty(value = "活动开始日期", example = "2023-12-20", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date beginDate;

    @ApiModelProperty(value = "活动结束日期", example = "2024-01-22", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    @ApiModelProperty(value = "原供价")
    private java.math.BigDecimal oprice;

    @ApiModelProperty(value = "现供价")
    private java.math.BigDecimal nprice;

    @ApiModelProperty(value = "预估销量（盒）")
    private java.math.BigDecimal saleForecast;

    @ApiModelProperty(value = "费用金额")
    private java.math.BigDecimal amount;

    @ApiModelProperty(value = "是否可用")
    private int disabled;
}