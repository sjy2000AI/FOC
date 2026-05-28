package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.constant.RuleFieldConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.Ccp2InvoicedMarketVo;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcFormSettlementDataService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICcp2Service;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.SysFile;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.annotation.FormPermissionCheck;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.CustomerDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * @author guof
 * @version 1.0
 * @description: 客户结算规则配置
 * @date 2023年12月26日09:59:27
 */
@RestController
@RequestMapping("/acrcRule")
@Slf4j
@Api(tags = "客户结算规则配置")
public class AcrcRuleController extends BaseController {
    private final IAcrcFormRuleService ruleService;
    private final IAcrcFormSettlementDataService settlementDataService;
    private final IAcrcMdmService acrcMdmService;
    private final ICcp2Service ccp2Service;
    private final RemoteFileService remoteFileService;
    private final RedisService redisService;

    @Autowired
    public AcrcRuleController(IAcrcFormRuleService ruleService,
                              IAcrcFormSettlementDataService settlementDataService,
                              IAcrcMdmService acrcMdmService,
                              ICcp2Service ccp2Service,
                              RemoteFileService remoteFileService,
                              RedisService redisService) {
        this.ruleService = ruleService;
        this.settlementDataService = settlementDataService;
        this.acrcMdmService = acrcMdmService;
        this.ccp2Service = ccp2Service;
        this.remoteFileService = remoteFileService;
        this.redisService = redisService;
    }


    /**
     * @MethodName: queryAcrcRule
     * @Description: 按当前时间查询智能系统系统配置信息
     * @Author: guofeng5
     * @Date: 2023/12/27 17:49
     * @param: searchType
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "按当前时间查询客户结算规则配置信息", notes = "按账单时间或推送时间，查询需要对账客户的结算规则配置信息", httpMethod = "GET")
    @GetMapping("/acrcRule/{searchType}")
    public R<List<AcrcRuleForm>> acrcRule(@PathVariable("searchType") int searchType) {
        return R.ok(ruleService.queryAcrcRule(searchType));
    }

    /**
     * @MethodName: queryRuleFormById
     * @Description: 按业务单号查询智能系统系统配置信息
     * @Author: guofeng5
     * @Date: 2023/12/27 17:48
     * @param: businessId
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */

    @ApiOperation(value = "按业务单号查询客户结算规则配置信息", notes = "按业务单号查询客户结算规则配置信息", httpMethod = "GET")
    @FormPermissionCheck
    @GetMapping("/id/{businessId}")
    public R<AcrcRuleForm> id(@ApiParam(name = "businessId", value = "业务单号", required = true)
                              @PathVariable(value = "businessId") String businessId) {
        return R.ok(ruleService.queryRuleFormById(businessId));
    }

    @ApiOperation(value = "获取票易通嵌入页URL", notes = "获取票易通嵌入页URL", httpMethod = "POST")
    @Log(title = "获取票易通嵌入页URL", businessType = BusinessType.OTHER)
    @PostMapping("/pyt/url/{procType}/{mode}")
    public R<String> getUnifiedRuleEmbeddedUrl(@ApiParam(name = "procType", value = "流程", required = true)
                                               @PathVariable String procType,
                                               @ApiParam(name = "mode", value = "页面模式:create/edit/detail", required = true)
                                               @PathVariable String mode,
                                               @ApiParam(name = "ruleForm", value = "表单数据", required = true)
                                                   @RequestBody AcrcRuleForm ruleForm) {
        return R.ok(ruleService.getUnifiedRuleEmbeddedUrl(procType, mode, ruleForm));
    }

