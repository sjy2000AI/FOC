package cn.wilmar.acrc.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.AcrcCheckInvoiceItem;
import cn.wilmar.acrc.domain.dto.AcrcCheckInvoiceQueryDTO;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcCheckInvoiceHeadVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcCheckInvoiceHeadService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.invoice.dto.PostSourceOrderDetailRes;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Api(tags = "勾选开票controller")
@RestController
@RequestMapping("/check-invoice")
public class AcrcCheckInvoiceController {
    /**
     * 勾选开票Service
     */
    private final IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService;
    /**
     * 智能对账系统配置操作接口
     */
    private final IAcrcFormRuleService acrcFormRuleService;


    @Autowired
    public AcrcCheckInvoiceController(IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService, IAcrcFormRuleService acrcFormRuleService) {
        this.acrcCheckInvoiceHeadService = acrcCheckInvoiceHeadService;
        this.acrcFormRuleService = acrcFormRuleService;
    }

    @ApiOperation(value = "查询开票平台待开票数据")
    @PostMapping("/queryInvoicePlateFormData")
    public R<List<PostSourceOrderDetailRes>> queryInvoicePlateFormData(@RequestBody AcrcCheckInvoiceQueryDTO dto) {
        return R.ok(acrcCheckInvoiceHeadService.queryInvoicePlateFormData(dto));
    }

