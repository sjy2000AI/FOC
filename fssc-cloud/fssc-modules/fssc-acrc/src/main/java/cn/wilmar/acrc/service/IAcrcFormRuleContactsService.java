package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormRuleContacts;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.domain.dto.RuleContactsExcelDTO;
import cn.wilmar.acrc.domain.rfc.ItKhlxfs;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_contacts(联系人信息)】的数据库操作Service
 * @createDate 2023-12-26 08:40:03
 */
public interface IAcrcFormRuleContactsService extends IService<AcrcFormRuleContacts> {
    List<AcrcFormRuleContacts> queryRuleContactsByBusId(String businessId);
    /**
     * @MethodName: checkRuleSalesManData
     * @Description: 验证业务员
     * @Author: guofeng5
     * @Date: 2023/12/28 17:17
     * @param: ruleContactsList
     * @return: 返回报错消息
     */
    List<String> checkRuleSalesManData(List<AcrcFormRuleContacts> ruleContactsList, String bukrs);

    /**
     * @MethodName: checkRuleContactsData
     * @Description: 验证税票接收人，询征人联系人信息
     * @Author: guofeng5
     * @Date: 2023/12/28 17:17
     * @param: ruleContactsList
     * @return: 返回报错消息
     */
    List<String> checkRuleContactsData(List<AcrcFormRuleContacts> ruleContactsList);

    /**
     * 解析excel模板中的联系人信息，返回业务员
     * @param: dtoList
     * @return:
     */
    List<AcrcFormRuleContacts> generateSalesManContacts(List<RuleContactsExcelDTO> dtoList);

    /**
     * 解析excel模板中的联系人信息，返回联系人，是否接收税票，询征
     * @param: dtoList
     * @return:
     */
    List<AcrcFormRuleContacts> generateCustomContacts(List<RuleContactsExcelDTO> dtoList);

    /**
     * 导出数据转换
     * @param: ruleForm
     * @return:
     */
    List<RuleContactsExcelDTO> exportConvertRuleInvoice(AcrcRuleForm ruleForm);

    /**
     * 按业务编号获取联系人信息
     * @param: ruleBasisList
     * @return:
     */
    List<ItKhlxfs> querySynRuleContacts(List<AcrcFormRuleBasis> ruleBasisList);
}