package cn.wilmar.acrc.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.domain.AcrcFormMarketDataExportDTO;
import cn.wilmar.acrc.domain.AcrcManualInvoiceHead;
import cn.wilmar.acrc.domain.dto.AcrcFormSapDataExportDTO;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.ManualInvoiceSubmitDTO;
import cn.wilmar.acrc.domain.vo.AcrcFormBatchHeadVO;
import cn.wilmar.acrc.domain.vo.AcrcManualInvoiceHeadVO;
import cn.wilmar.acrc.domain.vo.OrgBuCustomerVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcManualInvoiceHeadService;
import cn.wilmar.acrc.util.MatchUtil;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

@Api(tags = "人工开票controller")
@RestController
@RequestMapping("/manual-invoice")
public class AcrcManualInvoiceController {
    /**
     * 人工开票Service
     */
    private final IAcrcManualInvoiceHeadService acrcManualInvoiceHeadService;
    /**
     * 智能对账系统配置操作接口
     */
    private final IAcrcFormRuleService acrcFormRuleService;



    @Autowired
    public AcrcManualInvoiceController(IAcrcManualInvoiceHeadService acrcManualInvoiceHeadService,
                                       IAcrcFormRuleService acrcFormRuleService) {
        this.acrcManualInvoiceHeadService = acrcManualInvoiceHeadService;
        this.acrcFormRuleService = acrcFormRuleService;
    }

