package cn.wilmar.mdm.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.domain.KeyPair;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;
import cn.wilmar.mdm.service.IMdmSapEvaClassAccountService;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmSapEvaClassAccount;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 销售办事处基础数据接收
 * @date 2025/8/30 14:52
 */
public class MdmSapEvaClassAccountHandler implements BasicAndRelationOperator {
    /**
     * 评估类编码字段
     */
    private final static String EVAL_CLASS_CODE = "BKLAS";
    /**
     * 评估类描述字段
     */
    private final static String EVAL_CLASS_NAME = "BKBEZ";
    /**
     * 科目编码字段
     */
    private final static String GL_ACCOUNT_CODE = "KONTS";
    /**
     * 科目描述字段
     */
    private final static String GL_ACCOUNT_NAME = "TXT20";

    /**
     * @see BasicAndRelationOperator#saveData(List)
     */
    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapEvaClassAccount> saveList = new ArrayList<>();
        //全量更新数据
        list.forEach(evaRelation -> {
            MdmSapEvaClassAccount evaclass = new MdmSapEvaClassAccount();
            List<KeyPair> keyPairList = evaRelation.getRelationships();
            Map<String, String> map = new HashMap<>();
            for (KeyPair keyPair : keyPairList) {
                String key1 = keyPair.getKey1();
                String value1 = keyPair.getValue1();
                String key2 = keyPair.getKey2();
                String value2 = keyPair.getValue2();
                map.put(key1, value1);
                map.put(key2, value2);
            }
            //评估类编码
            evaclass.setEvalClass(map.get(EVAL_CLASS_CODE));
            //评估类描述
            evaclass.setEvalClassName(map.get(EVAL_CLASS_NAME));
            //科目编码
            evaclass.setGlAccount(map.get(GL_ACCOUNT_CODE));
            //科目描述
            evaclass.setGlAccountName(map.get(GL_ACCOUNT_NAME));
            saveList.add(evaclass);
        });

        if (CollUtil.isNotEmpty(saveList)) {
            IMdmSapEvaClassAccountService mdmSapEvaClassAccountService = SpringUtils.getBean(IMdmSapEvaClassAccountService.class);
            //全量推送，先删除后保存
            mdmSapEvaClassAccountService.receive(saveList);
        }
        return true;
    }
}
