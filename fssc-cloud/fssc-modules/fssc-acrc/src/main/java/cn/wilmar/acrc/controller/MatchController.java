package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.DiffCfgMrtlMap;
import cn.wilmar.acrc.domain.DiffFormMatchUpdate;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import cn.wilmar.acrc.domain.dto.MatchDataResultDto;
import cn.wilmar.acrc.domain.dto.UnmatchTabFlagDTO;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.MatchUtil;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @Description: 差异处理接口
 * @Author: xinpu
 * @Date: 2024-01-03 16:44
 * @Version: v1.0
 **/
@Api(tags = "差异处理接口")
@RestController
@RequestMapping("/match")
public class MatchController extends BaseController {
    // 处理无法匹配流程服务
    private final IHandleMatchService handleMatchService;
    // 无法匹配流程待更新数据流程
    private final IDiffFormMatchUpdateService matchUpdateService;
    private final IDiffCfgMrtlMapService mrtlMapService;
    private final IAcrcWebLockService webLockService;
    private final ICommCcpHeadService commCcpHeadService;
    private final IAcrcMdmService mdmService;

    @Autowired
    public MatchController(IHandleMatchService handleMatchService,
                           IDiffFormMatchUpdateService matchUpdateService,
                           IDiffCfgMrtlMapService mrtlMapService,
                           IAcrcWebLockService webLockService,
                           ICommCcpHeadService commCcpHeadService,
                           IAcrcMdmService mdmService) {
        this.handleMatchService = handleMatchService;
        this.matchUpdateService = matchUpdateService;
        this.mrtlMapService = mrtlMapService;
        this.webLockService = webLockService;
        this.commCcpHeadService = commCcpHeadService;
        this.mdmService = mdmService;
    }

    /**
     * @param mrtlMapsList  物料映射数据
     * @param marketAllMrtl 匹配物料列表
     * @param tempMrtlMap   物料映射临时Map
     * @Description 查询未匹配数据时处理物料映射
     * @Author xinpu
     * @Date 2024-09-09 15:56
     */
    private static void handleMrtlMap(@NotNull List<DiffCfgMrtlMap> mrtlMapsList,
                                      @NotNull List<String> marketAllMrtl,
                                      @NotNull Map<String, String> tempMrtlMap) {
        Set<String> marketMrtlSet = CollUtil.newHashSet(marketAllMrtl);
        if (CollUtil.isNotEmpty(mrtlMapsList)) {
            Map<String, Integer> mrtlMaps = mrtlMapsList.stream()
                    .collect(Collectors.toMap(
                            DiffCfgMrtlMap::getMrtl,
                            DiffCfgMrtlMap::getGroupId,
                            (k1, k2) -> k1));
            Map<Integer, List<DiffCfgMrtlMap>> groupIdCfgcollect = mrtlMapsList.stream()
                    .collect(Collectors.groupingBy(DiffCfgMrtlMap::getGroupId));
            mrtlMaps.forEach((k, v) -> {
                if (marketAllMrtl.contains(k)) {
                    marketMrtlSet.addAll(groupIdCfgcollect.get(v).stream().map(DiffCfgMrtlMap::getMrtl).toList());
                }
            });
            marketAllMrtl.clear();
            marketAllMrtl.addAll(marketMrtlSet);
            // 按物料映射，赋值临时物料
            groupIdCfgcollect.forEach((k, v) -> {
                String tempMrtl = v.getFirst().getMrtl();
                v.forEach(item -> tempMrtlMap.put(item.getMrtl(), tempMrtl));
            });
        }
    }

