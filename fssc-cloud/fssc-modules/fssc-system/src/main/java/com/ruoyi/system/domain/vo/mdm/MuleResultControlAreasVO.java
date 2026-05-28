package com.ruoyi.system.domain.vo.mdm;

import cn.hutool.core.annotation.Alias;
import com.ruoyi.system.api.domain.MdmControlAreas;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.domain.vo.mdm
 * @className: MuleResultControlAreasVO
 * @description: 接收Mule的返回的接收Mule的返回的SAP信贷控制范围主数据
 * @author: guofeng5
 * @createAt: 2024-03-24 10:01
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-24 10:01
 * @comments: 接收Mule的返回的接收Mule的返回的记SAP信贷控制范围主数据
 * @version: V1.0
 */
@Data
public class MuleResultControlAreasVO {
    @ApiParam(value = "返回类型")
    @Alias("EM_TYPE")
    private String emType;
    @ApiParam(value = "返回消息")
    @Alias("EM_MSG")
    private String emMsg;
    @ApiParam(value = "返回数据")
    @Alias("IT_CREDIT")
    private List<MdmControlAreas> itCredit;
}