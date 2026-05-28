package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmSapBuslineProdgrp;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_busline_prodgrp(业务线和产品组关联关系)】的数据库操作Service
 * @createDate 2024-05-10 11:43:21
 */
public interface IMdmSapBuslineProdgrpService extends IService<MdmSapBuslineProdgrp> {

    /**
     * 批量更新or保存
     *
     * @param list 要更新or保存的数据List
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/5/10 11:52
     */
    int saveOrUpdate(List<MdmSapBuslineProdgrp> list);
}
