package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormRuleItem;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_item(智能对账客户对账规则)】的数据库操作Service
 * @createDate 2023-12-26 08:40:03
 */
public interface IAcrcFormRuleItemService extends IService<AcrcFormRuleItem> {

    /**
     * 保存对账规则
     * @param: balanceAccountRule
     */
    void saveRuleItem(List<String> balanceAccountRule, String businessId);

    /**
     * 按业务单号加载对账规则
     * @param: businessId
     * @return:
     */
    List<AcrcFormRuleItem> queryRuleItemByBusId(String businessId);

    /**
     * 将对账规则转换成key-value
     * @param: ruleForm
     * @return:
     */
    String exportConvertRuleItem(AcrcRuleForm ruleForm, Map<String, String> ruleItemMap);

    /**
     * 按业务单号查询对账规则信息
     * @param: busIdList
     * @return:
     */
    Map<String, String>  querySynRuleItem(List<String> busIdList);

    /**
     * 对比两个对账规则
     * @param: ruleItemList
     * @param: oldRuleItemList
     * @return:
     */
    AcrcFormRuleModifyLog compareRuleItem(String businessId, String applicant, List<AcrcFormRuleItem> ruleItemList, List<AcrcFormRuleItem> oldRuleItemList);

}