    @ApiOperation(value = "人工开票流程手动提交")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "人工开票流程手动提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @RequestBody AcrcManualInvoiceHeadVO acrcManualInvoiceHeadVO) {
        String checkStr = this.validateParams(acrcManualInvoiceHeadVO);
        if(StringUtils.isNotEmpty(checkStr)){
            throw new ServiceException(checkStr);
        }
        if (StringUtils.isEmpty(acrcManualInvoiceHeadVO.getHead().getBusinessType())) {
            acrcManualInvoiceHeadVO.getHead().setBusinessType(AcrcProcTypeEnum.AR0802.getProcType());
        }
        AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(acrcManualInvoiceHeadVO.getHead().getSalesOrg()
                , acrcManualInvoiceHeadVO.getHead().getBu()
                , acrcManualInvoiceHeadVO.getHead().getCustomer());
        if (Objects.nonNull(ruleForm)) {
            acrcManualInvoiceHeadVO.getHead().setBukrs(ruleForm.getBukrs());
            acrcManualInvoiceHeadVO.getHead().setBukrsTxt(ruleForm.getBukrsTxt());
            acrcManualInvoiceHeadVO.getHead().setSysCode(ruleForm.getSysCode());
            acrcManualInvoiceHeadVO.getHead().setSysTxt(ruleForm.getSysTxt());
            acrcManualInvoiceHeadVO.getHead().setGrpDesc(ruleForm.getGrpDesc());
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setBukrs(ruleForm.getBukrs());
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setBukrsTxt(ruleForm.getBukrsTxt());
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setSysCode(ruleForm.getSysCode());
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setSysTxt(ruleForm.getSysTxt());
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setGrpDesc(ruleForm.getGrpDesc());
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setCreateBy(SecurityUtils.getUsername());
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setCreateTime(new Date());
            return R.ok(acrcManualInvoiceHeadService.submitForm(acrcManualInvoiceHeadVO, nodeType));
        }
        return R.ok();
    }

    @ApiOperation(value = "人工开票流程单据保存")
    @PostMapping("/saveForm/{nodeType}")
    @Log(title = "人工开票流程单据保存", businessType = BusinessType.INSERT)
    public R<CommFormSaveRespDto> saveForm(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                           @PathVariable("nodeType") String nodeType,
                                           @RequestBody AcrcManualInvoiceHeadVO acrcManualInvoiceHeadVO) {
        String checkStr = this.validateParams(acrcManualInvoiceHeadVO);
        if(StringUtils.isNotEmpty(checkStr)){
            throw new ServiceException(checkStr);
        }
        try {
            if (StringUtils.isEmpty(acrcManualInvoiceHeadVO.getHead().getBusinessType())) {
                acrcManualInvoiceHeadVO.getHead().setBusinessType(AcrcProcTypeEnum.AR0802.getProcType());
            }
            AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(acrcManualInvoiceHeadVO.getHead().getSalesOrg()
                    , acrcManualInvoiceHeadVO.getHead().getBu()
                    , acrcManualInvoiceHeadVO.getHead().getCustomer());
            if (Objects.nonNull(ruleForm)) {
                acrcManualInvoiceHeadVO.getHead().setBukrs(ruleForm.getBukrs());
                acrcManualInvoiceHeadVO.getHead().setBukrsTxt(ruleForm.getBukrsTxt());
                acrcManualInvoiceHeadVO.getHead().setSysCode(ruleForm.getSysCode());
                acrcManualInvoiceHeadVO.getHead().setSysTxt(ruleForm.getSysTxt());
                acrcManualInvoiceHeadVO.getHead().setGrpDesc(ruleForm.getGrpDesc());
                acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setBukrs(ruleForm.getBukrs());
                acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setBukrsTxt(ruleForm.getBukrsTxt());
                acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setSysCode(ruleForm.getSysCode());
                acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setSysTxt(ruleForm.getSysTxt());
                acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setGrpDesc(ruleForm.getGrpDesc());
                acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setCreateBy(SecurityUtils.getUsername());
                acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().setCreateTime(new Date());
                return R.ok(acrcManualInvoiceHeadService.saveForm(acrcManualInvoiceHeadVO, nodeType));
            }
            return R.ok();
        } catch (Exception e) {
            throw new CustomException("人工开票流程单据保存失败！", e);
        }
    }

    @ApiOperation(value = "根据单据号查询人工开票表单数据")
    @GetMapping("/info/{businessId}")
    public R<AcrcManualInvoiceHeadVO> getFormData(@PathVariable("businessId") String businessId) {
        AcrcManualInvoiceHeadVO acrcFormData = acrcManualInvoiceHeadService.getFormData(businessId);
        if (Objects.isNull(acrcFormData)) {
            return R.ok();
        }
        AcrcManualInvoiceHead acrcManualInvoiceHead = acrcFormData.getAcrcManualInvoiceHead();
        if (Objects.nonNull(acrcManualInvoiceHead) && CollectionUtils.isNotEmpty(acrcManualInvoiceHead.getAcrcManualInvoiceSapDataList())) {
            acrcManualInvoiceHead.getAcrcManualInvoiceSapDataList().forEach(item -> item.setGroup(MatchUtil.generateGroupId(item.getGroupNo())));
        }
        if (Objects.nonNull(acrcManualInvoiceHead) && CollectionUtils.isNotEmpty(acrcManualInvoiceHead.getAcrcManualInvoiceMarketDataList())) {
            acrcManualInvoiceHead.getAcrcManualInvoiceMarketDataList().forEach(item -> item.setGroup(MatchUtil.generateGroupId(item.getGroupNo())));
        }
        return R.ok(acrcFormData);
    }

    @ApiOperation(value = "查询直挂直对销售组织、事业部和客户")
    @GetMapping("/getDirectOrgBuCustomerVO")
    public R<List<OrgBuCustomerVO>> getDirectOrgBuCustomerVO() {
        return R.ok(acrcManualInvoiceHeadService.getDirectOrgBuCustomerVO());
    }

    @ApiOperation(value = "匹配批次信息")
    @Log(title = "匹配批次信息", businessType = BusinessType.OTHER)
    @GetMapping("/matchBatchInfo")
    public R<List<AcrcFormBatchHeadVO>> matchBatchInfo(@RequestParam("businessId") String businessId) {
        return R.ok(acrcManualInvoiceHeadService.matchBatchInfo(businessId));
    }


    @ApiOperation("导出列表")
    @PostMapping("/export/{businessId}/{dataHandleType}")
    public void export(@ApiParam(name = "response", value = "响应对象")
                       HttpServletResponse response,
                       @ApiParam(name = "businessId", value = "业务单号", required = true)
                       @PathVariable String businessId,
                       @ApiParam(name = "dataHandleType", value = "数据处理类型：M-客户数据，S-SAP数据", required = true)
                       @PathVariable String dataHandleType,
                       @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                       @RequestBody List<TableColumn> columns) {
        AcrcManualInvoiceHeadVO acrcManualInvoiceHeadVO = acrcManualInvoiceHeadService.getFormData(businessId);
        if (AcrcConstant.ACCT_DATA_TYPE_SAP.equals(dataHandleType)) {
            EasyExcelUtil<AcrcFormSapDataExportDTO> excelUtil = new EasyExcelUtil<>(AcrcFormSapDataExportDTO.class);
            List<AcrcFormSapDataExportDTO> sapList = new ArrayList<>();
            AtomicReference<Long> seqId = new AtomicReference<>(1L);
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().getAcrcManualInvoiceSapDataList().forEach(sap -> {
                AcrcFormSapDataExportDTO sapDataExportDTO = new AcrcFormSapDataExportDTO();
                BeanUtils.copyProperties(sap, sapDataExportDTO);
                sapDataExportDTO.setSeqId(seqId.getAndSet(seqId.get() + 1L));
                sapDataExportDTO.setGroup(MatchUtil.generateGroupId(sap.getGroupNo()));
                sapList.add(sapDataExportDTO);
            });
            excelUtil.exportEasyExcelWithHeaders(response, sapList, columns, "SAP数据");
        } else {
            EasyExcelUtil<AcrcFormMarketDataExportDTO> excelUtil = new EasyExcelUtil<>(AcrcFormMarketDataExportDTO.class);
            List<AcrcFormMarketDataExportDTO> marketList = new ArrayList<>();
            AtomicReference<Long> seqId = new AtomicReference<>(1L);
            acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().getAcrcManualInvoiceMarketDataList().forEach(market -> {
                AcrcFormMarketDataExportDTO marketDataExportDTO = new AcrcFormMarketDataExportDTO();
                BeanUtils.copyProperties(market, marketDataExportDTO);
                marketDataExportDTO.setSeqId(seqId.getAndSet(seqId.get() + 1L));
                marketDataExportDTO.setGroup(MatchUtil.generateGroupId(market.getGroupNo()));
                marketList.add(marketDataExportDTO);
            });
            excelUtil.exportEasyExcelWithHeaders(response, marketList, columns, "客户数据");
        }
    }

    @ApiOperation(value = "提交金税开票")
    @Log(title = "手动提交金税开票", businessType = BusinessType.OTHER)
    @PostMapping("/submitToInvoice")
    public R<String> submitToInvoice(@RequestBody ManualInvoiceSubmitDTO submitDTO) {
        if(acrcManualInvoiceHeadService.submitToInvoice(submitDTO)){
            return R.ok("提交开票成功！");
        }else{
            return R.fail("提交开票失败！");
        }
    }

    @ApiOperation(value = "提交校验接口", httpMethod = "POST")
    @Log(title = "直挂直对提交校验", businessType = BusinessType.OTHER)
    @PostMapping("/validate-commit/{businessId}")
    public R<Boolean> validateCommit(@ApiParam(name = "businessId", value = "业务单号", required = true) @PathVariable("businessId") String businessId) {
        return R.ok(acrcManualInvoiceHeadService.validateCommit(businessId));
    }

    /**
     * 参数校验
     *
     * @param acrcManualInvoiceHeadVO 手工开票表单数据
     */
    private String validateParams(AcrcManualInvoiceHeadVO acrcManualInvoiceHeadVO) {
        if (Objects.isNull(acrcManualInvoiceHeadVO)) {
            return "手工开票表单数据不能为空！";
        }
        if (Objects.isNull(acrcManualInvoiceHeadVO.getHead())) {
            return "通用表头数据不能为空！";
        }
        if (Objects.isNull(acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead())) {
            return "手工开票表头数据不能为空！";
        }
        if (StringUtils.isEmpty(acrcManualInvoiceHeadVO.getHead().getSalesOrg()) || StringUtils.isEmpty(acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().getSalesOrg())) {
            return "销售组织代码不能为空！";
        }
        if (StringUtils.isEmpty(acrcManualInvoiceHeadVO.getHead().getBu()) || StringUtils.isEmpty(acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().getBu())) {
            return "事业部代码不能为空！";
        }
        if (StringUtils.isEmpty(acrcManualInvoiceHeadVO.getHead().getCustomer()) || StringUtils.isEmpty(acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().getCustomer())) {
            return "客户代码不能为空！";
        }
        if (StringUtils.isEmpty(acrcManualInvoiceHeadVO.getAcrcManualInvoiceHead().getCurrentInvoiceDataScope())) {
            return "本次开票数据范围不能为空！";
        }

        //添加校验 2026-2-4 13:31:06-ymr
        String salesOrg = acrcManualInvoiceHeadVO.getHead().getSalesOrg();
        String bu = acrcManualInvoiceHeadVO.getHead().getBu();
        String customer = acrcManualInvoiceHeadVO.getHead().getCustomer();
        AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(salesOrg, bu, customer);
        if(ObjectUtil.isEmpty(ruleForm)){
            return "该客户未上线3.0，不允许发起流程";
        }else if(!StringUtils.equals(AcrcRuleConstant.ACRC_ACCOUNT_TYPE_ZGZD, ruleForm.getBalanceAccountType())){
            return "该客户对账类型不是直挂直对，不允许发起流程";
        }
        return null;
    }
}
