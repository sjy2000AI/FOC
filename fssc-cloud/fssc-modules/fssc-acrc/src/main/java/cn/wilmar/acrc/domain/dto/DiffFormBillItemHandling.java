package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 票折流程费用行项目表
 * @author xinpu
 * @TableName diff_form_bill_item
 */
@ApiModel("票折流程费用行项目导出数据-确认")
@ExcelIgnoreUnannotated
@Data
public class DiffFormBillItemHandling extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("行项目序号")
    @ExcelProperty("序号")
    private BigDecimal itemIndex;

    @ApiModelProperty("费用名称")
    @ExcelProperty("费用名称")
    private String expenseName;

    @ApiModelProperty("实扣金额")
    @ExcelProperty("实扣金额")
    private BigDecimal buckleAmount;

    @ApiModelProperty("转换后费用名称")
    @ExcelProperty("转换后费用名称")
    private String convertCostName;

    @ApiModelProperty("拆分金额")
    @ExcelProperty("拆分金额")
    private BigDecimal splitAmount;

    @ApiModelProperty("扣款类型")
    @ExcelProperty("扣款类型")
    private String deductionType;

    @ApiModelProperty("差异承担方")
    @ExcelProperty("差异承担方")
    private String bear;

    @ApiModelProperty("修正费用名称")
    @ExcelProperty("修正费用名称")
    private String updateCostName;

    @ApiModelProperty("业务原因描述")
    @ExcelProperty("业务原因")
    private String busiReasonTxt;

    @ApiModelProperty("合同费用开始日期")
    @ExcelProperty("合同费用开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date contractStartDate;

    @ApiModelProperty("合同费用截止日期")
    @ExcelProperty("合同费用截止日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date contractEndDate;

    @ApiModelProperty(value = "是否卖场一次性扣除", notes = "默认否")
    @ExcelProperty("是否拆分")
    private String marketOnceDeduction;

    @ApiModelProperty("费用税率")
    @ExcelProperty("税率")
    private BigDecimal costTax;

    @ApiModelProperty("修正税率")
    @ExcelProperty("修正税率")
    private BigDecimal upateTax;

    @ApiModelProperty("sap订单原因描述")
    @ExcelProperty("订单原因")
    private String orderReasonTxt;
}