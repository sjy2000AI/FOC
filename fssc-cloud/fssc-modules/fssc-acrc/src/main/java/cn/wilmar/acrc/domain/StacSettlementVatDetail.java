package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: StacSettlementVatDetail
 * @Description: 回款发票更新金税信息接口请求Body明细
 * @Author: yangmingrui
 * @CreateAt: 2024-12-02 10:35
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-02 10:35
 * @Comments: 回款发票更新金税信息接口请求Body明细
 * @version: V1.0
 */
@Data
public class StacSettlementVatDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 销售组织
     */
    @Alias("VKORG")
    private String vkorg;

    /**
     * 售达方
     */
    @Alias("KUNAG")
    private String kunag;

    /**
     * 结算单号
     */
    @Alias("DOC_NO")
    private String docNo;

}