    /**
     * @MethodName: process
     * @Description: 智能对账系统配置提交流程
     * @Author: guofeng5
     * @Date: 2023/12/29 11:12
     * @param: ruleForm
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
    @ApiOperation(value = "客户结算规则配置验证数据", notes = "验证数据，验证通过后保存，验证失败返回异常消息", httpMethod = "POST")
    @PostMapping("/process/{oaNodeType}")
    @Log(title = "智能对账系统配置提交流程", businessType = BusinessType.INSERT)
    public R<RuleMsgDTO> process(@ApiParam(name = "ruleForm", value = "表单数据", required = true)
                                 @RequestBody @Validated AcrcRuleForm ruleForm,
                                 @ApiParam(name = "oaNodeType", value = "OA节点类型", required = true)
                                 @PathVariable String oaNodeType) {
        boolean checked = false;
        String businessId = ruleForm.getBusinessId();
        String businessType = ruleForm.getBusinessType();
        List<String> emailList = ruleForm.getEmailList();
        if (CollUtil.isNotEmpty(emailList)) {
            ruleForm.setEmail(String.join(AcrcRuleConstant.SEMICOLON, emailList));
        }
        // #6308校验客户是否：冻结，该客户已被标记冻结，请在MDG客户主数据中解冻后再维护规则
        ruleService.checkCustomerFreeze(ruleForm);
        if (AcrcRuleConstant.BUS_TYPE_MODIFY.equals(businessType)) {
            // 业务类型=修改，获取流程状态
            String procStatus = acrcMdmService.queryProcStatus(businessId);
            // 驳回状态改为：OA节点类型校验-#325 20250114
            if (ProcessConstants.Status.APPL.getState().equals(procStatus) || OaNodeType.CREATE.getCode().equals(oaNodeType)) {
                // 校验：是否有审批中的单据
//                AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
//                BeanUtils.copyBeanProp(ruleBasis, ruleForm);
//                List<String> modifyStartProcess = ruleService.checkModifyStartProcess(ruleBasis);
                List<String> modifyStartProcess = ruleService.checkModifyStartProcess(ruleForm);
                if (CollUtil.isNotEmpty(modifyStartProcess)) {
                    return R.fail(modifyStartProcess.toString());
                }
                // 业务提交节点：业务节点提交时不校验数据，
                checked = true;
            } else if (ProcessConstants.Status.IN_PROCESS.getState().equals(procStatus) && ruleForm.isFocNode()) {
                // 检查是否有对账中的对账批次数据,先给出弹窗消息，如果用户点确认则继续校验
                RuleMsgDTO ruleMsg = ruleService.checkBatchForm(ruleForm);
                if (AcrcRuleConstant.EXIST_BATCH.equals(ruleMsg.getRuleCode())) {
                    return R.ok(ruleMsg);
                }

                // 共享审批节点
                RuleMsgDTO checkedModifyFoc = ruleService.checkModifyFoc(ruleForm);
                String ruleCode = checkedModifyFoc.getRuleCode();
                if (AcrcRuleConstant.RULE_CODE_RE_GET_DATA.equals(ruleCode)) {
                    return R.ok(checkedModifyFoc);
                }
                if (Constants.FAIL.toString().equals(ruleCode)) {
                    return R.fail(checkedModifyFoc.getRuleMsg());
                }

                checked = true;
            }
        } else {
            // 正常校验
//            RuleMsgDTO checkRuleForm = ruleService.checkRuleForm(ruleForm, oaNodeType);
//            String ruleCode = checkRuleForm.getRuleCode();
//            if (AcrcRuleConstant.RULE_CODE_RE_GET_DATA.equals(ruleCode)) {
//                // 重新加载数据
//                return R.ok(checkRuleForm);
//            }
            RuleMsgDTO checkRuleForm = ruleService.checkAddStartProcess(ruleForm);
            String ruleCode = checkRuleForm.getRuleCode();
            if (Constants.FAIL.toString().equals(ruleCode)) {
                // 校验失败
                return R.fail(checkRuleForm.getRuleMsg());
            }
            checked = true;
        }

        if (checked) {
            RuleMsgDTO ruleMsg = new RuleMsgDTO();
            if (Validator.isEmpty(businessId)) {
                businessId = acrcMdmService.genBusinessId(ruleForm.getBukrs(), AcrcRuleConstant.PROC_TYPE);
            }
            RuleResultMsg returnMsg = ruleService.saveRuleForm(ruleForm, businessId, AcrcRuleConstant.RULE_START_PROC, oaNodeType);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                ruleMsg.setBusinessId(businessId);
                return R.ok(ruleMsg, returnMsg.getEmMsg());
            } else {
                return R.fail(returnMsg.getEmMsg());
            }
        }
        return R.fail(null, "智能对账系统配置验证数据失败！");
    }

    /**
     * @Description: 保存智能对账系统配置信息
     * @Author: guofeng5
     * @Date: 2024/1/2 15:40
     * @param: ruleForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "保存客户结算规则配置信息", notes = "保存数据，不验证", httpMethod = "POST")
    @PostMapping
    @Log(title = "保存智能对账系统配置信息", businessType = BusinessType.INSERT)
    public R<RuleMsgDTO> create(@ApiParam(name = "ruleForm", value = "表单数据", required = true)
                                @RequestBody AcrcRuleForm ruleForm) {
        String businessId = ruleForm.getBusinessId();
        if (Validator.isEmpty(businessId)) {
            businessId = acrcMdmService.genBusinessId(ruleForm.getBukrs(), AcrcRuleConstant.PROC_TYPE);
        }
        try {
            RuleResultMsg returnMsg = ruleService.saveRuleForm(ruleForm, businessId, AcrcRuleConstant.RULE_SAVE_PROC, OaNodeType.CREATE.getCode());
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                RuleMsgDTO ruleMsg = new RuleMsgDTO();
                ruleMsg.setBusinessId(businessId);
                return R.ok(ruleMsg, returnMsg.getEmMsg());
            } else {
                return R.fail(returnMsg.getEmMsg());
            }
        } catch (Exception e) {
            log.error("保存智能对账系统配置失败：" + e.getMessage());
            return R.fail(null, MessageUtil.getMessage(StacConstant.SAVE_FAILED, e.getMessage()));
        }
    }

    /**
     * deleteRuleFormById
     *
     * @author: guofeng5
     * @date 2024/1/12 17:21
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "按业务单号删除客户结算规则配置信息", notes = "按业务单号删除智能对账系统配置信息", httpMethod = "DELETE")
    @DeleteMapping("/{businessId}")
    @Log(title = "按业务单号删除智能对账系统配置信息", businessType = BusinessType.DELETE)
    public R<Boolean> delete(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @NotBlank(message = "{businessId}{canNotEmpty}")
                             @PathVariable(value = "businessId") String businessId) {
        try {
            List<String> busIdList = new ArrayList<>();
            busIdList.add(businessId);
            ruleService.deleteRuleFormById(busIdList);
            return R.ok(null, MessageUtil.getMessage(StacConstant.DELETE_SUCCESS));
        } catch (Exception e) {
            return R.fail(MessageUtil.getMessage(StacConstant.DELETE_FAILED, e.getMessage()));
        }
    }

    @ApiOperation(value = "审批完成时", notes = "审批完成时，按业务单号更新智能对账系统配置数据状态为已完成，同步将数据推送至SAP", httpMethod = "GET")
    @GetMapping("/approveFinish/{businessId}")
    @Log(title = "更新规则状态并推送SAP", businessType = BusinessType.UPDATE)
    public R<String> approveFinish(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                   @NotBlank(message = "{businessId}{canNotEmpty}")
                                   @PathVariable(value = "businessId") String businessId) {
        try {
            RuleResultMsg msg = ruleService.approveFinish(businessId);
            if (msg.getEmType().equals(StacConstant.COMM_RESULT_E)) {
                return R.fail(msg.getEmMsg());
            }
            return R.ok(null, MessageUtil.getMessage(StacConstant.UPDATE_SUCCESS));
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation(value = "按销售组织，客户获取信贷范围", notes = "按销售组织，客户获取信贷范围", httpMethod = "GET")
    @GetMapping("/kkber")
    public R<List<CustomerKkberDTO>> kkber(@ApiParam(name = "salesOrg", value = "销售组织", required = true)
                                           @RequestParam("salesOrg") @NotBlank(message = "{salesOrg}{canNotEmpty}") String salesOrg,
                                           @ApiParam(name = "customer", value = "客户", required = true)
                                           @RequestParam("customer") @NotBlank(message = "{customer}{canNotEmpty}") String customer,
                                           @ApiParam(name = "bu", value = "事业部", required = true)
                                           @RequestParam("bu") @NotBlank(message = "{bu}{canNotEmpty}") String bu) {
        return R.ok(ruleService.queryCustomerKkber(salesOrg, customer, bu));
    }

    @ApiOperation(value = "按销售组织，客户和事业部获取销售办事处", httpMethod = "GET")
    @GetMapping("/saleDept")
    public R<CustomerSaleDeptDTO> getCustomerSaleDept(@ApiParam(name = "salesOrg", value = "销售组织", required = true)
                                                      @RequestParam("salesOrg") @NotBlank(message = "{salesOrg}{canNotEmpty}") String salesOrg,
                                                      @ApiParam(name = "customer", value = "客户", required = true)
                                                      @RequestParam("customer") @NotBlank(message = "{customer}{canNotEmpty}") String customer,
                                                      @ApiParam(name = "bu", value = "事业部", required = true)
                                                      @RequestParam("bu") @NotBlank(message = "{bu}{canNotEmpty}") String bu) {
        CustomerSaleDeptDTO customerSaleDeptDTO = new CustomerSaleDeptDTO();
        customerSaleDeptDTO.setSalesOrg(salesOrg);
        customerSaleDeptDTO.setCustomer(customer);
        customerSaleDeptDTO.setBu(bu);
        List<CustomerSaleDeptDTO> salesDeptList = ruleService.querySaleDepartment(List.of(customerSaleDeptDTO));
        return R.ok(CollUtil.isNotEmpty(salesDeptList) ? salesDeptList.getFirst() : new CustomerSaleDeptDTO());
    }

    @ApiOperation(value = "SAP提单转通威的结算单号", notes = "SAP提单转通威的结算单号", httpMethod = "POST")
    @PostMapping("/vbelnToDjbh")
    public R<List<SapVbeln>> vbelnToDjbh(@RequestBody
                                         @ApiParam(name = "vbelnList", value = "SAP提单数据", required = true)
                                         ValidateList<SapVbeln> vbelnList) {
        return R.ok(settlementDataService.vbelnToDjbh(vbelnList));
    }

    @ApiOperation(value = "按集团获取参照信息", notes = "维护智能对账系统配置时，按集团获取参照信息", httpMethod = "POST")
    @PostMapping("/referRuleData")
    public R<TableDataInfo<AcrcFormRuleBasisDTO>> referRuleData(
            @ApiParam(name = "filter", value = "查询条件", required = true)
            @RequestBody Map<String, MultiVauleFilterVo> filters) {
        MultiVauleFilterVo groupDescFilter = filters.get(RuleFieldConstant.GRPDESC);
        if (ObjectUtil.isEmpty(groupDescFilter) || CollUtil.isEmpty(groupDescFilter.getFilterValues())) {
            return R.fail(MessageUtil.getMessage(AcrcRuleConstant.REFER_RULE_DATA_SEARCH));
        }
        return R.ok(getDataTable(ruleService.queryReferRuleData(filters)));
    }


    @ApiOperation(value = "按业务单号获取参照明细信息", notes = "维护智能对账系统配置时，按业务单号获取参照数据明细信息", httpMethod = "GET")
    @GetMapping("/referDetailData/{businessId}")
    public R<AcrcRuleFormDTO> referDetailData(
            @ApiParam(name = "businessId", value = "业务单号", required = true)
            @NotBlank(message = "{businessId}{canNotEmpty}")
            @PathVariable(value = "businessId") String businessId) {
        return R.ok(ruleService.queryReferRuleDetailData(businessId));
    }

    @ApiOperation(value = "按销售组织，事业部，客户加载智能对账系统配置数据", notes = "按销售组织，事业部，客户加载智能对账系统配置数据", httpMethod = "GET")
    @Log(title = "按主键查询结算规则", businessType = BusinessType.OTHER)
    @GetMapping("/acrcRuleByKey")
    public R<AcrcRuleForm> acrcRuleByKey(
            @ApiParam(name = "salesOrg", value = "销售组织", required = true)
            @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam("salesOrg") String salesOrg,
            @ApiParam(name = "bu", value = "事业部", required = true)
            @NotBlank(message = "{bu}{canNotEmpty}") @RequestParam("bu") String bu,
            @ApiParam(name = "customer", value = "客户", required = true)
            @NotBlank(message = "{customer}{canNotEmpty}") @RequestParam("customer") String customer) {
        return R.ok(ruleService.queryRuleFormByBusKey(salesOrg, bu, customer));
    }


    @ApiOperation(value = "智能对账系统配置修改日志", notes = "智能对账系统配置修改日志", httpMethod = "GET")
    @GetMapping("/modifyLog/{businessId}")
    public R<AcrcRuleModifyLogDTO> modifyLog(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                             @NotBlank(message = "{businessId}{canNotEmpty}")
                                             @PathVariable(value = "businessId") String businessId) {
        startPage();
        AcrcRuleModifyLogDTO dto = new AcrcRuleModifyLogDTO();
        List<AcrcFormRuleModifyLog> list = ruleService.queryModifyLog(businessId);
        dto.setList(getDataTable(list));
        if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
            dto.setApplicant(list.getFirst().getCreateBy());
        }
        return R.ok(dto);
    }

    @ApiOperation(value = "按销售组织，事业部，客户，加载业务员", notes = "按销售组织，事业部，客户，加载业务员", httpMethod = "GET")
    @GetMapping("/salesMan")
    public R<List<AcrcFormRuleContactsDTO>> salesMan(
            @ApiParam(name = "salesOrg", value = "销售组织", required = true)
            @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam("salesOrg") String salesOrg,
            @ApiParam(name = "bu", value = "事业部", required = true)
            @RequestParam("bu") String bu,
            @ApiParam(name = "customer", value = "客户", required = true)
            @NotBlank(message = "{customer}{canNotEmpty}") @RequestParam("customer") String customer) {
        return R.ok(ruleService.querySalesMan(salesOrg, bu, customer));
    }

    /**
     * 按公司代码加载HR组织下的业务员信息
     *
     * @return EmplInfoDTO
     * @param: bukrs
     * @param: epmInf
     */
    @ApiOperation(value = "按公司代码加载智能对账系统配置业务员,可按员工编号或员工编号模糊查询", notes = "按公司代码加载智能对账系统配置业务员", httpMethod = "GET")
    @GetMapping("/emplInfo")
    public R<List<EmplInfoDTO>> emplInfo(@ApiParam(name = "bukrs", value = "公司代码", required = false)
                                         @RequestParam("bukrs") String bukrs,
                                         @ApiParam(name = "epmInf", value = "员工编号或员工编号")
                                         @RequestParam("epmInf") String epmInf) {
        return R.ok(ruleService.querySaleEmployeeInfo(epmInf));
    }

