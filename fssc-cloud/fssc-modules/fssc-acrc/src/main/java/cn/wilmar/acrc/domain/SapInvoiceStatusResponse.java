package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: SapInvoiceStatusResponse
 * @Description: SAP更新开票状态接口返回
 * @Author: yangmingrui
 * @CreateAt: 2024-03-17 11:41
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-17 11:41
 * @Comments: SAP更新开票状态接口返回结果
 * @version: V1.0
 */
@Data
public class SapInvoiceStatusResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Alias("ET_VATSTATS")
    private List<SapInvoiceStatusResponseDetail> statusList;
}
