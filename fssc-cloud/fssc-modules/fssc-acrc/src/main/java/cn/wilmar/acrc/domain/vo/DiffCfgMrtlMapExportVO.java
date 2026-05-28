package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffCfgMrtlMap;
import com.ruoyi.common.core.domain.TableColumn;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: DiffCfgMrtlMapExportVO
 * @Description: 物料映射关系导出VO
 * @Author: yangmingrui
 * @CreateAt: 2025-06-25 15:58
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-06-25 15:58
 * @Comments: 物料映射关系导出VO
 * @version: V1.0
 */
@Data
public class DiffCfgMrtlMapExportVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<TableColumn> columns;

    private List<DiffCfgMrtlMap> data;

}