    @ApiOperation(value = "按公司代码、销售组织、事业部加载客户", notes = "按公司代码、销售组织、事业部加载客户", httpMethod = "GET")
    @GetMapping("/customerInfo")
    public R<List<CustomerDTO>> customerInfo(@ApiParam(name = "bukrs", value = "公司代码", required = true)
                                             @NotBlank(message = "{bukrs}{canNotEmpty}") @RequestParam("bukrs") String bukrs,
                                             @ApiParam(name = "salesOrg", value = "销售组织", required = true)
                                             @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam("salesOrg") String salesOrg,
                                             @ApiParam(name = "bu", value = "事业部", required = true)
                                             @NotBlank(message = "{bu}{canNotEmpty}") @RequestParam("bu") String bu) {
        return R.ok(ruleService.queryCustomerInfo(bukrs, salesOrg, bu));
    }

    /**
     * @MethodName: importExcel
     * @Description: 导入期初数据
     * @Author: guofeng5
     * @Date: 2024/1/4 8:58
     * @param: multipartFile
     */
    @ApiOperation(value = "导入期初数据", notes = "导入期初数据", httpMethod = "POST")
    @PostMapping("/importData")
    @Log(title = "导入客户结算规则", businessType = BusinessType.INSERT)
    public R importExcel(@ApiParam(name = "file", value = "上传的excel文件", required = true) @RequestParam("file") MultipartFile file) {
        int titleNum = 1;
        try {
            //获取基础数据信息，前2行为说明行，不做业务数据处理
            ExcelUtil<RuleBasisExcelDTO> baseExcelUtil = new ExcelUtil<>(RuleBasisExcelDTO.class);
            List<RuleBasisExcelDTO> ruleBasisList = baseExcelUtil.importExcel("对账", file.getInputStream(), titleNum);
            if (CollUtil.isEmpty(ruleBasisList) || CollUtil.size(ruleBasisList) <= 3) {
                //"导入数据异常：基本信息不能为空"
                return R.fail(MessageUtil.getMessage(null,
                        AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON,
                        AcrcRuleConstant.BASIS_INFO,
                        AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            // 从待处理：对账数据清单中移除前3行的说明行
            ruleBasisList.removeFirst();
            ruleBasisList.removeFirst();
            ruleBasisList.removeFirst();
            //判断是否为批量冻结，如果是批量冻结不再执行非必填项校验，销售组织，事业部，客户，状态必填即可
            //#244 取消批量冻结功能 2025-1-9 13:34:29-ymr
//            if (ruleBasisList.stream().anyMatch(item -> AcrcRuleConstant.RULE_STATUS_D.equalsIgnoreCase(item.getRuleStatus()))) {
//                ruleService.batchFreeze(ruleBasisList);
//                return R.ok(null, MessageUtil.getMessage(AcrcRuleConstant.IMPORT_RULE_SUCCESS));
//            }

            //获取联系人信息，第1行为说明行，不做业务数据处理
            ExcelUtil<RuleContactsExcelDTO> contactsExcelUtil = new ExcelUtil<>(RuleContactsExcelDTO.class);
            List<RuleContactsExcelDTO> contactsList = contactsExcelUtil.importExcel("联系人信息", file.getInputStream(), titleNum);
            if (CollUtil.isEmpty(contactsList) || CollUtil.size(contactsList) <= 2) {
                //导入数据异常：获取联系人信息不能为空
                return R.fail(MessageUtil.getMessage(null,
                        AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON,
                        AcrcRuleConstant.CONTACTS_INFO,
                        AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            // 从待处理：联系人信息中移除前3行的说明行
            contactsList.remove(contactsList.getFirst());
            contactsList.remove(contactsList.getFirst());

            //开票规则，前2行为说明行，不做业务数据处理
            ExcelUtil<RuleInvoiceExcelDTO> invoiceExcelUtil = new ExcelUtil<>(RuleInvoiceExcelDTO.class);
            List<RuleInvoiceExcelDTO> invoiceList = invoiceExcelUtil.importExcel("开票", file.getInputStream(), titleNum);
            if (CollUtil.isEmpty(invoiceList) || CollUtil.size(invoiceList) <= 3) {
                //"导入数据异常：开票规则不能为空"
                return R.fail(MessageUtil.getMessage(null,
                        AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON,
                        AcrcRuleConstant.INVOICE_RULE_INFO,
                        AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            // 从待处理：开票规则清单中移除前3行的说明行
            invoiceList.removeFirst();
            invoiceList.removeFirst();
            invoiceList.removeFirst();

            //清账信息，前2行为说明行，不做业务数据处理
            ExcelUtil<RuleCaExcelDTO> caExcelUtil = new ExcelUtil<>(RuleCaExcelDTO.class);
            List<RuleCaExcelDTO> caList = caExcelUtil.importExcel("清账", file.getInputStream(), titleNum);
            if (CollUtil.isEmpty(caList) || CollUtil.size(caList) <= 3) {
                //"导入数据异常：开票规则不能为空"
                return R.fail(MessageUtil.getMessage(null,
                        AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON,
                        AcrcRuleConstant.CAM_INFO,
                        AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            // 从待处理：清账信息清单中移除前3行的说明行
            caList.removeFirst();
            caList.removeFirst();
            caList.removeFirst();

            List<String> errorMsgList = new ArrayList<>();
            ruleService.handleImportRuleData(ruleBasisList, contactsList, invoiceList, caList, errorMsgList);
            if (CollUtil.isNotEmpty(errorMsgList)) {
                return R.fail(String.join(AcrcRuleConstant.SEMICOLON_CN, errorMsgList));
            }
        } catch (Exception e) {
            log.error("导入期初数据异常：" + e.getMessage());
            return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, e.getMessage()));
        }
        return R.ok(null, MessageUtil.getMessage(AcrcRuleConstant.IMPORT_RULE_SUCCESS));
    }

    @ApiOperation(value = "导出数据", notes = "导出数据", httpMethod = "POST")
    @PostMapping("/export")
    public void export(HttpServletResponse response,
                       @ApiParam(name = "businessId", value = "业务单号", required = true)
                       @RequestParam("businessId")
                       @NotBlank(message = "{businessid}{canNotEmpty}")
                       String businessId) {
        AcrcRuleForm ruleForm = ruleService.queryRuleFormById(businessId);
        ExcelUtil<RuleBasisExcelDTO> util = new ExcelUtil<>(RuleBasisExcelDTO.class);
        if (ObjectUtil.isEmpty(ruleForm) || StringUtils.isEmpty(ruleForm.getCustomer())) {
            RuleBasisExcelDTO dto = new RuleBasisExcelDTO();
            dto.setSalesOrg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.NOT_FOUND));
            List<RuleBasisExcelDTO> list = new ArrayList<>();
            list.add(dto);
            util.exportExcel(response, list, AcrcRuleConstant.EXPORT_EXCEL_SHEET_NAME);
            return;
        }
        Map<String, List<RuleBasisExcelDTO>> map = ruleService.convertExportData(ruleForm);
        Map<String, Class> classMap = new LinkedHashMap<>();
        classMap.put("对账", RuleBasisExcelDTO.class);
        classMap.put("联系人信息", RuleContactsExcelDTO.class);
        classMap.put("开票", RuleInvoiceExcelDTO.class);
        classMap.put("清账", RuleCaExcelDTO.class);
        util.exportExcelManySheet(response, map, classMap, AcrcRuleConstant.EXPORT_EXCEL_SHEET_NAME);
    }


    /**
     * @MethodName: inidDictData
     * @Description: 加载字典码数据信息
     * @Author: guofeng5
     * @Date: 2023/12/28 10:26
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
    @ApiOperation(value = "加载字典码数据信息", notes = "加载页面需要使用的主数据信息", httpMethod = "GET")
    @GetMapping("/dictData")
    public R<AcrcDictData> dictData() {
        return R.ok(ruleService.initDictData());
    }

    @ApiOperation(value = "获取智能对账系统配置中的客户信息", notes = "获取智能对账系统配置中的客户信息", httpMethod = "GET")
    @GetMapping("/ruleCustomer")
    public R<List<MasterData>> ruleCustomer(@ApiParam(name = "salesOrg", value = "销售组织", required = true)
                                            @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam("salesOrg") String salesOrg,
                                            @ApiParam(name = "bu", value = "事业部", required = true)
                                            @NotBlank(message = "{bu}{canNotEmpty}") @RequestParam("bu") String bu) {
        return R.ok(ruleService.queryRuleCustomer(salesOrg, bu));
    }

    @ApiOperation(value = "按销售组织加载智能对账配置数据", notes = "按销售组织加载智能对账配置数据", httpMethod = "GET")
    @PostMapping("/queryRuleBasis")
    public R<List<AcrcFormRuleBasis>> queryRuleBasis(
            @RequestBody
            @ApiParam(name = "salesOrgList", value = "销售组织", required = true)
            @NotEmpty(message = "{salesOrg}{canNotEmpty}") ValidateList<String> salesOrgList) {
        return R.ok(ruleService.queryRuleBasis(salesOrgList));
    }

    @ApiOperation(value = "推送智能对账系统配置数据至SAP", notes = "推送智能对账系统配置数据至SAP", httpMethod = "POST")
    @PostMapping("/synRuleToSap")
    @Log(title = "推送智能对账系统配置数据至SAP", businessType = BusinessType.UPDATE)
    public R<List<ReturnMsg>> synRuleToSap(@ApiParam(name = "busIdList", value = "业务单号", required = true)
                                           @RequestBody
                                           @NotEmpty(message = "{businessid}{canNotEmpty}")
                                           List<String> busIdList) {
        List<ReturnMsg> list = ruleService.synRuleToSap(busIdList);
        //是否包含同步失败的行项目，如包含，返回报错消息
        boolean b = list.stream().anyMatch(item -> StacConstant.COMM_RESULT_E.equals(item.getEmType()));
        if (b) {
            return R.fail(list);
        }
        return R.ok(list);
    }

    @ApiOperation(value = "同步CCP2已开金税卖场数据uuid", httpMethod = "POST")
    @PostMapping("/ccp2InvoicedMarketData")
    @Log(title = "同步CCP2已开金税卖场数据uuid", businessType = BusinessType.UPDATE)
    public R synchCcp2InvoicedMarketData(@ApiParam(name = "filter", value = "CCP2已开票卖场数据查询条件", required = true)
                                         @RequestBody @Valid Ccp2InvoicedMarketVo filter) {
        if (ObjectUtil.isNotNull(filter)) {
            int rowNum = ccp2Service.synchCcp2InvoicedMarketData(filter.getSalesOrg(),
                    filter.getBu(),
                    filter.getCustomer(),
                    filter.getDateFrom(),
                    filter.getDateTo());
            int sapRowNum = ccp2Service.synchCcp2InvoicedSapData(filter.getSalesOrg(),
                    filter.getBu(),
                    filter.getCustomer(),
                    filter.getDateFrom(),
                    filter.getDateTo());
            return R.ok(null, MessageFormat.format("同步：{0}条CCP2已开金税卖场数据！{1}条CCP2已开金税SAP数据！", rowNum, sapRowNum));
        }
        return R.fail("同步条件为空，不能同步数据！");
    }

    @ApiOperation(value = "上传客户结算规则批量导入模板到AWS S3", httpMethod = "POST")
    @PostMapping("/uploadTemplate")
    @RequiresPermissions("acrc:acrcRule:uploadTemplate")
    @Log(title = "上传客户结算规则批量导入模板到AWS S3", businessType = BusinessType.UPDATE)
    public R<String> uploadTemplate(@ApiParam(name = "file", value = "客户结算规则模板", required = true)
                                    @RequestParam("file") MultipartFile file) {
        R<SysFile> uploadResult = remoteFileService.upload(file);
        if (R.SUCCESS == uploadResult.getCode()) {
            String templateUrl = uploadResult.getData().getUrl();
            // 将返回的模板地址保存至缓存服务器redis中
            String redisKey = getRedisKey();
            redisService.setCacheObject(redisKey, templateUrl);
            return R.ok(templateUrl);
        } else {
            return R.fail(uploadResult.getMsg());
        }
    }

    @ApiOperation(value = "获取客户结算规则批量导入模板AWS S3地址", httpMethod = "GET")
    @GetMapping("/getUploadTemplateUrl")
    public R<String> getUploadTemplateUrl() {
        // 获取保存至缓存服务器redis中的导入模板地址
        String redisKey = getRedisKey();
        boolean hasTemplate = redisService.hasKey(redisKey);
        if (hasTemplate) {
            return R.ok(redisService.getCacheObject(redisKey).toString());
        } else {
            return R.fail(MessageUtil.getMessage(MessageConstant.NO_RULES_UPLOAD_TEMPLATE));
        }
    }

    private static String getRedisKey() {
        return String.join(":", CacheConstants.FILE_URL, AcrcRuleConstant.REDIS_TEMPLATE_URL_KEY);
    }

    @ApiOperation(value = "结算规则共享节点校验", httpMethod = "POST")
    @Log(title = "结算规则共享节点校验", businessType = BusinessType.OTHER)
    @PostMapping("/dataCheck/fsscApprove/{businessId}")
    public R<Boolean> checkFsscApproveData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                           @PathVariable String businessId) {
        ruleService.checkFsscApproveData(businessId);
        return R.ok(true);
    }

}
