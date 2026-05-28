package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: SapInvoiceStatusDetail
 * @Description: SAP更新开票状态接口请求Body明细
 * @Author: yangmingrui
 * @CreateAt: 2024-03-15 14:27
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-15 14:27
 * @Comments: SAP更新开票状态接口请求Body明细
 * @version: V1.0
 */
@Data
public class SapInvoiceStatusDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 销售组织
     */
    @Alias("VKORG")
    private String vkorg;

    /**
     * 公司代码
     */
    @Alias("BUKRS")
    private String bukrs;

    /**
     * 系统发票
     */
    @Alias("VBELNFP")
    private String vbelnfp;

    /**
     * 系统发票行项目
     */
    @Alias("POSNR")
    private String posnr;

    /**
     * 对账批次号
     */
    @Alias("ZDZPCID")
    private String zdzpcid;

}
