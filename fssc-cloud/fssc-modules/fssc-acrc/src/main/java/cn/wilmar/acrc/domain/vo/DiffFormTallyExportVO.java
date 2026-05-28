package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffFormTally;
import com.ruoyi.common.core.domain.TableColumn;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 未理货数据跟进导出
 * @date 2025/2/28 11:09
 */
@Data
public class DiffFormTallyExportVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<TableColumn> columns;

    private List<DiffFormTally> data;
}
