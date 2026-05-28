package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialSales;

import java.util.List;

public interface IMdmSapMaterialSalesService extends IService<MdmSapMaterialSales> {
    /**
     * 根据销售组织查询物料主数据
     *
     * @param vkorg 销售组织
     * @return List
     */
    List<MdmSapMaterialHead> getByVkOrg(String vkorg);
}
