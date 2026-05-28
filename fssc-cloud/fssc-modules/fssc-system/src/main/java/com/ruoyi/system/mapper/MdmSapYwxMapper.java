package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapYwx;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_sap_ywx(记账用业务线)】的数据库操作Mapper
* @createDate 2024-03-14 18:36:52
* @Entity com.ruoyi.system.api.domain.MdmSapYwx
*/
public interface MdmSapYwxMapper extends BaseMapper<MdmSapYwx> {

    /**
     * 批量添加行项目
     * @param: list
     * @return:
     */
    int insertBatch(List<MdmSapYwx> list);

}




