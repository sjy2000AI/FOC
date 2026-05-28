package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapWbs;

import java.util.List;

public interface MdmSapWbsMapper extends BaseMapper<MdmSapWbs> {
    /**
     * 批量保存或更新
     *
     * @param mdmSapWbsList 数据
     */
    void saveOrUpdateBatch(List<MdmSapWbs> mdmSapWbsList);
}
