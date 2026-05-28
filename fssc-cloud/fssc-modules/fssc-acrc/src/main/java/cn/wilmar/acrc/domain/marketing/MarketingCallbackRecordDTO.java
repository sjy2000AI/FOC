package cn.wilmar.acrc.domain.marketing;

import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author codex
 * @date 2026/03/31
 */
@Data
@ApiModel(value = "MarketingCallbackRecordDTO", description = "营销回调报表记录")
public class MarketingCallbackRecordDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号")
    @ExcelProperty(value = "序号")
    @Excel(name = "序号", cellType = Excel.ColumnType.NUMERIC)
    private Integer serialNo;

    @ApiModelProperty(value = "销售组织")
    @ExcelProperty(value = "销售组织")
    @Excel(name = "销售组织", cellType = Excel.ColumnType.STRING)
    private String salesorgnztn;

    @ApiModelProperty(value = "系统")
    @ExcelProperty(value = "系统")
    @Excel(name = "系统", cellType = Excel.ColumnType.STRING)
    private String sysName;

    @ApiModelProperty(value = "产线")
    @ExcelProperty(value = "产线")
    @Excel(name = "产线", cellType = Excel.ColumnType.STRING)
    private String prodctnline;

    @ApiModelProperty(value = "月份")
    @ExcelProperty(value = "月份")
    @Excel(name = "月份", cellType = Excel.ColumnType.STRING)
    private String mth;

    @ApiModelProperty(value = "活动单号")
    @ExcelProperty(value = "活动单号")
    @Excel(name = "活动单号", cellType = Excel.ColumnType.STRING)
    private String actvtyOrdernum;

    @ApiModelProperty(value = "报销单号")
    @ExcelProperty(value = "报销单号")
    @Excel(name = "报销单号", cellType = Excel.ColumnType.STRING)
    private String rmbrsmntOrdernum;

    @ApiModelProperty(value = "系统发票号")
    @ExcelProperty(value = "系统发票号")
    @Excel(name = "系统发票号", cellType = Excel.ColumnType.STRING)
    private String sysInvcnum;

    @ApiModelProperty(value = "物料描述")
    @ExcelProperty(value = "物料描述")
    @Excel(name = "物料描述", cellType = Excel.ColumnType.STRING)
    private String matDescrptn;

    @ApiModelProperty(value = "品牌")
    @ExcelProperty(value = "品牌")
    @Excel(name = "品牌", cellType = Excel.ColumnType.STRING)
    private String brnd;

    @ApiModelProperty(value = "小小类")
    @ExcelProperty(value = "小小类")
    @Excel(name = "小小类", cellType = Excel.ColumnType.STRING)
    private String ssubcateg;

    @ApiModelProperty(value = "长陈营销公司承担占比")
    @ExcelProperty(value = "长陈营销公司承担占比")
    @Excel(name = "长陈营销公司承担占比", cellType = Excel.ColumnType.STRING)
    private String longtermdisplyMrktgCmpnyUndrtkPct;

    @ApiModelProperty(value = "票折长期特殊陈列费（元）")
    @ExcelProperty(value = "票折长期特殊陈列费（元）")
    @Excel(name = "票折长期特殊陈列费（元）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal invcdscntSpclDispFeeCny;

    @ApiModelProperty(value = "票折KA专项费用（元）")
    @ExcelProperty(value = "票折KA专项费用（元）")
    @Excel(name = "票折KA专项费用（元）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal invcdscntKaFeeCny;

    @ApiModelProperty(value = "票折其他营销费用（元）")
    @ExcelProperty(value = "票折其他营销费用（元）")
    @Excel(name = "票折其他营销费用（元）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal invcdscntOtherMrktgFeeCny;

    @ApiModelProperty(value = "其他营销费用备注费用类型")
    @ExcelProperty(value = "其他营销费用备注费用类型")
    @Excel(name = "其他营销费用备注费用类型", cellType = Excel.ColumnType.STRING)
    private String otherMrktgFeeRmksFeeTyp;

    @ApiModelProperty(value = "项目组")
    @ExcelProperty(value = "项目组")
    @Excel(name = "项目组", cellType = Excel.ColumnType.STRING)
    private String prjctteam;

    @ApiModelProperty(value = "利润表回调金额")
    @ExcelProperty(value = "利润表回调金额")
    @Excel(name = "利润表回调金额", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal incmstatmntAdjmntAmt;

    @ApiModelProperty(value = "是否三线")
    @ExcelProperty(value = "是否三线")
    @Excel(name = "是否三线", cellType = Excel.ColumnType.STRING)
    private String is3wire;

    @ApiModelProperty(value = "直销部描述")
    @ExcelProperty(value = "直销部描述")
    @Excel(name = "直销部描述", cellType = Excel.ColumnType.STRING)
    private String dirsalesdeptmntDescrptn;

    @ApiModelProperty(value = "订单原因描述")
    @ExcelProperty(value = "订单原因描述")
    @Excel(name = "订单原因描述", cellType = Excel.ColumnType.STRING)
    private String orderReasnDescrptn;

    @ApiModelProperty(value = "费用预算大类描述")
    @ExcelProperty(value = "费用预算大类描述")
    @Excel(name = "费用预算大类描述", cellType = Excel.ColumnType.STRING)
    private String feeBdgtLrgclsDescrptn;

    @ApiModelProperty(value = "费用预算中类描述")
    @ExcelProperty(value = "费用预算中类描述")
    @Excel(name = "费用预算中类描述", cellType = Excel.ColumnType.STRING)
    private String feeBdgtMidcategDescrptn;

    @ApiModelProperty(value = "费用预算小类描述")
    @ExcelProperty(value = "费用预算小类描述")
    @Excel(name = "费用预算小类描述", cellType = Excel.ColumnType.STRING)
    private String feeBdgtSubcategDescrptn;
}

