package cn.wilmar.acrc.api.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: BillMergeDataDTO
 * @Description: 票折明细数据
 * @Author: yangmingrui
 * @CreateAt: 2025-04-03 15:35
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-03 15:35
 * @Comments:
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BillMergeDataDTO {
    //合并key
    private String mergeKey;
    //mergeKey对应的票折数据明细
    private List<AcrcFormMarketData> list;
    //是否全部标记删除
    private String allDele;
}
