package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.api.domain.CustomerDTO;
import com.ruoyi.system.api.domain.MdmCustomerArea;
import com.ruoyi.system.api.domain.MdmCustomerCompany;
import com.ruoyi.system.api.domain.MdmCustomerSales;

import java.util.List;
import java.util.Map;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.service
 * @ClassName: IAcrcRuleFormService
 * @Description: 智能对账系统配置操作接口
 * @Author: guofeng5
 * @CreateAt: 2023-12-29 10:59
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-29 10:59
 * @Comments: 智能对账系统配置的所有操作都在这个接口中声明，在接口的实现类中实现
 * @version: V1.0
 */
public interface IAcrcFormRuleService {

    /**
     * 按推送时间或账单时间，查询智能对账系统配置数据
     *
     * @param: searchType
     * @return:
     */
    @Deprecated
    List<AcrcRuleForm> queryAcrcRule(int searchType);

    /**
     * 按推送时间或账单时间，查询智能对账系统配置数据
     * 原来的searchType方法传入了searchType字段，但是没有用，我也不知道为什么，反正是坑！就另起一个方法
     *
     * @param searchType 类型
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcRuleForm>
     * @author: zhanliangliang
     * @time: 2025/3/22 14:41
     */
    List<AcrcRuleForm> queryAcrcRuleBySearcheType(int searchType);

    /**
     * @MethodName: queryAcrcRuleByTimeCategory
     * @Description: 按照时间类型查询结算规则
     * @Author: yangmingrui
     * @Date: 2026/1/29 14:45
     * @param: timeCategory
     * @param: byHour
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcRuleForm>
     */
    List<AcrcRuleForm> queryAcrcRuleByTimeCategory(int timeCategory, boolean byHour);

    /**
     * 按集团查询智能对账系统配置数据
     *
     * @param grpDesc 集团
     * @return List
     */
    List<AcrcRuleForm> queryAcrcRuleByGrpDesc(String grpDesc);

    /**
     * 按推送时间或账单时间，查询智能对账系统配置数据，通知对账流程使用
     *
     * @param searchType 类型
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcRuleForm>
     * @author: zhanliangliang
     * @time: 2025/7/1 11:18
     */
    List<AcrcRuleForm> queryAcrcRuleByForNofifyAcct(int searchType);

    /**
     * 按业务单号查询智能对账系统配置数据
     *
     * @param: businessId
     * @return:
     */
    AcrcRuleForm queryRuleFormById(String businessId);

    /**
     * 按业务单号和页面模式拼接统一配置嵌入页URL
     *
     * @param procType 业务单号，可为空；为空时仅允许 mode=create
     * @param mode 页面模式:create/edit/detail
     * @return 嵌入页URL
     */
    String getUnifiedRuleEmbeddedUrl(String procType, String mode, AcrcRuleForm ruleForm);

    /**
     * 按销售组织，事业部，客户加载智能对账系统配置数据
     *
     * @param: salesOrg
     * @param: bu
     * @param: customer
     * @return:
     */
    AcrcRuleForm queryRuleFormByBusKey(String salesOrg, String bu, String customer);

    /**
     * @MethodName: queryRuleCaList
     * @Description: 查询清账属性
     * @Author: yangmingrui
     * @Date: 2026/3/5 10:18
     * @param: salesOrg
     * @param: bu
     * @param: customer
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormRuleCa>
     *
     */
    List<AcrcFormRuleCa> queryRuleCaList(String salesOrg, String customer, String bu);

    /**
     * 初始化字典码数据
     *
     * @return:
     */
    AcrcDictData initDictData();

    /**
     * 保存智能对账系统配置数据
     *
     * @param oaNodeType oa节点类型
     * @param: ruleForm
     * @param: businessId
     * @param: startProcFlag
     * @return:
     */
    RuleResultMsg saveRuleForm(AcrcRuleForm ruleForm, String businessId, String operateType, String oaNodeType);

    /**
     * 按业务单号，更新客户名称，集团，系统，客户，开票类型，审批状态
     *
     * @param: ruleBasisList
     * @return:
     */
    void updateCustomerInfo(List<AcrcFormRuleBasis> ruleBasisList);

    /**
     * 按业务单号，更新智能对账系统配置，账单时间，推送时间审批状态
     *
     * @param: ruleBasisList
     * @param: ruleStatus
     * @return:
     */
    void updateAcrcRuleStatus(List<AcrcFormRuleBasis> ruleBasisList, String ruleStatus);

    /**
     * 检查智能对账系统配置数据是否符合业务规范
     *
     * @param oaNodeType oa节点类型
     * @param: ruleForm
     * @return:
     */
    RuleMsgDTO checkRuleForm(AcrcRuleForm ruleForm, String oaNodeType);

