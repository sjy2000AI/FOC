package cn.wilmar.acrc.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.AcrcFuturesInvoiceItem;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcFuturesInvoiceHeadVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcFuturesInvoiceHeadService;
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

@Api(tags = "期货开票 controller")
@RestController
@RequestMapping("/futures-invoice")
public class AcrcFuturesInvoiceController {

    /**
     * 期货开票 Service
     */
    private final IAcrcFuturesInvoiceHeadService acrcFuturesInvoiceHeadService;
    /**
     * 智能对账系统配置操作接口
     */
    private final IAcrcFormRuleService acrcFormRuleService;

    @Autowired
    public AcrcFuturesInvoiceController(IAcrcFuturesInvoiceHeadService acrcFuturesInvoiceHeadService, IAcrcFormRuleService acrcFormRuleService) {
        this.acrcFuturesInvoiceHeadService = acrcFuturesInvoiceHeadService;
        this.acrcFormRuleService = acrcFormRuleService;
    }

    @ApiOperation(value = "期货开票流程单据保存")
    @PostMapping("/saveForm/{nodeType}")
    @Log(title = "期货开票流程单据保存", businessType = BusinessType.INSERT)
    public R<CommFormSaveRespDto> saveForm(@ApiParam(name = "nodeType", value = "OA 节点类型", required = true)
                                           @PathVariable("nodeType") String nodeType,
                                           @RequestBody AcrcFuturesInvoiceHeadVO acrcFuturesInvoiceHeadVO) {
        String checkStr = this.validateParams(acrcFuturesInvoiceHeadVO);
        if (StringUtils.isNotEmpty(checkStr)) {
            throw new ServiceException(checkStr);
        }
        try {
            // 设置默认业务类型，需确认枚举值是否适用或新增
            if (StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getHead().getBusinessType())) {
                acrcFuturesInvoiceHeadVO.getHead().setBusinessType(AcrcProcTypeEnum.AR1801.getProcType());
            }

            AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(
                    acrcFuturesInvoiceHeadVO.getHead().getSalesOrg(),
                    acrcFuturesInvoiceHeadVO.getHead().getBu(),
                    acrcFuturesInvoiceHeadVO.getHead().getCustomer());

            if (Objects.nonNull(ruleForm)) {
                // 填充通用表头信息
                acrcFuturesInvoiceHeadVO.getHead().setBukrs(ruleForm.getBukrs());
                acrcFuturesInvoiceHeadVO.getHead().setBukrsTxt(ruleForm.getBukrsTxt());
                acrcFuturesInvoiceHeadVO.getHead().setSysCode(ruleForm.getSysCode());
                acrcFuturesInvoiceHeadVO.getHead().setSysTxt(ruleForm.getSysTxt());
                acrcFuturesInvoiceHeadVO.getHead().setGrpDesc(ruleForm.getGrpDesc());

                // 填充业务表头信息
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setBukrs(ruleForm.getBukrs());
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setBukrsTxt(ruleForm.getBukrsTxt());
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setSysCode(ruleForm.getSysCode());
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setSysTxt(ruleForm.getSysTxt());
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setGrpDesc(ruleForm.getGrpDesc());
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setCreateBy(SecurityUtils.getUsername());
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setCreateTime(new Date());

                return R.ok(acrcFuturesInvoiceHeadService.saveForm(acrcFuturesInvoiceHeadVO, nodeType));
            }
            return R.ok();
        } catch (Exception e) {
            throw new CustomException("期货开票流程单据保存失败！", e);
        }
    }

    @ApiOperation(value = "期货开票流程手动提交")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "期货开票流程手动提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA 节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @RequestBody AcrcFuturesInvoiceHeadVO acrcFuturesInvoiceHeadVO) {
        String checkStr = this.validateParams(acrcFuturesInvoiceHeadVO);
        if (StringUtils.isNotEmpty(checkStr)) {
            throw new ServiceException(checkStr);
        }
        if (StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getHead().getBusinessType())) {
            acrcFuturesInvoiceHeadVO.getHead().setBusinessType(AcrcProcTypeEnum.AR1801.getProcType());
        }

        AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(
                acrcFuturesInvoiceHeadVO.getHead().getSalesOrg(),
                acrcFuturesInvoiceHeadVO.getHead().getBu(),
                acrcFuturesInvoiceHeadVO.getHead().getCustomer());

        if (Objects.nonNull(ruleForm)) {
            acrcFuturesInvoiceHeadVO.getHead().setBukrs(ruleForm.getBukrs());
            acrcFuturesInvoiceHeadVO.getHead().setBukrsTxt(ruleForm.getBukrsTxt());
            acrcFuturesInvoiceHeadVO.getHead().setSysCode(ruleForm.getSysCode());
            acrcFuturesInvoiceHeadVO.getHead().setSysTxt(ruleForm.getSysTxt());
            acrcFuturesInvoiceHeadVO.getHead().setGrpDesc(ruleForm.getGrpDesc());

            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setBukrs(ruleForm.getBukrs());
            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setBukrsTxt(ruleForm.getBukrsTxt());
            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setSysCode(ruleForm.getSysCode());
            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setSysTxt(ruleForm.getSysTxt());
            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setGrpDesc(ruleForm.getGrpDesc());
            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setCreateBy(SecurityUtils.getUsername());
            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().setCreateTime(new Date());

            return R.ok(acrcFuturesInvoiceHeadService.submitForm(acrcFuturesInvoiceHeadVO, nodeType));
        }
        return R.ok();
    }

    @ApiOperation(value = "根据单据号查询期货开票表单数据")
    @GetMapping("/info/{businessId}")
    public R<AcrcFuturesInvoiceHeadVO> getFormData(@PathVariable("businessId") String businessId) {
        return R.ok(acrcFuturesInvoiceHeadService.getFormData(businessId));
    }

    @ApiOperation("导出列表")
    @PostMapping("/export/{businessId}")
    public void export(@ApiParam(name = "response", value = "响应对象")
                       HttpServletResponse response,
                       @ApiParam(name = "businessId", value = "业务单号", required = true)
                       @PathVariable String businessId,
                       @ApiParam(name = "data", value = "导出数据参数")
                       @RequestBody List<TableColumn> columns) {
        AcrcFuturesInvoiceHeadVO acrcFuturesInvoiceHeadVO = acrcFuturesInvoiceHeadService.getFormData(businessId);
        EasyExcelUtil<AcrcFuturesInvoiceItem> excelUtil = new EasyExcelUtil<>(AcrcFuturesInvoiceItem.class);
        List<AcrcFuturesInvoiceItem> dataList = new ArrayList<>();

        if (acrcFuturesInvoiceHeadVO != null &&
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead() != null &&
                acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().getInvoiceItemList() != null) {
            acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().getInvoiceItemList().forEach(item -> {
                item.setSeqId(dataList.size() + 1);
                dataList.add(item);
            });
        }

        excelUtil.exportEasyExcelWithHeaders(response, dataList, columns, "期货开票数据");
    }

    /**
     * 参数校验
     *
     * @param acrcFuturesInvoiceHeadVO 期货开票表单数据
     */
    private String validateParams(AcrcFuturesInvoiceHeadVO acrcFuturesInvoiceHeadVO) {
        if (Objects.isNull(acrcFuturesInvoiceHeadVO)) {
            return "期货开票表单数据不能为空！";
        }
        if (Objects.isNull(acrcFuturesInvoiceHeadVO.getHead())) {
            return "通用表头数据不能为空！";
        }
        if (Objects.isNull(acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead())) {
            return "期货开票表头数据不能为空！";
        }
        if (StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getHead().getSalesOrg()) ||
                StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().getSalesOrg())) {
            return "销售组织代码不能为空！";
        }
        if (StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getHead().getBu()) ||
                StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().getBu())) {
            return "事业部代码不能为空！";
        }
        if (StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getHead().getCustomer()) ||
                StringUtils.isEmpty(acrcFuturesInvoiceHeadVO.getAcrcFuturesInvoiceHead().getCustomer())) {
            return "客户代码不能为空！";
        }

        String salesOrg = acrcFuturesInvoiceHeadVO.getHead().getSalesOrg();
        String bu = acrcFuturesInvoiceHeadVO.getHead().getBu();
        String customer = acrcFuturesInvoiceHeadVO.getHead().getCustomer();
        AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(salesOrg, bu, customer);
        if (ObjectUtil.isEmpty(ruleForm)) {
            return "该客户未上线 3.0，不允许发起流程";
        }
        return null;
    }
}