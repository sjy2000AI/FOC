package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.MdmSapMaterialSalesMapper;
import cn.wilmar.mdm.service.IMdmSapMaterialSalesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialSales;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MdmSapMaterialSalesServiceImpl extends ServiceImpl<MdmSapMaterialSalesMapper, MdmSapMaterialSales> implements IMdmSapMaterialSalesService {
    /**
     * @see IMdmSapMaterialSalesService#getByVkOrg(String)
     */
    public List<MdmSapMaterialHead> getByVkOrg(String vkorg) {
        return this.baseMapper.getByVkOrg(vkorg);
    }
}
