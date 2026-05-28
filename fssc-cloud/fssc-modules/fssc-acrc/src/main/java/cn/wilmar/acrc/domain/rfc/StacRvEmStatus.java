package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiParam;
import lombok.Data;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: StacRvEmStatus
 * @description: 向SAP回传RV单状态返回结果
 * @author: guofeng5
 * @createAt: 2024-04-30 10:33
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-30 10:33
 * @comments: 向SAP回传RV单状态返回结果
 * @version: V1.0
 */
@ApiModel(value = "向SAP回传RV单状态返回结果", description = "向SAP回传RV单状态返回结果")
@Data
public class StacRvEmStatus {
    @ApiParam(value = "返回状态")
    @Alias("EM_RESULT")
    private String emResult;
    @ApiParam(value = "返回消息")
    @Alias("EM_RESULT_MSG")
    private String emResultMsg;
}