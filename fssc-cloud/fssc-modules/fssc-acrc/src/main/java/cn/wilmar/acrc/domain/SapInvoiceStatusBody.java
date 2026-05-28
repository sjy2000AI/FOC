package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: SapInvoiceStatusBody
 * @Description: SAP更新开票状态接口请求Body
 * @Author: yangmingrui
 * @CreateAt: 2024-03-15 14:23
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-15 14:23
 * @Comments: SAP更新开票状态接口请求Body
 * @version: V1.0
 */
@Data
public class SapInvoiceStatusBody implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 更新开票状态入参明细
     */
    @Alias("IT_VATTODZ")
    private List<SapInvoiceStatusDetail> itVattodz;

}