    /**
     * @param diffFormMatchDisDtos 数据集合
     * @Description 排序查询数据
     * @Author xinpu
     * @Date 2024-10-29 15:29
     */
    private static void sortItems(List<DiffFormMatchDisDto> diffFormMatchDisDtos) {
        if (CollUtil.isNotEmpty(diffFormMatchDisDtos)) {
            diffFormMatchDisDtos.sort(Comparator.comparing(DiffFormMatchDisDto::getIsMarketMrtl)
                    .thenComparing(DiffFormMatchDisDto::getProfitStatus)
                    .thenComparing(DiffFormMatchDisDto::getTempMrtl)
                    .thenComparing(DiffFormMatchDisDto::getGroupNo, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(dto -> {
                        if (dto.getGroupNo() == null && AcrcConstant.DATA_CATG_SAP.equals(dto.getDataSource())) {
                            return dto.getPgiDate();
                        }
                        return null;
                    }, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(DiffFormMatchDisDto::getDataSource, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(dto -> {
                        // 按对账数量从大到小排序
                        if (AcrcConstant.DATA_CATG_MARKET.equals(dto.getDataSource())) {
                            // 客户数据使用 docAmt
                            // negate()实现降序
                            return dto.getDocAmt() != null ? dto.getDocAmt().negate() : null;
                        } else if (AcrcConstant.DATA_CATG_SAP.equals(dto.getDataSource())) {
                            // 我司数据使用 acctNum
                            // negate()实现降序
                            return dto.getAcctNum() != null ? dto.getAcctNum().negate() : null;
                        }
                        return null;
                    }, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(DiffFormMatchDisDto::getCustomQuantityId, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(DiffFormMatchDisDto::getZdfDate, Comparator.nullsLast(Date::compareTo))
            );
        }
    }


    @ApiOperation(value = "获取页面初始化数据", httpMethod = "GET")
    @GetMapping("/pageInitData/{businessId}")
    public R<Map<String, List<DicDataDto>>> getPageInitData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                            @PathVariable("businessId") String businessId) {
        Map<String, List<DicDataDto>> output = DictUtil.getDicData(
                DictConstant.ARCR_YES_NO,
                DictConstant.TALLY_STATUS);
        // 查询匹配原因字典码
        List<SysDictData> matchReasonDic = DictUtils.getDictCache(DictConstant.MATCHING_REASON);
        if (ObjectUtil.isNotNull(matchReasonDic)) {
            Map<String, List<SysDictData>> handleMap = matchReasonDic.stream().collect(Collectors.groupingBy(SysDictData::getDictValue));
            /*
                匹配编码	匹配原因	可选情形	匹配逻辑
                mr01	串收（采购订单号不一致）	对账规则包含客户采购订单号	按对账规则放开采购订单号
                mr02	串收（提单号不一致）	对账规则包含我司提单号	按对账规则放开提单号
                mr03	扩展物料映射	对账规则包含物料号	按对账规则（详见场景3）
                mr04	串收（验收单号不一致）	对账规则包含客户验收单号	按对账规则放开验收单号
                mr05	串收（销售订单号不一致）	对账规则包含我司销售订单号	按对账规则放开销售订单号
                mr06	商品编码有误	对账规则包含商品编码	按对账规则放开商品编码
                mr07	条码号有误	对账规则包含条码	按对账规则放开条码号
                mr08	送达方有误	对账规则包含送达方	按对账规则放开送达方
                mr09	客户数据错误-不改结算单（对方为准）	ALL	按对账规则
                mr10	客户数据错误-不改结算单（我方为准）	ALL	补充数据（详见场景4）
                mr11    客户数据错误-删除此行结算明细（本次不结算）	非前置客户	无需匹配（详见场景4）
                mr12    客户数据错误-修改此行结算明细	非前置客户	无需匹配（详见场景4）
                mr13    客户数据错误-重出结算单	非前置客户	无需匹配（详见场景4）
                mr15    客户数据部分结算 前置或非前置都可以使用
                mr16    验收时间差
             */
            AcrcFormBatchHead acrcFormBatchHead = handleMatchService.searchBatchHead(businessId);
            if (ObjectUtil.isNotNull(acrcFormBatchHead)) {
                List<DicDataDto> matchReasonList = new ArrayList<>();
                // 是否前置开票
                boolean isPreInvoice = acrcFormBatchHead.getPreInvoice() == AcrcRuleConstant.ACRC_RULE_PRE_INVOICE;
                // 对账规则转list
                List<String> handleList = Arrays.asList(acrcFormBatchHead.getBalanceAccountRule().split(AcrcRuleConstant.DELIMITER));
                handleList.forEach(str -> {
                    switch (str) {
                        // 采购订单号和送达方采购订单号
                        case AcrcConstant.RULE_PO_NO:
                        case AcrcConstant.RECIPIENT_PO:
                            // 采购订单号
                            handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_01);
                            break;
                        case AcrcConstant.RULE_BOL_NO:
                            // 提单号
                            handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_02);
                            break;
                        case AcrcConstant.RULE_MR_NO:
                            // 验收单号
                            handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_04);
                            break;
                        case AcrcConstant.RULE_SALES_ORDER:
                            // 销售订单号
                            handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_05);
                            break;
                        case AcrcConstant.RULE_GOODS:
                            // 商品编码
                            handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_06);
                            break;
                        case AcrcConstant.RULE_BAR_CODE:
                            // 条码号
                            handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_07);
                            break;
                        case AcrcConstant.RULE_SEND_TO:
                            // 送达方
                            handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_08);
                            break;
                        default:
                            break;
                    }
                });
                // 扩展物料映射
                handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_03);
                // 客户数据错误-不改结算单（对方为准）
                handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_09);
                // 客户数据错误-不改结算单（我方为准）
                handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_10);
                if (!isPreInvoice) {
                    // 非前置客户
                    // 客户数据错误-删除此行结算明细（本次不结算）
                    handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_11);
                    // 客户数据错误-修改此行结算明细
                    handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_12);
                    // 客户数据错误-重出结算单
                    handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_13);
                }
                //客户数据部分结算
                handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_15);
                // 验收时间差
                handleMatchReason(matchReasonList, handleMap, MatchConstant.MATCHING_REASON_16);
                // key：字典码编码驼峰式命名法转换
                output.put(StringUtils.toCamelCase(DictConstant.MATCHING_REASON), matchReasonList);
            }
        }
        return R.ok(output);
    }

    /**
     * @MethodName: handleMatchReason
     * @Description: 处理匹配原因
     * @Author: yangmingrui
     * @Date: 2025/2/25 13:07
     * @param: matchReasonList
     * @param: handleMap 匹配原因字典码Map
     * @param: mtchReason 匹配原因代码
     */
    private void handleMatchReason(
            List<DicDataDto> matchReasonList, Map<String, List<SysDictData>> handleMap, String mtchReason) {
        List<SysDictData> list = handleMap.get(mtchReason);
        if (CollUtil.isNotEmpty(list)) {
            SysDictData item = list.getFirst();
            matchReasonList.add(new DicDataDto(item.getDictCode(), item.getDictLabel(), item.getDictValue()));
        }
    }

    @ApiOperation(value = "生成无法匹配流程单据", httpMethod = "POST")
    @PostMapping("/form")
    @Log(title = "生成无法匹配流程单据", businessType = BusinessType.INSERT)
    public R createForm(@ApiParam(name = "data", value = "表单数据，包含表头和行项目", required = true)
                        @RequestBody @Validated MatchVo data) throws Exception {
        if (handleMatchService.createForm(data)) {
            return R.ok(true, MessageFormat.format("生成无法匹配流程单据成功，单据号：{0}", data.getHead().getBusinessId()));
        } else {
            return R.fail(false, MessageUtil.getMessage("saveFailed"));
        }
    }

    @ApiOperation(value = "根据业务单号删除单据", httpMethod = "DELETE")
    @DeleteMapping("/form/{businessId}")
    @Log(title = "根据业务单号删除单据", businessType = BusinessType.DELETE)
    public R deleteForm(@ApiParam(name = "businessId", value = "业务单号", required = true)
                        @PathVariable("businessId") String businessId) {
        if (handleMatchService.deleteByBusinessId(businessId)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_FAILED));
    }

    @ApiOperation(value = "根据业务单号和对账状态查询单据", httpMethod = "POST")
    @PostMapping("/items")
    public TableDataInfo<DiffFormMatchDisDto> searchItemData(@ApiParam(name = "data", value = "查询行项目条件", required = true)
                                                             @RequestBody @Validated MatchDataFilterVo data) {
        // 当前页数
        String currentPageNumStr = String.valueOf(Convert.toInt(ServletUtils.getParameter(TableSupport.PAGE_NUM), 1));
        // 流水号
        AtomicInteger index = new AtomicInteger(1);
        TableDataInfo<DiffFormMatchDisDto> output = new TableDataInfo<>();
        String businessId = data.getBusinessId();
        // 查询对账批次号
        AcrcFormBatchHead batchHead = handleMatchService.searchBatchHead(businessId);
        if (ObjectUtil.isNull(batchHead)) {
            return output;
        }
        String batchNo = batchHead.getBatchNo();
        if (StringUtils.isEmpty(batchNo)) {
            return output;
        }
        // 判断锁：待办打开时，判断是否存在job锁
        if (MatchConstant.OPEN_BY_UWL_MYTODO.equals(data.getOpenByUwl()) && isJobLocked(batchNo, output)) {
            return output;
        }
        String tabType = data.getTabType();
        if (StringUtils.isEmpty(tabType)) {
            return output;
        }
        // 查询数据
        Map<String, MultiVauleFilterVo> filter = data.getFilter();
        String salesOrg = batchHead.getSalesOrg();
        String balanceCompareNumberType = batchHead.getBalanceCompareNumberType();
        if (MatchConstant.TAB_TYPE_TALLY.equals(tabType)) {
            // 获取已理货提单号清单
            startPage();
            // 查询未理货提单号清单：无系统发票的提单号
            TableDataInfo<AcrcFormSapData> tableData = getDataTable(handleMatchService.searchNoTallyData(batchNo, balanceCompareNumberType, filter));
            List<AcrcFormSapData> sapData = tableData.getRows();
            List<DiffFormMatchDisDto> tempList = new ArrayList<>();
            if (CollUtil.isNotEmpty(sapData)) {
                sapData.forEach(item -> tempList.add(MatchUtil.convertSapItemToNoTallyDisplayData(balanceCompareNumberType, item, MatchUtil.getItemNumIndex(currentPageNumStr, index))));
                // 根据对账批次号获取未理货流程实例ID，默认取第一个，对账岗=未理货流程获取审批人
                handleMatchService.handleTallyEmpname(batchNo, tempList);
            }
            // 添加行项目数据
            output.setRows(tempList);
            output.setTotal(tableData.getTotal());
            output.setCode(tableData.getCode());
            output.setMsg(tableData.getMsg());
        } else if (AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(tabType)) {
            // 查询待更新和已标记删除数据
            startPage();
            TableDataInfo<AcrcFormMarketDataDele> tableData = getDataTable(handleMatchService.searchCancelData(batchNo, balanceCompareNumberType, filter));
            List<AcrcFormMarketDataDele> handleData = tableData.getRows();
            List<DiffFormMatchDisDto> tempList = new ArrayList<>();
            if (CollUtil.isNotEmpty(handleData)) {
                // 查询匹配原因字典码
                Map<String, String> dicMatchReason = DictUtil.getDicData(DictConstant.MATCHING_REASON)
                        .get(StringUtils.toCamelCase(DictConstant.MATCHING_REASON)).stream()
                        .collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
                handleData.forEach(item -> {
                    // 转换卖场数据为无法匹配流程显示数据
                    AcrcFormMarketData tempMarketData = new AcrcFormMarketData();
                    BeanUtils.copyProperties(item, tempMarketData);
                    DiffFormMatchDisDto displayData = MatchUtil.convertMarketDataToDisplayData(balanceCompareNumberType, tempMarketData, dicMatchReason);
                    // 赋值业务单号
                    displayData.setBusinessId(businessId);
                    // 赋值备注
                    displayData.setComments(item.getSgbz());
                    // 赋值合计结算数量
                    displayData.setDocAmt(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, tempMarketData));
                    displayData.setSumAmtInbox(tempMarketData.getAmtInbox());
                    displayData.setGroup(MatchUtil.generateGroupId(tempMarketData.getGroupNo()));
                    displayData.setTempMrtl(tempMarketData.getMrtl());
                    // 对账数量
                    displayData.setRecosQty(displayData.getDocAmt());
                    // 序号
                    displayData.setItemNumIndex(MatchUtil.getItemNumIndex(currentPageNumStr, index));
                    tempList.add(displayData);
                });
            }
            // 添加行项目数据
            output.setRows(tempList);
            output.setTotal(tableData.getTotal());
            output.setCode(tableData.getCode());
            output.setMsg(tableData.getMsg());
        } else {
            List<DiffFormMatchDisDto> diffFormMatchDisDtos;
            // 卖场分页后的物料清单，含物料映射
            List<String> marketAllMrtl = new ArrayList<>();
            // 所有物料映射的虚拟物料编码关系
            Map<String, String> tempMrtlMap = new HashMap<>();
            // 按分组号分页查询，改为按：物料编码排除分页查询
            // 没有过滤条件时，才做分页
            // 过滤的值都为空时也按没有过滤条件处理
            boolean isEmptyFilter = CollUtil.isEmpty(filter) || filter.values().stream().allMatch(o -> ObjectUtil.isNull(o) || CollUtil.isEmpty(o.getFilterValues()));
            if (isEmptyFilter) {
                startPage();
                TableDataInfo<String> mrtlTableData = getDataTable(handleMatchService.searchMarketMrtlByPage(batchHead, tabType));
                output.setTotal(mrtlTableData.getTotal());
                output.setCode(mrtlTableData.getCode());
                output.setMsg(mrtlTableData.getMsg());
                marketAllMrtl.addAll(mrtlTableData.getRows());
            } else {
                TableDataInfo<AcrcFormMarketData> mrtlTableData = getDataTable(handleMatchService.searchMarketAllMrtl(batchHead, balanceCompareNumberType, tabType, filter));
                marketAllMrtl.addAll(mrtlTableData.getRows().stream()
                        .map(AcrcFormMarketData::getMrtl)
                        .toList());
                output.setTotal(mrtlTableData.getTotal());
                output.setCode(mrtlTableData.getCode());
                output.setMsg(mrtlTableData.getMsg());
            }
            // 查询卖场数据的物料清单
            if (CollUtil.isNotEmpty(marketAllMrtl)) {
                // 取物料映射数据
                List<DiffCfgMrtlMap> mrtlMapsList = mrtlMapService.searchMrtlMap(salesOrg, batchHead.getBu(), batchHead.getCust());
                // 物料映射表中获取映射物料
                if (isEmptyFilter && CollUtil.isNotEmpty(mrtlMapsList)) {
                    // 卖场物料增加物料映射数据，且去重
                    handleMrtlMap(mrtlMapsList, marketAllMrtl, tempMrtlMap);
                }

                // 根据分组号查询并分类汇总类
                diffFormMatchDisDtos = handleMatchService.searchItemData(batchNo,
                        balanceCompareNumberType,
                        marketAllMrtl,
                        tempMrtlMap,
                        tabType,
                        filter);
            } else {
                // 添加行项目数据
                diffFormMatchDisDtos = new ArrayList<>();
            }

            // tabType-标签类型为：U-未匹配，且有待处理数据时，特殊处理
            if (MatchConstant.TAB_TYPE_UNMATCH.equals(tabType)) {
                // 未回写对账平台盘盈亏数据的分组号清单
                List<Integer> inventoryGroupNoList = handleMatchService.searchInventoryGroupNo(batchNo);
                if (CollUtil.isNotEmpty(diffFormMatchDisDtos) && CollUtil.isNotEmpty(inventoryGroupNoList)) {
                    // 根据分组号标记盘盈亏
                    diffFormMatchDisDtos.forEach(item -> {
                        if (inventoryGroupNoList.contains(item.getGroupNo())) {
                            // 0-正常数据，1-触发盘盈亏（草稿或流程中）
                            item.setProfitStatus(1);
                            // 根据盘盈亏添加差异描述
                            item.setDiffCode(MatchUtil.linkStr(AcrcRuleConstant.SEMICOLON,
                                    item.getDiffCode(), AcrcConstant.DIFF_CODE_D09));
                            item.setDiffTxt(MatchUtil.linkStr(AcrcRuleConstant.SEMICOLON,
                                    item.getDiffTxt(), MessageUtil.getMessage(MessageConstant.DIFF_DES_D09)));
                            // 2-不可选择
                            item.setSelectStatus(2);
                        }
                    });
                }
                // 过滤新的物料清单，排除标记盘盈亏的数据
                //查询盘盈亏数据
                List<String> inventoryMrtlList = diffFormMatchDisDtos.stream()
                        .filter(item -> item.getProfitStatus() == 1)
                        .map(DiffFormMatchDisDto::getMrtl).distinct().toList();

                List<Integer> groupNoMrtlList = diffFormMatchDisDtos.stream()
                        .filter(item -> item.getProfitStatus() == 1)
                        .map(DiffFormMatchDisDto::getGroupNo).distinct().toList();

                //marketAllMrtl已经包含了物料映射数据
                // 需要判断其他分组是否包含该物料，包含则不排除，不包含则排除
                // 收集非盘盈亏分组的物料集合（即其他分组的物料）
                Set<String> nonInventoryMrtlSet = diffFormMatchDisDtos.stream()
                        .filter(item -> item.getGroupNo() != null && !groupNoMrtlList.contains(item.getGroupNo()))
                        .map(DiffFormMatchDisDto::getMrtl)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                List<String> newMrtlList = marketAllMrtl.stream()
                        .filter(item -> nonInventoryMrtlSet.contains(item) || !inventoryMrtlList.contains(item))
                        .toList();

                // 查询我方单边数据有问题
                handleMatchService.mergeSapUnilateralData(batchHead, diffFormMatchDisDtos, newMrtlList, tempMrtlMap, filter);
            }
            // 排序
            sortItems(diffFormMatchDisDtos);
            // 赋值序号
            diffFormMatchDisDtos.forEach(item -> {
                item.setItemNumIndex(MatchUtil.getItemNumIndex(currentPageNumStr, index));
                // 分组号+提单+提单行项目+系统发票+系统发票行项目
                item.setUniqueCode(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getGroup(),
                        item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), item.getSlNo()));
            });
            // 添加行项目数据
            output.setRows(diffFormMatchDisDtos);
        }
        // 设置差异原因
        MatchUtil.setUnMtchDiffTxt(output);

        return output;
    }

    @ApiOperation(value = "新增待更新数据", httpMethod = "POST")
    @PostMapping("/matchUpdateData")
    @Log(title = "处理待更新数据", businessType = BusinessType.UPDATE)
    public R addUpdateData(@ApiParam(name = "data", value = "待更新数据清单", required = true)
                           @RequestBody @Validated ValidateList<DiffFormMatchUpdate> data) {
        if (matchUpdateService.saveBatch(data)) {
            return R.ok(null, MessageUtil.getMessage("saveSuccess"));
        } else {
            return R.fail(MessageUtil.getMessage("saveFailed"));
        }
    }

    @ApiOperation(value = "根据业务单号查询待更新数据", httpMethod = "GET")
    @GetMapping("/matchUpdateData/{businessId}")
    public R<Long> searchUpdateData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                    @PathVariable("businessId") String businessId) {
        return R.ok(matchUpdateService.countUpdateDataByBusinessId(businessId));
    }

    @ApiOperation(value = "处理待更新数据", httpMethod = "PUT")
    @PutMapping("/matchUpdateData/{businessId}")
    @Log(title = "处理待更新数据", businessType = BusinessType.UPDATE)
    public R<Boolean> confirmUpdateData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                        @PathVariable("businessId") String businessId) {
        if (matchUpdateService.confirmUpdateData(businessId)) {
            return R.ok(true, MessageUtil.getMessage("handleSuccess"));
        } else {
            return R.fail(MessageUtil.getMessage("handleFailed"));
        }
    }

    @ApiOperation(value = "检查扩展物料映射", httpMethod = "POST")
    @PostMapping("/checkExpandMrtlMap")
    public R<MatchDataResultDto> checkExpandMrtlMap(@ApiParam(name = "data", value = "待处理未匹配数据", required = true)
                                                    @RequestBody @Validated ValidateList<DiffFormMatchDisDto> data) {
        return R.ok(handleMatchService.checkExpandMrtlMap(data));
    }

    @ApiOperation(value = "处理未匹配数据", httpMethod = "POST")
    @PostMapping("/handleMatchData/{businessId}")
    @Log(title = "处理未匹配数据", businessType = BusinessType.UPDATE)
    public R<MatchDataResultDto> handleMatchData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                 @PathVariable("businessId") String businessId,
                                                 @ApiParam(name = "data", value = "待处理未匹配数据", required = true)
                                                 @RequestBody @Validated HandleMatchVo data) {
        //先判断后台Job是否正在处理
        String batchNo = BatchFormUtils.getBatchNoByBizId(businessId);
        if(MatchUtil.isJobLocked(batchNo)){
            return R.fail("后台Job正在处理对账数据，请稍后再试！");
        }else{
            //加锁
            webLockService.newOrRestoreBatchWebLock(batchNo);
        }
        return handleMatchService.handleUnMatchData(businessId, data);
    }

    @ApiOperation(value = "继续处理匹配数据：盘盈亏或拆分", httpMethod = "POST")
    @PostMapping("/subsequentHandle/{businessId}")
    @Log(title = "继续处理匹配数据", businessType = BusinessType.UPDATE)
    public R subsequentHandle(@ApiParam(name = "businessId", value = "业务单号", required = true)
                              @PathVariable("businessId") String businessId,
                              @ApiParam(name = "data", value = "待处理未匹配数据", required = true)
                              @RequestBody @Validated SubsequentHandleVo data) {
        return handleMatchService.subsequentHandle(businessId, data);
    }

    @ApiOperation(value = "恢复卖场对账数据的对账状态", httpMethod = "PUT")
    @PutMapping("/recoverMarketData")
    @Log(title = "恢复卖场对账数据", businessType = BusinessType.UPDATE)
    public R recoverMarketData(@ApiParam(name = "data", value = "待恢复卖场数据", required = true)
                               @RequestBody @Validated ValidateList<DiffFormMatchDisDto> data) {
        /*
            1、仅限人工匹配进入已取消界面的数据，可操作改按钮
            2、点击按钮，所选客户数据进入未匹配页签
            3、删除原有的匹配原因及标记"
         */
        // 人工处理的，才允许恢复，系统通过更新结算单数据的，不允许恢复
        List<DiffFormMatchDisDto> errorList = data.stream()
                .filter(o -> o.getMtchMode() == MatchConstant.MTCH_MODE_AUTO).toList();
        if (errorList.isEmpty()) {
            // 更新卖场数据source_type-数据来源，由C-已取消改为：U-未匹配
            MatchDataResultDto dto = handleMatchService.recoverMarketData(data);
            return R.ok(dto, dto.getErrorMsg());
        } else {
            List<String> errorGroupIdlist = errorList.stream().map(DiffFormMatchDisDto::getGroup).toList();
            return R.fail(MessageFormat.format("恢复卖场对账数据的对账状态失败，分组号：{0}为系统取消的，不允许恢复对账状态！", errorGroupIdlist));
        }
    }

    @ApiOperation(value = "结束流程前校验", httpMethod = "GET")
    @GetMapping("/verifyProcData/{businessId}")
    public R verifyEndProc(@ApiParam(name = "businessId", value = "业务单号", required = true)
                           @PathVariable("businessId") String businessId) {
        // 流程结束时校验
        return handleMatchService.verifyEndProc(businessId);
    }

    @ApiOperation(value = "取消匹配", httpMethod = "POST")
    @PostMapping("/cancelMatch")
    @Log(title = "取消匹配", businessType = BusinessType.UPDATE)
    public R cancelMatch(@ApiParam(name = "data", value = "取消匹配数据", required = true)
                         @RequestBody @Validated CancelMatchVo data) {
        //先判断后台Job是否正在处理
        String batchNo = BatchFormUtils.getBatchNoByBizId(data.getBusinessId());
        if(MatchUtil.isJobLocked(batchNo)){
            return R.fail("后台Job正在处理对账数据，请稍后再试！");
        }else{
            //加锁
            webLockService.newOrRestoreBatchWebLock(batchNo);
        }

        if (handleMatchService.cancelMatch(data)) {
            return R.ok("取消匹配成功");
        } else {
            return R.fail("取消匹配失败");
        }
    }

    @ApiOperation(value = "保存备注内容", httpMethod = "POST")
    @PostMapping("/comments")
    @Log(title = "保存备注内容", businessType = BusinessType.UPDATE)
    public R<Boolean> updateComments(@ApiParam(name = "data", value = "待保存备注内容", required = true)
                                     @RequestBody @Validated ValidateList<DiffFormMatchDisDto> data) {
        // 校验是否存在：对账批次号和分组号
        if (CollUtil.isEmpty(data)) {
            return R.fail("数据为空，不能保存备注内容");
        } else {
            DiffFormMatchDisDto firstItem = data.getFirst();
            if (StringUtils.isEmpty(firstItem.getBatchNo()) || firstItem.getGroupNo() == null) {
                return R.fail("对账批次号和分组号不能为空，不能保存备注内容");
            }
            return R.ok(handleMatchService.updateCommentsByGroupNo(data));
        }
    }

    @ApiOperation(value = "导出Excel", httpMethod = "POST")
    @PostMapping("/excel")
    public void exportData(HttpServletResponse response,
                           @ApiParam(name = "data", value = "导出数据参数")
                           @RequestBody @Validated MatchDataFilterVo data) {
        // 查询对账批次号
        AcrcFormBatchHead batchHead = handleMatchService.searchBatchHead(data.getBusinessId());
        if (ObjectUtil.isNull(batchHead)) {
            throw new ServiceException("未查询到对账批次信息");
        }
        String batchNo = batchHead.getBatchNo();
        String tabType = data.getTabType();
        List<TableColumn> columns = data.getColumns();
        if (StringUtils.isEmpty(batchNo) || StringUtils.isEmpty(tabType)) {
            throw new ServiceException("对账批次号和tab页类型不能为空");
        }
        int pageSize = data.getPageSize();
        if (pageSize <= 0) {
            // 默认每页10条数据
            pageSize = 10;
        }
        EasyExcelUtil<DiffFormMatchDisDto> excelUtil = new EasyExcelUtil<>(DiffFormMatchDisDto.class);
        String balanceCompareNumberType = batchHead.getBalanceCompareNumberType();
        if (MatchConstant.TAB_TYPE_TALLY.equals(tabType)) {
            // EasyExcelUtil<DiffFormMatchTallyDto> excelUtil = new EasyExcelUtil<>(DiffFormMatchTallyDto.class);
//            List<String> hideColumns = excelUtil.getHideColumns(DiffFormMatchTallyDto.class, columns);
//            excelUtil.hideColumn(hideColumns.toArray(new String[0]));
            excelUtil.exportEasyExcleByPageWithHeaders(response, "未开系统票", "未开系统票",
                    pageInfo -> {
                        // 当前页数
                        String currentPageNumStr = String.valueOf(pageInfo.getPageNum());
                        // 流水号
                        AtomicInteger index = new AtomicInteger(1);
                        // 查询未理货提单号清单：无量差，无系统发票的提单号
                        List<AcrcFormSapData> sapData = handleMatchService.searchNoTallyData(batchNo, balanceCompareNumberType, null);
                        TableDataInfo<AcrcFormSapData> sapDataTable = getDataTable(sapData);
                        List<DiffFormMatchDisDto> diffFormMatchDisDtos = new ArrayList<>();
                        if (CollUtil.isNotEmpty(sapData)) {
                            sapData.forEach(item -> diffFormMatchDisDtos.add(MatchUtil.convertSapItemToNoTallyDisplayData(balanceCompareNumberType, item, MatchUtil.getItemNumIndex(currentPageNumStr, index))));
                            // 根据对账批次号获取未理货流程实例ID，默认取第一个，对账岗=未理货流程获取审批人
                            handleMatchService.handleTallyEmpname(batchNo, diffFormMatchDisDtos);
                        }
                        // #8414 #8568 正式环境：提单单价、客户单价，导出excel无值   原因：导出结构与查询时不一致
                        // List<DiffFormMatchTallyDto> dtoList = new ArrayList<>();
                        // diffFormMatchDisDtos.forEach(item -> dtoList.add(BeanUtil.copyProperties(item, DiffFormMatchTallyDto.class)));
                        // 设置序号： 页数+行号
                        TableDataInfo<DiffFormMatchDisDto> dtoDataTable = new TableDataInfo<>();
                        dtoDataTable.setRows(diffFormMatchDisDtos);
                        dtoDataTable.setTotal(sapDataTable.getTotal());
                        return dtoDataTable;
                    }, columns, pageSize);
        } else if (AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(tabType)) {
            // EasyExcelUtil<DiffFormMatchCancelledDto> excelUtil = new EasyExcelUtil<>(DiffFormMatchCancelledDto.class);
//            List<String> hideColumns = excelUtil.getHideColumns(DiffFormMatchCancelledDto.class, columns);
//            excelUtil.hideColumn(hideColumns.toArray(new String[0]));
            excelUtil.exportEasyExcleByPageWithHeaders(response, "已取消", "已取消",
                    pageInfo -> {
                        // 当前页数
                        String currentPageNumStr = String.valueOf(pageInfo.getPageNum());
                        // 流水号
                        AtomicInteger index = new AtomicInteger(1);
                        // 查询待更新和已标记删除数据
                        List<DiffFormMatchDisDto> canlledDtoList = new ArrayList<>();
                        List<AcrcFormMarketDataDele> handleData = handleMatchService.searchCancelData(batchNo, balanceCompareNumberType, null);
                        TableDataInfo<AcrcFormMarketDataDele> handleDataTable = getDataTable(handleData);

                        if (CollUtil.isNotEmpty(handleData)) {
                            // 查询匹配原因字典码
                            Map<String, String> dicMatchReason = DictUtil.getDicData(DictConstant.MATCHING_REASON)
                                    .get(StringUtils.toCamelCase(DictConstant.MATCHING_REASON)).stream()
                                    .collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
                            handleData.forEach(item -> {
                                // 转换卖场数据为无法匹配流程显示数据
                                AcrcFormMarketData tempMarketData = new AcrcFormMarketData();
                                BeanUtils.copyProperties(item, tempMarketData);
                                DiffFormMatchDisDto displayData = MatchUtil.convertMarketDataToDisplayData(balanceCompareNumberType, tempMarketData, dicMatchReason);
                                // 赋值备注
                                displayData.setComments(item.getSgbz());
                                // 赋值合计结算数量
                                displayData.setDocAmt(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, tempMarketData));
                                displayData.setSumAmtInbox(tempMarketData.getAmtInbox());
                                displayData.setGroup(MatchUtil.generateGroupId(tempMarketData.getGroupNo()));
                                displayData.setTempMrtl(tempMarketData.getMrtl());
                                // 序号
                                displayData.setItemNumIndex(MatchUtil.getItemNumIndex(currentPageNumStr, index));
                                canlledDtoList.add(displayData);
                            });
                        }
                        // #8414 #8568 正式环境：提单单价、客户单价，导出excel无值   原因：导出结构与查询时不一致
                        TableDataInfo<DiffFormMatchDisDto> canlledDataTable = new TableDataInfo<>();
                        canlledDataTable.setRows(canlledDtoList);
                        canlledDataTable.setTotal(handleDataTable.getTotal());
                        return canlledDataTable;
                    }, columns, pageSize);
        } else {
            // 取物料映射数据
            List<DiffCfgMrtlMap> mrtlMapsList = mrtlMapService.searchMrtlMap(batchHead.getSalesOrg(), batchHead.getBu(), batchHead.getCust());
            switch (tabType) {
                case AcrcConstant.ACCT_DATA_SOURCE_MATCHED:
                    // #8414 #8568 正式环境：提单单价、客户单价，导出excel无值   原因：导出结构与查询时不一致
                    // EasyExcelUtil<DiffFormMatchDisDto> matchedDtoExcelUtil = new EasyExcelUtil<>(DiffFormMatchDisDto.class);
//                    List<String> hideColumns = matchedDtoExcelUtil.getHideColumns(DiffFormMatchMatchedDto.class, columns);
//                    matchedDtoExcelUtil.hideColumn(hideColumns.toArray(new String[0]));
                    excelUtil.exportEasyExcleByPageWithHeaders(response, "已匹配数据", "已匹配数据",
                            pageInfo -> {
                                // 当前页数
                                String currentPageNumStr = String.valueOf(pageInfo.getPageNum());
                                // 流水号
                                AtomicInteger index = new AtomicInteger(1);
                                TableDataInfo<DiffFormMatchDisDto> matchedDataTable = new TableDataInfo<>();
                                // 查询卖场数据的物料清单，按物料分页
                                TableDataInfo<String> dataTable = getDataTable(handleMatchService.searchMarketMrtlByPage(batchHead, tabType));
                                if (CollUtil.isEmpty(dataTable.getRows())) {
                                    matchedDataTable.setTotal(0);
                                    return matchedDataTable;
                                }

                                List<String> marketAllMrtl = new ArrayList<>(dataTable.getRows());
                                // 取物料映射数据
                                Map<String, String> tempMrtlMap = new HashMap<>();
                                // 物料映射表中获取映射物料
                                if (CollUtil.isNotEmpty(mrtlMapsList)) {
                                    handleMrtlMap(mrtlMapsList, marketAllMrtl, tempMrtlMap);
                                }
                                // 所有物料清单，去重
                                List<String> handleMrtlList = marketAllMrtl.stream().distinct().toList();
                                // 根据分组号查询并分类汇总类
                                List<DiffFormMatchDisDto> diffFormMatchDisDtos = handleMatchService.searchItemData(batchNo,
                                        balanceCompareNumberType,
                                        handleMrtlList,
                                        tempMrtlMap,
                                        tabType,
                                        null);
                                sortItems(diffFormMatchDisDtos);
                                diffFormMatchDisDtos.forEach(item -> {
                                    // 序号
                                    item.setItemNumIndex(MatchUtil.getItemNumIndex(currentPageNumStr, index));
                                });
                                matchedDataTable.setRows(diffFormMatchDisDtos);
                                matchedDataTable.setTotal(dataTable.getTotal());
                                return matchedDataTable;
                            }, columns, pageSize);
                    break;
                case AcrcConstant.ACCT_DATA_SOURCE_UNMATCH:
                    List<AcrcFormSapData> handleSapData = handleMatchService.searchSapUnilateralDataForExport(batchHead);
                    // #8414 #8568 正式环境：提单单价、客户单价，导出excel无值   原因：导出结构与查询时不一致
                    // EasyExcelUtil<DiffFormMatchDisDto> matchDisDtoExcelUtil = new EasyExcelUtil<>(DiffFormMatchDisDto.class);
//                    List<String> hideColumns1 = matchDisDtoExcelUtil.getHideColumns(DiffFormMatchDisDto.class, columns);
//                    matchDisDtoExcelUtil.hideColumn(hideColumns1.toArray(new String[0]));
                    excelUtil.exportEasyExcleByPageWithHeaders(response, "待确认", "待确认",
                            pageInfo -> {
                                // 当前页数
                                String currentPageNumStr = String.valueOf(pageInfo.getPageNum());
                                // 流水号
                                AtomicInteger index = new AtomicInteger(1);
                                TableDataInfo<DiffFormMatchDisDto> unMatchedDataTable = new TableDataInfo<>();
                                // 查询卖场数据的物料清单，按物料分页
                                TableDataInfo<String> dataTable = getDataTable(handleMatchService.searchMarketMrtlByPage(batchHead, tabType));
                                if (CollUtil.isEmpty(dataTable.getRows())) {
                                    unMatchedDataTable.setTotal(0);
                                    return unMatchedDataTable;
                                }
                                // 首次查询时，如果只有1页，加载不在卖场物料里的我司单边， 如果最后一页，加载在卖场物料里的我司单边
                                boolean isSearchPurelySapUnilateral = (pageInfo.isIsFirstPage() && dataTable.getTotal() <= pageInfo.getPageSize()) || pageInfo.isIsLastPage();
                                List<String> marketAllMrtl = new ArrayList<>(dataTable.getRows());
                                Map<String, String> tempMrtlMap = new HashMap<>();
                                // 物料映射表中获取映射物料
                                if (CollUtil.isNotEmpty(mrtlMapsList)) {
                                    // 卖场物料数据增加物料映射数据，且去重
                                    handleMrtlMap(mrtlMapsList, marketAllMrtl, tempMrtlMap);
                                }
                                // 根据分组号查询并分类汇总类
                                List<DiffFormMatchDisDto> diffFormMatchDisDtos = handleMatchService.searchItemData(batchNo,
                                        balanceCompareNumberType,
                                        marketAllMrtl,
                                        tempMrtlMap,
                                        tabType,
                                        null);
                                if (CollUtil.isNotEmpty(diffFormMatchDisDtos)) {
                                    // 处理我方单边数据
                                    handleMatchService.mergeSapUnilateralDataForExport(batchHead, handleSapData, diffFormMatchDisDtos, marketAllMrtl, tempMrtlMap, isSearchPurelySapUnilateral);
                                    sortItems(diffFormMatchDisDtos);
                                    // 序号
                                    diffFormMatchDisDtos.forEach(item -> item.setItemNumIndex(MatchUtil.getItemNumIndex(currentPageNumStr, index)));
                                }
                                unMatchedDataTable.setRows(diffFormMatchDisDtos);
                                // 设置差异原因
                                MatchUtil.setUnMtchDiffTxt(unMatchedDataTable);
                                unMatchedDataTable.setTotal(dataTable.getTotal());
                                return unMatchedDataTable;
                            }, columns, pageSize);
                    break;
                default:
                    break;
            }

        }
    }

    @ApiOperation(value = "根据对账批次号刷新匹配", httpMethod = "POST")
    @PostMapping("/batch/{businessId}")
    @Log(title = "对账批次刷新匹配", businessType = BusinessType.UPDATE)
    public R<List<DiffFormMatchDisDto>> matchDataByBatchNo(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                           @PathVariable("businessId") String businessId,
                                                           @ApiParam(name = "sapSingleData", value = "已加入未匹配的我司单边数据", required = true)
                                                           @RequestBody List<DiffFormMatchDisDto> sapSingleData) {
        List<String> msgList = new ArrayList<>();
        // 刷新匹配新加入对账批次的我司数据，并返回给前端
        List<DiffFormMatchDisDto> handledData = new ArrayList<>();
        if (handleMatchService.matchDataByBatchNo(businessId, msgList, sapSingleData, handledData)) {
            return R.ok(handledData, MessageFormat.format("刷新匹配数据成功，消息：{0}", msgList));
        }
        return R.fail(handledData, MessageFormat.format("刷新匹配数据失败，消息：{0}", msgList));
    }

    @ApiOperation(value = "根据字段查询我司单边数据", httpMethod = "POST")
    @PostMapping("/sapBatchData")
    public R<List<DiffFormMatchDisDto>> searchSapUnilateralData(@ApiParam(name = "data", value = "查询我司单边数据入参", required = true)
                                                                @RequestBody @Validated SapUnilateralDataVo data) {
        // 待补查询逻辑
        return R.ok(handleMatchService.searchSapUnilateralData(data));
    }

    @ApiOperation(value = "批量盘盈亏", httpMethod = "POST")
    @PostMapping("/handleInventory/{businessId}")
    @Log(title = "批量盘盈亏", businessType = BusinessType.INSERT)
    public R handleBatchInventory(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                  @PathVariable("businessId") String businessId) {
        //先判断后台Job是否正在处理
        String batchNo = BatchFormUtils.getBatchNoByBizId(businessId);
        if(MatchUtil.isJobLocked(batchNo)){
            return R.fail("后台Job正在处理对账数据，请稍后再试！");
        }else{
            //加锁
            webLockService.newOrRestoreBatchWebLock(batchNo);
        }

        return handleMatchService.handleBatchInventory(businessId);
    }

    @ApiOperation(value = "刷新理货状态", httpMethod = "POST")
    @PostMapping("/tally/{businessId}")
    @Log(title = "刷新理货状态", businessType = BusinessType.UPDATE)
    public R refreshTallyStatus(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                @PathVariable("businessId") String businessId) {
        //先判断后台Job是否正在处理
        String batchNo = BatchFormUtils.getBatchNoByBizId(businessId);
        if(MatchUtil.isJobLocked(batchNo)){
            return R.fail("后台Job正在处理对账数据，请稍后再试！");
        }else{
            //加锁
            webLockService.newOrRestoreBatchWebLock(batchNo);
        }
        // 查询对账批次号
        return handleMatchService.refreshTallyStatus(businessId);
    }

    @ApiOperation(value = "根据单据号查询待处理数据数量", httpMethod = "GET")
    @GetMapping("/count/{businessId}")
    public R<Map<String, Integer>> getMatchCount(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                 @PathVariable("businessId") String businessId) {
        return R.ok(handleMatchService.getMatchCount(businessId));
    }

    /**
     * @param batchNo 对账批次号
     * @param output  返回数据
     * @return boolean
     * @Description 是否存在job锁
     * @Author xinpu
     * @Date 2024-10-29 15:29
     */
    private boolean isJobLocked(String batchNo, TableDataInfo<DiffFormMatchDisDto> output) {
        Map<String, String> batchWebLock = webLockService.getBatchWebLock(batchNo);
        if (CollUtil.isNotEmpty(batchWebLock)) {
            String lockUserName = batchWebLock.get(AcrcWebLockConstant.WEB_LOCK_MAP_KEY_USERNAME);
            // 判断是否job锁
            String userId = BatchFormUtils.getBackendAccount().getValue();
            if (StringUtils.equals(lockUserName, userId)) {
                output.setCode(Constants.FAIL);
                output.setMsg("后台Job正在处理对账数据，请稍后再试！");
                return true;
            }
        }
        return false;
    }

    @GetMapping("/sseTest")
    @ApiOperation(value = "sse测试", httpMethod = "GET")
    public R noticeCustDataChanged(@ApiParam("域账号") @RequestParam("userName") @NotBlank String userName,
                                   @ApiParam("对账批次号") @RequestParam("batchNo") @NotBlank String batchNo) {

        String uid = String.join("@",batchNo, "dataChange");
        BatchFormUtils.sseSendMsg(uid, true, null, false);
        return R.ok(null, "消息发送成功！");

    }

    @ApiOperation(value = "查询无法匹配跟进流程页签标记", httpMethod = "GET")
    @GetMapping("/tabFlag/{businessId}")
    public R<UnmatchTabFlagDTO> getTabFlag(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                           @PathVariable("businessId") String businessId) {
        CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (null != commHead) {
            return R.ok(MatchUtil.getUnMatchFormFlag(commHead.getBatchNo()));
        } else {
            return R.fail("未找到业务单号对应的业务单头！");
        }

    }

    /**
     * @MethodName: getSettlementUnit
     * @Description: 根据物料号查询结算单位
     * @Author: yangmingrui
     * @Date: 2025/5/22 14:18
     * @param: matnr 物料号
     * @return: com.ruoyi.common.core.domain.R<java.util.List < java.lang.String>>
     */
    @ApiOperation(value = "查询物料结算单位", httpMethod = "GET")
    @GetMapping("/settlementUnit/{matnr}")
    public R<List<String>> getSettlementUnit(@ApiParam(name = "matnr", value = "物料号", required = true)
                                             @PathVariable("matnr") String matnr) {
        return R.ok(mdmService.getSettlementUnit(matnr));
    }

    @ApiOperation(value = "删除分组内我司数据", httpMethod = "POST")
    @PostMapping("/deleSapData/{businessId}")
    @Log(title = "删除分组内我司数据", businessType = BusinessType.DELETE)
    public R deleteGroupSapData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                 @PathVariable("businessId") String businessId,
                                                 @ApiParam(name = "data", value = "待处理数据", required = true)
                                                 @RequestBody HandleMatchVo data) {
        handleMatchService.deleteGroupSapData(businessId, data);
        return R.ok(null, "删除成功！");
    }

    /**
     * @MethodName: getCustMergeDetail
     * @Description: 查询客户合并明细
     * @Author: yangmingrui
     * @Date: 2025/9/25 15:51
     * @param: businessId
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>>
     *
     */
    @ApiOperation(value = "查询客户合并明细", httpMethod = "POST")
    @PostMapping("/custMergeDetail/{businessId}")
    public R<List<DiffFormMatchDisDto>> getCustMergeDetail(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                               @PathVariable("businessId") String businessId,
                                                           @ApiParam(name = "data", value = "待处理数据", required = true)@RequestBody DiffFormMatchDisDto data){
        return R.ok(handleMatchService.queryCustMergeDetail(businessId, data));
    }

    /**
     * @MethodName: deleBatchSapData
     * @Description: 删除批次内我司数据
     * @Author: yangmingrui
     * @Date: 2025/10/28 17:25
     * @param: businessId
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.dto.MatchDataResultDto>
     */
    @ApiOperation(value = "删除批次内我司数据", httpMethod = "POST")
    @PostMapping("/batchSapData/{businessId}/{nodeId}")
    @Log(title = "删除批次内我司数据", businessType = BusinessType.UPDATE)
    public R<MatchDataResultDto> deleBatchSapData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                 @PathVariable("businessId") String businessId,
                                                  @ApiParam(name = "nodeId", value = "审批流节点id", required = true)
                                                  @PathVariable("nodeId") String nodeId,
                                                 @ApiParam(name = "data", value = "待处理未匹配数据", required = true)
                                                 @RequestBody HandleMatchVo data) {
        return R.ok(handleMatchService.deleteBatchSapData(businessId, nodeId, data));
    }
    
    @ApiOperation(value = "单边数据匹配", httpMethod = "POST")
    @PostMapping("/singleSideMatch/{businessId}")
    @Log(title = "单边数据匹配", businessType = BusinessType.UPDATE)
    public R<MatchDataResultDto> singleSideMatch(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                 @PathVariable("businessId") String businessId,
                                                 @ApiParam(name = "data", value = "待处理未匹配数据", required = true)
                                                 @RequestBody @Validated HandleSingleSideMatchVo data){
        //先判断后台Job是否正在处理
        String batchNo = BatchFormUtils.getBatchNoByBizId(businessId);
        if(MatchUtil.isJobLocked(batchNo)){
            return R.fail("后台Job正在处理对账数据，请稍后再试！");
        }else{
            //加锁
            webLockService.newOrRestoreBatchWebLock(batchNo);
        }
        return R.ok(handleMatchService.handleSingleSideMatch(businessId, data));
    }

    @ApiOperation(value = "确认单边数据匹配", httpMethod = "POST")
    @PostMapping("/confirmSingleSideMatch/{businessId}")
    @Log(title = "确认单边数据匹配", businessType = BusinessType.UPDATE)
    public R confirmSingleSideMatch(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                 @PathVariable("businessId") String businessId,
                                                 @ApiParam(name = "data", value = "待处理未匹配数据", required = true)
                                                 @RequestBody @Validated HandleSingleSideMatchVo data){
        //先判断后台Job是否正在处理
        String batchNo = BatchFormUtils.getBatchNoByBizId(businessId);
        if(MatchUtil.isJobLocked(batchNo)){
            return R.fail("后台Job正在处理对账数据，请稍后再试！");
        }else{
            //加锁
            webLockService.newOrRestoreBatchWebLock(batchNo);
        }
        handleMatchService.confirmSingleSideMatch(businessId, data);
        return R.ok();
    }
}
