package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_cost_center(SAP成本中心主数据)】的数据库操作Mapper
 * @createDate 2025-08-28 17:16:34
 * @Entity cn.wilmar.mdm.domain.MdmSapCostCenter
 */
public interface MdmSapCostCenterMapper extends BaseMapper<MdmSapCostCenter> {

    boolean saveOrUpdate(List<MdmSapCostCenter> costCenters);
}




