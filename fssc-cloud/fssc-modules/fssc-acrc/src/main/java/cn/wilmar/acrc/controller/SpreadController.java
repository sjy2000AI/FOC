package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.DiffFormSpreadProc;
import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.dto.SpreadValidationResultDto;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.SpreadUtil;
import cn.wilmar.diff.api.RemoteDiffService;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 价差处理接口
 * @Author: xinpu
 * @Date: 2024-01-22 19:29
 * @Version: v1.0
 **/
@Api(tags = "价差处理接口")
@RestController
@RequestMapping("/spread")
public class SpreadController extends BaseController {
    private final ICommCcpHeadService commCcpHeadService;
    private final IHandleSpreadService handleSpreadService;
    private final IDiffFormSpreadRppiService spreadRppiService;
    private final IDiffFormSpreadProcService spreadProcService;
    private final RemoteDiffService remoteDiffService;
    private final IDiffFormLoanService diffFormLoanService;
    private final ICfgLoanBusinessReasonService cbrService;

    @Autowired
    public SpreadController(ICommCcpHeadService commCcpHeadService,
                            IHandleSpreadService handleSpreadService,
                            IDiffFormSpreadRppiService spreadRppiService,
                            IDiffFormSpreadProcService spreadProcService,
                            RemoteDiffService remoteDiffService,
                            IDiffFormLoanService diffFormLoanService,
                            ICfgLoanBusinessReasonService cbrService) {
        this.commCcpHeadService = commCcpHeadService;
        this.handleSpreadService = handleSpreadService;
        this.spreadRppiService = spreadRppiService;
        this.spreadProcService = spreadProcService;
        this.remoteDiffService = remoteDiffService;
        this.diffFormLoanService = diffFormLoanService;
        this.cbrService = cbrService;
    }

