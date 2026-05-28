package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.service.IAcrcWebLockService;
import cn.wilmar.acrc.service.IHandleStacBillFeeService;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description: 账扣费用接口类
 * @Author: xinpu
 * @Date: 2026-03-02 15:05
 * @Version: v1.0
 **/
@RestController
@RequestMapping("/stacBillFee")
@Slf4j
@Api(tags = "账扣费用接口类")
@RequiredArgsConstructor
public class StacBillFeeController extends BaseController {
    private final IHandleStacBillFeeService handleStacBillFeeService;
    private final IAcrcWebLockService lockService;

    @ApiOperation(value = "创建账扣费用流程", httpMethod = "POST")
    @PostMapping("/createBill")
    @Log(title = "创建账扣费用流程", businessType = BusinessType.INSERT)
    public R<String> createForm(@ApiParam(name = "data", value = "账扣费用流程数据", required = true)
                                @RequestBody @Validated StacBillFeeDto data) {
        try {
            String businessId = handleStacBillFeeService.createForm(data);
            return R.ok(businessId);
        } catch (Exception e) {
            log.error("创建账扣费用流程失败", e);
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation(value = "创建草稿-测试用", httpMethod = "POST")
    @PostMapping("/createDraft")
    public R<String> createDraft(@ApiParam(name = "data", value = "账扣费用流程数据", required = true)
                                 @RequestBody @Validated StacBillFeeDto data) {
        try {
            String businessId = handleStacBillFeeService.createDraft(data);
            return R.ok(businessId);
        } catch (Exception e) {
            log.error("创建账扣费用流程失败", e);
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation(value = "删除账扣费用拆分行数据", httpMethod = "DELETE")
    @DeleteMapping("/items")
    @Log(title = "删除账扣费用数据", businessType = BusinessType.DELETE)
    public R<String> deleteItems(@ApiParam(name = "itemList", value = "待删除拆分行数据", required = true)
                                 @RequestBody List<StacFormBillFeeItem> itemList) {
        try {
            handleStacBillFeeService.deleteItems(itemList);
            return R.ok("删除成功");
        } catch (Exception e) {
            log.error("删除账扣费用数据失败", e);
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation(value = "新增或更新数据数据", httpMethod = "PUT")
    @PutMapping("/items")
    @Log(title = "新增或更新数据数据", businessType = BusinessType.UPDATE)
    public R<String> saveOrUpdateItems(@ApiParam(name = "itemList", value = "新增或更新数据数据", required = true)
                                       @RequestBody List<StacFormBillFeeItem> itemList) {
        try {
            handleStacBillFeeService.saveOrUpdateItems(itemList);
            return R.ok("保存成功");
        } catch (Exception e) {
            log.error("保存账扣费用流程失败", e);
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation(value = "根据业务单号查询账扣费用业务表头数据", httpMethod = "GET")
    @GetMapping("/busHead/{businessId}")
    public R<StacFormBillFeeHead> queryBusHead(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                               @PathVariable("businessId") String businessId) {
        return R.ok(handleStacBillFeeService.queryBusHead(businessId));
    }

    @ApiOperation(value = "根据业务单号查询账扣费用明细", httpMethod = "POST")
    @PostMapping("/items/{businessId}")
    public TableDataInfo<StacFormBillFeeItem> queryItems(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                         @PathVariable("businessId") String businessId,
                                                         @ApiParam(name = "dataType", value = "查询的数据类型")
                                                         @RequestParam(value = "dataType", required = false) String dataType,
                                                         @ApiParam(name = "businessId", value = "过滤条件", required = true)
                                                         @RequestBody Map<String, MultiVauleFilterVo> filter) {
        startPage();
        return getDataTable(handleStacBillFeeService.queryItems(businessId, dataType, filter));
    }

    @ApiOperation(value = "导出账扣费用明细", httpMethod = "POST")
    @PostMapping("/export/stacItemData/{businessId}")
    public void exportItems(@ApiParam(name = "response", value = "响应对象")
                            HttpServletResponse response,
                            @ApiParam(name = "businessId", value = "业务单号", required = true)
                            @PathVariable("businessId") String businessId,
                            @ApiParam(name = "dataType", value = "查询的数据类型")
                            @RequestParam(value = "dataType", required = false) String dataType,
                            @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                            @RequestBody StacFormBillFeeItemExportDto body) {
        handleStacBillFeeService.exportItems(response, businessId, dataType, body);
    }

    @ApiOperation(value = "账扣费用查询合同条款清单", httpMethod = "POST")
    @PostMapping("/contractTerm")
    public R<List<ContractTermDetailDTO>> queryContractTerm(@ApiParam(name = "filter", value = "查询条件", required = true)
                                                            @RequestBody @Validated ContractTermFilterVO filter) {
        if (ObjectUtil.isNull(filter)) {
            return R.ok();
        }

        List<String> dateList = filter.getDateList();
        if (CollUtil.isEmpty(dateList) || dateList.stream().allMatch(StringUtils::isEmpty)) {
            return R.ok();
        }

        List<ContractTermDetailDTO> list = handleStacBillFeeService.queryContractTerm(filter);
        if (CollUtil.isEmpty(list)) {
            return R.ok(new ArrayList<>());
        }

        TicketDiscountUtils.convertContractDetailDesc(true, list);
        return R.ok(list);
    }

    @ApiOperation(value = "确定合同条款", httpMethod = "POST")
    @PostMapping("/confirmContractTerm/{itemId}")
    @Log(title = "确定合同条款", businessType = BusinessType.UPDATE)
    public R<String> confirmContractTerm(@ApiParam(name = "itemId", value = "费用行Id", required = true)
                                         @PathVariable("itemId") Long itemId,
                                         @ApiParam(name = "termItem", value = "合同条款数据", required = true)
                                         @RequestBody @Validated ContractTermDetailConfirmDTO termItem) {
        return R.ok(handleStacBillFeeService.confirmContractTerm(itemId, termItem));
    }

    @ApiOperation(value = "删除合同条款", httpMethod = "DELETE")
    @DeleteMapping("/confirmContractTerm/{itemId}")
    @Log(title = "删除合同条款", businessType = BusinessType.DELETE)
    public R<String> deleteContractTerm(@ApiParam(name = "itemId", value = "费用行Id", required = true)
                                        @PathVariable("itemId") Long itemId) {
        return R.ok(handleStacBillFeeService.deleteContractTerm(itemId));
    }

    @ApiOperation(value = "查询合同条款详情", httpMethod = "GET")
    @GetMapping("/contractTermDetail")
    public R<ContractTermDetailDTO> queryContractTerm(@ApiParam(name = "orderId", value = "内部审批单号", required = true)
                                                      @RequestParam("orderId") String orderId,
                                                      @ApiParam(name = "contractTermsId", value = "合同条款编号", required = true)
                                                      @RequestParam("contractTermsId") String contractTermsId,
                                                      @ApiParam(name = "contractTermsSubId", value = "合同条款附加编号", required = true)
                                                      @RequestParam("contractTermsSubId") String contractTermsSubId) {
        return R.ok(handleStacBillFeeService.showContractTermDetail(orderId, contractTermsId, contractTermsSubId));
    }

    @ApiOperation(value = "查询合同条款坎级清单", httpMethod = "POST")
    @PostMapping("/contractTermLevel")
    public R<List<RebateAchievementDataDTO>> queryContractTermLevel(@ApiParam(name = "item", value = "账扣费用数据", required = true)
                                                                    @RequestBody StacFormBillFeeItem item) {
        return R.ok(handleStacBillFeeService.queryContractTermLevel(item));
    }

    @ApiOperation(value = "确定返利达成坎级接口", httpMethod = "POST")
    @PostMapping("/confirmRebateAchievement/{itemId}")
    @Log(title = "确定返利达成坎级接口", businessType = BusinessType.UPDATE)
    public R<String> confirmRebateAchievement(@ApiParam(name = "itemId", value = "账扣费用数据id", required = true)
                                              @PathVariable("itemId") Long itemId,
                                              @ApiParam(name = "data", value = "返利达成数据", required = true)
                                              @RequestBody RebateAchievementDataDTO data) {
        return R.ok(handleStacBillFeeService.confirmRebateAchievement(itemId, data));
    }

    @ApiOperation(value = "查询活动单和基本促销费", httpMethod = "POST")
    @PostMapping("/applyFormInfo")
    public R<List<BillDiscountApplyFormInfoDto>> queryActAndCbpaData(@RequestBody BillDiscountApplyFormVO filterVo) {
        return R.ok(handleStacBillFeeService.queryActAndCbpaData(filterVo));
    }

    @ApiOperation(value = "确定活动单", httpMethod = "POST")
    @PostMapping("/confirmAct/{itemId}")
    @Log(title = "确定活动单", businessType = BusinessType.UPDATE)
    public R<String> confirmAct(@ApiParam(name = "itemId", value = "账扣费用数据id", required = true)
                                @PathVariable("itemId") Long itemId,
                                @ApiParam(name = "data", value = "活动单数据", required = true)
                                @RequestBody @Validated List<BillDiscountApplyFormInfoDto> actItemList) {
        return R.ok(handleStacBillFeeService.confirmAct(itemId, actItemList));
    }

    @ApiOperation(value = "根据：销售组织，事业部，客户查询可关联对账批次", httpMethod = "GET")
    @GetMapping("/acrcBatch")
    public R<List<StacFeeAcrcBatchVo>> queryAcctBatch(@ApiParam(name = "saleOrg", value = "销售组织", required = true)
                                                      @RequestParam("saleOrg") String saleOrg,
                                                      @ApiParam(name = "bu", value = "事业部", required = true)
                                                      @RequestParam("bu") String bu,
                                                      @ApiParam(name = "cust", value = "客户", required = true)
                                                      @RequestParam("cust") String cust) {
        return R.ok(handleStacBillFeeService.queryAcctBatchData(saleOrg, bu, cust));
    }

    @ApiOperation(value = "确认关联对账批次", httpMethod = "POST")
    @PostMapping("/confirmAcctBatch/{itemId}")
    @Log(title = "确认关联对账批次", businessType = BusinessType.UPDATE)
    public R<Boolean> confirmAcctBatch(@ApiParam(name = "itemId", value = "账扣费用数据id", required = true)
                                       @PathVariable("itemId") Long itemId,
                                       @ApiParam(name = "data", value = "关联对账批次数据", required = true)
                                       @RequestBody @Validated List<StacFeeAcrcBatchVo> acctBatchData) {
        return R.ok(handleStacBillFeeService.confirmAcctBatch(itemId, acctBatchData));
    }

    @ApiOperation(value = "删除关联对账批次", httpMethod = "DELETE")
    @DeleteMapping("/acctBatch/{itemId}")
    @Log(title = "删除关联对账批次", businessType = BusinessType.DELETE)
    public R<Boolean> deleteAcctBatch(@ApiParam(name = "itemId", value = "账扣费用数据id", required = true)
                                      @PathVariable("itemId") Long itemId) {
        return R.ok(handleStacBillFeeService.deleteAcctBatch(itemId));
    }

    @ApiOperation(value = "查询单据可发起扣费差异流程的账扣费用数据", httpMethod = "GET")
    @GetMapping("/items/reductionDiffData/{businessId}")
    public R<List<StacFormBillFeeItem>> queryReductionDiffBillFeeData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                      @PathVariable("businessId") String businessId) {
        // 根据业务单号查询需发起扣费差异审批流程的数据（仅查询未发起过扣费差异审批流程的数据）
        return R.ok(handleStacBillFeeService.queryReductionDiffBillFeeData(businessId));
    }

    @ApiOperation(value = "校验扣费差异流程的账扣费用数据", httpMethod = "POST")
    @PostMapping("/items/checkReductionDiffData")
    public R<Boolean> checkReductionDiffData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                             @RequestBody List<StacFormBillFeeItem> items) {
        // 有审批完成的，返还true，有审批中的500错误。
        return R.ok(handleStacBillFeeService.checkReductionDiffData(items));
    }

    @ApiOperation(value = "发起扣费差异审批流程", httpMethod = "POST")
    @PostMapping("/startReductionDiff/{businessId}")
    @Log(title = "触发扣费差异审批流程", businessType = BusinessType.OTHER)
    public R<Boolean> startReductionDiff(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                         @PathVariable("businessId") String businessId,
                                         @ApiParam(name = "data", value = "待处理数据", required = true)
                                         @RequestBody @Validated StacFeeReductionDiffDto data) {
        if (lockService.isLocked(businessId)) {
            return R.fail(MessageFormat.format("单据{0}正在后台处理中，请稍后刷新后再试!", businessId));
        }
        return R.ok(handleStacBillFeeService.startReductionDiffProc(businessId, data), "触发扣费差异审批流程成功！");
    }

    @ApiOperation(value = "报销按钮校验接口", httpMethod = "POST")
    @PostMapping("/reimburse/dataCheck/{businessId}")
    public R<List<StacFormBillFeeItem>> checkReimburseData(@ApiParam(name = "businessId", value = "单据号", required = true)
                                                           @PathVariable String businessId,
                                                           @ApiParam(name = "items", value = "勾选的费用明细数据", required = true)
                                                           @RequestBody @Validated List<StacFormBillFeeItem> items) {
        return R.ok(handleStacBillFeeService.checkReimburseData(businessId, items));
    }

    @ApiOperation(value = "生成报销单草稿", httpMethod = "POST")
    @PostMapping("/reimburse/confirm/{businessId}")
    @Log(title = "生成报销单草稿", businessType = BusinessType.OTHER)
    public R<String> saveReimburse(@ApiParam(name = "businessId", value = "单据号", required = true)
                                   @PathVariable String businessId,
                                   @ApiParam(name = "data", value = "待报销数据", required = true)
                                   @RequestBody @Validated ReimburseDataVO data) {
        return R.ok(handleStacBillFeeService.saveReimburse(businessId, data));
    }

    @ApiOperation(value = "查询EPM可关联报销单接口", httpMethod = "POST")
    @PostMapping("/relateReimburse/list/{businessId}")
    public R<List<EpmReimburseVo>> queryEpmRelateReimburseList(@ApiParam(name = "businessId", value = "单据号", required = true)
                                                               @PathVariable String businessId,
                                                               @ApiParam(name = "item", value = "当前费用明细数据", required = true)
                                                               @RequestBody StacFormBillFeeItem item) {
        return R.ok(handleStacBillFeeService.queryEpmRelateReimburseList(businessId, item));
    }

    @ApiOperation(value = "确定关联报销接口", httpMethod = "POST")
    @PostMapping("/relateReimburse/confirm/{itemId}")
    @Log(title = "确定关联报销接口", businessType = BusinessType.UPDATE)
    public R<String> relateReimburseConfirm(@ApiParam(name = "itemId", value = "账扣费用数据id", required = true)
                                            @PathVariable("itemId") Long itemId,
                                            @ApiParam(name = "items", value = "勾选的费用明细数据", required = true)
                                            @RequestBody List<EpmReimburseVo> epmReimburseList) {

        return R.ok(handleStacBillFeeService.saveRelateReimburse(itemId, epmReimburseList));
    }

    @ApiOperation(value = "删除已关联报销单接口", httpMethod = "DELETE")
    @DeleteMapping("/relateReimburse/related")
    @Log(title = "删除已关联报销单接口", businessType = BusinessType.DELETE)
    public R<String> relateReimburseDelete(@ApiParam(name = "items", value = "勾选的费用明细数据", required = true)
                                           @RequestBody List<DiffFormBillReimbRelation> items) {
        return R.ok(handleStacBillFeeService.deleteRelateReimburse(items));
    }

    @ApiOperation(value = "根据行项目id查询报销单信息接口", httpMethod = "GET")
    @GetMapping("/reimburse/related/{itemId}")
    public R<List<DiffFormBillReimbRelation>> getReimburseInfor(@ApiParam(name = "itemId", value = "行项目id", required = true)
                                           @PathVariable("itemId") Long itemId) {
        return R.ok(handleStacBillFeeService.getReimburseInfor(itemId));
    }

    @ApiOperation(value = "查询待关联返还接口", httpMethod = "POST")
    @PostMapping("/relateReturn/todo/list/{businessId}")
    public R<List<StacFormBillFeeItem>> queryRelateReturn(@ApiParam(name = "businessId", value = "单据号", required = true)
                                                          @PathVariable String businessId,
                                                          @ApiParam(name = "bu", value = "事业部")
                                                          @RequestParam("bu") String bu,
                                                          @ApiParam(name = "relateBid", value = "查询待关联的业务单号")
                                                          @RequestParam("relateBid") String relateBid,
                                                          @ApiParam(name = "items", value = "账扣费用明细行数据", required = true)
                                                          @RequestBody @Valid List<StacFormBillFeeItem> items) {
        return R.ok(handleStacBillFeeService.queryToRelateReturnList(businessId, items, bu, relateBid));
    }

    @ApiOperation(value = "确定关联返还数据接口", httpMethod = "POST")
    @PostMapping("/relateReturn/confirm/{businessId}")
    @Log(title = "确定关联返还数据接口", businessType = BusinessType.UPDATE)
    public R<String> relateReturnConfirm(@ApiParam(name = "businessId", value = "单据号", required = true)
                                         @PathVariable String businessId,
                                         @ApiParam(name = "items", value = "勾选的费用明细数据", required = true)
                                         @RequestBody @Validated StacFeeRelateReturnDto data) {
        return R.ok(handleStacBillFeeService.relateReturnConfirm(businessId, data));
    }

    @ApiOperation(value = "查询已关联数据清单接口", httpMethod = "POST")
    @PostMapping("/relateReturn/related/list")
    public R<List<DiffFormFeeAssociation>> queryRelateReturnList(@ApiParam(name = "item", value = "待查询的明细数据", required = true)
                                                                 @RequestBody StacFormBillFeeItem item) {
        return R.ok(handleStacBillFeeService.queryRelatedReturnList(item));
    }

    @ApiOperation(value = "删除已关联返还数据接口", httpMethod = "DELETE")
    @DeleteMapping("/relateReturn/related")
    @Log(title = "删除已关联返还数据接口", businessType = BusinessType.DELETE)
    public R<String> deleteRelateReturn(@ApiParam(name = "item", value = "待删除的关联数据", required = true)
                                        @RequestBody List<DiffFormFeeAssociation> items) {
        return R.ok(handleStacBillFeeService.deleteRelateReturn(items));
    }

    @ApiOperation(value = "01业务（确认&处理费用）同意时校验接口", httpMethod = "POST")
    @PostMapping("/dataCheck/agree/{businessId}")
    public R<Boolean> checkAgree(@ApiParam(name = "businessId", value = "单据号", required = true)
                                 @PathVariable String businessId) {
        return R.ok(handleStacBillFeeService.checkAgree(businessId));
    }

    @ApiOperation(value = "01-1业务（确认费用）节点提交时校验接口", httpMethod = "POST")
    @PostMapping("/dataCheck/confirmFee/{businessId}")
    public R<Boolean> checkConfirmFee(@ApiParam(name = "businessId", value = "单据号", required = true)
                                      @PathVariable String businessId) {
        return R.ok(handleStacBillFeeService.checkConfirmFee(businessId));
    }

    @ApiOperation(value = "01-2业务（处理费用）节点提交时校验接口", httpMethod = "POST")
    @PostMapping("/dataCheck/handleFee/{businessId}")
    public R<Boolean> checkHandleFee(@ApiParam(name = "businessId", value = "单据号", required = true)
                                     @PathVariable String businessId) {
        return R.ok(handleStacBillFeeService.checkHandleFee(businessId));
    }

    @ApiOperation(value = "02共享（暂扣款、押金保证金审核）", httpMethod = "POST")
    @PostMapping("/dataCheck/tempDeduction/{businessId}")
    public R<Boolean> checkTempDeduction(@ApiParam(name = "businessId", value = "单据号", required = true)
                                         @PathVariable String businessId) {
        return R.ok(handleStacBillFeeService.checkTempDeduction(businessId));
    }

    @ApiOperation(value = "02共享（确认返利达成坎级）", httpMethod = "POST")
    @PostMapping("/dataCheck/rebateLevel/{businessId}")
    public R<Boolean> checkRebateLevel(@ApiParam(name = "businessId", value = "单据号", required = true)
                                       @PathVariable String businessId) {
        return R.ok(handleStacBillFeeService.checkRebateLevel(businessId));
    }

    @ApiOperation(value = "账扣费用拆分校验", httpMethod = "POST")
    @PostMapping("/item/dataCheck/split/{checkType}")
    @Log(title = "账扣费用拆分校验", businessType = BusinessType.OTHER)
    public R<Boolean> checkItemSplit(@ApiParam(name = "checkType", value = "校验类型", required = true)
                                     @PathVariable String checkType,
                                     @ApiParam(name = "item", value = "勾选的差异明细数据", required = true)
                                     @RequestBody StacFormBillFeeItem item) {
        return R.ok(handleStacBillFeeService.checkSplit(checkType, item));
    }

    @ApiOperation(value = "测试初始记账", httpMethod = "POST")
    @PostMapping("/initAcct")
    public R<Boolean> initAcct(@ApiParam(name = "businessId", value = "单据号", required = true)
                               @RequestParam String businessId) {
        handleStacBillFeeService.handleMqInitAcct(businessId);
        return R.ok(true);
    }

    @ApiOperation(value = "发起特殊红字流程", httpMethod = "POST")
    @PostMapping("/creditInvoice/start")
    @Log(title = "发起特殊红字流程", businessType = BusinessType.OTHER)
    public R<String> startCreditInvoice(@ApiParam(name = "items", value = "费用明细行", required = true)
                                        @RequestBody List<StacFormBillFeeItem> items) {
        return R.ok(handleStacBillFeeService.startCreditInvoice(items));
    }

    @ApiOperation(value = "删除关联特殊红字单号", httpMethod = "DELETE")
    @DeleteMapping("/creditInvoice/{itemId}")
    @Log(title = "删除关联特殊红字单号", businessType = BusinessType.DELETE)
    public R<String> deleteCreditInvoice(@ApiParam(name = "itemId", value = "费用行Id", required = true)
                                         @PathVariable("itemId") Long itemId) {
        return R.ok(handleStacBillFeeService.deleteCreditInvoice(itemId));
    }

    @ApiOperation(value = "接收SAP返回的错扣暂扣款清账结果", httpMethod = "POST")
    @PostMapping("/receiveClearResult")
    @Log(title = "接收SAP错扣暂扣款清账结果", businessType = BusinessType.UPDATE)
    public EsbReturnMsg receiveClearResult(@ApiParam(name = "input", value = "SAP返回的清账结果行项目列表", required = true)
                                           @RequestBody @Validated ValidateList<VbelnItemDTO> input) {
        return handleStacBillFeeService.receiveStacBillFeeClearResult(input);
    }
}