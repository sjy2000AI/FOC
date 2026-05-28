package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapVkorg;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_vkorg(销售组织主数据)】的数据库操作Mapper
 * @createDate 2024-03-12 13:42:10
 * @Entity com.ruoyi.system.api.domain.MdmSapVkorg
 */
public interface MdmSapVkorgMapper extends BaseMapper<MdmSapVkorg> {

    /**
     * 保存保存数据
     *
     * @param: list
     * @return: 返回保存条数
     */
    int insertBatch(List<MdmSapVkorg> list);
}




