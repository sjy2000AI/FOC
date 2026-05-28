package com.ruoyi.system.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapBelongSystem;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmSapBelongSystemService;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.factory.impl
 * @className: MdmSapSystemDataHandler
 * @description: 接收SAP所属系统主数据信息
 * @author: guofeng5
 * @createAt: 2024-04-08 15:05
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-08 15:05
 * @comments: 接收SAP所属系统主数据信息
 * @version: V1.0
 */
public class MdmSapSystemDataHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {

        if (CollUtil.isNotEmpty(list)) {
            List<MdmSapBelongSystem> systemList = list.stream()
                    .filter(evaRelations ->
                            CharSequenceUtil.isNotBlank(evaRelations.getKey()) && CharSequenceUtil.isNotBlank(evaRelations.getDescription()))
                    .map(evaRelations -> {
                        MdmSapBelongSystem item = new MdmSapBelongSystem();
                        item.setKdgrp(evaRelations.getKey());
                        item.setKtext(evaRelations.getDescription());
                        return item;
                    }).toList();
            //先删后插
            IMdmSapBelongSystemService systemService = SpringUtils.getBean(IMdmSapBelongSystemService.class);
            systemService.saveBatch(systemList);
        }
        return true;
    }
}
