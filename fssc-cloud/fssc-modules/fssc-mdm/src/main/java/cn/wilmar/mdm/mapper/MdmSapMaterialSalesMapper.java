package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialSales;

import java.util.List;

public interface MdmSapMaterialSalesMapper extends BaseMapper<MdmSapMaterialSales> {
    /**
     * 根据销售组织查询物料主数据
     *
     * @param vkorg 销售组织
     * @return List
     */
    List<MdmSapMaterialHead> getByVkOrg(String vkorg);
}
