package cn.wilmar.mdm.prft.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 利润预算达成-集团财务上传 行 DTO（与独立模板 Excel 列一致，读写共用）
 */
@Data
public class GroupFinanceReadDto {

    @ExcelProperty(index = 0, value = "公司代码")
    private String companyCode;

    @ExcelProperty(index = 1, value = "集团财务上传当年YTD（万元）")
    private BigDecimal ytdCurrent;

    @ExcelProperty(index = 2, value = "集团财务上传上年YTD（万元）")
    private BigDecimal ytdLastYear;
}
