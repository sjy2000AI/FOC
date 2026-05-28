package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ContentFontStyle;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.alibaba.excel.enums.BooleanEnum;
import com.alibaba.excel.enums.poi.BorderStyleEnum;
import com.alibaba.excel.enums.poi.FillPatternTypeEnum;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.alibaba.excel.enums.poi.VerticalAlignmentEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.Font;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: CustDataTemplate
 * @description: 客户数据下载模板
 * @author: guofeng5
 * @createAt: 2024-03-05 11:13
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-05 11:13
 * @comments: 客户数据下载模板
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@ExcelIgnoreUnannotated
public class CustDataTemplate extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "填写说明")
    @HeadFontStyle(fontName = "宋体", fontHeightInPoints = (short) 12, bold = BooleanEnum.TRUE, color = Font.COLOR_RED)
    @HeadStyle(fillPatternType = FillPatternTypeEnum.SOLID_FOREGROUND,
            borderBottom = BorderStyleEnum.THIN, bottomBorderColor = (short) 0,
            borderLeft = BorderStyleEnum.THIN, leftBorderColor = (short) 0,
            borderRight = BorderStyleEnum.THIN, rightBorderColor = (short) 0,
            borderTop = BorderStyleEnum.THIN, topBorderColor = (short) 0,
            horizontalAlignment = HorizontalAlignmentEnum.CENTER, verticalAlignment = VerticalAlignmentEnum.CENTER,
            fillForegroundColor = (short) 1,
            wrapped = BooleanEnum.TRUE, shrinkToFit = BooleanEnum.TRUE)
    @ContentFontStyle(fontName = "宋体", fontHeightInPoints = (short) 12, bold = BooleanEnum.TRUE, color = Font.COLOR_RED)
    @ContentStyle(fillPatternType = FillPatternTypeEnum.SOLID_FOREGROUND,
            borderBottom = BorderStyleEnum.THIN, bottomBorderColor = (short) 0,
            borderLeft = BorderStyleEnum.THIN, leftBorderColor = (short) 0,
            borderRight = BorderStyleEnum.THIN, rightBorderColor = (short) 0,
            borderTop = BorderStyleEnum.THIN, topBorderColor = (short) 0,
            horizontalAlignment = HorizontalAlignmentEnum.CENTER, verticalAlignment = VerticalAlignmentEnum.CENTER,
            fillForegroundColor = (short) 1,
            wrapped = BooleanEnum.TRUE, shrinkToFit = BooleanEnum.TRUE)
    @ApiModelProperty(value = "填写说明")
    private String notes;

    @ExcelProperty(value = "销售组织")
    @ApiModelProperty(value = "销售组织代码", required = true)
    private String gsdm;

    @ExcelProperty(value = "事业部")
    @ApiModelProperty(value = "事业部")
    private String bu;

    @ExcelProperty(value = "客户")
    @ApiModelProperty(value = "客户", required = true)
    private String sudf;

    @ExcelProperty(value = "集团")
    @ApiModelProperty(value = "集团")
    private String grp;

    @ExcelProperty(value = "系统")
    @ApiModelProperty(value = "系统")
    private String sysCode;

    @ExcelProperty(value = "结算单号")
    @ApiModelProperty(value = "单据编号/结算单号")
    private String djbh;

    @ExcelProperty(value = "结算单含税金额")
    @ApiModelProperty(value = "结算单含税金额")
    private BigDecimal hsje;

    @ExcelProperty(value = "采购订单号")
    @ApiModelProperty(value = "采购订单号")
    private String cgddh;

    @ExcelProperty(value = "验收单号")
    @ApiModelProperty(value = "验收单号")
    private String shh;

    @ExcelProperty(value = "销售订单")
    @ApiModelProperty(value = "销售订单")
    private String sapSo;

    @ExcelProperty(value = "提单号")
    @ApiModelProperty(value = "提单号")
    private String sapTo;

    @ExcelProperty(value = "送达方")
    @ApiModelProperty(value = "送达方（SAP)")
    private String sodf;

    @ExcelProperty(value = "条码号")
    @ApiModelProperty(value = "条码号")
    private String barCode;

    @ExcelProperty(value = "商品编码")
    @ApiModelProperty(value = "商品编码")
    private String spbm;

    @ExcelProperty(value = "商品名称")
    @ApiModelProperty(value = "商品名称")
    private String spms;

    @ExcelProperty(value = "收退货日期(yyyy-mm-dd)")
    @ApiModelProperty(value = "收退货日期(yyyy-mm-dd)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat("yyyy-MM-dd")
    private Date strq;

    @ExcelProperty(value = "物料号")
    @ApiModelProperty(value = "物料号")
    private String wlh;

    @ExcelProperty(value = "物料描述")
    @ApiModelProperty(value = "物料描述")
    private String wlms;

    @ExcelProperty(value = "客户数量")
    @ApiModelProperty(value = "客户数量")
    private BigDecimal mcsl;

    @ExcelProperty(value = "客户单价")
    @ApiModelProperty(value = "客户单价")
    private String mcdj;

    @ExcelProperty(value = "税率")
    @ApiModelProperty(value = "税率")
    private String sl;

    @ExcelProperty(value = "折后含税金额")
    @ApiModelProperty(value = "折后含税金额")
    private BigDecimal zhhs;

    @ExcelProperty(value = "折后未税金额")
    @ApiModelProperty(value = "折后未税金额")
    private BigDecimal zhws;

    @ExcelProperty(value = "折前含税金额")
    @ApiModelProperty(value = "折前含税金额")
    private BigDecimal zqhs;

    @ExcelProperty(value = "折前未税金额")
    @ApiModelProperty(value = "折前未税金额")
    private BigDecimal zqws;

    @ExcelProperty(value = "对账批次号")
    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    @ExcelProperty(value = "对账规则")
    @ApiModelProperty(value = "对账规则")
    private String ruleItem;
}
