package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.domain.vo
 * @ClassName: InventoryWsBody
 * @Description: 盘盈亏接口入参
 * @Author: yangmingrui
 * @CreateAt: 2024-03-24 16:42
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-24 16:42
 * @Comments: 盘盈亏接口入参
 * @version: V1.0
 */
@Data
public class InventoryWsBody implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Alias("IT_GR")
    private List<InventoryWsDetail> detailsList;
}
