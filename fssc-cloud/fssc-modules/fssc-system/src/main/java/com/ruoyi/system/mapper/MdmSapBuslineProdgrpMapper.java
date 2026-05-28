package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.MdmSapBuslineProdgrp;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_busline_prodgrp(业务线和产品组关联关系)】的数据库操作Mapper
 * @createDate 2024-05-10 11:43:21
 * @Entity com.ruoyi.system.domain.MdmSapBuslineProdgrp
 */
public interface MdmSapBuslineProdgrpMapper extends BaseMapper<MdmSapBuslineProdgrp> {

    int saveOrUpdate(List<MdmSapBuslineProdgrp> list);
}




