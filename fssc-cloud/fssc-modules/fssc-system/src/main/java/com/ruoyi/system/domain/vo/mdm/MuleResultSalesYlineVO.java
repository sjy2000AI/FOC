package com.ruoyi.system.domain.vo.mdm;

import cn.hutool.core.annotation.Alias;
import com.ruoyi.system.api.domain.MdmSapSalesLine;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.domain.vo.mdm
 * @className: MuleResultSalesYlineVO
 * @description: 接收Mule的返回销售业务线信贷范围产品组
 * @author: guofeng5
 * @createAt: 2024-03-17 10:42
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-17 10:42
 * @comments: 接收Mule的返回销售业务线信贷范围产品组
 * @version: V1.0
 */
@Data
public class MuleResultSalesYlineVO implements Serializable {
    @ApiParam(value = "接收Mule的返回销售业务线信贷范围产品组")
    @Alias("IT_YLCRDI")
    private List<MdmSapSalesLine> itYlcrdi;
}