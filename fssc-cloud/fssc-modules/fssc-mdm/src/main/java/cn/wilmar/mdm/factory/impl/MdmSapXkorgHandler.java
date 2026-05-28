package cn.wilmar.mdm.factory.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.domain.KeyPair;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;
import cn.wilmar.mdm.service.IMdmSapXkorgService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapXkorg;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.factory.impl
 * @ClassName: MdmSapXkorgHandler
 * @Description: SAP虚拟销售组织处理器
 * @Author: yangmingrui
 * @CreateAt: 2024-03-01 15:22
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-01 15:22
 * @Comments: SAP虚拟销售组织处理器
 * @version: V1.0
 */
public class MdmSapXkorgHandler implements BasicAndRelationOperator {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapXkorg> saveList = new ArrayList<>();
        list.forEach(evaRelations -> {
            List<KeyPair> keyPairList = evaRelations.getRelationships();
            if (CollUtil.isNotEmpty(keyPairList)) {
                MdmSapXkorg mdmSapXkorg = new MdmSapXkorg();
                keyPairList.forEach(keyPair -> {
                    String key1 = StringUtils.isNotEmpty(keyPair.getKey1()) ? keyPair.getKey1().toLowerCase() : "";
                    String value1 = keyPair.getValue1();
                    //大小写需要保持一致
                    BeanUtil.setProperty(mdmSapXkorg, key1, value1);
                });
                saveList.add(mdmSapXkorg);
            }
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapXkorgService sapXkorgService = SpringUtils.getBean(IMdmSapXkorgService.class);
            //全量推送，先删除后保存
            sapXkorgService.remove(new LambdaQueryWrapper<>());
            sapXkorgService.saveOrUpdate(saveList);
        }
        return true;
    }
}
