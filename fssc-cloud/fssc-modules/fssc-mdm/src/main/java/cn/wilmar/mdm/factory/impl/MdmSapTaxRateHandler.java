package cn.wilmar.mdm.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.domain.KeyPair;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;
import cn.wilmar.mdm.service.IMdmSapTaxRateService;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapTaxRate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 税率税码关联关系数据接收（serviceName=TaxCN）
 * @date 2026/4/28 15:25
 */
public class MdmSapTaxRateHandler implements BasicAndRelationOperator {
    /**
     * 税码字段
     */
    private static final String TAX_CODE = "MWSKZ";
    /**
     * 税码描述字段
     */
    private static final String TAX_CODE_NAME = "DESC";
    /**
     * 税率字段
     */
    private static final String TAX_RATE = "KBETR";

    /**
     * @see BasicAndRelationOperator#saveData(List)
     */
    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapTaxRate> saveList = new ArrayList<>();
        list.forEach(evaRelation -> {
            List<KeyPair> keyPairList = evaRelation.getRelationships();
            if (CollUtil.isEmpty(keyPairList)) {
                return;
            }
            Map<String, String> map = new HashMap<>();
            for (KeyPair keyPair : keyPairList) {
                String key1 = keyPair.getKey1();
                String value1 = keyPair.getValue1();
                String key2 = keyPair.getKey2();
                String value2 = keyPair.getValue2();
                if (StringUtils.isNotEmpty(key1)) {
                    map.put(key1.toUpperCase(), value1);
                }
                if (StringUtils.isNotEmpty(key2)) {
                    map.put(key2.toUpperCase(), value2);
                }
            }
            MdmSapTaxRate taxRate = new MdmSapTaxRate();
            taxRate.setTaxCode(map.get(TAX_CODE));
            taxRate.setTaxCodeName(map.get(TAX_CODE_NAME));
            taxRate.setTaxRate(map.get(TAX_RATE));
            saveList.add(taxRate);
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapTaxRateService taxRateService = SpringUtils.getBean(IMdmSapTaxRateService.class);
            //全量推送，先删除后保存
            taxRateService.receive(saveList);
        }
        return true;
    }
}
