package com.ruoyi.system.factory.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapOrderChannel;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmSapOrderChannelService;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.factory.impl
 * @ClassName: MdmSapOrderChannelHandler
 * @Description: 订单渠道-价格组(客户)基础项处理类
 * @Author: yangmingrui
 * @CreateAt: 2025-02-20 18:01
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-02-20 18:01
 * @Comments: 接收订单渠道-价格组(客户)基础项
 * @version: V1.0
 */
public class MdmSapOrderChannelHandler implements BasicAndRelationOperator  {
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapOrderChannel> saveList = new ArrayList<>();
        list.forEach(evaRelations -> {
            //订单渠道代码
            String key = evaRelations.getKey();
            //订单渠道描述
            String description = evaRelations.getDescription();
            MdmSapOrderChannel data = new MdmSapOrderChannel();
            data.setOrderChannel(key);
            data.setOrderChannelTxt(description);
            saveList.add(data);
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapOrderChannelService orderChannelService = SpringUtils.getBean(IMdmSapOrderChannelService.class);
            //全量推送，先删除后保存
            orderChannelService.remove(new LambdaUpdateWrapper<>());
            orderChannelService.saveBatch(saveList);
        }
        return true;
    }
}
