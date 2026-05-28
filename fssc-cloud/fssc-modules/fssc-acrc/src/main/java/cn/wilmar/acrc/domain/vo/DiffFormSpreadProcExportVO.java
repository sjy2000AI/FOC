package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffFormSpreadProc;
import com.ruoyi.common.core.domain.TableColumn;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 价差流程数据导出VO
 * @date 2025/2/28 16:37
 */
@Data
public class DiffFormSpreadProcExportVO implements Serializable {

    //生成serialUUID
    private static final long serialVersionUID = 1L;

    private List<DiffFormSpreadProc> data;
    
    private List<TableColumn> columns;

}
