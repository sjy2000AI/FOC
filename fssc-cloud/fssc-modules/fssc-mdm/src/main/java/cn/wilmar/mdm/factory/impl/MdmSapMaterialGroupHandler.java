package cn.wilmar.mdm.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;
import cn.wilmar.mdm.service.IMdmSapMaterialGroupService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapMaterialGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.factory.impl
 * @ClassName: MdmSapMaterialGroupHandler
 * @Description: 物料组-产线处理类
 * @Author: yangmingrui
 * @CreateAt: 2025-02-26 13:35
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-02-26 13:35
 * @Comments: 物料组-产线处理类
 * @version: V1.0
 */
public class MdmSapMaterialGroupHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapMaterialGroup> saveList = new ArrayList<>();
        list.forEach(evaRelations -> {
            //订单渠道代码
            String key = evaRelations.getKey();
            //订单渠道描述
            String description = evaRelations.getDescription();
            MdmSapMaterialGroup data = new MdmSapMaterialGroup();
            data.setMaterialGroup(key);
            data.setMaterialGroupTxt(description);
            saveList.add(data);
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapMaterialGroupService materialGroupService = SpringUtils.getBean(IMdmSapMaterialGroupService.class);
            //全量推送，先删除后保存
            materialGroupService.remove(new LambdaUpdateWrapper<>());
            return materialGroupService.saveBatch(saveList);
        }
        return true;
    }
}
