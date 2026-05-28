package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: StacSettlementVatBody
 * @Description: 回款发票更新金税信息接口请求Body
 * @Author: yangmingrui
 * @Author: yangmingrui
 * @CreateAt: 2024-12-02 10:34
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-02 10:34
 * @Comments: 回款发票更新金税信息接口请求Body
 * @version: V1.0
 */
@Data
public class StacSettlementVatBody implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Alias("IT_JSD")
    private List<StacSettlementVatDetail> list;
}
