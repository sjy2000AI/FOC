package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: UnpaidParamVbeln
 * @description: 封装查询赊销清账未清项&发票清账状态
 * @author: guofeng5
 * @createAt: 2024-03-20 9:45
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-20 9:45
 * @comments: 封装查询发票号及返回的清账状态
 * @version: V1.0
 */
@Data
public class UnpaidParamVbeln implements Serializable {
    @ApiParam(value = "开票凭证")
    @Alias("VBELN")
    private String vbeln;
    @ApiParam(value = "状态,'1'（未处理）'2'（已处理无需对账）")
    @Alias("ZSTATES")
    private String zstates;
}