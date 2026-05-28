package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: StacVoucherSap
 * @description: 赊销客户应收清账申请调用zhangkou接口
 * @author: guofeng5
 * @createAt: 2024-03-14 14:40
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-14 14:40
 * @comments: 封装记账，清账，冲销，强制结束传输参数
 * @version: V1.0
 */
@Data
public class StacVoucherSap {
    @Alias("IM_FLAG")
    private String imFlag;
    @Alias("IT_FLAGP")
    private List<StacItemOperateP> itFlagP;
    @Alias("IT_FLAGC")
    private List<StacItemOperateC> itFlagC;
    @Alias("IT_FLAGR")
    private List<StacItemOperateR> itFlagR;
    @Alias("IT_MAIN")
    private List<StacItemForceEnd> itMain;
}