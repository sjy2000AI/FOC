package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffFormAccountItem;
import com.ruoyi.common.core.domain.TableColumn;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: DiffFormAccountItemExportVO
 * @Description: 票折记账明细导出VO
 * @Author: yangmingrui
 * @CreateAt: 2025-08-21 20:05
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-21 20:05
 * @Comments: 票折记账明细导出VO
 * @version: V1.0
 */
@Data
public class DiffFormAccountItemExportVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<DiffFormAccountItem> data;

    private List<TableColumn> columns;

}