    @ApiOperation(value = "勾选开票流程单据保存")
    @PostMapping("/saveForm/{nodeType}")
    @Log(title = "勾选开票流程单据保存", businessType = BusinessType.INSERT)
    public R<CommFormSaveRespDto> saveForm(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                           @PathVariable("nodeType") String nodeType,
                                           @RequestBody AcrcCheckInvoiceHeadVO acrcCheckInvoiceHeadVO) {
        String checkStr = this.validateParams(acrcCheckInvoiceHeadVO);
        if (StringUtils.isNotEmpty(checkStr)) {
            throw new ServiceException(checkStr);
        }
        try {
            if (StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getHead().getBusinessType())) {
                acrcCheckInvoiceHeadVO.getHead().setBusinessType(AcrcProcTypeEnum.AR1501.getProcType());
            }
            /*AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(acrcCheckInvoiceHeadVO.getHead().getSalesOrg()
                    , acrcCheckInvoiceHeadVO.getHead().getBu()
                    , acrcCheckInvoiceHeadVO.getHead().getCustomer());
            if (Objects.nonNull(ruleForm)) {*/
                acrcCheckInvoiceHeadVO.getHead().setBukrs(acrcCheckInvoiceHeadVO.getHead().getBukrs());
                acrcCheckInvoiceHeadVO.getHead().setBukrsTxt(acrcCheckInvoiceHeadVO.getHead().getBukrsTxt());
                acrcCheckInvoiceHeadVO.getHead().setSysCode(acrcCheckInvoiceHeadVO.getHead().getSysCode());
                acrcCheckInvoiceHeadVO.getHead().setSysTxt(acrcCheckInvoiceHeadVO.getHead().getSysTxt());
                acrcCheckInvoiceHeadVO.getHead().setGrpDesc(acrcCheckInvoiceHeadVO.getHead().getGrpDesc());
                acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setBukrs(acrcCheckInvoiceHeadVO.getHead().getBukrs());
                acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setBukrsTxt(acrcCheckInvoiceHeadVO.getHead().getBukrsTxt());
                acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setSysCode(acrcCheckInvoiceHeadVO.getHead().getSysCode());
                acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setSysTxt(acrcCheckInvoiceHeadVO.getHead().getSysTxt());
                acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setGrpDesc(acrcCheckInvoiceHeadVO.getHead().getGrpDesc());
                acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setCreateBy(SecurityUtils.getUsername());
                acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setCreateTime(new Date());
                return R.ok(acrcCheckInvoiceHeadService.saveForm(acrcCheckInvoiceHeadVO, nodeType));
            /*}
            return R.ok();*/
        } catch (Exception e) {
            throw new CustomException("勾选开票流程单据保存失败！", e);
        }
    }

    @ApiOperation(value = "勾选开票流程手动提交")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "勾选开票流程手动提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @RequestBody AcrcCheckInvoiceHeadVO acrcCheckInvoiceHeadVO) {
        String checkStr = this.validateParams(acrcCheckInvoiceHeadVO);
        if (StringUtils.isNotEmpty(checkStr)) {
            throw new ServiceException(checkStr);
        }
        if (StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getHead().getBusinessType())) {
            acrcCheckInvoiceHeadVO.getHead().setBusinessType(AcrcProcTypeEnum.AR1501.getProcType());
        }
        /*AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(acrcCheckInvoiceHeadVO.getHead().getSalesOrg()
                , acrcCheckInvoiceHeadVO.getHead().getBu()
                , acrcCheckInvoiceHeadVO.getHead().getCustomer());
        if (Objects.nonNull(ruleForm)) {*/
            acrcCheckInvoiceHeadVO.getHead().setBukrs(acrcCheckInvoiceHeadVO.getHead().getBukrs());
            acrcCheckInvoiceHeadVO.getHead().setBukrsTxt(acrcCheckInvoiceHeadVO.getHead().getBukrsTxt());
            acrcCheckInvoiceHeadVO.getHead().setSysCode(acrcCheckInvoiceHeadVO.getHead().getSysCode());
            acrcCheckInvoiceHeadVO.getHead().setSysTxt(acrcCheckInvoiceHeadVO.getHead().getSysTxt());
            acrcCheckInvoiceHeadVO.getHead().setGrpDesc(acrcCheckInvoiceHeadVO.getHead().getGrpDesc());
            acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setBukrs(acrcCheckInvoiceHeadVO.getHead().getBukrs());
            acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setBukrsTxt(acrcCheckInvoiceHeadVO.getHead().getBukrsTxt());
            acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setSysCode(acrcCheckInvoiceHeadVO.getHead().getSysCode());
            acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setSysTxt(acrcCheckInvoiceHeadVO.getHead().getSysTxt());
            acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setGrpDesc(acrcCheckInvoiceHeadVO.getHead().getGrpDesc());
            acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setCreateBy(SecurityUtils.getUsername());
            acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().setCreateTime(new Date());
            return R.ok(acrcCheckInvoiceHeadService.submitForm(acrcCheckInvoiceHeadVO, nodeType));
        //}
        //return R.ok();
    }

    @ApiOperation("勾选开票流程作废")
    @Log(title = "勾选开票流程作废", businessType = BusinessType.UPDATE)
    @PostMapping("/cancel")
    public R<Void> cancel(@RequestParam("businessId") String businessId) {
        acrcCheckInvoiceHeadService.cancel(businessId);
        return R.ok();
    }

    @ApiOperation(value = "根据单据号查询勾选开票表单数据")
    @GetMapping("/info/{businessId}")
    public R<AcrcCheckInvoiceHeadVO> getFormData(@PathVariable("businessId") String businessId) {
        return R.ok(acrcCheckInvoiceHeadService.getFormData(businessId));
    }

    @ApiOperation("导出列表")
    @PostMapping("/export/{businessId}")
    public void export(@ApiParam(name = "response", value = "响应对象")
                       HttpServletResponse response,
                       @ApiParam(name = "businessId", value = "业务单号", required = true)
                       @PathVariable String businessId,
                       @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                       @RequestBody List<TableColumn> columns) {
        AcrcCheckInvoiceHeadVO acrcCheckInvoiceHeadVO = acrcCheckInvoiceHeadService.getFormData(businessId);
        EasyExcelUtil<AcrcCheckInvoiceItem> excelUtil = new EasyExcelUtil<>(AcrcCheckInvoiceItem.class);
        List<AcrcCheckInvoiceItem> dataList = new ArrayList<>();
        acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().getInvoiceItemList().forEach(item -> {
            item.setSeqId(dataList.size() + 1);
            dataList.add(item);
        });
        excelUtil.exportEasyExcelWithHeaders(response, dataList, columns, "勾选开票数据");
    }

    @Deprecated
    @PostMapping("/invoiceInstructionApply/{businessId}")
    public R<Boolean> invoiceInstructionApply(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                              @PathVariable String businessId) {
        return R.ok(acrcCheckInvoiceHeadService.invoiceInstructionApply(businessId));
    }

    /**
     * 参数校验
     *
     * @param acrcCheckInvoiceHeadVO 勾选开票表单数据
     */
    private String validateParams(AcrcCheckInvoiceHeadVO acrcCheckInvoiceHeadVO) {
        if (Objects.isNull(acrcCheckInvoiceHeadVO)) {
            return "勾选开票表单数据不能为空！";
        }
        if (Objects.isNull(acrcCheckInvoiceHeadVO.getHead())) {
            return "通用表头数据不能为空！";
        }
        if (Objects.isNull(acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead())) {
            return "勾选开票表头数据不能为空！";
        }
        if (StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getHead().getSalesOrg()) || StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().getSalesOrg())) {
            return "销售组织代码不能为空！";
        }
        if (StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getHead().getBu()) || StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().getBu())) {
            return "事业部代码不能为空！";
        }
        if (StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getHead().getCustomer()) || StringUtils.isEmpty(acrcCheckInvoiceHeadVO.getAcrcCheckInvoiceHead().getCustomer())) {
            return "客户代码不能为空！";
        }

        /*String salesOrg = acrcCheckInvoiceHeadVO.getHead().getSalesOrg();
        String bu = acrcCheckInvoiceHeadVO.getHead().getBu();
        String customer = acrcCheckInvoiceHeadVO.getHead().getCustomer();
        AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(salesOrg, bu, customer);
        if (ObjectUtil.isEmpty(ruleForm)) {
            return "该客户未上线3.0，不允许发起流程";
        }*/
        return null;
    }
}
