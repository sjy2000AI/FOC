package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.Fssc2ReturnMessage;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.DiffFormAccountItem;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.DiffFormBillMrtl;
import cn.wilmar.acrc.domain.DiffFormBillReimbRelation;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.domain.dto.BillDiscountApplyFormInfoDto;
import cn.wilmar.acrc.domain.dto.BillDiscountMergeRuleDTO;
import cn.wilmar.acrc.domain.dto.ContractTermDetailDTO;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.dto.Fssc2RelatedReturnDataDTO;
import cn.wilmar.acrc.domain.dto.MrtlAllocDTO;
import cn.wilmar.acrc.domain.dto.RuleResultMsg;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceInputDTO;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceOutputDetailDTO;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.BillDiscountApplyFormVO;
import cn.wilmar.acrc.domain.vo.ContractTermFilterVO;
import cn.wilmar.acrc.domain.vo.DiffFormAccountItemExportVO;
import cn.wilmar.acrc.domain.vo.DiffFormOtherBillItemVO;
import cn.wilmar.acrc.domain.vo.HandleReductionDiffVO;
import cn.wilmar.acrc.domain.vo.MrtlAllocFilterVo;
import cn.wilmar.acrc.domain.vo.ReimburseDataVO;
import cn.wilmar.acrc.domain.vo.RelateReturnData;
import cn.wilmar.acrc.domain.vo.RelateReturnFilterVO;
import cn.wilmar.acrc.domain.vo.RelateReturnResultVO;
import cn.wilmar.acrc.service.IAcrcWebLockService;
import cn.wilmar.acrc.service.IDiffFormAccountItemService;
import cn.wilmar.acrc.service.IDiffFormBillItemService;
import cn.wilmar.acrc.service.IDiffFormBillReimbRelationService;
import cn.wilmar.acrc.service.IExternalInterfaceService;
import cn.wilmar.acrc.service.IFssc2Service;
import cn.wilmar.acrc.service.IHandleBillAutoMrtlService;
import cn.wilmar.acrc.service.IHandleBillItemService;
import cn.wilmar.acrc.service.IHandleBillManualMrtlService;
import cn.wilmar.acrc.service.IRelateReturnService;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description: 票折接口类
 * @Author: xinpu
 * @Date: 2024-12-17 2:35
 * @Version: v1.0
 **/
@Api(tags = "票折接口")
@RestController
@RequestMapping("/bill")
public class BillDiscountController extends BaseController {

    private final IHandleBillItemService handleBillItemService;
    private final IHandleBillAutoMrtlService handleAutoMrtlService;
    private final IHandleBillManualMrtlService billHandleManualMrtlService;
    private final IExternalInterfaceService externalInterfaceService;
    private final IFssc2Service fssc2Service;
    private final IDiffFormAccountItemService diffFormAccountItemService;
    private final IDiffFormBillItemService diffFormBillItemService;
    private final IRelateReturnService relateReturnService;
    private final IDiffFormBillReimbRelationService diffFormBillReimbRelationService;
    private final IAcrcWebLockService lockService;

    @Autowired
    public BillDiscountController(IHandleBillItemService handleBillItemService,
                                  IHandleBillAutoMrtlService handleAutoMrtlService,
                                  IHandleBillManualMrtlService billHandleManualMrtlService,
                                  IExternalInterfaceService externalInterfaceService,
                                  IFssc2Service fssc2Service,
                                  IDiffFormAccountItemService diffFormAccountItemService,
                                  IDiffFormBillItemService diffFormBillItemService,
                                  IRelateReturnService relateReturnService,
                                  IDiffFormBillReimbRelationService diffFormBillReimbRelationService, IAcrcWebLockService lockService) {
        this.handleBillItemService = handleBillItemService;
        this.handleAutoMrtlService = handleAutoMrtlService;
        this.billHandleManualMrtlService = billHandleManualMrtlService;
        this.externalInterfaceService = externalInterfaceService;
        this.fssc2Service = fssc2Service;
        this.diffFormAccountItemService = diffFormAccountItemService;
        this.diffFormBillItemService = diffFormBillItemService;
        this.relateReturnService = relateReturnService;
        this.diffFormBillReimbRelationService = diffFormBillReimbRelationService;
        this.lockService = lockService;
    }

    @ApiOperation(value = "获取票折流程下拉框选项", httpMethod = "GET")
    @GetMapping("/initData")
    public R<Map<String, List<DicDataDto>>> pageInitData() {
        // 扣款类型，差异承担方，是否卖场一次性扣除
        return R.ok(handleBillItemService.pageInitData());
    }

