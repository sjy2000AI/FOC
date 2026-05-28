package cn.wilmar.mdm.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.api.domain.MdmSapSaleOffice;
import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;
import cn.wilmar.mdm.service.IMdmSapSaleOfficeService;
import com.ruoyi.common.core.utils.SpringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 销售办事处基础数据接收
 * @date 2025/8/30 14:52
 */
public class MdmSapSalesOfficeHandler implements BasicAndRelationOperator {
    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapSaleOffice> saveList = new ArrayList<>();
        //全量更新数据
        list.forEach(evaRelations -> {
            //订单渠道代码
            String key = evaRelations.getKey();
            //订单渠道描述
            String description = evaRelations.getDescription();
            MdmSapSaleOffice data = new MdmSapSaleOffice();
            data.setSaleOffice(key);
            data.setSaleOfficeTxt(description);
            saveList.add(data);
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapSaleOfficeService sapSaleOfficeService = SpringUtils.getBean(IMdmSapSaleOfficeService.class);
            //全量推送，先删除后保存
            sapSaleOfficeService.fullUpdate(saveList);
        }
        return true;
    }
}
