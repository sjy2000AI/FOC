package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.SapSoInvoiceConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.DiffFormSpreadProc;
import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import cn.wilmar.acrc.domain.dto.SpreadRppiErrorResultDto;
import cn.wilmar.acrc.domain.dto.SpreadValidationResultDto;
import cn.wilmar.acrc.domain.vo.SpreadProcBatchUpdateVo;
import cn.wilmar.acrc.enums.DiffSpreadProcBatchUpdateFieldEnum;
import cn.wilmar.acrc.mapper.DiffFormSpreadProcMapper;
import cn.wilmar.acrc.mapper.DiffFormSpreadRppiMapper;
import cn.wilmar.acrc.service.IDiffFormLoanService;
import cn.wilmar.acrc.service.IDiffFormSpreadProcService;
import cn.wilmar.acrc.service.IDiffFormSpreadRppiService;
import cn.wilmar.acrc.util.MatchUtil;
import cn.wilmar.acrc.util.SpreadUtil;
import cn.wilmar.acrc.util.YhsoUtil;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.date.DateUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteMdmDataService;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【diff_form_spread_proc(价差流程显示数据表)】的数据库操作Service实现
 * @createDate 2024-01-22 17:20:15
 */
@Service
public class DiffFormSpreadProcServiceImpl extends ServiceImpl<DiffFormSpreadProcMapper, DiffFormSpreadProc> implements IDiffFormSpreadProcService {
    private final IDiffFormLoanService diffFormLoanService;
    private final RemoteMdmDataService remoteMdmDataService;
    private final IDiffFormSpreadRppiService spreadRppiService;

    @Autowired
    public DiffFormSpreadProcServiceImpl(IDiffFormLoanService diffFormLoanService,
                                         RemoteMdmDataService remoteMdmDataService,
                                         IDiffFormSpreadRppiService spreadRppiService) {
        this.diffFormLoanService = diffFormLoanService;
        this.remoteMdmDataService = remoteMdmDataService;
        this.spreadRppiService = spreadRppiService;
    }

