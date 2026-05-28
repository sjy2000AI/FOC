package com.ruoyi.system.mapper;

import com.ruoyi.system.api.domain.MdmSapDivision;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_division(产品组TSPAT)】的数据库操作Mapper
* @createDate 2024-01-31 17:35:19
* @Entity com.ruoyi.system.api.domain.MdmSapDivision
*/
public interface MdmSapDivisionMapper extends BaseMapper<MdmSapDivision> {

    int saveOrUpdate(List<MdmSapDivision> list);

}




