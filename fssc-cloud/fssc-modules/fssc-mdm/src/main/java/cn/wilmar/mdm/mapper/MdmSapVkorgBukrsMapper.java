package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_vkorg_bukrs(销售组织与公司代码关系)】的数据库操作Mapper
 * @createDate 2024-03-12 13:42:20
 * @Entity com.ruoyi.system.api.domain.MdmSapVkorgBukrs
 */
public interface MdmSapVkorgBukrsMapper extends BaseMapper<MdmSapVkorgBukrs> {

    /**
     * 批量保存数据
     *
     * @param: list
     * @return: 返回保存条数
     */
    int insertBatch(List<MdmSapVkorgBukrs> list);
}




