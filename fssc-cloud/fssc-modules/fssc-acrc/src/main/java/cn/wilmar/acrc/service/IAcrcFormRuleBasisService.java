package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.RuleBasisExcelDTO;
import cn.wilmar.acrc.domain.dto.RuleInvoiceExcelDTO;
import cn.wilmar.acrc.domain.dto.VkorgDTO;
import cn.wilmar.acrc.domain.rfc.ItKpgz;
import cn.wilmar.acrc.domain.rfc.ItQzfs;
import cn.wilmar.acrc.domain.vo.OrgBuCustomerVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_basis(智能对账系统配置基础表)】的数据库操作Service
 * @createDate 2023-12-25 16:42:30
 */

public interface IAcrcFormRuleBasisService extends IService<AcrcFormRuleBasis> {

    /**
     * 按id批量更新智能对账系统配置客户组织架构信息
     *
     * @param: list
     * @return:
     */
    void updateBatchCustBaseById(List<AcrcFormRuleBasis> list);

    /**
     * 按销售组织，事业部，客户，批量更新智能对账系统配置客户组织架构信息
     *
     * @param: list
     * @return:
     */
    void updateBatchCustBaseByKey(List<AcrcFormRuleBasis> list);

    /**
     * @MethodName: checkData
     * @Description: 保存数据前，验证数据是否合法
     * @Author: guofeng5
     * @Date: 2023/12/28 14:36
     * @param ruleBasis 智能对账系统配置基础表数据
     * @param ruleTimeList 智能对账账单时间及推送时间数据
     * @param isImport 是否导入场景，导入场景修改时不交易修改内容
     */
    List<String> checkRuleBasisData(AcrcFormRuleBasis ruleBasis, List<AcrcFormRuleTime> ruleTimeList, boolean isImport);

    /**
     * @Description 规则修改发起流程前校验
     * @param ruleBasis 规则基本数据
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-07-17 13:18
     */
    List<String> checkModifyStartProcess(AcrcFormRuleBasis ruleBasis);

    List<String> checkModifyStartProcess(AcrcRuleForm ruleForm);

    /**
     * 验证下拉选择数据是否有效
     *
     * @Author: guofeng5
     * 2024年1月17日16:46:15
     */
    List<String> checkOptionValid(AcrcRuleForm ruleForm);

    /**
     * @MethodName: convertRuleForm
     * @Description: 将导入模板的数据转换成bean
     * @Author: guofeng5
     * @Date: 2024/1/10 9:15
     * @param: basisDto
     * @return: cn.wilmar.acrc.domain.dto.AcrcRuleForm
     */
    AcrcRuleForm convertRuleForm(RuleBasisExcelDTO basisDto, Map<String, Long> cfgCreditInvoiceMap);

    /**
     * @MethodName: convertRuleForm
     * @Description: 将导入模板的数据转换成bean
     * @Author: guofeng5
     * @Date: 2024/1/10 9:15
     * @param: basisDto
     * @return: cn.wilmar.acrc.domain.dto.AcrcRuleForm
     */
    void convertRuleFormInvoice(AcrcRuleForm ruleForm, RuleInvoiceExcelDTO invoiceExcelDto);

    /**
     * 将基础数据转换成需要导出的bean
     *
     * @param: ruleForm
     * @return:
     */
    RuleBasisExcelDTO exportConvertRuleBasis(AcrcRuleForm ruleForm);

    /**
     * 将开票数据转换成需要导出的bean
     *
     * @param: ruleForm
     * @return:
     */
    RuleInvoiceExcelDTO exportConvertRuleInvoice(AcrcRuleForm ruleForm);

    /**
     * 按业务单号获取需要同步至SAP的智能对账系统配置基础信息
     *
     * @param: busIdList
     * @return:
     */
    List<AcrcFormRuleBasis> querySynRuleBasis(List<String> busIdList);

    /**
     * @param: salesOrg
     * @param: bu
     * @param: customer
     * @return:
     */
    String queryModifyBusinessId(String salesOrg, String bu, String customer);

    /**
     * 将智能对账系统配置基础信息转换成sap接口结构
     *
     * @param: ruleBasisList
     * @param: busIdList
     * @return:
     */
    List<ItKpgz> convertSynRuleBasis(List<AcrcFormRuleBasis> ruleBasisList, List<String> busIdList, List<ItQzfs> itQzfs);

    /**
     * 按销售组织，事业部，客户，查询历史生效数据的业务单号
     * @param: list
     * @return:
     */
    List<String> queryBusIdByRuleKey(List<RuleBasisExcelDTO> list);

    /**
     * 按销售组织，事业部，客户，查询历史生效数据的业务单号,业务主键
     * @param: list
     * @return:
     */
    List<AcrcFormRuleBasis> queryRuleKey(List<AcrcFormRuleBasis> list);

    /**
     * 根据输入的客户代码或者客户描述，模糊查询对账开票规则中的客户信息
     *
     * @param filter 输入的客户代码或者客户描述
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * @author: zhanliangliang
     * @time: 2024/5/10 14:21
     */
    List<MasterData> getCustomer(String filter);

    /**
     * 根据输入的客户代码或者客户描述，模糊查询对账开票规则中的客户信息
     *
     * @param filter 输入的客户代码或者客户描述
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * @author: zhanliangliang
     * @time: 2024/5/10 14:21
     */
    List<MasterData> getCustomer(String grp, String system, String filter);

    /**
     * 查询对账开票规则中用到的系统
     *
     * @param
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * @author: zhanliangliang
     * @time: 2024/5/10 14:47
     */
    List<MasterData> getAllSystem();

    /**
     * 获取对账开票规则中的集团
     *
     * @param
     * @return: java.util.List<java.lang.String>
     * @author: zhanliangliang
     * @time: 2024/5/10 14:48
     */
    List<String> getAllGroup();

    /**
     * 按业务员域账号获取权限内的销售组织
     * @param: contactsEmpId
     * @return:
     */
    List<VkorgDTO> querySalesOrg(String contactsEmpId);

    /**
     * 查询直挂直对销售组织、事业部和客户
     *
     * @return boolean
     */
    List<OrgBuCustomerVO> getDirectOrgBuCustomerVO();
}