    /**
     * @param ruleBasis 规则基本数据
     * @return java.util.List<java.lang.String>
     * @Description 规则修改发起流程前校验
     * @Author xinpu
     * @Date 2024-07-17 13:18
     */
    List<String> checkModifyStartProcess(AcrcFormRuleBasis ruleBasis);

    List<String> checkModifyStartProcess(AcrcRuleForm ruleForm);

    RuleMsgDTO checkAddStartProcess(AcrcRuleForm ruleForm);


    /**
     * 检查智能对账系统配置数据是否符合业务规范
     *
     * @param: ruleForm
     * @return:
     */
    RuleMsgDTO checkModifyFoc(AcrcRuleForm ruleForm);

    /**
     * 按销售组织，事业部，客户，检查，是否包含对账中的对账批次数据
     *
     * @param: ruleForm
     * @return: 返回对账批次号
     */
    RuleMsgDTO checkBatchForm(AcrcRuleForm ruleForm);

    /**
     * 按业务单号删除智能对账系统配置数据
     *
     * @param: businessId
     * @return:
     */
    void deleteRuleFormById(List<String> busIdList);

    /**
     * 审批完成时，按业务单号更新智能对账系统配置数据状态为已完成，同步将数据推送至SAP
     *
     * @param: businessId
     */
    RuleResultMsg approveFinish(String businessId);

    /**
     * 按集团查询参数的智能对账系统配置数据
     *
     * @param: filter
     * @return:
     */
    List<AcrcFormRuleBasisDTO> queryReferRuleData(Map<String, MultiVauleFilterVo> filters);

    /**
     * 按业务单号查询参数的智能对账系统配置明细数据
     *
     * @param: businessId
     * @return:
     */
    AcrcRuleFormDTO queryReferRuleDetailData(String businessId);

    /**
     * 按销售组织，事业部，客户，加载业务员
     *
     * @param: salesOrg
     * @param: bu
     * @param: customer
     * @return:
     */
    List<AcrcFormRuleContactsDTO> querySalesMan(String salesOrg, String bu, String customer);

    /**
     * 按公司代码加载HR组织下的业务员信息
     *
     * @param: bukrs
     * @param: emplInfo
     * @return:
     */
    List<EmplInfoDTO> queryEmplInfo(String bukrs, String emplInfo);

    /**
     * 整合Excel导入的智能对账系统配置数据
     *
     * @param: basisList
     * @param: contactsList
     * @param: invoiceList
     * @param: caList
     * @return:
     */
    List<AcrcRuleForm> integrationRuleForm(List<RuleBasisExcelDTO> basisList,
                                           List<RuleContactsExcelDTO> contactsList,
                                           List<RuleInvoiceExcelDTO> invoiceList,
                                           List<RuleCaExcelDTO> caList);


    /**
     * 通过销售组织，客户，加载客户的信贷范围，客户属性数据
     *
     * @param: salesOrg
     * @param: customer
     * @return:
     */
    List<CustomerKkberDTO> queryCustomerKkber(String salesOrg, String customer, String bu);

    /**
     * 按公司代码，销售组织，事业部，加载客户
     *
     * @param: bukrx
     * @param: salesOrg
     * @param: bu
     * @return:
     */
    List<CustomerDTO> queryCustomerInfo(String bukrs, String salesOrg, String bu);

    /**
     * 按公司代码，销售组织，事业部，加载客户
     *
     * @param: bukrx
     * @param: salesOrg
     * @param: bu
     * @return:
     */
    List<CustomerDTO> getCustomerInfo(String bukrs, String salesOrg, String bu);

    /***
     * @MethodName: convertExportData
     * @Description: 将表单转换成需要导入的样式
     * @Author: guofeng5
     * @Date: 2024/1/11 17:56
     * @param: ruleForm
     * @return: java.util.Map
     */
    Map convertExportData(AcrcRuleForm ruleForm);

    /**
     * 按销售组织，客户，信贷范围，查询信贷范围与清账方式的对应关系
     *
     * @param: vkorg
     * @param: kunnr
     * @param: kkberList
     * @return:
     */
    Map<String, AcrcFormRuleCa> queryInfoSource(String vkorg, String kunnr, List<String> kkberList);

    /**
     * 智能对账系统配置的流程中申请人等信息信息赋值
     *
     * @param: username 申请人
     * @param: ruleBasis
     */
    AcrcFormRuleBasis setApplicantInfo(String username, AcrcFormRuleBasis ruleBasis);

    /**
     * 将公司代码信息转换成智能对账系统配置
     *
     * @param: kunnr 客户号
     * @param: name 客户名称
     * @param: konzs 集团
     * @param: companies
     * @return:
     */
    Map<String, Map<String, AcrcFormRuleBasis>> convertCustomerBukrsInfo(String kunnr, String name, String konzs, List<MdmCustomerCompany> companies);

