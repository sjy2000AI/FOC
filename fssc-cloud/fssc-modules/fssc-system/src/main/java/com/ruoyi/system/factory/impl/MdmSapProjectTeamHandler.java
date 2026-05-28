package com.ruoyi.system.factory.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapProjectTeam;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmSapProjectTeamService;

import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.factory.impl
 * @ClassName: MdmSapProjectTeamHandler
 * @Description: 归属项目组处理类
 * @Author: yangmingrui
 * @CreateAt: 2025-02-26 15:11
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-02-26 15:11
 * @Comments: 归属项目组处理类
 * @version: V1.0
 */
public class MdmSapProjectTeamHandler implements BasicAndRelationOperator {
    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapProjectTeam> saveList = new ArrayList<>();
        list.forEach(evaRelations -> {
            //订单渠道代码
            String key = evaRelations.getKey();
            //订单渠道描述
            String description = evaRelations.getDescription();
            MdmSapProjectTeam data = new MdmSapProjectTeam();
            data.setProjectTeam(key);
            data.setProjectTeamTxt(description);
            saveList.add(data);
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapProjectTeamService projectTeamService = SpringUtils.getBean(IMdmSapProjectTeamService.class);
            //全量推送，先删除后保存
            projectTeamService.remove(new LambdaUpdateWrapper<>());
            projectTeamService.saveBatch(saveList);
        }
        return true;
    }
}
