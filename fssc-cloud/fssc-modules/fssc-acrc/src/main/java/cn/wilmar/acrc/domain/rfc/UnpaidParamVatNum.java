package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: UnpaidParamVatNum
 * @description: 封装查询赊销清账未清项&发票清账状态
 * @author: guofeng5
 * @createAt: 2024-03-20 9:44
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-20 9:44
 * @comments: 查询金税票号
 * @version: V1.0
 */
@Data
public class UnpaidParamVatNum {
    @ApiParam(value = "全电VAT号码")
    @Alias("VATNUM")
    private String vatNum;
}