    @Override
    @Slave
    public List<DiffFormSpreadProc> searchByBusinessId(String businessId) {
        List<DiffFormSpreadProc> output = list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId));
        // 处理查询后的差异数据
        handleProcData(businessId, output);
        return output;
    }

    @Override
    public List<DiffFormSpreadProc> searchOurProcByBusinessId(String businessId) {
        // 不能加@Slave注解，保存单据时，前置流程自动执行系统发票，不能从从库查询
        return list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .eq(DiffFormSpreadProc::getBearer, SpreadConstant.BEARER_OUR));
    }

    @Override
    @Slave
    public List<DiffFormSpreadProc> searchByGroupNo(String businessId, List<Integer> groupNoList, Map<String, MultiVauleFilterVo> filters) {
        if (CollectionUtils.isEmpty(groupNoList)) {
            return new ArrayList<>();
        }
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<Integer>> partitionList = ListUtil.partition(groupNoList, 1000);
        // 构建过滤条件
        LambdaQueryWrapper<DiffFormSpreadProc> qw = MultiVauleFilterUtil.buildFilterConditions(filters, DiffFormSpreadProc.class);
        // 必须加排序，否则前端合并单元格会有问题
        qw.eq(DiffFormSpreadProc::getBusinessId, businessId)
                .orderByAsc(List.of(DiffFormSpreadProc::getGroupNo, DiffFormSpreadProc::getId))
                .and(wrapper -> partitionList.forEach(sublist -> wrapper.in(DiffFormSpreadProc::getGroupNo, sublist)));
        List<DiffFormSpreadProc> output = list(qw);
        // 处理查询数据的group和客户分组字段，数量金额2位小数显示，是否强制价策，是否尾差，贸易类型，差异数据错误消息赋值到前端的：开票凭证处理消息中
        handleProcData(businessId, output);
        return output;
    }

    /**
     * @Description 补充借贷项数据
     * @param businessId 业务单号
     * @param output 差异数据
     * @Author xinpu
     * @Date 2024-04-21 10:03
     */
    private void handleLoandData(String businessId, List<DiffFormSpreadProc> output) {
        // 补充借贷项数据
        List<DiffFormLoan> loanList = diffFormLoanService.list(new LambdaQueryWrapper<DiffFormLoan>().eq(DiffFormLoan::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(loanList)) {
            // 按proc_id转map
            Map<Long, DiffFormLoan> loanMap = loanList.stream()
                    .collect(Collectors.toMap(DiffFormLoan::getProcId, Function.identity(), (key1, key2) -> key1));
            output.forEach(procEntry -> {
                DiffFormLoan loanEntry = loanMap.get(procEntry.getId());
                if (loanEntry != null) {
                    // 借贷项数据
                    procEntry.setYhsoVbeln(loanEntry.getYhsoVbeln());
                    procEntry.setYhsoMessage(loanEntry.getYhsoMessage());
                    procEntry.setVbelnDate(loanEntry.getVbelnDate());
                    // 系统发票数据
                    procEntry.setVf01Invoice(loanEntry.getVf01Invoice());
                    procEntry.setVf01InvoiceDate(loanEntry.getBudat());
                    procEntry.setVf01InvoiceMsg(loanEntry.getVf01InvoiceMsg());

                    if (SapSoInvoiceConstant.SEND_TO_FLAG == loanEntry.getYhsoFlag()
                            && StringUtils.isEmpty(procEntry.getYhsoVbeln())
                            && StringUtils.isEmpty(procEntry.getYhsoMessage())) {
                        procEntry.setYhsoMessage("已推送SAP，未收到处理结果");
                    }

                    if (SapSoInvoiceConstant.SEND_TO_FLAG == loanEntry.getYhinvoiceFlag()
                            && StringUtils.isEmpty(procEntry.getVf01Invoice())
                            && StringUtils.isEmpty(procEntry.getVf01InvoiceMsg())) {
                        procEntry.setYhsoMessage("已推送SAP，未收到处理结果");
                    }
                }
            });
        }
    }

    @Override
    @Slave
    public List<DiffFormSpreadProc> searchGroupNoList(String businessId, Map<String, MultiVauleFilterVo> filters) {
        // 构建过滤条件
        LambdaQueryWrapper<DiffFormSpreadProc> qw = MultiVauleFilterUtil.buildFilterConditions(filters, DiffFormSpreadProc.class);
        return list(qw.select(DiffFormSpreadProc::getGroupNo)
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .groupBy(DiffFormSpreadProc::getGroupNo)
                .orderByAsc(DiffFormSpreadProc::getGroupNo));
    }

    @Override
    public List<DiffFormSpreadProc> searchProcDataByProcType(String businessId, String procType) {
        List<DiffFormSpreadProc> output;
        LambdaQueryWrapper<DiffFormSpreadProc> qw = new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .groupBy(DiffFormSpreadProc::getGroupNo)
                .orderByAsc(DiffFormSpreadProc::getGroupNo);
        switch (procType) {
            case SpreadConstant.PROC_TYPE_DIFF_PRICE_20:
                // 单价差异占比：绝对值大于20%的数据
                qw.and(o -> o.gt(DiffFormSpreadProc::getPersentDup, SpreadConstant.DIFF_PRICE_20)
                        .or(q -> q.lt(DiffFormSpreadProc::getPersentDup, SpreadConstant.DIFF_PRICE_20.negate()))
                );
                break;
            case SpreadConstant.PROC_TYPE_CK:
                // 差异原因：真实错扣
                qw.eq(DiffFormSpreadProc::getDiffReason, SpreadConstant.DIFF_REASON_REAL_ERROR);
                break;
            default:
                break;
        }
        output = list(qw);
        // 处理查询后的差异数据
        handleProcData(businessId, output);
        return output;
    }

    /**
     * @Description 处理查询后的差异数据
     * @param businessId 业务单号
     * @param output 输出清单
     * @Author xinpu
     * @Date 2024-04-22 15:46
     */
    private void handleProcData(String businessId, List<DiffFormSpreadProc> output) {
        if (CollUtil.isNotEmpty(output)) {
            // 处理贸易类型描述和物料中类描述
            Map<String, String> mrtlMidClassMap = new HashMap<>();
            R<List<MdmMaterialMidClass>> mdmMaterialMidClassR = remoteMdmDataService.listMatMidClass(SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == mdmMaterialMidClassR.getCode()) {
                List<MdmMaterialMidClass> mdmMaterialMidClassList = mdmMaterialMidClassR.getData();
                if (CollUtil.isNotEmpty(mdmMaterialMidClassList)) {
                    mrtlMidClassMap.putAll(mdmMaterialMidClassList.stream()
                            .collect(Collectors.toMap(MdmMaterialMidClass::getMidClass, MdmMaterialMidClass::getMidClassTxt, (key1, key2) -> key1)));
                }
            }
            output.forEach(procEntry -> {
                procEntry.setGroup(MatchUtil.generateGroupId(procEntry.getGroupNo()));
                procEntry.setCustomQuantityId(String.join(",", String.valueOf(procEntry.getGroupNo()), procEntry.getMrtl()));
                // 销售数量
                procEntry.setSalesAmt(SpreadUtil.formartNum(procEntry.getSalesAmt()));
                // 对账数量
                procEntry.setNum(SpreadUtil.formartNum(procEntry.getNum()));
                // 我司总价
                procEntry.setTotalPrice(SpreadUtil.formartAmount(procEntry.getTotalPrice()));
                // 金额差
                procEntry.setDiffAmount(SpreadUtil.formartAmount(procEntry.getDiffAmount()));
                // 是否贸易
                if (StringUtils.isEmpty(procEntry.getMydd())) {
                    procEntry.setMydd(MessageUtil.getMessage("no"));
                } else if (SpreadConstant.SAP_STR_TRUE.equalsIgnoreCase(procEntry.getMydd())) {
                    procEntry.setMydd(MessageUtil.getMessage("yes"));
                }
                // 物料中类描述
                procEntry.setMrtlClass(mrtlMidClassMap.get(procEntry.getMrtlClass()));
                // 是否强制价策
                procEntry.setRppiFlagTxt(SpreadUtil.getFlagTxt(procEntry.getRppiFlag()));
                // 是否尾差
                procEntry.setTailFlagTxt(SpreadUtil.getFlagTxt(procEntry.getTailFlag()));
                // 差异数据错误消息赋值到前端的：开票凭证处理消息中
                if (StringUtils.isNotEmpty(procEntry.getErrorMsg()) && StringUtils.isEmpty(procEntry.getVf01InvoiceMsg())) {
                    procEntry.setVf01Invoice(procEntry.getErrorMsg());
                }
            });
            // 合并后的：订单创建日期，按：分组编码+物料号维度合并，多个用用“;”隔开，前端显示用
            output.stream().collect(Collectors.groupingBy(DiffFormSpreadProc::getCustomQuantityId))
                    .forEach((key, value) -> {
                        List<Date> salesOrderDateList = value.stream()
                                .map(DiffFormSpreadProc::getSalesOrderDate)
                                .filter(Objects::nonNull)
                                .distinct().toList();
                        value.forEach(item -> {
                            item.setSalesOrderDateList(salesOrderDateList);
                            item.setMergeSalesOrderDate(salesOrderDateList.stream()
                                    .map(DateUtils::dateTime)
                                    .collect(Collectors.joining(";")));
                        });
                    });
            // 补充借贷项数据
            handleLoandData(businessId, output);
        }
    }

    @Override
    public List<DiffFormSpreadProc> searchExceptionProcData(String businessId, List<DiffFormLoan> loanList) {
        /*
        三种业务场景
            1、没有借贷项数据，显示所有承担方=我司承担的数据
            2、有异常借贷项数据，按异常借贷项数据的差异数据id清单查询
            3、没有异常借贷项数据，返回空list
         */
        // 过滤异常借贷项数据
        List<DiffFormLoan> errorLoanlist = loanList.stream()
                .filter(item -> StringUtils.isEmpty(item.getSysInvoice()) || StringUtils.isEmpty(item.getVf01Invoice()))
                .toList();
        // 判断：是否有借贷项数据
        boolean beNoLoanData = CollUtil.isEmpty(loanList);
        // 判断：是否有异常借贷项数据
        boolean beHasErrorLoandata = CollUtil.isNotEmpty(errorLoanlist);
        if (beNoLoanData || beHasErrorLoandata) {
            // 异常借贷项数据的差异数据id清单
            List<Long> procIdList = errorLoanlist.stream().map(DiffFormLoan::getProcId).toList();
            // 显示差异原因为“我司承担”、且借贷项凭证号或系统发票号为空的数据

            List<DiffFormSpreadProc> output = list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                    .eq(DiffFormSpreadProc::getBusinessId, businessId)
                    .groupBy(DiffFormSpreadProc::getGroupNo)
                    .orderByAsc(List.of(DiffFormSpreadProc::getGroupNo, DiffFormSpreadProc::getId))
                    .eq(DiffFormSpreadProc::getBearer, SpreadConstant.BEARER_OUR)
                    .in(CollUtil.isNotEmpty(procIdList), DiffFormSpreadProc::getId, procIdList));
            // 处理查询后的差异数据
            handleProcData(businessId, output);
            return output;
        }
        // 没有错误的接待下数据时，返回空
        return new ArrayList<>();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProcDataByGroupNoBatch(CommCcpHead head, List<DiffFormSpreadProc> data, boolean beMustRppi, SpreadValidationResultDto result) {
        // 获取所有分组号差异数据
        List<Integer> groupNoList = data.stream().map(DiffFormSpreadProc::getGroupNo).distinct().toList();
        Map<Integer, List<DiffFormSpreadProc>> inputGroupNoMap = data.stream().collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo));
        Map<Long, DiffFormSpreadProc> inputIdMap = data.stream()
                .collect(Collectors.toMap(DiffFormSpreadProc::getId, item -> item, (key1, key2) -> key1));
        List<DiffFormSpreadProc> handleData = list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, head.getBusinessId())
                .and(o -> ListUtil.partition(groupNoList, 1000)
                        .forEach(subList -> o.or().in(DiffFormSpreadProc::getGroupNo, subList))));
        if (CollUtil.isEmpty(handleData)) {
            throw new ServiceException("未查询到待处理数据");
        }
        // 更新差异明细：差异承担方，业务原因，订单原因，差异原因，修正系统发票号，修正系统发票行项目号
        // 如果差异承担方=客户承担-不改结算（我方为准）时，清空业务原因，差异原因自动赋值：卖场价格错误 USER STORY 137099 TASK 138450
        inputGroupNoMap.forEach((groupNo, procList) -> procList.forEach(procItem -> {
            if (SpreadConstant.BEARER_CUSTOM_NOT_MODIFY.equals(procItem.getBearer())) {
                // 业务原因，订单原因
                procItem.setBusiReason(null);
                procItem.setBusiReasonTxt(null);
                procItem.setOrderReason(null);
                procItem.setOrderReasonTxt(null);
                // 差异原因自动赋值：卖场价格错误
                procItem.setDiffReason(SpreadConstant.DIFF_REASON_STORE_PRICE_ERROR);
                procItem.setDiffReasonTxt(SpreadConstant.DIFF_REASON_STORE_PRICE_ERROR_TXT);
            }
        }));
        handleData.forEach(item -> {
            DiffFormSpreadProc firstItem = inputGroupNoMap.get(item.getGroupNo()).getFirst();
            item.setBusiReason(firstItem.getBusiReason());
            item.setBusiReasonTxt(firstItem.getBusiReasonTxt());
            item.setBearer(firstItem.getBearer());
            item.setBearerTxt(firstItem.getBearerTxt());
            item.setOrderReason(firstItem.getOrderReason());
            item.setOrderReasonTxt(firstItem.getOrderReasonTxt());
            item.setDiffReason(firstItem.getDiffReason());
            item.setDiffReasonTxt(firstItem.getDiffReasonTxt());
            // 赋值：修正系统发票号，修正发票行项目号
            DiffFormSpreadProc inputProcItem = inputIdMap.get(item.getId());
            if (inputProcItem != null) {
                item.setUpdateSysInvoice(inputProcItem.getUpdateSysInvoice());
                item.setUpdateInvoiceItem(inputProcItem.getUpdateInvoiceItem());
                // 格式化修正发票行项目号
                handleProcUpdateInvoice(item);
            }
            // 赋值价策数据
            item.setPriceNo(firstItem.getPriceNo());
        });

        // 更新是否强制价策
        Map<Integer, List<DiffFormSpreadProc>> groupMap = handleData.stream().collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo));
        final boolean isYjso = SpreadConstant.VKORG_YJSO.equals(head.getSalesOrg());
        setRppiFlag(beMustRppi, groupMap, isYjso);
        // 删除没有价策单号的价策
        List<Integer> handleDelRppiGroupNoList = handleData.stream()
                .filter(item -> StringUtils.isEmpty(item.getPriceNo()))
                .map(DiffFormSpreadProc::getGroupNo)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(handleDelRppiGroupNoList)) {
            spreadRppiService.remove(new LambdaQueryWrapper<DiffFormSpreadRppi>()
                    .eq(DiffFormSpreadRppi::getBusinessId, head.getBusinessId())
                    .and(o -> ListUtil.partition(handleDelRppiGroupNoList, 200)
                            .forEach(subList -> o.or().in(DiffFormSpreadRppi::getGroupNo, subList))));
        }
        // 更新价差数据
        IDiffFormSpreadProcService currService = (IDiffFormSpreadProcService) AopContext.currentProxy();
        return currService.updateBatchById(handleData);
    }

    /***
     * @Description 检查价策数据
     * @param item 待校验差异数据
     */
    private void checkRppiData(DiffFormSpreadProc item) {
        // 4.1、按价策单号+产品SAP代码维度合计本次占用数量，校验本次占用数量合计≤可用数量，否则报错：价策单号XXX，物料XXX本次占用数量超出剩余可用数量，请重新选择价策单
        // 4.2、校验不通过时，对应行的价策单号显示红色字体
        if (item == null || item.getMdmkmisPs() == null) {
            throw new ServiceException("差异数据或价策数据为空，不能保存");
        }
        // 一行数据只允许选择一个价策单
        MdmKmisPs mdmkmisPs = item.getMdmkmisPs();
        item.setPriceNo(mdmkmisPs.getAppNo());
        if (item.getSumNumPackUnit() == null) {
            item.setSumNumPackUnit(BigDecimal.ZERO);
        }
        if (item.getSumNumPackUnit().compareTo(NumberUtil.nullToZero(mdmkmisPs.getAvailableNum())) > 0) {
            // 否则报错：价策单号XXX，物料XXX本次占用数量超出剩余可用数量，请重新选择价策单
            throw new ServiceException(
                    MessageFormat.format("价策单号{0}，物料{1}本次占用数量超出剩余可用数量，请重新选择价策单", 
                            mdmkmisPs.getAppNo(), mdmkmisPs.getMatnr() + "-" + mdmkmisPs.getMaktx()));
        }
    }

    /**
     * @Description 处理差异数据的更新发票
     * @param item 差异数据
     * @Author xinpu
     * @Date 2024-11-04 14:19
     */
    private static void handleProcUpdateInvoice(DiffFormSpreadProc item) {
        String updateSysInvoice = item.getUpdateSysInvoice();
        String updateInvoiceItem = item.getUpdateInvoiceItem();
        List<String> errorMsgList = new ArrayList<>();
        if (StringUtils.isNotEmpty(updateSysInvoice) && NumberUtil.isNumber(updateSysInvoice) && updateSysInvoice.length() != 10) {
            errorMsgList.add("修正系统发票号格式错误：10位数字");
        }
        if (StringUtils.isNotEmpty(updateInvoiceItem) && NumberUtil.isNumber(updateInvoiceItem) && updateInvoiceItem.length() > 6) {
            errorMsgList.add("修正发票行项目格式错误：6位数字");
        }
        boolean bothEmpty = StringUtils.isEmpty(updateSysInvoice) && StringUtils.isEmpty(updateInvoiceItem);
        boolean bothNoteEmpty = StringUtils.isNotEmpty(updateSysInvoice) && StringUtils.isNotEmpty(updateInvoiceItem);
        if (!bothEmpty && !bothNoteEmpty) {
            errorMsgList.add("修正系统发票号和修正发票行项目号必须同时维护");
        }
        if (CollUtil.isNotEmpty(errorMsgList)) {
            throw new ServiceException(String.join(AcrcRuleConstant.SEMICOLON_CN, errorMsgList));
        }
        if (bothNoteEmpty) {
            updateInvoiceItem = YhsoUtil.generateSapItmNumber(updateInvoiceItem);
            if (StringUtils.isEmpty(updateInvoiceItem)) {
                throw new ServiceException("修正发票行项目格式错误：6位数字");
            }
            item.setUpdateInvoiceItem(updateInvoiceItem);
        }
    }

    @Override
    public boolean updateProcDataBatch(CommCcpHead head, SpreadProcBatchUpdateVo data, boolean beMustRppi) {
        String businessId = head.getBusinessId();
        Map<String, MultiVauleFilterVo> filters = data.getFilters();
        // 构建过滤条件
        LambdaQueryWrapper<DiffFormSpreadProc> qw = MultiVauleFilterUtil.buildFilterConditions(filters, DiffFormSpreadProc.class);
        qw.eq(DiffFormSpreadProc::getBusinessId, businessId);
        List<DiffFormSpreadProc> handleData = list(qw);
        if (CollectionUtils.isEmpty(handleData)) {
            return false;
        }
        // 批量更新：差异承担方，业务原因和订单原因
        List<Map<String, String>> updateList = data.getUpdateList();
        if (CollUtil.isNotEmpty(updateList)) {
            // 批量更字段转map
            EnumMap<DiffSpreadProcBatchUpdateFieldEnum, String> updateMap = new EnumMap<>(DiffSpreadProcBatchUpdateFieldEnum.class);
            for (Map<String, String> map : updateList) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    DiffSpreadProcBatchUpdateFieldEnum field = DiffSpreadProcBatchUpdateFieldEnum.fromString(entry.getKey());
                    if (field != null) {
                        updateMap.put(field, entry.getValue());
                    }
                }
            }

            handleBatchUpdateProcData(updateMap, handleData);
        }
        // 销售组织是否为家乐氏
        final boolean isYjso = SpreadConstant.VKORG_YJSO.equals(head.getSalesOrg());
        // 按分组号过滤我是对账数据
        Map<Integer, List<DiffFormSpreadProc>> groupNoMap = handleData.stream().collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo));
        // 更新是否强制价策
        setRppiFlag(beMustRppi, groupNoMap, isYjso);
        // 删除没有价策单号的价策
        List<Integer> handleDelRppiGroupNoList = handleData.stream()
                .filter(item -> StringUtils.isEmpty(item.getPriceNo()))
                .map(DiffFormSpreadProc::getGroupNo)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(handleDelRppiGroupNoList)) {
            spreadRppiService.remove(new LambdaQueryWrapper<DiffFormSpreadRppi>()
                    .eq(DiffFormSpreadRppi::getBusinessId, head.getBusinessId())
                    .and(o -> ListUtil.partition(handleDelRppiGroupNoList, 200)
                            .forEach(subList -> o.or().in(DiffFormSpreadRppi::getGroupNo, subList))));
        }
        IDiffFormSpreadProcService currService = (IDiffFormSpreadProcService) AopContext.currentProxy();
        return currService.updateBatchById(handleData);
    }

    /**
     * @Description 批量赋值：差异承担方，业务原因，订单原因，差异原因
     * @param updateMap 批量更新字段
     * @param handleData 待处理数据
     * @Author xinpu
     * @Date 2024-11-04 15:19
     */
    private static void handleBatchUpdateProcData(Map<DiffSpreadProcBatchUpdateFieldEnum, String> updateMap, List<DiffFormSpreadProc> handleData) {
        // 1.2、批量赋值：差异承担方时=客户承担-不改结算（我方为准）时，清空业务原因，差异原因自动赋值：卖场价格错误 USER STORY 137099 TASK 138450
        String bearer = updateMap.get(DiffSpreadProcBatchUpdateFieldEnum.BEARER);
        if (StringUtils.isNotEmpty(bearer)) {
            // 是否客户承担-不改结算（我方为准）
            boolean isCustomNotModify = SpreadConstant.BEARER_CUSTOM_NOT_MODIFY.equals(bearer);
            for (DiffFormSpreadProc item : handleData) {
                setIfNotEmpty(item::setBearer, bearer);
                if (isCustomNotModify) {
                    item.setBusiReason(null);
                    item.setBusiReasonTxt(null);
                    item.setOrderReason(null);
                    item.setOrderReasonTxt(null);
                    // 差异原因自动赋值：卖场价格错误
                    item.setDiffReason(SpreadConstant.DIFF_REASON_STORE_PRICE_ERROR);
                    item.setDiffReasonTxt(SpreadConstant.DIFF_REASON_STORE_PRICE_ERROR_TXT);
                }
            }
        } else {
            // 1.3、批量赋值：业务原因和差异原因时，排除赋值差异承担方=客户承担-不改结算（我方为准）的行 USER STORY 137099 TASK 138450
            handleData.forEach(item -> {
                if (SpreadConstant.BEARER_OUR.equals(item.getBearer())) {
                    setIfNotEmpty(item::setBusiReason, updateMap.get(DiffSpreadProcBatchUpdateFieldEnum.BUSI_REASON));
                    setIfNotEmpty(item::setBusiReasonTxt, updateMap.get(DiffSpreadProcBatchUpdateFieldEnum.BUSI_REASON_TXT));
                    setIfNotEmpty(item::setOrderReason, updateMap.get(DiffSpreadProcBatchUpdateFieldEnum.ORDER_REASON));
                    setIfNotEmpty(item::setOrderReasonTxt, updateMap.get(DiffSpreadProcBatchUpdateFieldEnum.ORDER_REASON_TXT));
                    setIfNotEmpty(item::setDiffReason, updateMap.get(DiffSpreadProcBatchUpdateFieldEnum.DIFF_REASON));
                }
            });
        }
    }

    /**
     * @Description 封装赋值差异数据
     * @param setter 设置器
     * @param value 值
     * @Author xinpu
     * @Date 2024-11-04 14:20
     */
    private static void setIfNotEmpty(Consumer<String> setter, String value) {
        if (StringUtils.isNotEmpty(value)) {
            setter.accept(value);
        }
    }

    private static void setRppiFlag(boolean beMustRppi, Map<Integer, List<DiffFormSpreadProc>> groupNoMap, boolean isYjso) {
        groupNoMap.forEach((groupNo, items) -> {
            // 原始是否必须关联价策的值
            Integer oldRppiFlag = items.getFirst().getRppiFlag();
            boolean originalRppiFlag = oldRppiFlag != null && oldRppiFlag == SpreadConstant.YES_RPPI;
            if (beMustRppi) {
                Map<String, List<DiffFormSpreadProc>> mrtlMap = items.stream().collect(Collectors.groupingBy(DiffFormSpreadProc::getMrtl));
                // 合计同一分组号的：合计我方对账数量，每个物料取首行
                BigDecimal sumSapBatchAmt = BigDecimal.ZERO;
                Set<String> keySet = mrtlMap.keySet();
                for (String mrtl : keySet) {
                    sumSapBatchAmt = sumSapBatchAmt.add(mrtlMap.get(mrtl).getFirst().getNum());
                }
                for (DiffFormSpreadProc item : items) {
                    // #7083 差异原因为：真实错扣和客诉，不强控价策
                    String diffReason = item.getDiffReason();
                    if (org.apache.commons.lang3.StringUtils.equalsAny(diffReason, SpreadConstant.DIFF_REASON_REAL_ERROR, SpreadConstant.DIFF_REASON_CUSTOM_COMPLAINT)) {
                        item.setRppiFlag(SpreadConstant.NOT_RPPI);
                    } else if (!isYjso && sumSapBatchAmt.signum() > 0 && item.getDiffBefAmount().signum() < 0) {
                        SpreadUtil.handleRppiFlag(item);
                    } else {
                        item.setRppiFlag(SpreadConstant.NOT_RPPI);
                    }
                    if (originalRppiFlag && item.getRppiFlag() == SpreadConstant.NOT_RPPI) {
                        // 如果原来是必须关联价策，变为不强控价策时，清空价策单号
                        item.setPriceNo(null);
                    }
                }
            } else {
                items.forEach(item -> {
                    item.setRppiFlag(SpreadConstant.NOT_RPPI);
                    if (originalRppiFlag && item.getRppiFlag() == SpreadConstant.NOT_RPPI) {
                        // 如果原来是必须关联价策，变为不强控价策时，清空价策单号
                        item.setPriceNo(null);
                    }
                });
            }
        });
    }

    @Override
    @Slave
    public List<String> searchRppiMrtl(String businessId) {
        List<String> output = new ArrayList<>();
        List<DiffFormSpreadProc> procMrtlData = list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .select(DiffFormSpreadProc::getMrtl, DiffFormSpreadProc::getPmatnr)
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .eq(DiffFormSpreadProc::getRppiFlag, SpreadConstant.YES_RPPI)
                .groupBy(DiffFormSpreadProc::getMrtl));
        procMrtlData.forEach(o -> {
            output.add(o.getMrtl());
            if (StringUtils.isNotEmpty(o.getPmatnr())) {
                output.add(o.getPmatnr());
            }
        });
        return output;
    }

    @Override
    public List<DiffFormSpreadProc> searchByBusinessIdFromMaster(String businessId) {
        List<DiffFormSpreadProc> output = list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId));
        // 处理查询后的差异数据
        handleProcData(businessId, output);
        return output;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProcRppiData(String businessId, DiffFormSpreadProc item) {
        // 检查价策数据并转换价策数据
        checkRppiData(item);
        // 转换并保存价策数据
        List<DiffFormSpreadRppi> handleRppiData = new ArrayList<>();
        Set<Integer> delRppiGroupNoSet = new HashSet<>();
        // 待保存的kmis价策数据
        MdmKmisPs mdmkmisPs = item.getMdmkmisPs();
        DiffFormSpreadRppi rppi = item.getRppi();
        // 待删除价策数据的
        if (rppi == null && mdmkmisPs == null) {
            delRppiGroupNoSet.add(item.getGroupNo());
        } else if (mdmkmisPs != null) {
            // 为空时，说明没有维护过价策
            if (rppi == null) {
                // 数据校验
                BigDecimal sumNumPackUnit = NumberUtil.nullToZero(item.getSumNumPackUnit());
                BigDecimal mktPackUnitPricePbd = NumberUtil.nullToZero(item.getMktPackUnitPricePbd());
                // ①可用数量≥箱数，否则报错：价策可使用数量不足
                if (sumNumPackUnit.compareTo(NumberUtil.nullToZero(mdmkmisPs.getAvailableNum())) > 0) {
                    throw new ServiceException("价策可使用数量不足");
                }
                // ②特供KA价（箱）≤客户箱价”，否则报错：卖场单价不可低于特供KA价（箱）
                if (mktPackUnitPricePbd.compareTo(NumberUtil.nullToZero(mdmkmisPs.getKaSpecialBox())) < 0) {
                    throw new ServiceException("卖场单价不可低于特供KA价（箱）");
                }
                rppi = new DiffFormSpreadRppi();
                rppi.setBusinessId(item.getBusinessId());
                rppi.setItemNum(0);
                rppi.setGroupNo(item.getGroupNo());
                rppi.setCurrentQuantity(sumNumPackUnit);
                rppi.setProcMrtl(StringUtils.isNotEmpty(item.getPmatnr()) ? item.getPmatnr() : item.getMrtl());
            }
            // 赋值价策数据
            SpreadUtil.assignmentRppiFromKmisPs(mdmkmisPs, rppi);
            handleRppiData.add(rppi);
        }
        if (CollUtil.isNotEmpty(handleRppiData)) {
            DiffFormSpreadRppiMapper rppiMapper = (DiffFormSpreadRppiMapper) spreadRppiService.getBaseMapper();
            rppiMapper.saveOrUpdateRppiBatch(handleRppiData);
        }
        if (CollUtil.isNotEmpty(delRppiGroupNoSet)) {
            List<Integer> handleDelRppiGroupNoList = delRppiGroupNoSet.stream().toList();
            spreadRppiService.remove(new LambdaQueryWrapper<DiffFormSpreadRppi>()
                    .eq(DiffFormSpreadRppi::getBusinessId, businessId)
                    .and(o -> ListUtil.partition(handleDelRppiGroupNoList, 200)
                            .forEach(subList -> o.or().in(DiffFormSpreadRppi::getGroupNo, subList))));
        }
        // 更新价策单号
        this.update(new LambdaUpdateWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .eq(DiffFormSpreadProc::getGroupNo, item.getGroupNo())
                .eq(DiffFormSpreadProc::getMrtl, item.getMrtl())
                .set(DiffFormSpreadProc::getPriceNo, item.getPriceNo()));
    }
}
