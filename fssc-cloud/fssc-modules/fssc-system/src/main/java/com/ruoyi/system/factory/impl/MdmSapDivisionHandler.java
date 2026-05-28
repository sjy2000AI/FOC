package com.ruoyi.system.factory.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapDivision;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmSapDivisionService;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.factory.impl
 * @ClassName: MdmSapDivisionHandler
 * @Description: SAP产品组主数据处理类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 10:28
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 10:28
 * @Comments: SAP产品组主数据处理类
 * @version: V1.0
 */
public class MdmSapDivisionHandler implements BasicAndRelationOperator {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapDivision> saveList = new ArrayList<>();
        list.forEach(evaRelations -> {
            String key = evaRelations.getKey();
            String description = evaRelations.getDescription();
            MdmSapDivision mdmSapDivision = new MdmSapDivision();
            mdmSapDivision.setSpart(key);
            mdmSapDivision.setVtext(description);
            saveList.add(mdmSapDivision);
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapDivisionService sapDivisionService = SpringUtils.getBean(IMdmSapDivisionService.class);
            //全量推送，先删除后保存
            sapDivisionService.remove(new LambdaUpdateWrapper<>());
            sapDivisionService.saveBatch(saveList);
        }
        return true;
    }
}