    /**
     * 将客户公司代码与信贷范围数据转换成公司代码，产品线，事业部映射关系
     * Map结构Map<公司代码, Map<产品线, 事业部>>
     *
     * @param: customerAreasList
     * @return:
     */
    Map<String, Map<String, String>> convertBukrSpartBuMap(List<MdmCustomerArea> customerAreasList);

    /**
     * 将销售数据、公司数据，信贷范围数据，整合成智能对账系统配置数据
     *
     * @param: customerSalesList
     * @return:
     */
    List<AcrcFormRuleBasis> convertCustomerSalesInfo(List<MdmCustomerSales> customerSalesList,
                                                     Map<String, Map<String, AcrcFormRuleBasis>> bukrsMap, Map<String, Map<String, String>> bukrsByBuMap, String kunnr);

    /**
     * 按客户号查询智能对账系统配置数据
     *
     * @param: customerList
     * @return:
     */
    List<AcrcFormRuleBasis> queryExistAcrcRule(List<String> customerList);

    /**
     * 按业务单号加载修改日志
     *
     * @param: businessId
     * @return:
     */
    List<AcrcFormRuleModifyLog> queryModifyLog(String businessId);

    /**
     * 拼接智能对账系统配置key
     *
     * @param: salesOrg
     * @param: bu
     * @param: customer
     * @return:
     */
    String genRuleKey(String salesOrg, String bu, String customer);

    /**
     * 同步智能对账系统配置信息到SAP
     *
     * @param: busIdList
     */
    List<ReturnMsg> synRuleToSap(List<String> busIdList);

    /**
     * @MethodName: syncRuleToPyt
     * @Description: 同步智能对账系统配置信息到票易通
     * @Author: yangmingrui
     * @Date: 2026/4/13 13:17
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.rfc.ReturnMsg>
     */
    List<ReturnMsg> syncRuleToPyt(String businessId);

    /**
     * @MethodName: syncRuleStatusToPyt
     * @Description: 同步智能对账系统配置状态到票易通
     * @Author: Cursor
     * @Date: 2026/4/13
     * @param businessId 业务单号
     * @param status 目标状态，1-启用，0-停用
     * @return: java.util.List<cn.wilmar.acrc.domain.rfc.ReturnMsg>
     */
    List<ReturnMsg> syncRuleStatusToPyt(String businessId, Integer status);

    /**
     * @MethodName: syncRuleStatusToPytByBatch
     * @Description: 批量同步智能对账系统配置状态到票易通
     * @Author: Cursor
     * @Date: 2026/4/13
     * @param pytRuleIdList 票易通规则ID列表
     * @param status 目标状态，1-启用，0-停用
     * @return: java.util.List<cn.wilmar.acrc.domain.rfc.ReturnMsg>
     */
    List<ReturnMsg> syncRuleStatusToPytByBatch(List<String> pytRuleIdList, Integer status);

    /**
     * 按销售组织，事业部，获取智能对账系统配置中的客户信息
     *
     * @param: salesOrg
     * @param: bu
     * @return: 返回客户代码，客户名称
     */
    List<MasterData> queryRuleCustomer(String salesOrg, String bu);

    /**
     * 按销售组织返回所有智能对账系统配置基础信息
     *
     * @param: salesOrgList
     * @return:
     */
    List<AcrcFormRuleBasis> queryRuleBasis(List<String> salesOrgList);

    /**
     * 将智能对账系统配置表单转换成公共表
     *
     * @param: ruleForm
     * @return:
     */
    CommCcpHead convertCommCcpHead(AcrcFormRuleBasis ruleForm);

    /**
     * 1、按导入的销售组织，事业部，客户，冻结客户结算规则配置数据
     * 2、同步修改推送时间，账单时间的冻结状态
     * 3、将冻结状态修改到SAP
     *
     * @param: ruleBasisList
     * @return:
     */
    boolean batchFreeze(List<RuleBasisExcelDTO> ruleBasisList);

    /**
     * @param businessId 参考的业务单号
     * @param upCaData   智能对账客户清账方式变更数据，仅更改：av_credit-账期控制类型，cam-清账方式和infor_sources-回款明细信息来源
     * @return R
     * @Description 参考业务单号发起新流程
     * @Author xinpu
     * @Date 2024-06-27 17:03
     */
    R referenceStartProcess(String businessId, List<RuleAvCreditDto> upCaData);