    @ApiOperation(value = "触发扣费差异审批弹窗下拉框选项", httpMethod = "POST")
    @PostMapping("/triggerDiffInitData")
    public R<Map<String, List<DicDataDto>>> triggerDiffInitData(@ApiParam(name = "input", value = "票折行项目数据", required = true)
                                                             @RequestBody DiffFormBillItem input) {
        // 触发扣费差异审批弹窗下拉框选项
        return R.ok(handleBillItemService.triggerDiffInitData(input));
    }

    @ApiOperation(value = "根据id删除行项目拆分行", httpMethod = "DELETE")
    @DeleteMapping("/item/{ids}")
    @Log(title = "删除票折差异数据拆分行", businessType = BusinessType.DELETE)
    public R<Boolean> deleteSplitItem(@ApiParam(name = "ids", value = "自增ID数组", required = true)
                                      @PathVariable Long[] ids) {
        String businessId = TicketDiscountUtils.getBizIdByIdList(ids);
        if(lockService.isLocked(businessId)){
            return R.fail(MessageFormat.format("单据{0}正在后台处理中，请稍后刷新后再试!", businessId));
        }
        return R.ok(handleBillItemService.deleteSplitItem(ids));
    }

    @ApiOperation(value = "保存或更新票折差异数据", httpMethod = "POST")
    @PostMapping("/item/{businessId}")
    @Log(title = "保存或更新票折差异数据", businessType = BusinessType.UPDATE)
    public R<Boolean> saveOrUpdateItemData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                           @PathVariable String businessId,
                                           @ApiParam(name = "items", value = "差异明细数据", required = true)
                                           @RequestBody @Validated ValidateList<DiffFormBillItem> items) {
        if(lockService.isLocked(businessId)){
            return R.fail(MessageFormat.format("单据{0}正在后台处理中，请稍后刷新后再试!", businessId));
        }
        return R.ok(handleBillItemService.saveOrUpdateItemData(businessId, items));
    }

    @ApiOperation(value = "保存或更新票折差异数据", httpMethod = "POST")
    @PostMapping("/itemData/{businessId}")
    @Log(title = "更新票折费用行项目数据", businessType = BusinessType.UPDATE)
    public R<Boolean> saveOrUpdateItem(@ApiParam(name = "input", value = "票折行项目数据", required = true)
                                           @RequestBody DiffFormBillItem input) {
        return R.ok(diffFormBillItemService.saveOrUpdate(input));
    }

    @ApiOperation(value = "取消差异数据行项目", httpMethod = "PUT")
    @PutMapping("/item/cancel")
    @Log(title = "取消票折差异数据行项目", businessType = BusinessType.UPDATE)
    public R<Boolean> handleItemCancel(@ApiParam(name = "data", value = "差异数据行项目清单", required = true)
                                       @RequestBody @NotEmpty ValidateList<DiffFormBillItem> data) {
        return R.ok(handleBillItemService.handleItemCancel(data));
    }

    @ApiOperation(value = "恢复客户数据", httpMethod = "PUT")
    @PutMapping("/item/restore/{ids}")
    @Log(title = "恢复票折差异数据行项目", businessType = BusinessType.UPDATE)
    public R<Boolean> restoreItemStatus(@ApiParam(name = "ids", value = "自增ID数组", required = true)
                                        @PathVariable Long[] ids) {
        return R.ok(handleBillItemService.restoreItemStatus(ids));
    }

    @ApiOperation(value = "查询票折差异明细列表", httpMethod = "GET")
    @GetMapping("/item/list/{businessId}/{dataHandleType}")
    public TableDataInfo<DiffFormBillItem> getItemList(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                       @PathVariable String businessId,
                                                       @ApiParam(name = "dataHandleType", value = "数据处理类型：0-已取消，1-待确认，2-已确认", required = true)
                                                       @PathVariable int dataHandleType) {
        // 按拆分原始行分页查询差异数据
        startPage();
        List<DiffFormBillItem> list = handleBillItemService.getItemList(businessId, dataHandleType);
        TicketDiscountUtils.convertBillItemDesc(list);
        //解锁
        lockService.deleteLock(businessId);
        return getDataTable(list);
    }

    @ApiOperation(value = "确认差异节点提交前校验", httpMethod = "POST")
    @Log(title = "确认差异节点提交前校验", businessType = BusinessType.OTHER)
    @PostMapping("/item/dataCheck/confirmDiff/{businessId}")
    public R<Boolean> checkConfirmDiffData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                           @PathVariable String businessId) {
        handleBillItemService.confirmDifferencesItemData(businessId, true);
        return R.ok(true);
    }

    @ApiOperation(value = "处理差异校验节点提交前校验", httpMethod = "POST")
    @Log(title = "处理差异校验节点提交前校验", businessType = BusinessType.OTHER)
    @PostMapping("/item/dataCheck/handleDiff/{businessId}")
    public R<Boolean> checkHandleDiffData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                          @PathVariable String businessId) {
        handleBillItemService.checkHandleDiffData(businessId);
        return R.ok(true);
    }

    @ApiOperation(value = "确认返利节点提交前校验", httpMethod = "POST")
    @Log(title = "确认返利节点提交前校验", businessType = BusinessType.OTHER)
    @PostMapping("/item/dataCheck/confirmRebate/{businessId}")
    public R<Boolean> checkConfirmRebate(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                          @PathVariable String businessId) {
        handleBillItemService.checkConfirmRebate(businessId);
        return R.ok(true);
    }

    @ApiOperation(value = "确认返利节点提交前校验", httpMethod = "POST")
    @Log(title = "确认返利节点提交前校验", businessType = BusinessType.OTHER)
    @PostMapping("/item/dataCheck/fsscApprove/{businessId}")
    public R<Boolean> checkFsscApprove(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                         @PathVariable String businessId) {
        handleBillItemService.checkFsscApprove(businessId);
        return R.ok(true);
    }


    @ApiOperation(value = "关联报销校验", httpMethod = "POST")
    @PostMapping("/item/dataCheck/reimburse/{checkType}")
    @Log(title = "关联报销校验", businessType = BusinessType.UPDATE)
    public R<String> checkReimburse(@ApiParam(name = "checkType", value = "校验类型：0-报销,1-手动维护报销单号", required = true)
                                           @PathVariable String checkType,
                                           @ApiParam(name = "items", value = "勾选的差异明细数据", required = true)
                                           @RequestBody @Validated ValidateList<DiffFormBillItem> items) {
        return R.ok(null, handleBillItemService.checkReimburse(checkType, items));
    }

    @ApiOperation(value = "报销确认", httpMethod = "POST")
    @Log(title = "报销确认", businessType = BusinessType.OTHER)
    @PostMapping("/reimburse/confirm/{businessId}")
    public R<Boolean> confirmReimburse(@ApiParam(name = "businessId", value = "单据号", required = true)
                                           @PathVariable String businessId,
                                       @ApiParam(name = "data", value = "待报销数据", required = true)
                                      @RequestBody @Validated ReimburseDataVO data) {
        Fssc2ReturnMessage result = handleBillItemService.confirmReimburse(businessId, data);
        boolean rs = ObjectUtil.isNotEmpty(result) && CommonConstants.SUCCESS.equals(result.getResult());
        String url = null;
        if (rs) {
            url = handleBillItemService.getReimbUrl(result.getBusinessId(), AcrcConstant.URL_TYPE_TODO);
        }
        return R.ok(rs, url);
    }

    @ApiOperation(value = "获取报销单url地址", httpMethod = "GET")
    @Log(title = "获取报销单url", businessType = BusinessType.OTHER)
    @GetMapping("/reimburse/url/{reimbBusinessId}")
    public R<String> getReimbUrl(@ApiParam(name = "reimbBusinessId", value = "报销单号", required = true)
                                       @PathVariable String reimbBusinessId) {
        return R.ok(handleBillItemService.getReimbUrl(reimbBusinessId, AcrcConstant.URL_TYPE_HIS));
    }

    @ApiOperation(value = "导出票折差异明细数据", httpMethod = "POST")
    @PostMapping("/item/export/{businessId}/{dataHandleType}")
    public void exportItemData(@ApiParam(name = "response", value = "响应对象")
                               HttpServletResponse response,
                               @ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable String businessId,
                               @ApiParam(name = "dataHandleType", value = "数据处理类型：0-已取消，1-待确认，2-已确认", required = true)
                               @PathVariable int dataHandleType,
                               @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                               @RequestBody List<TableColumn> data) {
        handleBillItemService.exportItemData(response, businessId, dataHandleType, data);
    }

    @ApiOperation(value = "根据ids删除物料分摊拆分行", httpMethod = "DELETE")
    @DeleteMapping("/mrtl-share/{ids}")
    @Log(title = "删除票折物料拆分行项目", businessType = BusinessType.UPDATE)
    public R<Boolean> deleteMrtlSplitDataByIds(@ApiParam(name = "ids", value = "自增ID数组", required = true)
                                               @PathVariable Long[] ids) {
        return R.ok(handleAutoMrtlService.deleteMrtlSplitDataByIds(ids));
    }

    @ApiOperation(value = "保存或更新物料分摊数据", httpMethod = "POST")
    @PostMapping("/mrtl-share/{businessId}")
    @Log(title = "保存或更新票折物料分摊数据", businessType = BusinessType.UPDATE)
    public R<Boolean> saveOrUpdateMrtlShareData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                @PathVariable String businessId,
                                                @ApiParam(name = "items", value = "物料分摊数据", required = true)
                                                @RequestBody List<DiffFormBillMrtl> items) {
        return R.ok(handleAutoMrtlService.saveOrUpdateMrtlShareData(businessId, items));
    }

    @ApiOperation(value = "查询物料分摊数据", httpMethod = "GET")
    @GetMapping("/mrtl-share/list/{businessId}/{dataType}")
    public TableDataInfo<DiffFormBillMrtl> getMrtlShareList(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                            @PathVariable String businessId,
                                                            @ApiParam(name = "dataType", value = "数据类型，0-待分摊，1-已分摊")
                                                            @PathVariable int dataType) {
        // 按拆分原始行分页查询物料分摊数据
        startPage();
        return getDataTable(handleAutoMrtlService.getMrtlShareList(businessId, dataType));
    }

    @ApiOperation(value = "导出物料分摊数据", httpMethod = "POST")
    @PostMapping("/mrtl-share/export/{businessId}/{dataType}")
    public void exportMrtlShareData(@ApiParam(name = "response", value = "响应对象")
                                    HttpServletResponse response,
                                    @ApiParam(name = "businessId", value = "业务单号", required = true)
                                    @PathVariable String businessId,
                                    @ApiParam(name = "dataType", value = "数据类型，0-待分摊，1-已分摊")
                                    @PathVariable int dataType,
                                    @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                                    @RequestBody List<TableColumn> data) {
        handleAutoMrtlService.exportMrtlShareData(response, businessId, dataType, data);
    }

    @ApiOperation(value = "恢复默认分摊和自动分摊", httpMethod = "PUT")
    @PutMapping("/mrtl-share/reset/{businessId}")
    @Log(title = "恢复票折物料分摊数据", businessType = BusinessType.UPDATE)
    public R<Boolean> resetMrtlShareData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                         @PathVariable String businessId) {
        return R.ok(handleAutoMrtlService.resetMrtlShareData(businessId));
    }

    @ApiOperation(value = "已分摊页签取消分摊", httpMethod = "PUT")
    @PutMapping("/mrtl-share/reset-item/{businessId}")
    @Log(title = "票折物料已分摊页签取消分摊", businessType = BusinessType.UPDATE)
    public R<Boolean> resetMrtlShareItemData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                             @PathVariable String businessId,
                                             @ApiParam(name = "data", value = "取消分摊数据清单", required = true)
                                             @RequestBody @Validated ValidateList<DiffFormBillMrtl> data) {
        // 仅把已分摊数据移动到待分摊标签页中
        return R.ok(handleAutoMrtlService.resetMrtlShareItemData(businessId, data));
    }

    @ApiOperation(value = "手工分摊查询物料批次内", httpMethod = "POST")
    @Log(title = "手工分摊查询物料批次内", businessType = BusinessType.OTHER)
    @PostMapping("/manual/mrtl-alloc/inside/{businessId}")
    public TableDataInfo<BillAutoMrtlDto> getMrtlAllocBatchInside(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                  @PathVariable String businessId,
                                                                  @ApiParam(name = "filter", value = "物料分摊查询条件", required = true)
                                                                  @RequestBody @Validated MrtlAllocFilterVo filter) {
        // 根据物料编码和税率过滤，且按费用物料排序
        List<BillAutoMrtlDto> handleAutoMrtlData = billHandleManualMrtlService.getMrtlAllocBatchInsideByFilter(businessId, filter);
        // 转换数据，处理过滤、排序和分页
        PageDomain pageDomain = TableSupport.buildPageRequest();
        return billHandleManualMrtlService.convertMrtlAllocBatchInside(businessId, handleAutoMrtlData, filter, pageDomain);
    }

    @ApiOperation(value = "手工分摊查询物料批次外", httpMethod = "POST")
    @Log(title = "手工分摊查询物料批次外", businessType = BusinessType.OTHER)
    @PostMapping("/manual/mrtl-alloc/outside/{businessId}")
    public TableDataInfo<MrtlAllocDTO> getMrtlAllocBatchOutside(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                @PathVariable String businessId,
                                                                @ApiParam(name = "filter", value = "物料分摊查询条件", required = true)
                                                                @RequestBody @Validated MrtlAllocFilterVo filter) {
        // 转换数据，处理过滤、排序和分页
        PageDomain pageDomain = TableSupport.buildPageRequest();
        return billHandleManualMrtlService.getMrtlAllocBatchOutsideByFilter(businessId, filter, pageDomain);
    }

    @ApiOperation(value = "物料分摊提交前校验", httpMethod = "POST")
    @Log(title = "票折物料分摊提交前校验", businessType = BusinessType.OTHER)
    @PostMapping("/mrtl/dataCheck/{businessId}")
    public R<Boolean> checkMrtlData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                    @PathVariable String businessId) {
        return R.ok(handleAutoMrtlService.checkMrtlDataForSubmit(businessId));
    }

    @ApiOperation(value = "查询借贷项要选择的系统发票信息", httpMethod = "POST")
    @PostMapping("/loanInvoice")
    public R<List<LoanInvoiceOutputDetailDTO>> queryLoanInvoice(@RequestBody LoanInvoiceInputDTO input) {
        if (ObjectUtil.isNotNull(input)) {
            return R.ok(externalInterfaceService.queryLoanInvoiceData(input));
        }
        return R.ok();
    }

    /**
     * @MethodName: queryBillMergeRule
     * @Description: 查询票折合并规则
     * @Author: yangmingrui
     * @Date: 2025/4/3 13:19
     * @param: baseBatchVO
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.dto.BillDiscountMergeRuleDTO>>
     */
    @ApiOperation(value = "查询票折合并规则", httpMethod = "POST")
    @PostMapping("/billMergeRule")
    public R<List<BillDiscountMergeRuleDTO>> queryBillMergeRule(@RequestBody BaseBatchVO baseBatchVO) {
        if (ObjectUtil.isNotNull(baseBatchVO)) {
            return R.ok(fssc2Service.queryBillDiscountMergeRule(
                    baseBatchVO.getSalesOrg(), baseBatchVO.getBu(), baseBatchVO.getCust(), null));
        }
        return R.ok();
    }

    /**
     * @MethodName: queryContractTerm
     * @Description: 查询合同条款明细
     * @Author: yangmingrui
     * @Date: 2025/7/15 17:50
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.dto.ContractTermDetailDTO>>
     */
    @ApiOperation(value = "查询合同条款明细", httpMethod = "POST")
    @Log(title = "查询合同条款明细", businessType = BusinessType.OTHER)
    @PostMapping("/contractTerm")
    public R<List<ContractTermDetailDTO>> queryContractTerm(@RequestBody @Validated ContractTermFilterVO filter) {
        if (ObjectUtil.isNull(filter)) {
            return R.ok();
        }

        List<String> dateList = filter.getDateList();
        if(CollUtil.isEmpty(dateList) || dateList.stream().allMatch(StringUtils::isEmpty)){
            return R.ok();
        }

        //票折查询合同费用查扣款方式是票扣的
        filter.setDeductType(DiscountConstant.DEDUCTION_TYPE_TICKET);
        List<ContractTermDetailDTO> list = fssc2Service.queryContractTermDetail(filter);

        if (CollUtil.isEmpty(list)) {
            return R.ok(list);
        }

        TicketDiscountUtils.convertContractDetailDesc(true, list);
        return R.ok(list);
    }

    /**
     * @MethodName: queryContractTerm
     * @Description: 展示合同条款详情
     * @Author: yangmingrui
     * @Date: 2025/10/16 21:32
     * @param: item
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.dto.ContractTermDetailDTO>
     */
    @ApiOperation(value = "展示合同条款详情", httpMethod = "POST")
    @Log(title = "展示合同条款详情", businessType = BusinessType.OTHER)
    @PostMapping("/ContractTermDetail")
    public R<ContractTermDetailDTO> queryContractTerm(@RequestBody @Validated DiffFormBillItem item) {
        return R.ok(handleBillItemService.showContractTermDetail(item));
    }

    /**
     * @MethodName: verifyReductionDiffItem
     * @Description: 校验勾选的要触发扣费差异审批流程的行项目是否已经触发流流程并且审批完成
     * @Author: yangmingrui
     * @Date: 2025/10/30 9:44
     * @param: items
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "校验勾选的要触发扣费差异审批流程的行项目是否已经触发流流程并且审批完成", httpMethod = "POST")
    @Log(title = "触发扣费差异审批校验", businessType = BusinessType.OTHER)
    @PostMapping("/dataCheck/ReductionDiffItem")
    public R<RuleResultMsg> verifyReductionDiffItem(@ApiParam(name = "items", value = "勾选的差异明细数据", required = true)
                                              @RequestBody @Validated ValidateList<DiffFormBillItem> items){
        return R.ok(handleBillItemService.verifyReductionDiffItem(items));
    }

    @ApiOperation(value = "关联返还校验", httpMethod = "POST")
    @Log(title = "关联返还校验", businessType = BusinessType.OTHER)
    @PostMapping("/dataCheck/relateReturnItem")
    public R<RuleResultMsg> verifyRelateReturnItem(@ApiParam(name = "items", value = "勾选的差异明细数据", required = true)
                                                    @RequestBody  List<DiffFormBillItem> items){
        return R.ok(handleBillItemService.verifyRelateReturnItem(items));
    }

    /**
     * @MethodName: queryReductionItem
     * @Description: 查询扣费差异数据
     * @Author: yangmingrui
     * @Date: 2025/7/21 22:14
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.DiffFormBillItem>>
     */
    @ApiOperation(value = "查询扣费差异数据", httpMethod = "GET")
    @GetMapping("/reductionDiffList/{businessId}")
    public R<List<DiffFormBillItem>> queryReductionItem(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                        @PathVariable String businessId) {
        return R.ok(handleBillItemService.queryReductionItem(businessId));
    }

    /**
     * @MethodName: startReductionDiff
     * @Description: 触发扣费差异审批流程
     * @Author: yangmingrui
     * @Date: 2025/7/22 14:14
     * @param: businessId
     * @param: data
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "触发扣费差异审批流程", httpMethod = "POST")
    @PostMapping("/startReductionDiff/{businessId}")
    @Log(title = "触发扣费差异审批流程", businessType = BusinessType.OTHER)
    public R<Boolean> startReductionDiff(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                @PathVariable("businessId") String businessId,
                                @ApiParam(name = "data", value = "待处理数据", required = true)
                                @RequestBody HandleReductionDiffVO data) {
        if(lockService.isLocked(businessId)){
            return R.fail(MessageFormat.format("单据{0}正在后台处理中，请稍后刷新后再试!", businessId));
        }
        return R.ok(handleBillItemService.startReductionDiffProc(businessId, data), "触发扣费差异审批流程成功！");
    }

    @ApiOperation(value = "查询活动单和基本促销费申请单信息", httpMethod = "POST")
    @Log(title = "票折查询活动单", businessType = BusinessType.OTHER)
    @PostMapping("/applyFormInfo")
    public R<List<BillDiscountApplyFormInfoDto>> queryBillDiscountApplyFormInfo(@RequestBody BillDiscountApplyFormVO filterVo) {
        return R.ok(fssc2Service.getBillDiscountApplyFormInfo(filterVo));
    }

    @PostMapping("/contractWriteOff/{businessId}")
    @Log(title = "合同条款冲销接口", businessType = BusinessType.UPDATE)
    public R<Boolean> contractWriteOff(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                       @PathVariable String businessId) {
        return R.ok(handleBillItemService.handleContractWriteOff(businessId));
    }

    @PostMapping("/voucher/{businessId}")
    @Log(title = "合同条款冲销接口", businessType = BusinessType.UPDATE)
    public R<Boolean> voucher(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                       @PathVariable String businessId) {
        return R.ok(handleBillItemService.convertBillAccountData(businessId));
    }

    /**
     * @MethodName: getAccountItemList
     * @Description: 查询记账明细数据
     * @Author: yangmingrui
     * @Date: 2025/8/21 19:39
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.DiffFormAccountItem>>
     */
    @ApiOperation(value = "查询记账明细数据", httpMethod = "GET")
    @GetMapping("/accountItem/{businessId}")
    public R<List<DiffFormAccountItem>> getAccountItemList(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                           @PathVariable String businessId) {
        List<DiffFormAccountItem> list = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                .eq(DiffFormAccountItem::getBusinessId, businessId));
        TicketDiscountUtils.convertBillAccountItemDesc(true, list);
        return R.ok(list);
    }

    /**
     * @MethodName: queryAccountItemData
     * @Description: 更新记账明细方法
     * @Author: yangmingrui
     * @Date: 2025/8/21 20:25
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @ApiOperation(value = "更新记账明细方法", httpMethod = "POST")
    @PostMapping("/accountItem")
    public R<String> saveAccountItemData(@ApiParam(name = "input", value = "记账明细", required = true)
                                         @RequestBody List<DiffFormAccountItem> input) {
        if (diffFormAccountItemService.saveOrUpdateBatch(input)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
    }


    /**
     * @MethodName: exportAccountItemData
     * @Description: 导出记账明细数据
     * @Author: yangmingrui
     * @Date: 2025/8/21 20:25
     * @param: response
     * @param: businessId
     * @param: body
     */
    @ApiOperation(value = "导出记账明细数据", httpMethod = "POST")
    @PostMapping("/accountItem/export/{businessId}")
    public void exportAccountItemData(@ApiParam(name = "response", value = "响应对象")
                                      HttpServletResponse response,
                                      @ApiParam(name = "businessId", value = "业务单号", required = true)
                                      @PathVariable String businessId,
                                      @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                                      @RequestBody DiffFormAccountItemExportVO body) {
        EasyExcelUtil<DiffFormAccountItem> util = new EasyExcelUtil<>(DiffFormAccountItem.class);
        // 默认勾选数据
        String sheetName = "记账明细-勾选数据";
        List<TableColumn> columns = body.getColumns();
        List<DiffFormAccountItem> data = body.getData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "记账明细-所有数据";
            data = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                    .eq(DiffFormAccountItem::getBusinessId, businessId));
        }
        TicketDiscountUtils.convertBillAccountItemDesc(true, data);
        util.exportEasyExcelWithHeaders(response, data, columns, sheetName);
    }

    @ApiOperation(value = "查询其他票折流程的可报销费用行项目", httpMethod = "POST")
    @ExiLog(title = "查询可报销费用行项目", type = InterfaceType.OTHER)
    @PostMapping("/otherBillItem/list")
    public R<List<DiffFormBillItem>> getOtherBillItemList(@ApiParam(name = "filter", value = "查询条件", required = true)
                                                              @RequestBody DiffFormOtherBillItemVO filter) {
        return R.ok(diffFormBillItemService.getOtherItemList(filter));
    }

    @ApiOperation(value = "查询关联返还信息", httpMethod = "POST")
    @ExiLog(title = "查询关联返还信息", type = InterfaceType.OTHER)
    @PostMapping("/relateReturn/list")
    public R<List<RelateReturnData>> getRelateReturnList(@ApiParam(name = "filter", value = "查询条件", required = true)
                                                                 @RequestBody RelateReturnFilterVO filter) {
        return R.ok(relateReturnService.getRelateReturnList(filter));
    }

    @ApiOperation(value = "保存关联返还信息", httpMethod = "POST")
    @Log(title = "保存关联返还信息", businessType = BusinessType.UPDATE)
    @PostMapping("/relateReturn/confirm")
    public R<Boolean> saveRelateReturnData(@ApiParam(name = "input", value = "关联返还信息", required = true)
                                          @RequestBody RelateReturnResultVO input) {
        return R.ok(relateReturnService.saveRelateReturnData(input));
    }

    @ApiOperation(value = "查看行项目报销单明细信息", httpMethod = "POST")
    @PostMapping("/reimburseProc/list")
    public R<List<DiffFormBillReimbRelation>> getReimburseProcList(@ApiParam(name = "filter", value = "查询条件信息", required = true)
                                                                       @RequestBody DiffFormBillReimbRelation filter){
        if(StringUtils.isEmpty(filter.getBillBusinessId()) || filter.getBillItemId() == null){
            throw new ServiceException("票折单据号及行项目ID不能为空！");
        }
        if(null == filter.getSplitOriginalIndex()){
            return R.ok(diffFormBillReimbRelationService.listByCondition(filter));
        }else{
            //拆分行需要查两次,查自身及原始行报销明细
            List<DiffFormBillReimbRelation> result = new ArrayList<>();
            //查询自身
            List<DiffFormBillReimbRelation> selfList = diffFormBillReimbRelationService.listByCondition(filter);
            CollUtil.addAll(result, selfList);
            //查询原始行报销信息，只有第一个拆分行才能查询原始行拆分信息
            if (TicketDiscountUtils.isFirstSplitItem(filter.getBillItemId())) {
                DiffFormBillReimbRelation originFilter = TicketDiscountUtils.getOriginItemFilter(filter);
                if(ObjectUtil.isNotEmpty(originFilter)){
                    List<DiffFormBillReimbRelation> originList = diffFormBillReimbRelationService.listByCondition(originFilter);
                    CollUtil.addAll(result, originList);
                }
            }
            return R.ok(result);
        }

    }

    @ApiOperation(value = "查询CCP3关联返还信息", httpMethod = "POST")
    @PostMapping("/ccp3/relateReturn/list")
    public R<Fssc2RelatedReturnDataDTO> getRelateReturnList(@ApiParam(name = "filter", value = "查询条件", required = true)
                                                         @RequestBody BaseBatchVO filter) {
        return R.ok(relateReturnService.getCcp3RelatedReturnData(filter));
    }


    @ApiOperation(value = "根据票折行项目查询所有可选订单原因", httpMethod = "POST")
    @PostMapping("/bizReason")
    public R<List<CfgLoanBusinessReason>> getOrderTypeDataByBillItem(@ApiParam(name = "input", value = "票折行项目数据", required = true)
                                                                         @RequestBody DiffFormBillItem input) {
        return R.ok(handleBillItemService.getOrderTypeDataByBillItem(input));
    }

    @ApiOperation(value = "填充合同信息", httpMethod = "POST")
    @Log(title = "填充合同信息", businessType = BusinessType.UPDATE)
    @PostMapping("/fillContract")
    public R<Boolean> fillContractInfo(@ApiParam(name = "input", value = "费用明细", required = true)
                                         @RequestBody DiffFormBillItem input) {
        return R.ok(handleBillItemService.fillContractInfo(input));
    }

    @ApiOperation(value = "自动分摊物料", httpMethod = "POST")
    @PostMapping("/autoShareMrtl/{businessId}")
    @Log(title = "自动分摊物料", businessType = BusinessType.UPDATE)
    public R<Boolean> saveOrUpdateMrtlShareData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                @PathVariable String businessId) {
        return R.ok(handleBillItemService.handleMqAutoShareMrtl(businessId));
    }

    @ApiOperation(value = "修正合同费用", httpMethod = "POST")
    @PostMapping("/adjustContractDeduct/{businessId}")
    @Log(title = "修正合同费用", businessType = BusinessType.UPDATE)
    public R<Boolean> adjustContractDeduct(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                @PathVariable String businessId) {
        return R.ok(handleBillItemService.adjustContractDeduct(businessId));
    }

    @ApiOperation(value = "票折拆分校验", httpMethod = "POST")
    @PostMapping("/item/dataCheck/split/{checkType}")
    @Log(title = "票折拆分校验", businessType = BusinessType.OTHER)
    public R<String> checkItemSplit(@ApiParam(name = "checkType", value = "校验类型", required = true)
                                    @PathVariable String checkType,
                                    @ApiParam(name = "item", value = "勾选的差异明细数据", required = true)
                                    @RequestBody DiffFormBillItem item) {
        return R.ok(null, handleBillItemService.checkSplit(checkType, item));
    }

    @ApiOperation(value = "票折拆分金额校验", httpMethod = "POST")
    @PostMapping("/item/dataCheck/splitAmount")
    @Log(title = "票折拆分金额校验", businessType = BusinessType.OTHER)
    public R<String> checkItemSplitAmount(@ApiParam(name = "item", value = "勾选的差异明细数据", required = true)
                                    @RequestBody DiffFormBillItem item) {
        return R.ok(null, handleBillItemService.checkSplitAmount(item));
    }


    @ApiOperation(value = "票折流程事件校验", httpMethod = "POST")
    @PostMapping("/dataCheck/flowEvent/{businessId}/{action}")
    @Log(title = "票折流程事件校验", businessType = BusinessType.OTHER)
    public R<String> checkFlowEvent(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                              @PathVariable String businessId,
                                          @ApiParam(name = "action", value = "数据处理类型", required = true)
                                              @PathVariable String action) {
        return R.ok(null, handleBillItemService.checkFlowEvent(businessId, action));
    }

    @ApiOperation(value = "转换借贷项", httpMethod = "POST")
    @PostMapping("/convert/loanItem/{businessId}")
    @Log(title = "转换借贷项", businessType = BusinessType.UPDATE)
    public R<Boolean> convertLoanItem(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                          @PathVariable String businessId) {
        return R.ok(handleAutoMrtlService.convertLoandData(businessId));
    }

    @ApiOperation(value = "分摊物料批次外信贷范围获取", httpMethod = "GET")
    @GetMapping("/mrtl-alloc/outside/kkber/{businessId}")
    public R<List<DicDataDto>> getKkber(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                            @PathVariable String businessId) {
        return R.ok(handleBillItemService.getKkberForAllocOutside(businessId));
    }
}
