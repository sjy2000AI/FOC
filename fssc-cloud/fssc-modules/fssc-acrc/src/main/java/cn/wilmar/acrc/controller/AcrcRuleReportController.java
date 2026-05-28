package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.dto.RuleReportAccountDto;
import cn.wilmar.acrc.domain.dto.RuleReportCaDto;
import cn.wilmar.acrc.domain.dto.RuleReportContactDto;
import cn.wilmar.acrc.domain.dto.RuleReportFormDto;
import cn.wilmar.acrc.domain.dto.RuleReportInvoiceDto;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcRuleReportService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 客户结算规则报表查询接口
 * @Author: xinpu
 * @Date: 2024-08-02 8:35
 * @Version: v1.0
 **/
@Api(tags = "客户结算规则报表查询接口")
@RestController
@Slf4j
@RequestMapping("/ruleReport")
public class AcrcRuleReportController extends BaseController {
    private final IAcrcFormRuleService ruleService;
    private final IAcrcRuleReportService ruleReportService;

    @Autowired
    public AcrcRuleReportController(IAcrcFormRuleService ruleService,
                                    IAcrcRuleReportService ruleReportService) {
        this.ruleService = ruleService;
        this.ruleReportService = ruleReportService;
    }

    @ApiOperation(value = "根据查询条件查询对客户结算账规则生效的数据", httpMethod = "POST")
    @PostMapping("/rule-form/{dataType}")
    public TableDataInfo<RuleReportFormDto> getRuleForm(
            @ApiParam(name = "dataType", value = "tab页编码：all-全部， contacts-联系人信息，account-对账，invoice-开票，ca-清账", required = true)
            @PathVariable("dataType") String dataType,
            @ApiParam(name = "filter", value = "查询条件", required = true)
            @RequestBody Map<String, MultiVauleFilterVo> filter) {
        startPage();
        TableDataInfo<AcrcFormRuleBasis> tableBasisData = getDataTable(ruleService.searchReportBasisData(filter));
        return switch (dataType) {
            case AcrcRuleConstant.RPT_DATA_TYPE_ALL -> ruleService.handleReportAllData(tableBasisData, filter);
            case AcrcRuleConstant.RPT_DATA_TYPE_CONTACTS ->
                    ruleService.handleReportContactsData(tableBasisData, filter);
            case AcrcRuleConstant.RPT_DATA_TYPE_ACCOUNT -> ruleService.handleReportAccountData(tableBasisData, filter);
            case AcrcRuleConstant.RPT_DATA_TYPE_INVOICE -> ruleService.handleReportInvoiceData(tableBasisData, filter);
            case AcrcRuleConstant.RPT_DATA_TYPE_CA -> ruleService.handleReportCaData(tableBasisData, filter);
            default -> getDataTable(new ArrayList<>());
        };
    }

    @ApiOperation(value = "导出数据", notes = "导出数据", httpMethod = "POST")
    @PostMapping("/export")
    public void export(HttpServletResponse response,
                       @RequestBody Map<String, MultiVauleFilterVo> filter) {
        ExcelUtil<RuleReportAccountDto> util = new ExcelUtil<>(RuleReportAccountDto.class);
        Map map = ruleService.exportRuleReportData(filter);
        Map<String, Class> classMap = new LinkedHashMap<>();
        classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_ACCOUNT_TXT, RuleReportAccountDto.class);
        classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_CONTACTS_TXT, RuleReportContactDto.class);
        classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_INVOICE_TXT, RuleReportInvoiceDto.class);
        classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_CA_TXT, RuleReportCaDto.class);
        util.exportEasyExcelMultiSheet(response, map, classMap, AcrcRuleConstant.EXPORT_EXCEL_SHEET_NAME);
    }

    @ApiOperation(value = "导出数据(上传模板格式)", notes = "导出数据(上传模板格式)", httpMethod = "POST")
    @PostMapping("/exportTemplate")
    public void exportTemplate(HttpServletResponse response,
                               @RequestBody Map<String, MultiVauleFilterVo> filter) {
        try {
            ruleReportService.exportExcelUploadTemplate(response, filter);
        } catch (Exception e) {
            log.info("导出数据(上传模板格式)失败", e);
        }
    }

    @Log(title = "同步客户结算规则到SAP", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "同步客户结算规则到SAP", httpMethod = "POST")
    @PostMapping("/sendToSap")
    public R sentRuleToSap(@RequestBody @Validated ValidateList<String> businessIdList) {
        // 排除空值，去重
        List<String> handleList = businessIdList.stream()
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(handleList)) {
            //数据推送至SAP
            List<ReturnMsg> returnMsgs = ruleService.synRuleToSap(handleList);
            boolean b = returnMsgs.stream().anyMatch(returnMsg -> returnMsg.getEmType().equals(StacConstant.COMM_RESULT_E));
            if (b) {
                return R.fail("推送SAP失败:" + AcrcRuleUtil.getErrMsg(returnMsgs));
            }
            return R.ok(null, "推送SAP成功。");
        }
        return R.fail("无合法的待推送SAP客户结算规则单据号");
    }

    @Log(title = "标记删除客户结算规则", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "根据业务ID标记删除客户结算规则", httpMethod = "PUT")
    @PutMapping("rule-form")
    @RequiresPermissions("acrc:customRuleReport:delete")
    public R markDeletionAndSendToSap(@RequestBody @Validated ValidateList<String> businessIdList) {
        // 排除空值，去重
        List<String> handleList = businessIdList.stream()
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(handleList)) {
            List<ReturnMsg> returnMsgs = ruleService.markDeletionAndSendToSap(handleList);
            boolean b = returnMsgs.stream().anyMatch(returnMsg -> returnMsg.getEmType().equals(StacConstant.COMM_RESULT_E));
            if (b) {
                return R.fail("推送SAP失败:" + AcrcRuleUtil.getErrMsg(returnMsgs));
            }
            return R.ok("推送SAP成功。");
        }
        return R.fail("无合法的待标记删除的单据号");
    }


    @Log(title = "取消标记删除客户结算规则", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "根据业务ID取消标记删除客户结算规则", httpMethod = "PUT")
    @PutMapping("/cancelMarkDelete")
    @RequiresPermissions("acrc:customRuleReport:cancelMarkDelete")
    public R cancelMarkDeletion(@RequestBody @Validated ValidateList<String> businessIdList) {
        // 排除空值，去重
        List<String> handleList = businessIdList.stream()
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(handleList)) {
            List<ReturnMsg> returnMsgs = ruleService.cancelMarkDeletionAndSendToSap(handleList);
            boolean b = returnMsgs.stream().anyMatch(returnMsg -> returnMsg.getEmType().equals(StacConstant.COMM_RESULT_E));
            if (b) {
                return R.fail("推送SAP失败:" + AcrcRuleUtil.getErrMsg(returnMsgs));
            }
            return R.ok("推送SAP成功");
        }
        return R.fail("无合法的取消标记删除的单据号");
    }
}