    /**
     * @param basisList    基础信息
     * @param contactsList 联系人信息
     * @param invoiceList  发票信息
     * @param caList       清账方式
     * @param errorMsgList 错误信息清单
     * @Description 导入智能对账系统配置数据
     * @Author xinpu
     * @Date 2024-07-24 10:44
     */
    void handleImportRuleData(List<RuleBasisExcelDTO> basisList,
                              List<RuleContactsExcelDTO> contactsList,
                              List<RuleInvoiceExcelDTO> invoiceList,
                              List<RuleCaExcelDTO> caList,
                              List<String> errorMsgList);

    List<AcrcFormRuleBasis> searchReportBasisData(Map<String, MultiVauleFilterVo> filter);

    /**
     * @param tableBasisData 分页查询到的基本数据
     * @param filter         查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportFormVo>
     * @Description 根据过滤条件查询对账规则报表数据
     * @Author xinpu
     * @Date 2024-08-02 8:54
     */
    TableDataInfo<RuleReportFormDto> handleReportAllData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter);

    /**
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportContactVo>
     * @Description 根据过滤条件查询：联系人信息
     * @Author xinpu
     * @Date 2024-08-05 16:26
     */
    TableDataInfo<RuleReportFormDto> handleReportContactsData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter);

    /**
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportAccountVo>
     * @Description 根据过滤条件查询：对账信息
     * @Author xinpu
     * @Date 2024-08-05 16:26
     */
    TableDataInfo<RuleReportFormDto> handleReportAccountData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter);

    /**
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportInvoiceVo>
     * @Description 根据过滤条件查询：开票信息
     * @Author xinpu
     * @Date 2024-08-05 16:27
     */
    TableDataInfo<RuleReportFormDto> handleReportInvoiceData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter);

    /**
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportCaVo>
     * @Description 根据过滤条件查询：清账信息
     * @Author xinpu
     * @Date 2024-08-05 16:27
     */
    TableDataInfo<RuleReportFormDto> handleReportCaData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter);

    /**
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportFormVo>
     * @Description 根据过滤条件导出客户结算规则报表
     * @Author xinpu
     * @Date 2024-08-06 19:01
     */
    Map exportRuleReportData(Map<String, MultiVauleFilterVo> filter);

    /**
     * @MethodName: exportRuleReportDataByCode
     * @Description: 按照代码格式导出截胡结算规则报表
     * @Author: yangmingrui
     * @Date: 2025/3/16 17:08
     * @param: filter
     * @return: java.util.Map
     */
    Map exportRuleReportDataByCode(Map<String, MultiVauleFilterVo> filter);


    /**
     * @param businessIdList 业务ID清单
     * @return boolean
     * @Description 根据业务ID清单标记删除客户结算规则，并推送SAP
     * @Author xinpu
     * @Date 2024-08-06 19:01
     */
    List<ReturnMsg> markDeletionAndSendToSap(List<String> businessIdList);

    /**
     * 取消标记删除修改本地状态
     *
     * @param businessIdList 业务清单号
     * @return  返回推送sap结果
     */
    List<ReturnMsg> cancelMarkDeletionAndSendToSap(List<String> businessIdList);

    /**
     * @MethodName: querySaleEmployeeInfo
     * @Description: 加载业务员信息
     * @Author: yangmingrui
     * @Date: 2025/5/15 16:07
     * @param: emplInfo
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.EmplInfoDTO>
     */
    List<EmplInfoDTO> querySaleEmployeeInfo(String emplInfo);

    /**
     * 批量按销售组织，客户获取销售办事处
     *
     * @param customerSaleDeptDTO 销售组织，客户
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.CustomerSaleDeptDTO>
     * @author: zhanliangliang
     * @time: 2025/8/29 17:24
     */
    List<CustomerSaleDeptDTO> querySaleDepartment(List<CustomerSaleDeptDTO> customerSaleDeptDTO);

    /**
     * @MethodName: autoCcp2InvoicedMarketData
     * @Description: 自动询证
     * @Author: fanbinbingv
     * @Date: 2025/9/24 10:20
     * @param: salesOrg 公司
     * @param: bu 事业部
     * @param customer  客户
     * @param: isCashSale 是否现销
     */
    void autoCcp2InvoicedMarketData(String salesOrg, String bu, String customer);

    /**
     * @Description 校验客户是否冻结
     * @param ruleForm 规则数据
     */
    void checkCustomerFreeze(AcrcRuleForm ruleForm);
    
    /**
     * @Description 查询销有效的开票规则中的售组织和系统关系Map
     * @return 售组织Map，key：销售组织编码， value：系统清单
     */
    Map<String, List<String>> getSaleOrgSysMap();

    /**
     * @Description 校验规则数据基本信息
     * @return 校验结果
     */
    RuleMsgDTO checkRuleFormBasicInfo();

    /**
     * @Description 校验FSSC审批数据
     * @param businessId 业务ID
     */
    void checkFsscApproveData(String businessId);
}
