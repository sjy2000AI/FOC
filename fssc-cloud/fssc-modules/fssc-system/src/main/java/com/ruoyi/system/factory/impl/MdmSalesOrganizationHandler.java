package com.ruoyi.system.factory.impl;

import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapVkorg;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmSapVkorgService;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 销售组织
 * @date 2024/2/4 12:55
 */
public class MdmSalesOrganizationHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapVkorg> vkorgList = new ArrayList<>();
        list.forEach(evaRelations -> {
            MdmSapVkorg vkorgItem = new MdmSapVkorg();
            vkorgItem.setVkorg(evaRelations.getKey());
            vkorgItem.setVtext(evaRelations.getDescription());
            vkorgList.add(vkorgItem);
        });
        if (!vkorgList.isEmpty()) {
            IMdmSapVkorgService vkorgService = SpringUtils.getBean(IMdmSapVkorgService.class);
            vkorgService.saveBatch(vkorgList);
        }
        return true;
    }
}
