package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: StacCallBackRvStatus
 * @description: 向SAP回传RV单状态
 * @author: guofeng5
 * @createAt: 2024-04-30 8:54
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-30 8:54
 * @comments: 向SAP回传RV单状态
 * @version: V1.0
 */
@ApiModel(value = "向SAP回传RV单状态", description = "向SAP回传RV单状态")
@Data
public class StacCallBackRvStatus implements Serializable {
    @ApiParam(value = "公司代码+RV单号")
    @Alias("IM_BUSINESS_ID")
    private String imBusinessId;
    @ApiParam(value = "创建人")
    @Alias("IM_UNAME")
    private String imUname;
    @ApiParam(value = "创建人名称")
    @Alias("IM_BNAME")
    private String imBname;
    @ApiParam(value = "状态，1创建，3作废")
    @Alias("IM_OPT_STATUS")
    private String imOptStatus;
    @ApiParam(value = "业务单号")
    @Alias("IM_BUSINESS_ID_NEW")
    private String imBusinessIdNew;
}