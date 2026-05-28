package cn.wilmar.mdm.prft.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 利润预算达成-企业上传 行 DTO（与独立模板 Excel 列一致，读写共用）
 */
@Data
public class EnterpriseBudgetReadDto {

    @ExcelProperty(index = 0, value = "公司代码")
    private String companyCode;

    @ExcelProperty(index = 1, value = "产线类别")
    private String lineCategory;

    @ExcelProperty(index = 2, value = "年度目标（万元）")
    private BigDecimal profitTarget;

    @ExcelProperty(index = 3, value = "当年YTD（万元）")
    private BigDecimal ytdCurrent;

    @ExcelProperty(index = 4, value = "上年YTD（万元）")
    private BigDecimal ytdLastYear;

    @ExcelProperty(index = 5, value = "其他利润说明")
    private String otherProfitRemark;
}
