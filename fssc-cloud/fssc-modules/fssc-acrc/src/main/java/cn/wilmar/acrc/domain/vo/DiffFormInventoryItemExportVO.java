package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import com.ruoyi.common.core.domain.TableColumn;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 盘盈亏差异处理导出VO
 * @date 2025/2/27 15:59
 */
@Data
public class DiffFormInventoryItemExportVO implements Serializable {
    //生成serialUUID
    @Serial
    private static final long serialVersionUID = 1L;

    private List<TableColumn> columns;

    private List<DiffFormInventoryItem> data;
}
