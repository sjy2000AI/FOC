package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 票折流程费用行项目表
 * @author xinpu
 * @TableName diff_form_bill_item
 */
@ApiModel("票折流程费用行项目导出数据-已取消")
@ExcelIgnoreUnannotated
@Data
public class DiffFormBillItemCancelled extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("行项目序号")
    @ExcelProperty("序号")
    private BigDecimal itemIndex;

    @ApiModelProperty("费用名称")
    @ExcelProperty("费用名称")
    private String expenseName;

    @ApiModelProperty("转换后费用名称")
    @ExcelProperty("转换后费用名称")
    private String convertCostName;

    @ApiModelProperty("修正费用名称")
    @ExcelProperty("修正费用名称")
    private String updateCostName;

    @ApiModelProperty("实扣金额")
    @ExcelProperty("实扣金额")
    private BigDecimal buckleAmount;

    @ApiModelProperty("差异承担方")
    @ExcelProperty("差异承担方")
    private String bear;

    @ApiModelProperty("取消数据状态：0-待更新，1-已更新")
    @ExcelProperty("取消数据状态")
    private String cancelStatus;

    @ApiModelProperty("单据编号/结算单号")
    @ExcelProperty("单据编号")
    private String docNo;
}