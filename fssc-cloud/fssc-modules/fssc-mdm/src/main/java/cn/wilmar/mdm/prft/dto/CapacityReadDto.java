package cn.wilmar.mdm.prft.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 产能利用率 行 DTO（与独立模板 Excel 列一致，读写共用）
 */
@Data
public class CapacityReadDto {

    @ExcelProperty(index = 0, value = "公司代码")
    private String companyCode;

    @ExcelProperty(index = 1, value = "产线类别")
    private String lineCategory;

    @ExcelProperty(index = 2, value = "年度目标")
    private BigDecimal yearTarget;

    @ExcelProperty(index = 3, value = "当年YTD")
    private BigDecimal ytdCurrent;

    @ExcelProperty(index = 4, value = "上年YTD")
    private BigDecimal ytdLastYear;
}
