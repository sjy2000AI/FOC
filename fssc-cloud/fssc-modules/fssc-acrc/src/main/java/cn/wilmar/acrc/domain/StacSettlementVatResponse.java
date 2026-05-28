package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: StacSettlementVatResponse
 * @Description: 回款发票更新金税信息接口返回结果
 * @Author: yangmingrui
 * @CreateAt: 2024-12-02 10:47
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-02 10:47
 * @Comments: 回款发票更新金税信息接口返回结果
 * @version: V1.0
 */
@Data
public class StacSettlementVatResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Alias("IT_RETURN")
    private List<StacSettlementVatResponseDetail> list;
}
