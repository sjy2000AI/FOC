package com.ruoyi.system.factory.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.domain.vo.mdm.KeyPair;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmSapVkorgBukrsService;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 销售组织所属公司
 * @date 2024/2/4 17:14
 */
public class MdmSalesOrganizationBukrsHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapVkorgBukrs> mdmList = new ArrayList<>();
        list.forEach(item -> {
            List<KeyPair> keyPairList = item.getRelationships();
            if (CollUtil.isNotEmpty(keyPairList)) {
                MdmSapVkorgBukrs bean = new MdmSapVkorgBukrs();
                keyPairList.forEach(keyPair -> {
                    String value1 = keyPair.getValue1();
                    if (StringUtils.isNotEmpty(value1)) {
                        String key1 = StringUtils.isNotEmpty(keyPair.getKey1()) ? keyPair.getKey1().toLowerCase() : "";
                        //大小写需要保持一致
                        BeanUtil.setProperty(bean, key1, value1);
                    }
                });
                mdmList.add(bean);
            }
        });
        if (!mdmList.isEmpty()) {
            IMdmSapVkorgBukrsService service = SpringUtils.getBean(IMdmSapVkorgBukrsService.class);
            service.saveBatch(mdmList);
        }
        return true;
    }
}
