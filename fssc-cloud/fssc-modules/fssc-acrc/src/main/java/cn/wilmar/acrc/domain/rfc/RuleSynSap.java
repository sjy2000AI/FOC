package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: RuleSynSap
 * @description: 同步智能对账系统配置数据至SAP
 * @author: guofeng5
 * @createAt: 2024-02-18 16:15
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-18 16:15
 * @comments: 同步智能对账系统配置数据至SAP
 * @version: V1.0
 */
@Data
public class RuleSynSap {
    @ApiParam(value = "智能对账配置-基础信息，开票规则")
    @Alias("IT_KPGZ")
    private List<ItKpgz> itKpgz;
    @ApiParam(value = "智能对账配置-开票频率")
    @Alias("IT_KPPL")
    private List<ItKppl> itKppl;
    @ApiParam(value = "智能对账配置-清账方式")
    @Alias("IT_QZFS")
    private List<ItQzfs> itQzfs;
    @Alias("IT_KHLXFS")
    @ApiParam(value = "智能对账配置-联系人")
    private List<ItKhlxfs> itKhlxfs;
}