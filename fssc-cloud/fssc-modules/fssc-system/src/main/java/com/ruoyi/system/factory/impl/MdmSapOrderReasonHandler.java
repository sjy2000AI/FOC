package com.ruoyi.system.factory.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapOrderReason;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmSapOrderReasonService;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yangmingrui
 * @version 1.0
 * @description: 订单原因
 * @date
 */
public class MdmSapOrderReasonHandler implements BasicAndRelationOperator {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapOrderReason> saveList = new ArrayList<>();
        list.forEach(evaRelations -> {
            String key = evaRelations.getKey();
            String description = evaRelations.getDescription();
            String ext1 = evaRelations.getExt1();
            String ext2 = evaRelations.getExt2();
            MdmSapOrderReason mdmSapOrderReason = new MdmSapOrderReason();
            mdmSapOrderReason.setAugru(key);
            mdmSapOrderReason.setBezei(description);
            mdmSapOrderReason.setYx(SapConstant.DELETE_X.equalsIgnoreCase(ext1) ? CommonConstants.DELETED : CommonConstants.NORMAL);
            mdmSapOrderReason.setYxjd(SapConstant.DELETE_X.equalsIgnoreCase(ext2) ? CommonConstants.DELETED : CommonConstants.NORMAL);
            saveList.add(mdmSapOrderReason);

        });
        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapOrderReasonService orderReasonService = SpringUtils.getBean(IMdmSapOrderReasonService.class);
            //全量推送，先删除后保存
            orderReasonService.remove(new LambdaQueryWrapper<>());
            orderReasonService.saveOrUpdate(saveList);
        }
        return true;
    }
}
