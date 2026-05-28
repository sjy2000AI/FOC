package cn.wilmar.mdm.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 上传公司代码权限-导入模板行 DTO（导出模板表头与导入填写列一致）
 */
@Data
public class CompanyPermissionTemplateDto {

    @ExcelProperty(index = 0, value = "用户名（域账号）")
    private String username;

    @ExcelProperty(index = 1, value = "公司代码")
    private String companyCode;
}
