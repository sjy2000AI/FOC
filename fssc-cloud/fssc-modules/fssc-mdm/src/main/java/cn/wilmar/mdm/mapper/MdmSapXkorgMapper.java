package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapXkorg;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_xkorg(SAP虚拟销售组织映射表)】的数据库操作Mapper
 * @createDate 2024-03-01 14:13:27
 * @Entity com.ruoyi.system.api.domain.MdmSapXkorg
 */
public interface MdmSapXkorgMapper extends BaseMapper<MdmSapXkorg> {

    int saveOrUpdate(List<MdmSapXkorg> list);

}




