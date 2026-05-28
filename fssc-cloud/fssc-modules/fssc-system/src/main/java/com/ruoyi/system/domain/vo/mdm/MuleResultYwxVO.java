package com.ruoyi.system.domain.vo.mdm;

import cn.hutool.core.annotation.Alias;
import com.ruoyi.system.api.domain.MdmSapYwx;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.domain.vo
 * @className: MuleResultYwxVO
 * @description: 接收Mule的返回的记账用业务线
 * @author: guofeng5
 * @createAt: 2024-03-14 18:58
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-14 18:58
 * @comments: 接收Mule的返回的记账用业务线
 * @version: V1.0
 */
@Data
public class MuleResultYwxVO implements Serializable {
    @ApiParam(value = "返回类型")
    @Alias("EM_TYPE")
    private String emType;
    @ApiParam(value = "返回消息")
    @Alias("EM_MSG")
    private String emMsg;
    @ApiParam(value = "返回数据")
    @Alias("IT_PAY")
    private List<MdmSapYwx> itPay;
}