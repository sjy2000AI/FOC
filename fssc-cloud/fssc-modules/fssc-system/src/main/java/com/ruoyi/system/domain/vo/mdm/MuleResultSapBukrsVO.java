package com.ruoyi.system.domain.vo.mdm;

import cn.hutool.core.annotation.Alias;
import com.ruoyi.system.domain.vo.ItCompany;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.domain.vo.mdm
 * @className: MuleResultSapBukrsVO
 * @description: 接收Mule的返回公司代码主数据
 * @author: guofeng5
 * @createAt: 2024-03-17 10:57
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-17 10:57
 * @comments: 接收Mule的返回公司代码主数据
 * @version: V1.0
 */
@Data
public class MuleResultSapBukrsVO implements Serializable {
    @ApiParam(value = "接收Mule的返回公司代码主数据")
    @Alias("IT_COMPANY")
    private List<ItCompany> itCompany;
}