    @ApiOperation(value = "获取页面初始化数据", httpMethod = "GET")
    @GetMapping("/pageInitData/{businessId}")
    public R<Map<String, Object>> initPageData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                               @PathVariable("businessId") String businessId) {
        return R.ok(handleSpreadService.initPageData(businessId));
    }

    @ApiOperation(value = "生成价差流程单据", httpMethod = "POST")
    @PostMapping("/form")
    @Log(title = "生成价差流程单据", businessType = BusinessType.INSERT)
    public R createForm(@ApiParam(name = "data", value = "表单数据，包含表头，业务对账表头数据和行项目", required = true)
                        @RequestBody @Validated SpreadVo data) throws Exception {
        if (handleSpreadService.createForm(data)) {
            // 新建价差单据：{0}成功
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            // 新建价差单据失败
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    @ApiOperation(value = "价差流程驳回后提交", httpMethod = "PUT", notes = "价差流程驳回后提交")
    @PutMapping("/reSubmit/{businessId}")
    @Log(title = "价差流程驳回后提交", businessType = BusinessType.UPDATE)
    public R<Boolean> reSubmitForm(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                   @PathVariable("businessId") String businessId) {
        if (handleSpreadService.reSubmitForm(businessId)) {
            return R.ok(true, "提交流程成功");
        }
        return R.fail("提交流程失败");
    }

    @ApiOperation(value = "根据业务单号删除单据", httpMethod = "DELETE")
    @DeleteMapping("/form/{businessId}")
    @Log(title = "删除价差流程单据", businessType = BusinessType.DELETE)
    public R delete(@ApiParam(name = "businessId", value = "业务单号", required = true)
                    @PathVariable("businessId") String businessId) {
        if (handleSpreadService.deleteByBusinessId(businessId)) {
            // 单据：{0}删除成功
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        } else {
            // 单据：{0}删除失败
            return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_FAILED));
        }
    }

    @ApiOperation(value = "根据业务单号查询页面编辑字段的只读控制", httpMethod = "GET")
    @GetMapping("/disabled/{businessId}")
    public R<Map<String, Boolean>> disabled(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                            @PathVariable("businessId") String businessId) {
        return R.ok(handleSpreadService.checkDisabled(businessId));
    }

    @ApiOperation(value = "根据业务单号查询已关联的价策数据", httpMethod = "POST")
    @PostMapping("/rppi/{businessId}")
    public TableDataInfo<DiffFormSpreadRppi> searchRppiData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                            @PathVariable("businessId") String businessId,
                                                            @ApiParam(name = "filters", value = "过滤参数")
                                                            @RequestBody Map<String, MultiVauleFilterVo> filters) {
        // 分页查询行项目数据
        startPage();
        return getDataTable(spreadRppiService.searchByBusinessId(businessId, filters));
    }

    @ApiOperation(value = "新增关联的价策数据", httpMethod = "POST")
    @PostMapping("/rppi")
    @Log(title = "新增关联的价策数据", businessType = BusinessType.INSERT)
    public R addRppiData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                         @RequestParam("businessId") String businessId,
                         @ApiParam(name = "data", value = "待新增数据", required = true)
                         @RequestBody @Validated ValidateList<MdmKmisPs> data) {
        // 新增数据前，校验差异数据中差异承担方是否都有值
        List<DiffFormSpreadProc> procList = spreadProcService.list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .select(DiffFormSpreadProc::getGroupId)
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .and(o -> o.isNull(DiffFormSpreadProc::getBearer).or().eq(DiffFormSpreadProc::getBearer, AcrcConstant.EMPTY_STRING)));
        if (CollUtil.isNotEmpty(procList)) {
            return R.fail(MessageFormat.format("请维护分组号：{0}的差异承担方，再选择价策", procList.stream().map(DiffFormSpreadProc::getGroupId).distinct().toList()));
        }
        if (spreadRppiService.addIgnoreRppiData(businessId, data)) {
            // 保存价策数据成功
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            // 保存价策数据失败
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    @ApiOperation(value = "删除关联的价策数据", httpMethod = "DELETE")
    @DeleteMapping("/rppi/{id}")
    @Log(title = "删除关联的价策数据", businessType = BusinessType.DELETE)
    public R delteRppiData(@ApiParam(name = "id", value = "序号", required = true)
                           @PathVariable("id") Long id) {
        if (spreadRppiService.removeById(id)) {
            // 删除价策行成功
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            // 删除价策行失败
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    @ApiOperation(value = "更新已关联的价策数据", httpMethod = "PUT")
    @PutMapping("/rppi")
    @Log(title = "更新已关联的价策数据", businessType = BusinessType.UPDATE)
    public R updateRppiData(@ApiParam(name = "data", value = "待更新数据", required = true)
                            @RequestBody @Validated ValidateList<DiffFormSpreadRppi> data) {
        if (spreadRppiService.saveAndUpdateRppiData(data)) {
            // 更新价策数据成功
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            // 更新价策数据失败
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    @ApiOperation(value = "自动计算价策本次占用金额", httpMethod = "PUT")
    @PutMapping("/rppi/currAmount/{businessId}")
    @Log(title = "自动计算价策本次占用金额", businessType = BusinessType.UPDATE)
    public R countRppiCurrAmount(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                 @PathVariable("businessId") String businessId) {
        // 先查询待关联价策数据，按物料合计金额
        List<DiffFormSpreadProc> procMrtlData = spreadProcService.list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .select(DiffFormSpreadProc::getMrtl,
                        DiffFormSpreadProc::getRppiFlag,
                        DiffFormSpreadProc::getBearer,
                        DiffFormSpreadProc::getPmatnr,
                        DiffFormSpreadProc::getDiffBefAmount)
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .eq(DiffFormSpreadProc::getRppiFlag, SpreadConstant.YES_RPPI)
                .eq(DiffFormSpreadProc::getBearer, SpreadConstant.BEARER_OUR));
        if (CollUtil.isEmpty(procMrtlData)) {
            return R.fail("未查询到待关联价策数据，无需计算本次占用金额");
        }
        // 根据分组号和物料编码去重，并计算物料待关联金额
        Map<String, BigDecimal> mrtlAmountMap = new HashMap<>();
        SpreadUtil.handleProcRppiAmount(SpreadUtil.getHandleRppiProcData(procMrtlData), mrtlAmountMap);
        // 根据价策可用金额自动分摊
        // 查询价策数据
        List<DiffFormSpreadRppi> rppiList = spreadRppiService.searchByBusinessId(businessId, null);
        // 分摊金额
        Map<String, List<DiffFormSpreadRppi>> rppiMap = rppiList.stream().collect(Collectors.groupingBy(DiffFormSpreadRppi::getMatnr));
        SpreadUtil.autoHandleRiipAmount(rppiMap, mrtlAmountMap);
        // 保存分摊
        spreadRppiService.updateBatchById(rppiMap.values().stream().flatMap(List::stream).toList());
        // 判断是否分摊完成
        Map<String, BigDecimal> checkMrtlAmount = mrtlAmountMap.entrySet().stream()
                .filter(o -> o.getValue().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (CollUtil.isEmpty(checkMrtlAmount)) {
            return R.ok(null, "完成自动计算本次占用金额");
        }
        return R.fail(MessageFormat.format("未分摊完物料：{0}", checkMrtlAmount));
    }

    @ApiOperation(value = "根据业务单号查询差异明细数据中需关联价策清单", httpMethod = "POST")
    @PostMapping("/spreadPs/{businessId}")
    public R<List<MdmKmisPs>> searchRppiMrtl(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                             @PathVariable("businessId") String businessId,
                                             @RequestBody SpreadPsFilterVo filter) {
        // 检查filter， mrtlList和salesOrderDateList必须由前端传入，做必填项校验
        if (CollUtil.isEmpty(filter.getMrtlList()) || CollUtil.isEmpty(filter.getSalesOrderDateList())) {
            return R.fail("查询价策时，物料和订单创建日期不能为空");
        }
        // 查询业务数据的物料清单
        List<String> mrtlList = filter.getMrtlList();
        // 查询表头数据
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
        // 根据mrtlList从物料主数据中获取物料的参考定价物料，并加入物料清单中，查询价策使用
        filter.setVkorg(head.getSalesOrg());
        filter.setKdgrp(head.getSysCode());
        filter.setCust(head.getCustomer());
        filter.setMrtlList(mrtlList);
        return R.ok(handleSpreadService.searchSpreadPriceStratege(businessId, filter), null);
    }

    @ApiOperation(value = "根据业务单号查询差异明细数据", httpMethod = "POST")
    @PostMapping("/proc/{businessId}")
    public TableDataInfo<DiffFormSpreadProc> searchProcData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                            @PathVariable("businessId") String businessId,
                                                            @ApiParam(name = "filter", value = "过滤参数")
                                                            @RequestBody SpreadProcFilterVo filter) {
        TableDataInfo<DiffFormSpreadProc> output = new TableDataInfo<>();
        if (StringUtils.isEmpty(filter.getProcType())) {
            // 分页查询行项目数据
            startPage();
            // 查询分组号
            TableDataInfo<DiffFormSpreadProc> groupNoTable = getDataTable(spreadProcService.searchGroupNoList(businessId, filter.getFilters()));
            // 按分组号分页查询差异明细数据
            List<Integer> groupNoList = groupNoTable.getRows().stream()
                    .map(DiffFormSpreadProc::getGroupNo).toList();
            // 按分组号分页查询行项目数据
            output.setRows(spreadProcService.searchByGroupNo(businessId, groupNoList, filter.getFilters()));
            output.setTotal(groupNoTable.getTotal());
            output.setCode(groupNoTable.getCode());
            output.setMsg(groupNoTable.getMsg());
        } else if (SpreadConstant.PROC_TYPE_EXCEPTION.equals(filter.getProcType())) {
            // 先查询是否有借贷项数据
            // 查询借贷项数据
            List<DiffFormLoan> loanList = diffFormLoanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                    .eq(DiffFormLoan::getBusinessId, businessId));
            // 分页查询行项目数据
            startPage();
            output = getDataTable(spreadProcService.searchExceptionProcData(businessId, loanList));

        } else {
            // 分页查询行项目数据
            startPage();
            output = getDataTable(spreadProcService.searchProcDataByProcType(businessId, filter.getProcType()));
        }
        // 关联价策数据
        List<DiffFormSpreadProc> procData = output.getRows();
        if (procData.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getPriceNo()))) {
            // 补充价策数据
            handleSpreadService.searchProcRppiData(businessId, procData);
        }
        return output;
    }

    @ApiOperation(value = "更新差异明细：差异承担方，业务原因和订单原因", httpMethod = "PUT")
    @PutMapping("/proc/busdata")
    @Log(title = "差异明细更新", businessType = BusinessType.UPDATE)
    public R<SpreadValidationResultDto> updateProcBusData(@ApiParam(name = "data", value = "待更新数据", required = true)
                                                          @RequestBody @Validated ValidateList<DiffFormSpreadProc> data) {
        SpreadValidationResultDto result = new SpreadValidationResultDto();
        if (data.stream().anyMatch(item -> SpreadConstant.BEARER_CUSTOM_RESETTLEMENT.equals(item.getBearer()))) {
            //重出结算处理逻辑
            if (handleSpreadService.handleSpreadResettlement(data.getFirst().getBusinessId())) {
                // 更新差异明细数据成功
                result.setSuccess(true);
                return R.ok(result, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
            } else {
                // 更新差异明细数据失败
                result.setSuccess(false);
                return R.fail(result, MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
            }
        } else {
            CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(data.getFirst().getBusinessId());
            // 判断是否必须关联价策，取配置表-xinpu20260105
            boolean beMustRppi = handleSpreadService.isMustRppiRelation(head);
            if (spreadProcService.updateProcDataByGroupNoBatch(head, data, beMustRppi, result)) {
                // 更新差异明细数据成功
                return R.ok(result, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
            } else {
                // 更新差异明细数据失败
                return R.fail(result, MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
            }
        }
    }

    @ApiOperation(value = "批量更新：差异承担方，业务原因和订单原因", httpMethod = "PUT")
    @PutMapping("/proc/batch/{businessId}")
    @Log(title = "批量更新差异明细", businessType = BusinessType.UPDATE)
    public R updateBatchProcBusData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                    @PathVariable("businessId") String businessId,
                                    @ApiParam(name = "data", value = "待更新数据", required = true)
                                    @RequestBody SpreadProcBatchUpdateVo data) {
        if (!SpreadUtil.containsResettlement(data.getUpdateList())) {
            //非重出结算逻辑
            CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
            // 判断是否必须关联价策，不再取配置表，都必须关联-xinpu20260105
            boolean beMustRppi = handleSpreadService.isMustRppiRelation(head);
            if (spreadProcService.updateProcDataBatch(head, data, beMustRppi)) {
                // 批量更新差异明细数据成功
                return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
            } else {
                // 批量更新差异明细数据失败
                return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
            }
        } else {
            //重出结算处理逻辑
            if (handleSpreadService.handleSpreadResettlement(businessId)) {
                // 批量更新差异明细数据成功
                return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
            } else {
                // 批量更新差异明细数据失败
                return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
            }
        }
    }

    @ApiOperation(value = "流程结束前校验", httpMethod = "GET")
    @GetMapping("/verification/{businessId}")
    public R<SpreadValidationResultDto> verifyProcData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                       @PathVariable("businessId") String businessId) {
        // 查询价策数据
        if (SpreadUtil.isResettlement(businessId)) {
            SpreadValidationResultDto result = new SpreadValidationResultDto();
            result.setSuccess(true);
            return R.ok(result);
        } else {
            List<DiffFormSpreadRppi> rppiList = spreadRppiService.searchByBusinessId(businessId, null);
            return handleSpreadService.verifyProcData(businessId, rppiList);
        }
    }

    @ApiOperation(value = "导出差异数据Excel", httpMethod = "POST")
    @PostMapping("/proc/excel/{businessId}")
    public void exportProcData(HttpServletResponse response,
                               @ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable("businessId") String businessId,
                               @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                               @RequestBody DiffFormSpreadProcExportVO body) {
        Map<String, List<DicDataDto>> dicData = DictUtil.getDicData(
                DictConstant.ARCR_YES_NO,
                DictConstant.SPREAD_DIFF_BEARER,
                DictConstant.SPREAD_DIFF_REASONS);
        EasyExcelUtil<DiffFormSpreadProc> util = new EasyExcelUtil<>(DiffFormSpreadProc.class);
        Map<String, String> acrcYesNoMap = dicData.get(StringUtils.toCamelCase(DictConstant.ARCR_YES_NO))
                .stream()
                .collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
        Map<String, String> bearerMap = dicData.get(StringUtils.toCamelCase(DictConstant.SPREAD_DIFF_BEARER))
                .stream()
                .collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
        Map<String, String> diffReasonsMap = dicData.get(StringUtils.toCamelCase(DictConstant.SPREAD_DIFF_REASONS))
                .stream()
                .collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
        // 默认勾选数据
        String sheetName = "差异数据-勾选数据";
        List<TableColumn> columns = body.getColumns();
        List<DiffFormSpreadProc> data = body.getData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "差异数据-所有数据";
            // 根据业务单号查询行项目数据
            data = spreadProcService.searchByBusinessId(businessId);

            // 赋值描述
            for (int i = 0; i < data.size(); i++) {
                DiffFormSpreadProc item = data.get(i);
                item.setItemNum(i + 1);
                int rppiFlag = NumberUtil.nullToZero(item.getRppiFlag());
                int tailFlag = NumberUtil.nullToZero(item.getTailFlag());
                item.setBearerTxt(bearerMap.get(item.getBearer()));
                item.setDiffReasonTxt(diffReasonsMap.get(item.getDiffReason()));
                item.setRppiFlagTxt(acrcYesNoMap.get("" + rppiFlag));
                item.setTailFlagTxt(acrcYesNoMap.get("" + tailFlag));
            }
        }
        util.exportEasyExcelWithHeaders(response, data, columns, sheetName);
    }

    @ApiOperation(value = "导出关联的价策单数据Excle", httpMethod = "POST")
    @PostMapping("/rppi/excel/{businessId}")
    public void exportRppiData(HttpServletResponse response,
                               @ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable("businessId") String businessId,
                               @RequestBody List<TableColumn> columns) {
        // 默认勾选数据
        String sheetName = "关联价策";
        List<DiffFormSpreadRppi> data = spreadRppiService.searchByBusinessId(businessId, null);

        EasyExcelUtil<DiffFormSpreadRppi> util = new EasyExcelUtil<>(DiffFormSpreadRppi.class);
        util.exportEasyExcelWithHeaders(response, data, columns, sheetName);
    }

    @ApiOperation(value = "转换差异数据", httpMethod = "POST")
    @PostMapping("/procData/{businessId}")
    @Log(title = "转换差异数据", businessType = BusinessType.UPDATE)
    public R convertProcData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @PathVariable("businessId") String businessId) {
        // 根据业务单号生成差异数据
        return handleSpreadService.generateProcData(businessId);
    }

    @ApiOperation(value = "转换借贷项数据", httpMethod = "POST")
    @PostMapping("/loan/{businessId}")
    @Log(title = "转换借贷项数据", businessType = BusinessType.UPDATE)
    public R convertLoanData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @PathVariable("businessId") String businessId) {
        // 根据业务单号生成借贷项数据
        return handleSpreadService.generateSoData(businessId);
    }

    @ApiOperation(value = "计算价差流程的相关金额", httpMethod = "PUT")
    @PutMapping("/totalAmout/{businessId}")
    @Log(title = "计算价差流程的相关金额", businessType = BusinessType.UPDATE)
    public R countSpreadAmount(@ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable("businessId") String businessId) {
        return R.ok(handleSpreadService.countSpreadAmount(businessId));
    }

    @ApiOperation(value = "查询业务原因", httpMethod = "POST")
    @PostMapping("/businessReason/{businessId}")
    public R<List<CfgLoanBusinessReason>> searchCfgLoanBusinessReason(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                      @PathVariable("businessId") String businessId,
                                                                      @ApiParam(name = "voData", value = "查询条件", required = true)
                                                                      @RequestBody LoanBusinessReasonVo voData) {
        // 价差流程默认只带出“xxx-发票折扣不显示”（前置+非前置）
        CfgLoanBusinessReason cbrFilter = voData.getQueryFilter();
        if (ObjectUtil.isNull(cbrFilter)) {
            cbrFilter = new CfgLoanBusinessReason();
        }
        cbrFilter.setOrderType(SpreadConstant.ORDER_TYPE_013);
        voData.setQueryFilter(cbrFilter);
        return R.ok(cbrService.searchCfgLoanBusinessReason(voData));
    }

    @ApiOperation(value = "价差重出结算处理", httpMethod = "POST")
    @PostMapping("/resettlement/{businessId}")
    public R resettlement(@ApiParam(name = "businessId", value = "业务单号", required = true)
                          @PathVariable("businessId") String businessId) {
        if (handleSpreadService.handleSpreadResettlement(businessId)) {
            // 更新差异明细数据成功
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            // 更新差异明细数据失败
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    /**
     * @MethodName: refreshLoanData
     * @Description: 刷新价差流程借贷项数据
     * @Author: yangmingrui
     * @Date: 2025/7/10 13:12
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "刷新价差流程借贷项数据", httpMethod = "POST")
    @Log(title = "刷新价差流程借贷项数据", businessType = BusinessType.OTHER)
    @PostMapping("/refreshLoanData/{businessId}")
    public R refreshLoanData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @PathVariable("businessId") String businessId) {
        handleSpreadService.refreshSpreadLoanData(businessId);
        return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
    }

    /**
     * @MethodName: checkLoanData
     * @Description: 验证价差流程借贷项数据
     * @Author: yangmingrui
     * @Date: 2025-7-10 13:30:55
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "刷新价差流程借贷项数据", httpMethod = "POST")
    @Log(title = "验证价差流程借贷项数据", businessType = BusinessType.OTHER)
    @PostMapping("/checkLoanData/{businessId}")
    public R checkLoanData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                           @PathVariable("businessId") String businessId) {
        String checkStr = handleSpreadService.checkLoanData(businessId);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(null, checkStr);
        }
        return R.ok();
    }

    @ApiOperation(value = "重新生成价差业务数据", httpMethod = "POST")
    @PostMapping("/reGenerateProcData/{businessId}")
    public R reGenerateProcData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                @PathVariable("businessId") String businessId) {
        return handleSpreadService.reGenerateProcData(businessId);
    }

    @ApiOperation(value = "更新价策数据", httpMethod = "PUT")
    @PutMapping("/proc/rppiData/{businessId}")
    @Log(title = "更新价策数据", businessType = BusinessType.UPDATE)
    public R updateProcRppiData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                @PathVariable("businessId") String businessId,
                                @ApiParam(name = "data", value = "待更新数据", required = true)
                                @RequestBody DiffFormSpreadProc data) {
        spreadProcService.saveProcRppiData(businessId, data);
        return R.ok();
    }
    
    @ApiOperation(value = "自动匹配价策", httpMethod = "POST")
    @PostMapping("/autoMatchPrice/{businessId}")
    @Log(title = "自动匹配价策", businessType = BusinessType.UPDATE)
    public R autoMatchPrice(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                @PathVariable("businessId") String businessId) {
        handleSpreadService.autoMatchPrice(businessId);
        return R.ok();
    }
}
