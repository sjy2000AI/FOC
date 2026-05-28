package com.ruoyi.system.domain.vo.mdm;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.system.api.domain.MdmVendorBukrs;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.domain.vo.mdm
 * @className: MuleResultVendorBukrsVO
 * @description: 关联方的公司-公司代码与其对应的客户和供应商编码
 * @author: guofeng5
 * @createAt: 2024-03-15 10:28
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-15 10:28
 * @comments: 关联方的公司-公司代码与其对应的客户和供应商编码
 * @version:
 */
@Data
public class MuleResultVendorBukrsVO implements Serializable {
    @ApiParam(value = "接收Mule的返回关联方公司客户")
    @JsonProperty("IT_GLFDZ")
    private List<MdmVendorBukrs> itGlfdz;

}