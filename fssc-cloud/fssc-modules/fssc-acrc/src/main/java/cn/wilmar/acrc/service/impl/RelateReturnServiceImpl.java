package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.DiffFormFeeAssociation;
import cn.wilmar.acrc.domain.Fssc2ReturnData;
import cn.wilmar.acrc.domain.dto.Fssc2RelatedReturnDataDTO;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.RelateReturnData;
import cn.wilmar.acrc.domain.vo.RelateReturnFilterVO;
import cn.wilmar.acrc.domain.vo.RelateReturnResultVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import cn.wilmar.acrc.service.IDiffFormBillItemService;
import cn.wilmar.acrc.service.IDiffFormFeeAssociationService;
import cn.wilmar.acrc.service.IFssc2Service;
import cn.wilmar.acrc.service.IHandleBillItemService;
import cn.wilmar.acrc.service.IRelateReturnService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: RelateReturnServiceImpl
 * @Description: 关联返还服务具体实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-08-26 21:33
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-26 21:33
 * @Comments: 关联返还服务具体实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class RelateReturnServiceImpl implements IRelateReturnService {

    private final IFssc2Service fssc2Service;
    private final IDiffFormBatchHeadService batchHeadService;
    private final IAcrcMdmService acrcMdmService;
    private final IDiffFormBillItemService billItemService;
    private final IDiffFormFeeAssociationService feeAssociationService;
    private final IHandleBillItemService handleBillItemService;

    @Autowired
    public RelateReturnServiceImpl(IFssc2Service fssc2Service,
                                   IDiffFormBatchHeadService batchHeadService,
                                   IAcrcMdmService acrcMdmService,
                                   IDiffFormBillItemService billItemService,
                                   IDiffFormFeeAssociationService feeAssociationService,
                                   IHandleBillItemService handleBillItemService) {
        this.fssc2Service = fssc2Service;
        this.batchHeadService = batchHeadService;
        this.acrcMdmService = acrcMdmService;
        this.billItemService = billItemService;
        this.feeAssociationService = feeAssociationService;
        this.handleBillItemService = handleBillItemService;
    }

    @Override
    public List<RelateReturnData> getRelateReturnList(RelateReturnFilterVO filter) {
        String buisnessId = filter.getBusinessId();

        if(StringUtils.isEmpty(buisnessId)){
            return CollUtil.toList();
        }
        String searchType = filter.getSearchType();
        List<DiffFormBillItem> itemList = filter.getItem();
        if (StringUtils.isEmpty(searchType)) {
            //未关联
            List<RelateReturnData> urList = new ArrayList<>();
            //已关联
            List<RelateReturnData> rlList = new ArrayList<>();
            //查询3.0数据
            getCcp3RelateReturnList(filter, urList, rlList);
            //查询2.0数据
            getFssc2RelateReturnList(buisnessId, urList, rlList);

            //需要排除传入的行项目，不能关联自身
            Set<String> idSet = CollUtil.isNotEmpty(itemList) ? itemList.stream().map(
                    item -> String.join(
                            AcrcConstant.STR_CONNECTOR,
                            item.getBusinessId(),
                            String.valueOf(item.getId()))
            ).collect(Collectors.toSet()) : Collections.emptySet();

            urList = urList.stream().filter(
                    urData -> !idSet.contains(String.join(
                            AcrcConstant.STR_CONNECTOR,
                            urData.getRelationBusId(),
                            urData.getRelationItemId()))
            ).collect(Collectors.toList());

            if(CollUtil.isNotEmpty(urList)){
                Map<String, String> buMap = acrcMdmService.queryBuMap();
                Map<String, BigDecimal> paidMap = new HashMap<>();
                for(RelateReturnData rlData : rlList){
                    String relationKey = String.join("&", rlData.getRelationBusId(), rlData.getRelationItemId());
                    BigDecimal tempPaidAmount = NumberUtil.nullToZero(paidMap.get(relationKey));
                    BigDecimal paidAmt = NumberUtil.sub(tempPaidAmount, NumberUtil.nullToZero(rlData.getCurrAmount()));
                    if (paidMap.containsKey(relationKey)) {
                        paidMap.put(relationKey, NumberUtil.add(paidAmt, paidMap.get(relationKey)));
                    }else{
                        paidMap.put(relationKey, paidAmt);
                    }
                }
                int index = 1;
                for(RelateReturnData urData : urList){
                    if (!MuleHeaderContants.SYS_CCP.equals(urData.getFromSource())) {
                        String paidKey = String.join("&", urData.getRelationBusId(), urData.getRelationItemId());
                        BigDecimal paidAmount = paidMap.getOrDefault(paidKey, BigDecimal.ZERO);
                        BigDecimal splitAmt = NumberUtil.nullToZero(urData.getReSplitAmount());
                        BigDecimal bucketAmount = NumberUtil.nullToZero(urData.getReBuckleAmount());
                        BigDecimal amt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? bucketAmount : splitAmt;
                        BigDecimal reBucketAmount = NumberUtil.sub(NumberUtil.nullToZero(amt), paidAmount);
                        urData.setBuTxt(buMap.getOrDefault(urData.getBu(), ""));
                        urData.setAvaliableAmount(reBucketAmount);
                    }
                    urData.setId((long) index++);
                }
            }
            return urList;
        }else if(StringUtils.equals(AcrcConstant.OP_TYPE_SHOW, searchType)){
            List<DiffFormFeeAssociation> asscList = feeAssociationService.list(new LambdaQueryWrapper<DiffFormFeeAssociation>()
                    .eq(DiffFormFeeAssociation::getBusinessId, buisnessId)
                    .or()
                    .eq(DiffFormFeeAssociation::getRelationBusId, buisnessId));
            if(CollUtil.isEmpty(itemList) || CollUtil.isEmpty(asscList)){
                return Collections.emptyList();
            }

            DiffFormBillItem firstItem = itemList.getFirst();
            String itemKey = String.join(AcrcConstant.STR_CONNECTOR, firstItem.getBusinessId(), String.valueOf(firstItem.getId()));

            Map<String, DiffFormBillItem> itemMap = itemList.stream().collect(
                    Collectors.toMap(
                            item -> String.join(AcrcConstant.STR_CONNECTOR, item.getBusinessId(), String.valueOf(item.getId())),
                            item -> item));
            List<DiffFormFeeAssociation> tmpList = asscList.stream().filter(assc ->
                    itemMap.containsKey(
                            String.join(AcrcConstant.STR_CONNECTOR, assc.getBusinessId(),
                                    NumberUtil.nullToZero(assc.getItemIndex()).stripTrailingZeros().toPlainString()))
            || itemMap.containsKey(
                            String.join(AcrcConstant.STR_CONNECTOR, assc.getRelationBusId(),
                                    NumberUtil.nullToZero(assc.getRelationItemIndex()).stripTrailingZeros().toPlainString())) ).collect(Collectors.toList());
            return convertAssociationToReturnData(itemKey, tmpList);
        }
        return Collections.emptyList();
    }

    @Slave
    @Override
    public Fssc2RelatedReturnDataDTO getCcp3RelatedReturnData(BaseBatchVO filter) {
        if (ObjectUtil.isEmpty(filter) || (StringUtils.isEmpty(filter.getSalesOrg())
                && StringUtils.isEmpty(filter.getCust()) && StringUtils.isEmpty(filter.getBu()))) {
            return null;
        }
        Fssc2RelatedReturnDataDTO result = new Fssc2RelatedReturnDataDTO();
        List<Fssc2ReturnData> urList = new ArrayList<>();
        List<Fssc2ReturnData> rlList = new ArrayList<>();
        //待关联信息
        CommCcpHead filterVo = new CommCcpHead();
        String salesOrg = filter.getSalesOrg();
        String cust = filter.getCust();
        String bu = filter.getBu();
        String businessId = filter.getBusinessId();
        filterVo.setSalesOrg(salesOrg);
        filterVo.setCustomer(cust);
        filterVo.setBu(bu);
        filterVo.setBusinessId(businessId);
        CollUtil.addAll(urList, convertBillItemToFssc2ReturnData(
                filter, convertBillItemToReturnData(billItemService.getRelateReturnItemList(filter.isNeg(), filterVo))));
        result.setUnrelatedList(urList);

        //已关联信息,排除本单之外的
        List<DiffFormFeeAssociation> asscList = feeAssociationService.list(new LambdaQueryWrapper<DiffFormFeeAssociation>()
                .ne(StringUtils.isNotEmpty(businessId), DiffFormFeeAssociation::getBusinessId, businessId)
                .eq(StringUtils.isNotEmpty(salesOrg), DiffFormFeeAssociation::getSalesOrg, salesOrg)
                .eq(StringUtils.isNotEmpty(cust), DiffFormFeeAssociation::getCust, cust));
        if(CollUtil.isNotEmpty(asscList)){
            CollUtil.addAll(rlList, convertBillItemToFssc2ReturnData(filter, convertAssociationToReturnData("", asscList)));
        }
        result.setRelatedList(rlList);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveRelateReturnData(RelateReturnResultVO data) {
        // 数据校验
        String checkStr = checkData(data);
        if (StringUtils.isNotEmpty(checkStr)) {
            throw new ServiceException(checkStr);
        }

        // 基础变量提取
        String operateType = data.getOperateType();
        List<DiffFormBillItem> itemList = data.getBillItems();
        List<RelateReturnData> relateList = data.getRelateList();

        String businessId = itemList.getFirst().getBusinessId();
        DiffFormBatchHead head = batchHeadService.searchBatchHead(businessId);
        List<String> effectBizIdList = getEffectBizIdList(data);
        //加锁
        TicketDiscountUtils.batchAddLock(effectBizIdList);
        // 保存操作逻辑
        if (StringUtils.equals(AcrcConstant.OP_TYPE_SAVE, operateType)) {
            //结算返还只会一对多或者多对一，其他情况不允许
            boolean multiRelate  = relateList.size() > 1;
            List<DiffFormFeeAssociation> asscList = new ArrayList<>();
            log.info("保存关联返还数据: multiRelate={}", multiRelate);
            if(multiRelate){
                for (RelateReturnData returnData : relateList) {
                    //待关联数据的正负号要处理成和扣费一致
                    BigDecimal availableAmount = NumberUtil.nullToZero(returnData.getAvaliableAmount()).negate();
                    if (availableAmount.compareTo(BigDecimal.ZERO) == 0) {
                        // 可用金额为0空，跳过
                        continue;
                    }

                    DiffFormBillItem item = itemList.getFirst();
                    // 计算费用金额（优先使用拆分金额，无则使用抵扣金额）
                    BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                    BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
                    BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                    BigDecimal resolvedAmt = NumberUtil.nullToZero(item.getResolvedAmount());
                    BigDecimal restAmt = NumberUtil.sub(feeAmt, resolvedAmt);

                    // 计算当前可分配金额
                    BigDecimal curAmt = availableAmount.abs().compareTo(restAmt.abs()) > 0 ? restAmt : availableAmount;
                    if (curAmt.compareTo(BigDecimal.ZERO) == 0) {
                        // 无可用分配金额，跳过
                        continue;
                    }

                    //被关联行的解决金额
                    returnData.setResolvedAmt(NumberUtil.nullToZero(returnData.getResolvedAmt()).add(curAmt.negate()));

                    // 构建关联对象
                    DiffFormFeeAssociation association = new DiffFormFeeAssociation();
                    association.setSalesOrg(head.getSalesOrg());
                    association.setBu(head.getBu());
                    association.setCust(head.getCust());
                    association.setBusinessId(businessId);
                    association.setItemIndex(NumberUtil.toBigDecimal(item.getId()));
                    association.setFeeAmount(feeAmt);
                    association.setRelationBusId(returnData.getRelationBusId());
                    association.setRelationItemIndex(NumberUtil.toBigDecimal(returnData.getRelationItemId()));
                    association.setReFeeAmount(returnData.getReBuckleAmount());
                    association.setCurrAmount(curAmt);
                    association.setRelationBu(returnData.getBu());
                    association.setRelationItemSeq(StringUtils.isEmpty(returnData.getRelationItemNum()) ? null : new BigDecimal(returnData.getRelationItemNum()));
                    association.setRelationExpenseName(returnData.getExpenseName());
                    association.setRelationBuckleAmountNotax(returnData.getReBuckleAmountNoTax());
                    association.setRelationBuckleAmount(returnData.getReBuckleAmount());
                    association.setRelationSplitAmount(returnData.getReSplitAmount());
                    association.setItemSeq(item.getItemIndex());
                    association.setExpenseName(item.getExpenseName());
                    association.setBuckleAmountNotax(item.getBuckleAmountNoTax());
                    association.setBuckleAmount(item.getBuckleAmount());
                    association.setSplitAmount(item.getSplitAmount());
                    asscList.add(association);

                    // 更新单据项解决金额和状态
                    item.setResolvedAmount(NumberUtil.add(resolvedAmt, curAmt));
                    boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(item.getResolvedAmount()).abs()) <= 0;
                    item.setResolvedFlag(isResolved ? 1 : 0);
                    item.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                    item.setManualReimbFlag(0);
                    if (isResolved) {
                        item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                    }

                    // 扣减可用金额
                    availableAmount = NumberUtil.sub(availableAmount, curAmt);
                    if (availableAmount.compareTo(BigDecimal.ZERO) == 0) {
                        // 可用金额已用完，跳出当前单据项循环
                        continue;
                    }
                }
                //被关联数据已解决金额处理,returnData已经设置了本次解决的金额resolvedAmt,需要更新到含项目上去
                if(!handleRelatedData(relateList)){
                    // 标记事务为回滚
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                }
            }else{
                //勾选多行票折行项目，只选择一行关联返还,勾选的行项目有正有负，处理逻辑比较复杂
                //判断勾选的票折数据合计剩余未解决金额是正数还是负数
                BigDecimal totalAmt = itemList.stream()
                        .filter(item -> !item.isHasSplit())
                        .map(item -> {
                            // 获取基础金额（根据splitOriginalIndex判断取哪个金额）
                            BigDecimal baseAmount = NumberUtil.nullToZero(item.getSplitOriginalIndex() == null
                                    ? item.getBuckleAmount()
                                    : item.getSplitAmount());

                            // 获取ResolvedAmount（可能为null）
                            BigDecimal resolvedAmount = NumberUtil.nullToZero(item.getResolvedAmount());

                            // 计算最终金额：基础金额 - ResolvedAmount
                            return baseAmount.subtract(resolvedAmount);
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalAmtAbs = totalAmt.abs();
                RelateReturnData relateData = relateList.getFirst();
                //待关联数据可用金额
                BigDecimal availableAmount = NumberUtil.nullToZero(relateData.getAvaliableAmount());
                BigDecimal availableAmtAbs = availableAmount.abs();

                //关联返还处理
                log.info("关联返还处理: totalAmtAbs={}, availableAmtAbs={}", totalAmtAbs, availableAmtAbs);
                if(totalAmtAbs.compareTo(availableAmtAbs)<1){
                    //如果勾选的金额绝对值小于等于可用金额绝对值，那勾选的行项目全部可处理完成，即剩余未解决金额，可全部处理完
                    for (DiffFormBillItem item : itemList) {
                        // 计算费用金额（优先使用拆分金额，无则使用抵扣金额）
                        BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                        BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
                        BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                        BigDecimal resolvedAmt = NumberUtil.nullToZero(item.getResolvedAmount());
                        BigDecimal restAmt = NumberUtil.sub(feeAmt, resolvedAmt);

                        // 计算当前可分配金额
                        BigDecimal curAmt = restAmt;
                        if (curAmt.compareTo(BigDecimal.ZERO) == 0) {
                            // 无可用分配金额，跳过
                            continue;
                        }

                        // 构建关联对象
                        DiffFormFeeAssociation association = new DiffFormFeeAssociation();
                        association.setSalesOrg(head.getSalesOrg());
                        association.setBu(head.getBu());
                        association.setCust(head.getCust());
                        association.setBusinessId(businessId);
                        association.setItemIndex(NumberUtil.toBigDecimal(item.getId()));
                        association.setFeeAmount(feeAmt);
                        association.setRelationBusId(relateData.getRelationBusId());
                        association.setRelationItemIndex(NumberUtil.toBigDecimal(relateData.getRelationItemId()));
                        association.setReFeeAmount(relateData.getReBuckleAmount());
                        association.setCurrAmount(curAmt);
                        association.setRelationBu(relateData.getBu());
                        association.setRelationItemSeq(StringUtils.isEmpty(relateData.getRelationItemNum()) ? null : new BigDecimal(relateData.getRelationItemNum()));
                        association.setRelationExpenseName(relateData.getExpenseName());
                        association.setRelationBuckleAmountNotax(relateData.getReBuckleAmountNoTax());
                        association.setRelationBuckleAmount(relateData.getReBuckleAmount());
                        association.setRelationSplitAmount(relateData.getReSplitAmount());
                        association.setItemSeq(item.getItemIndex());
                        association.setExpenseName(item.getExpenseName());
                        association.setBuckleAmountNotax(item.getBuckleAmountNoTax());
                        association.setBuckleAmount(item.getBuckleAmount());
                        association.setSplitAmount(item.getSplitAmount());
                        asscList.add(association);

                        // 更新单据项解决金额和状态
                        item.setResolvedAmount(NumberUtil.add(resolvedAmt, curAmt));
                        boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(item.getResolvedAmount()).abs()) <= 0;
                        item.setResolvedFlag(isResolved ? 1 : 0);
                        item.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                        item.setManualReimbFlag(0);
                        if (isResolved) {
                            item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                        }
                    }

                    //处理被关联数据的已解决金额和状态
                    BigDecimal relateResolvedAmount = totalAmt.negate();
                    List<DiffFormBillItem> relateBillItemList = billItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                            .eq(DiffFormBillItem::getBusinessId, relateData.getRelationBusId())
                            .eq(DiffFormBillItem::getId, relateData.getRelationItemId()));
                    if(CollUtil.isNotEmpty(relateBillItemList)){
                        DiffFormBillItem relateBillItem = relateBillItemList.getFirst();
                        log.info("查询出的被关联返还数据0: relateBillItem={}", JSONUtil.toJsonStr(relateBillItem));
                        // 计算费用金额（优先使用拆分金额，无则使用抵扣金额）
                        BigDecimal splitAmt = NumberUtil.nullToZero(relateBillItem.getSplitAmount());
                        BigDecimal buckleAmt = NumberUtil.nullToZero(relateBillItem.getBuckleAmount());
                        BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                        BigDecimal resolvedAmt = NumberUtil.nullToZero(relateBillItem.getResolvedAmount());
                        // 更新单据项解决金额和状态
                        relateBillItem.setResolvedAmount(NumberUtil.add(resolvedAmt, relateResolvedAmount));
                        boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(relateBillItem.getResolvedAmount()).abs()) <= 0;
                        relateBillItem.setResolvedFlag(isResolved ? 1 : 0);
                        relateBillItem.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                        relateBillItem.setManualReimbFlag(0);
                        if (isResolved) {
                            relateBillItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                        }
                        log.info("更新关联返还数据1: relateBillItem={}", JSONUtil.toJsonStr(relateBillItem));
                        if(!billItemService.updateById(relateBillItem)){
                            // 标记事务为回滚
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        }
                    }
                }else{
                    /*
                     * 如果勾选的金额绝对值大于可用金额绝对值，那勾选的行项目全部可无法全部处理完成，剩余未解决金额，需要分在相同符号数据上，具体还要看够不够分
                     * 被关联的行，剩余未解决金额，可以全部解决
                     */
                    //先计算合计有多少未解决金额
                    BigDecimal relateResolvedAmount = availableAmount;
                    BigDecimal unresolvedAmt = totalAmt.add(availableAmount);
                    BigDecimal unresolvedAmtAbs = unresolvedAmt.abs();
                    //再将itemList排序，和unresolvedAmt相同符号的排上面
                    sortItemsWithComparator(itemList, unresolvedAmt);
                    //开始处理数据
                    for (DiffFormBillItem item : itemList) {
                        // 计算费用金额（优先使用拆分金额，无则使用抵扣金额）
                        BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                        BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
                        BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                        BigDecimal resolvedAmt = NumberUtil.nullToZero(item.getResolvedAmount());
                        BigDecimal restAmt = NumberUtil.sub(feeAmt, resolvedAmt);
                        BigDecimal restAmtAbs = restAmt.abs();
                        // 计算当前可分配金额
                        BigDecimal curAmt = BigDecimal.ZERO;
                        if (unresolvedAmtAbs.compareTo(BigDecimal.ZERO)>0) {
                            if(restAmtAbs.compareTo(unresolvedAmtAbs)>-1){
                                curAmt = restAmt.subtract(unresolvedAmt);
                                unresolvedAmt = BigDecimal.ZERO;
                                unresolvedAmtAbs = unresolvedAmt.abs();
                            }else{
                                curAmt = BigDecimal.ZERO;
                                unresolvedAmt = unresolvedAmt.subtract(restAmt);
                                unresolvedAmtAbs = unresolvedAmt.abs();
                            }
                            if (curAmt.compareTo(BigDecimal.ZERO) == 0) {
                                // 无可用分配金额，跳过
                                continue;
                            }
                        }else{
                            curAmt = restAmt;
                        }

                        // 构建关联对象
                        DiffFormFeeAssociation association = new DiffFormFeeAssociation();
                        association.setSalesOrg(head.getSalesOrg());
                        association.setBu(head.getBu());
                        association.setCust(head.getCust());
                        association.setBusinessId(businessId);
                        association.setItemIndex(NumberUtil.toBigDecimal(item.getId()));
                        association.setFeeAmount(feeAmt);
                        association.setRelationBusId(relateData.getRelationBusId());
                        association.setRelationItemIndex(NumberUtil.toBigDecimal(relateData.getRelationItemId()));
                        association.setReFeeAmount(relateData.getReBuckleAmount());
                        association.setCurrAmount(curAmt);
                        association.setRelationBu(relateData.getBu());
                        association.setRelationItemSeq(StringUtils.isEmpty(relateData.getRelationItemNum()) ? null : new BigDecimal(relateData.getRelationItemNum()));
                        association.setRelationExpenseName(relateData.getExpenseName());
                        association.setRelationBuckleAmountNotax(relateData.getReBuckleAmountNoTax());
                        association.setRelationBuckleAmount(relateData.getReBuckleAmount());
                        association.setRelationSplitAmount(relateData.getReSplitAmount());
                        association.setItemSeq(item.getItemIndex());
                        association.setExpenseName(item.getExpenseName());
                        association.setBuckleAmountNotax(item.getBuckleAmountNoTax());
                        association.setBuckleAmount(item.getBuckleAmount());
                        association.setSplitAmount(item.getSplitAmount());
                        asscList.add(association);

                        // 更新单据项解决金额和状态
                        item.setResolvedAmount(NumberUtil.add(resolvedAmt, curAmt));
                        boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(item.getResolvedAmount()).abs()) <= 0;
                        item.setResolvedFlag(isResolved ? 1 : 0);
                        item.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                        item.setManualReimbFlag(0);
                        if (isResolved) {
                            item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                        }
                    }

                    //处理被关联数据的已解决金额和状态
                    List<DiffFormBillItem> relateBillItemList = billItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                            .eq(DiffFormBillItem::getBusinessId, relateData.getRelationBusId())
                            .eq(DiffFormBillItem::getId, relateData.getRelationItemId()));
                    if(CollUtil.isNotEmpty(relateBillItemList)){
                        DiffFormBillItem relateBillItem = relateBillItemList.getFirst();
                        // 计算费用金额（优先使用拆分金额，无则使用抵扣金额）
                        BigDecimal splitAmt = NumberUtil.nullToZero(relateBillItem.getSplitAmount());
                        BigDecimal buckleAmt = NumberUtil.nullToZero(relateBillItem.getBuckleAmount());
                        BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                        BigDecimal resolvedAmt = NumberUtil.nullToZero(relateBillItem.getResolvedAmount());
                        // 更新单据项解决金额和状态
                        relateBillItem.setResolvedAmount(NumberUtil.add(resolvedAmt, relateResolvedAmount));
                        boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(relateBillItem.getResolvedAmount()).abs()) <= 0;
                        relateBillItem.setResolvedFlag(isResolved ? 1 : 0);
                        relateBillItem.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                        relateBillItem.setManualReimbFlag(0);
                        if (isResolved) {
                            relateBillItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                        }
                        log.info("更新关联返还数据2: relateBillItem={}", JSONUtil.toJsonStr(relateBillItem));
                        if(!billItemService.updateById(relateBillItem)){
                            // 标记事务为回滚
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        }
                    }
                }
            }

            // 批量保存关联数据和单据项
            if (CollUtil.isNotEmpty(asscList)) {
                log.info("保存关联返还及票折行项目数据: asscList={}, itemList={}", JSONUtil.toJsonStr(asscList), JSONUtil.toJsonStr(itemList));
                if(feeAssociationService.saveOrUpdateBatch(asscList) && billItemService.saveOrUpdateBatch(itemList)){
                    //集中处理原始行已处理状态
                    log.info("集中处理原始行已处理状态: effectBizIdList={}", JSONUtil.toJsonStr(effectBizIdList));
                    if(CollUtil.isNotEmpty(effectBizIdList)){
                        for(String bizId: effectBizIdList){
                            if(!handleBillItemService.handleOriginalItemResolvedFlag(bizId)){
                                // 标记事务为回滚
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            }
                        }
                    }
                }else{
                    // 标记事务为回滚
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    return false;
                }
            }
        }
        // 删除操作逻辑
        else if (StringUtils.equals(AcrcConstant.OP_TYPE_DELE, operateType)) {
            String deleCheckStr = checkDeleteRelatedData(relateList);
            if (StringUtils.isNotEmpty(deleCheckStr)) {
                throw new ServiceException(deleCheckStr);
            }
            return deleteRelatedData(businessId, relateList);
        }

        // 默认返回成功
        return true;
    }

    private String checkDeleteRelatedData(List<RelateReturnData> relateList){
        List<String> bizId = relateList.stream().map(RelateReturnData::getRelationBusId).filter(StringUtils::isNotEmpty).distinct().toList();
        if(CollUtil.isNotEmpty(bizId)){
            Map<String, String>  procStatusMap = BatchFormUtils.getProcStatus(bizId);
            List<String> completeList = bizId.stream().filter(id -> procStatusMap.containsKey(id)
                    && StringUtils.equals(procStatusMap.get(id), ProcessConstants.Status.COMPLETED.getState())).distinct().toList();
            if(CollUtil.isNotEmpty(completeList)){
                return MessageFormat.format("关联数据单据[{0}]已审批完成，不能删除！", String.join("、", completeList));
            }
        }
        return StringUtils.EMPTY;
    }

    private boolean deleteRelatedData(String businessId, List<RelateReturnData> relateList){
        //查询关联数据
        List<DiffFormFeeAssociation> asscList = feeAssociationService.list(
                new LambdaQueryWrapper<DiffFormFeeAssociation>()
                        .eq(DiffFormFeeAssociation::getBusinessId, businessId)
                        .or()
                        .eq(DiffFormFeeAssociation::getRelationBusId, businessId)
        );

        if (CollUtil.isNotEmpty(asscList)) {
            // 从传入的要删除的关联数据中，构建关联ID集合
            Set<String> relatedIds = relateList.stream()
                    .map(item -> String.join(AcrcConstant.STR_CONNECTOR,
                            item.getBusinessId(),
                            item.getStrItemNum(),
                            item.getRelationBusId(),
                            item.getRelationItemId()))
                    .collect(Collectors.toSet());

            // 筛选真正需要删除的关联数据
            List<DiffFormFeeAssociation> deleList = asscList.stream()
                    .filter(item -> relatedIds.contains(
                            String.join(AcrcConstant.STR_CONNECTOR,
                                    item.getBusinessId(),
                                    NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString(),
                                    item.getRelationBusId(),
                                    NumberUtil.nullToZero(item.getRelationItemIndex()).stripTrailingZeros().toPlainString()))
                            || relatedIds.contains(
                            String.join(AcrcConstant.STR_CONNECTOR,
                                    item.getRelationBusId(),
                                    NumberUtil.nullToZero(item.getRelationItemIndex()).stripTrailingZeros().toPlainString(),
                                    item.getBusinessId(),
                                    NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString()))
                    ).collect(Collectors.toList());

            //根据要删除的关联数据，修正关联的双方数据解决金额，解决标记，数据类型等
            if (CollUtil.isNotEmpty(deleList)) {
                List<DiffFormBillItem> effectSplitItems = new ArrayList<>();
                //需要先查出要删除的关联的双方数据
                List<DiffFormBillItem> itemList = getAsscBillItem(deleList);
                if (CollUtil.isNotEmpty(itemList)) {
                    for (DiffFormFeeAssociation dele : deleList) {
                        //主动关联key
                        String keyStr = String.join(AcrcConstant.STR_CONNECTOR,
                                dele.getBusinessId(),
                                NumberUtil.nullToZero(dele.getItemIndex()).stripTrailingZeros().toPlainString());
                        //被动关联key
                        String reKeyStr = String.join(AcrcConstant.STR_CONNECTOR,
                                dele.getRelationBusId(),
                                NumberUtil.nullToZero(dele.getRelationItemIndex()).stripTrailingZeros().toPlainString());
                        for (DiffFormBillItem item : itemList) {
                            String itemKeyStr = String.join(AcrcConstant.STR_CONNECTOR,
                                    item.getBusinessId(),
                                    String.valueOf(NumberUtil.nullToZero(item.getId())));
                            BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                            BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
                            BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                            if (StringUtils.equals(itemKeyStr, keyStr) || StringUtils.equals(itemKeyStr, reKeyStr)) {
                                if (null != item.getSplitOriginalIndex()) {
                                    effectSplitItems.add(item);
                                }
                                // 更新解决金额
                                BigDecimal newResolvedAmount = NumberUtil.sub(
                                        NumberUtil.nullToZero(item.getResolvedAmount()),
                                        TicketDiscountUtils.sameSymbol(feeAmt, NumberUtil.nullToZero(dele.getCurrAmount()))
                                );
                                item.setResolvedAmount(newResolvedAmount);
                                if(0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(item.getResolvedAmount()))){
                                    item.setManualReimbFlag(null);
                                }

                                // 更新解决状态
                                boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(item.getResolvedAmount()).abs()) <= 0;
                                item.setResolvedFlag(isResolved ? 1 : 0);
                                item.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);

                                // 更新处理类型
                                item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM);
                                if (isResolved) {
                                    item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                                }
                            }
                        }
                    }

                    // 批量删除关联数据并更新单据项
                    log.info("删除关联返还及票折行项目数据: deleList={}, itemList={}", JSONUtil.toJsonStr(deleList), JSONUtil.toJsonStr(itemList));
                    if(handleSplitOriginItemForDele(effectSplitItems)
                            && feeAssociationService.removeBatchByIds(deleList)
                            && billItemService.saveOrUpdateBatch(itemList)){
                        return true;
                    }else{
                        // 标记事务为回滚
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private List<DiffFormBillItem> getAsscBillItem(List<DiffFormFeeAssociation> deleList){
        List<DiffFormBillItem> billItemList = new ArrayList<>();

        List<Long> itemIdList = new ArrayList<>();
        for (DiffFormFeeAssociation association : deleList) {
            // 转换itemIndex为Long并添加到列表
            if (association.getItemIndex() != null) {
                itemIdList.add(NumberUtil.parseLong(NumberUtil.nullToZero(association.getItemIndex()).stripTrailingZeros().toPlainString()));
            }

            // 转换relationItemIndex为Long并添加到列表
            if (association.getRelationItemIndex() != null) {
                itemIdList.add(NumberUtil.parseLong(NumberUtil.nullToZero(association.getRelationItemIndex()).stripTrailingZeros().toPlainString()));
            }
        }

        if (CollUtil.isNotEmpty(itemIdList)) {
            // 每1000个ID查询一次
            List<List<Long>> partitions = ListUtil.partition(itemIdList, 1000);
            for (List<Long> partition : partitions) {
                List<DiffFormBillItem> partList = billItemService.list(
                        new LambdaQueryWrapper<DiffFormBillItem>()
                                .in(DiffFormBillItem::getId, partition)
                );
                CollUtil.addAll(billItemList, partList);
            }
        }
        return billItemList;
    }

    private boolean handleSplitOriginItemForDele(List<DiffFormBillItem> effectSplitItems){
        if(CollUtil.isNotEmpty(effectSplitItems)){
            List<String> effectBizIdList = effectSplitItems.stream().map(
                    DiffFormBillItem::getBusinessId).distinct().collect(Collectors.toList());
            if(CollUtil.isNotEmpty(effectBizIdList)){
                List<DiffFormBillItem> itemList = new ArrayList<>();
                List<List<String>> partitions = ListUtil.partition(effectBizIdList, 1000);
                for (List<String> partition : partitions) {
                    List<DiffFormBillItem> partList = billItemService.list(
                            new LambdaQueryWrapper<DiffFormBillItem>()
                                    .in(DiffFormBillItem::getId, partition)
                    );
                    CollUtil.addAll(itemList, partList);
                }
                if(CollUtil.isNotEmpty(itemList)){
                    //找出受影响的原始行
                    Set<String> keyIds = effectSplitItems.stream()
                            .map(item -> String.join(AcrcConstant.STR_CONNECTOR,
                                    item.getBusinessId(),
                                    NumberUtil.nullToZero(item.getSplitOriginalIndex()).stripTrailingZeros().toPlainString())
                            ).collect(Collectors.toSet());
                    List<DiffFormBillItem> originList = itemList.stream()
                            .filter(item -> keyIds.contains(
                                    String.join(AcrcConstant.STR_CONNECTOR,
                                            item.getBusinessId(),
                                            NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString())
                            )).collect(Collectors.toList());
                    if(CollUtil.isNotEmpty(originList)){
                        for (DiffFormBillItem originItem : originList){
                            originItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM);
                            originItem.setResolvedFlag(0);
                            originItem.setResolvedDate(null);
                        }
                        return billItemService.saveOrUpdateBatch(originList);
                    }
                }
            }
        }
        return true;
    }

    /**
     * @MethodName: getEffectBizIdList
     * @Description: 获取受影响的业务ID列表
     * @Author: yangmingrui
     * @Date: 2026/1/5 15:20
     * @param: data
     * @return: java.util.List<java.lang.String>
     *
     */
    private List<String> getEffectBizIdList(RelateReturnResultVO data){
        Set<String> effectBizIdSet = new HashSet<>();
        
        List<DiffFormBillItem> itemList = data.getBillItems();
        if(CollUtil.isNotEmpty(itemList)){
            effectBizIdSet.addAll(itemList.stream()
                    .map(DiffFormBillItem::getBusinessId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));
        }
        
        List<RelateReturnData> relateList = data.getRelateList();
        if(CollUtil.isNotEmpty(relateList)){
            effectBizIdSet.addAll(relateList.stream()
                    .map(RelateReturnData::getRelationBusId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));
        }
        
        return new ArrayList<>(effectBizIdSet);
    }

    private boolean handleRelatedData(List<RelateReturnData> relateList){
        List<Long> relateItemIdList = relateList.stream()
                .map(x -> NumberUtil.parseLong(x.getRelationItemId()))
                .distinct()
                .collect(Collectors.toList());

        List<DiffFormBillItem> relateBillItemList = new ArrayList<>();

        // 每1000个ID查询一次
        List<List<Long>> partitions = ListUtil.partition(relateItemIdList, 1000);
        for (List<Long> partition : partitions) {
            List<DiffFormBillItem> partList = billItemService.list(
                    new LambdaQueryWrapper<DiffFormBillItem>()
                            .in(DiffFormBillItem::getId, partition)
            );
            CollUtil.addAll(relateBillItemList, partList);
        }

        if(CollUtil.isNotEmpty(relateBillItemList)){
            for (DiffFormBillItem relateItem : relateBillItemList) {
                BigDecimal splitAmt = NumberUtil.nullToZero(relateItem.getSplitAmount());
                BigDecimal buckleAmt = NumberUtil.nullToZero(relateItem.getBuckleAmount());
                BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                Long id = relateItem.getId();
                Optional<RelateReturnData> relateItemDataOpt = relateList.stream()
                        .filter(relateData -> relateData.getRelationItemId().equals(String.valueOf(id)))
                        .findFirst();
                if(relateItemDataOpt.isPresent()){
                    BigDecimal currentResolved = NumberUtil.nullToZero(relateItem.getResolvedAmount());
                    BigDecimal newResolvedAmt = NumberUtil.nullToZero(relateItemDataOpt.get().getResolvedAmt());
                    relateItem.setResolvedAmount(currentResolved.add(newResolvedAmt));
                    boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(relateItem.getResolvedAmount()).abs()) <= 0;
                    relateItem.setResolvedFlag(isResolved ? 1 : 0);
                    relateItem.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                    relateItem.setManualReimbFlag(0);
                    if (isResolved) {
                        relateItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                    }
                }
            }
            log.info("handleRelatedData: relateBillItemList={}", JSONUtil.toJsonStr(relateBillItemList));
            return billItemService.saveOrUpdateBatch(relateBillItemList);
        }
        return true;
    }

    private boolean handleRelatedDataForDele(List<DiffFormFeeAssociation> asscList){
        List<Long> relateItemIdList = asscList.stream()
                .map(x -> NumberUtil.parseLong(NumberUtil.nullToZero(x.getRelationItemIndex()).stripTrailingZeros().toPlainString()))
                .distinct()
                .collect(Collectors.toList());


        Map<String, List<DiffFormFeeAssociation>> asscMap = asscList.stream()
                .collect(Collectors.groupingBy(x -> NumberUtil.nullToZero(x.getRelationItemIndex()).stripTrailingZeros().toPlainString()));

        List<DiffFormBillItem> relateBillItemList = new ArrayList<>();

        // 每1000个ID查询一次
        List<List<Long>> partitions = ListUtil.partition(relateItemIdList, 1000);
        for (List<Long> partition : partitions) {
            List<DiffFormBillItem> partList = billItemService.list(
                    new LambdaQueryWrapper<DiffFormBillItem>()
                            .in(DiffFormBillItem::getId, partition)
            );
            CollUtil.addAll(relateBillItemList, partList);
        }

        if(CollUtil.isNotEmpty(relateBillItemList)){
            for (DiffFormBillItem relateItem : relateBillItemList) {
                BigDecimal splitAmt = NumberUtil.nullToZero(relateItem.getSplitAmount());
                BigDecimal buckleAmt = NumberUtil.nullToZero(relateItem.getBuckleAmount());
                BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                Long id = relateItem.getId();
                List<DiffFormFeeAssociation> tmpList = asscMap.get(String.valueOf(id));
                if(CollUtil.isNotEmpty(tmpList)){
                    relateItem.setResolvedAmount(NumberUtil.nullToZero(relateItem.getResolvedAmount()).add(NumberUtil.nullToZero(tmpList.getFirst().getCurrAmount())));
                    if(0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(relateItem.getResolvedAmount()))){
                        relateItem.setManualReimbFlag(null);
                    }
                    boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(relateItem.getResolvedAmount()).abs()) <= 0;
                    relateItem.setResolvedFlag(isResolved ? 1 : 0);
                    relateItem.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                    if (isResolved) {
                        relateItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                    }else{
                        relateItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM);
                    }
                }
            }
            return billItemService.saveOrUpdateBatch(relateBillItemList);
        }
        return true;
    }

    private void sortItemsWithComparator(List<DiffFormBillItem> itemList, BigDecimal unresolvedAmt) {
        if (CollUtil.isEmpty(itemList) || NumberUtil.nullToZero(unresolvedAmt).compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        // 根据 unresolvedAmt 的正负决定排序方向
        Comparator<DiffFormBillItem> comparator = Comparator.comparing(this::calculateRestAmt);

        if (unresolvedAmt.compareTo(BigDecimal.ZERO) > 0) {
            // 正数：restAmt从大到小排序（降序）
            comparator = comparator.reversed();
        }
        // 负数：restAmt从小到大排序（升序） - comparator 已经是升序，不需要调整

        itemList.sort(comparator);
    }

    private BigDecimal calculateRestAmt(DiffFormBillItem item) {
        // 计算 baseAmount
        BigDecimal baseAmount;
        if (item.getSplitOriginalIndex() == null) {
            baseAmount = NumberUtil.nullToZero(item.getBuckleAmount());
        } else {
            baseAmount = NumberUtil.nullToZero(item.getSplitAmount());
        }

        // 计算 restAmt = baseAmount - resolvedAmount
        BigDecimal resolvedAmount = NumberUtil.nullToZero(item.getResolvedAmount());
        return baseAmount.subtract(resolvedAmount);
    }

    private String checkData(RelateReturnResultVO data){
        String operateType = data.getOperateType();
        List<DiffFormBillItem> itemList = data.getBillItems();
        List<RelateReturnData> relateList = data.getRelateList();
        if(StringUtils.isEmpty(operateType) || CollUtil.isEmpty(itemList) || CollUtil.isEmpty(relateList)){
            return "关联返还数据不能为空!";
        }

        if(itemList.size()>1 && relateList.size()>1){
            return "多行费用明细不可关联多行返还明细!";
        }
        return StringUtils.EMPTY;
    }

    private List<Fssc2ReturnData> convertBillItemToFssc2ReturnData(BaseBatchVO filter, List<RelateReturnData> list){
        List<Fssc2ReturnData> result = new ArrayList<>();
        for(RelateReturnData data : list){
            Fssc2ReturnData item = new Fssc2ReturnData();
            item.setSalesOrg(filter.getSalesOrg());
            item.setCust(filter.getCust());
            item.setBu(data.getBu());
            item.setBusinessId(data.getBusinessId());
            item.setStrItemNum(data.getStrItemNum());
            item.setDataType(data.getDataType());
            item.setBuckleAmount(data.getCurrAmount());
            item.setReProcType(data.getReProcType());
            item.setReProcTypeTxt(data.getReProcTypeTxt());
            item.setRelationBusId(data.getRelationBusId());
            item.setRelationItemNum(data.getRelationItemNum());
            item.setReDataType(data.getReDataType());
            item.setRefundType(data.getRefundType());
            item.setDocNo(data.getDocNo());
            item.setExpenseNo(data.getExpenseNo());
            item.setExpenseName(data.getExpenseName());
            item.setReBuckleAmount(data.getCurrAmount());
            item.setVbeln(null);
            item.setPaidAmount(data.getPaidAmount());
            item.setCurrAmount(data.getCurrAmount());
            item.setBatchNo(data.getBatchNo());
            item.setReBatchNo(data.getReBatchNo());
            item.setRetDate(null);
            item.setBuTxt(data.getBuTxt());
            result.add(item);

        }
        return result;
    }

    private void getCcp3RelateReturnList(RelateReturnFilterVO filter, List<RelateReturnData> urList, List<RelateReturnData> rlList) {
        //①处理方式=结算单返还，扣费金额或者拆分金额为负数，扣费差异审批流程“流程状态”为已审批；或者处理方式=结算单返还，扣费金额或者拆分金额为正数；
        //②扣费金额（含税）/拆分金额的正负数属性与本流程勾选数据合计金额相反（例如勾选的票折流程中金额合计正数则只能选择负数进行关联）
        String businessId = filter.getBusinessId();
        DiffFormBatchHead head = batchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(head)){
            return;
        }

        //判断勾选的票折数据合计金额是正数还是负数
        BigDecimal totalAmount = filter.getItem().stream()
                .filter(item -> !item.isHasSplit())
                .map(item -> Optional.ofNullable(item.getSplitOriginalIndex() == null
                                ? item.getBuckleAmount()
                                : item.getSplitAmount())
                        .orElse(BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean isNeg = totalAmount.compareTo(BigDecimal.ZERO) < 0;

        //待关联信息
        CommCcpHead filterVo = new CommCcpHead();
        String salesOrg = head.getSalesOrg();
        String cust = head.getCust();
        filterVo.setSalesOrg(salesOrg);
        filterVo.setCustomer(cust);
        filterVo.setBu(filter.getRelateBu());
        filterVo.setBusinessId(filter.getRelateBizId());
        CollUtil.addAll(urList, convertBillItemToReturnData(billItemService.getRelateReturnItemList(isNeg, filterVo)));

//        //已关联信息,排除本单之外的
//        List<DiffFormFeeAssociation> asscList = feeAssociationService.list(new LambdaQueryWrapper<DiffFormFeeAssociation>()
//                .ne(DiffFormFeeAssociation::getBusinessId, businessId)
//                .eq(StringUtils.isNotEmpty(salesOrg), DiffFormFeeAssociation::getSalesOrg, salesOrg)
//                .eq(StringUtils.isNotEmpty(cust), DiffFormFeeAssociation::getCust, cust));
//        if(CollUtil.isNotEmpty(asscList)){
//            CollUtil.addAll(rlList, convertAssociationToReturnData(asscList));
//        }

    }

    private List<RelateReturnData> convertAssociationToReturnData(String itemKeyStr, List<DiffFormFeeAssociation> asscList){
        Map<String, String> buMap = acrcMdmService.queryBuMap();
        List<RelateReturnData> result = new ArrayList<>();
        for(DiffFormFeeAssociation assc : asscList){
            String reKey = String.join(AcrcConstant.STR_CONNECTOR, assc.getRelationBusId(), NumberUtil.nullToZero(assc.getRelationItemIndex()).stripTrailingZeros().toPlainString());
            boolean beRelated = StringUtils.equals(itemKeyStr, reKey);
            RelateReturnData data = new RelateReturnData();
            if(beRelated){
                //如果是A关联B，现在查B的关联信息，关联和被关联字段需要反一下
                data.setBusinessId(assc.getRelationBusId());
                data.setStrItemNum(NumberUtil.nullToZero(assc.getRelationItemIndex()).stripTrailingZeros().toPlainString());
                data.setDataType(null);
                data.setBuckleAmount(assc.getReFeeAmount());
                data.setReProcType(null);
                data.setReProcTypeTxt(null);
                data.setRelationBusId(assc.getBusinessId());
                data.setRelationItemNum(NumberUtil.nullToZero(assc.getItemSeq()).stripTrailingZeros().toPlainString());
                data.setRelationItemId(NumberUtil.nullToZero(assc.getItemIndex()).stripTrailingZeros().toPlainString());
                data.setReDataType(null);
                data.setRefundType(null);
                data.setDocNo(null);
                data.setExpenseNo(null);
                data.setExpenseName(assc.getExpenseName());
                data.setReBuckleAmount(assc.getBuckleAmount());
                data.setReBuckleAmountNoTax(assc.getBuckleAmountNotax());
                data.setReSplitAmount(assc.getSplitAmount());
                data.setSplitAmount(null);
                BigDecimal reBuckleAmount = NumberUtil.nullToZero(data.getReBuckleAmount());
                BigDecimal reSplitAmount = NumberUtil.nullToZero(data.getReSplitAmount());
                BigDecimal reFeeAmt = 0 == reSplitAmount.compareTo(BigDecimal.ZERO) ? reBuckleAmount : reSplitAmount;
                data.setPaidAmount(TicketDiscountUtils.sameSymbol(reFeeAmt, assc.getCurrAmount()));
                data.setCurrAmount(TicketDiscountUtils.sameSymbol(reFeeAmt, assc.getCurrAmount()));
                data.setAvaliableAmount(null);
                data.setUsedAmount(TicketDiscountUtils.sameSymbol(reFeeAmt, assc.getCurrAmount()));
                data.setBatchNo(null);
                data.setReBatchNo(null);
                data.setBu(assc.getBu());
                data.setBuTxt(BatchFormUtils.linkCodeDesc("-", data.getBu(), buMap.get(data.getBu())));
                data.setId(assc.getId());
            }else{
                data.setBusinessId(assc.getBusinessId());
                data.setStrItemNum(NumberUtil.nullToZero(assc.getItemIndex()).stripTrailingZeros().toPlainString());
                data.setDataType(null);
                data.setBuckleAmount(assc.getFeeAmount());
                data.setReProcType(null);
                data.setReProcTypeTxt(null);
                data.setRelationBusId(assc.getRelationBusId());
                data.setRelationItemNum(NumberUtil.nullToZero(assc.getRelationItemSeq()).stripTrailingZeros().toPlainString());
                data.setRelationItemId(NumberUtil.nullToZero(assc.getRelationItemIndex()).stripTrailingZeros().toPlainString());
                data.setReDataType(null);
                data.setRefundType(null);
                data.setDocNo(null);
                data.setExpenseNo(null);
                data.setExpenseName(assc.getRelationExpenseName());
                data.setReBuckleAmount(assc.getRelationBuckleAmount());
                data.setReBuckleAmountNoTax(assc.getRelationBuckleAmountNotax());
                data.setReSplitAmount(assc.getRelationSplitAmount());
                data.setSplitAmount(null);
                BigDecimal reBuckleAmount = NumberUtil.nullToZero(data.getReBuckleAmount());
                BigDecimal reSplitAmount = NumberUtil.nullToZero(data.getReSplitAmount());
                BigDecimal reFeeAmt = 0 == reSplitAmount.compareTo(BigDecimal.ZERO) ? reBuckleAmount : reSplitAmount;
                data.setPaidAmount(NumberUtil.nullToZero(assc.getCurrAmount()).negate());
                data.setCurrAmount(NumberUtil.nullToZero(assc.getCurrAmount()).negate());
                data.setAvaliableAmount(null);
                data.setUsedAmount(NumberUtil.nullToZero(assc.getCurrAmount()).negate());
                data.setBatchNo(null);
                data.setReBatchNo(null);
                data.setBu(assc.getRelationBu());
                data.setBuTxt(BatchFormUtils.linkCodeDesc("-", data.getBu(), buMap.get(data.getBu())));
                data.setId(assc.getId());
            }
            result.add(data);
        }
        return result;
    }

    private List<RelateReturnData> convertBillItemToReturnData(List<DiffFormBillItem> billItems){
        if(CollUtil.isEmpty(billItems)){
            return CollUtil.toList();
        }
        List<String> bizIdList = billItems.stream().map(DiffFormBillItem::getBusinessId).distinct().toList();
        List<DiffFormBatchHead> headList = batchHeadService.list(new LambdaQueryWrapper<DiffFormBatchHead>()
                .in(DiffFormBatchHead::getBusinessId, bizIdList));
        if(CollUtil.isEmpty(headList)){
            return CollUtil.toList();
        }
        Map<String, DiffFormBatchHead> headMap = headList.stream().collect(
                Collectors.toMap(DiffFormBatchHead::getBusinessId, obj->obj));

        List<RelateReturnData> result = new ArrayList<>();
        for(DiffFormBillItem billItem : billItems){
            String businessId = billItem.getBusinessId();
            DiffFormBatchHead head = headMap.get(businessId);
            RelateReturnData data = new RelateReturnData();

            BigDecimal splitAmt = NumberUtil.nullToZero(billItem.getSplitAmount());
            BigDecimal buckleAmt = NumberUtil.nullToZero(billItem.getBuckleAmount());
            BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
            BigDecimal resolvedAmt = NumberUtil.nullToZero(billItem.getResolvedAmount());
            BigDecimal restAmt = NumberUtil.sub(feeAmt, resolvedAmt);

            //业务单号
            data.setBusinessId(null);

            //行项目序号
            data.setStrItemNum(null);

            //数据类别
            data.setDataType(null);

            //实扣金额
            data.setBuckleAmount(null);

            //流程类型
            data.setReProcType(AcrcProcTypeEnum.AR05.getProcType());

            //流程类型描述
            data.setReProcTypeTxt(AcrcProcTypeEnum.AR05.getProcTypeDesc());

            //关联业务单号,票折流程单号
            data.setRelationBusId(businessId);

            //关联行项目序号,序号
            data.setRelationItemNum(NumberUtil.toStr(billItem.getItemIndex()));

            //关联行项目Id
            data.setRelationItemId(NumberUtil.toStr(billItem.getId()));

            //关联数据类别
            data.setReDataType(AcrcProcTypeEnum.AR05.getProcType());

            //处理方式
            data.setRefundType("结算返还");

            //结算单号
            data.setDocNo(head.getSettlementNo());

            //费用单号
            data.setExpenseNo(billItem.getExpenseNo());

            //费用名称
            data.setExpenseName(billItem.getExpenseName());

            //关联实扣金额,扣费金额（含税）
            data.setReBuckleAmount(billItem.getBuckleAmount());

            //关联实扣金额(不含税),扣费金额（不含税）
            data.setReBuckleAmountNoTax(billItem.getBuckleAmountNoTax());

            //关联拆分金额
            data.setReSplitAmount(billItem.getSplitAmount());

            //已返还金额
            data.setPaidAmount(null);

            //本次返还金额
            data.setCurrAmount(null);

            //待关联金额
            data.setAvaliableAmount(restAmt);

            //已关联金额
            data.setUsedAmount(null);

            //对账批次号
            data.setBatchNo(null);

            //关联对账批次号
            data.setReBatchNo(head.getBatchNo());

            //事业部
            data.setBu(head.getBu());

            //事业部描述
            data.setBuTxt(head.getBuTxt());
            data.setFromSource(MuleHeaderContants.SYS_CCP);
            result.add(data);
        }
        return result;
    }

    private void getFssc2RelateReturnList(String businessId, List<RelateReturnData> urList, List<RelateReturnData> rlList) {
        DiffFormBatchHead head = batchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(head)){
            return;
        }
        String vkorg = head.getSalesOrg();
        String kunnr = head.getCust();
        String bu = head.getBu();
        Fssc2RelatedReturnDataDTO data = fssc2Service.getRelatedReturnInfo(businessId, vkorg, bu, kunnr);
        convertFssc2ReturnData(businessId, data, urList, rlList);
    }

    /**
     * @MethodName: convertFssc2ReturnData
     * @Description: 将2.0的关联返还数据转换为关联返还数据
     * @Author: yangmingrui
     * @Date: 2025/8/27 21:26
     * @param: businessId
     * @param: fssc2Data
     * @param: buMap
     * @return: java.util.List<cn.wilmar.acrc.domain.vo.RelateReturnData>
     */
    private void convertFssc2ReturnData(String businessId, Fssc2RelatedReturnDataDTO fssc2Data, List<RelateReturnData> urList, List<RelateReturnData> rlList){
        if(ObjectUtil.isEmpty(fssc2Data) || CollUtil.isEmpty(fssc2Data.getRelatedList())){
            return;
        }

        List<Fssc2ReturnData> fssc2UrList = fssc2Data.getUnrelatedList().stream().filter(obj ->
                0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(obj.getBuckleAmount()))).toList();
        if(CollUtil.isEmpty(fssc2UrList)){
            return;
        }
        List<Fssc2ReturnData> fssc2RlList = fssc2Data.getRelatedList();
        for(Fssc2ReturnData urData : fssc2UrList){
            RelateReturnData rd = new RelateReturnData();
            rd.setBusinessId(businessId);
            rd.setStrItemNum(null);
            rd.setDataType(null);
            rd.setBuckleAmount(null);
            rd.setReProcType(urData.getReProcType());
            rd.setReProcTypeTxt(urData.getReProcTypeTxt());
            rd.setRelationBusId(urData.getRelationBusId());
            rd.setRelationItemNum(urData.getRelationItemNum());
            rd.setRelationItemId(null);
            rd.setReDataType(urData.getReDataType());
            rd.setRefundType(urData.getRefundType());
            rd.setDocNo(urData.getDocNo());
            rd.setExpenseNo(urData.getExpenseNo());
            rd.setExpenseName(urData.getExpenseName());
            rd.setReBuckleAmount(urData.getReBuckleAmount());
            rd.setReBuckleAmountNoTax(null);
            rd.setSplitAmount(null);
            rd.setPaidAmount(urData.getPaidAmount());
            rd.setCurrAmount(urData.getCurrAmount());
            rd.setAvaliableAmount(null);
            rd.setUsedAmount(null);
            rd.setBatchNo(null);
            rd.setReBatchNo(urData.getReBatchNo());
            rd.setBu(urData.getBu());
            rd.setBuTxt(null);
            urList.add(rd);
        }

        List<Fssc2ReturnData> fssc2RlLst = fssc2Data.getRelatedList();
        if(CollUtil.isNotEmpty(fssc2RlLst)){
            for(Fssc2ReturnData rlData : fssc2RlLst){
                RelateReturnData rd = new RelateReturnData();
                rd.setBusinessId(businessId);
                rd.setStrItemNum(null);
                rd.setDataType(null);
                rd.setBuckleAmount(null);
                rd.setReProcType(rlData.getReProcType());
                rd.setReProcTypeTxt(rlData.getReProcTypeTxt());
                rd.setRelationBusId(rlData.getRelationBusId());
                rd.setRelationItemNum(rlData.getRelationItemNum());
                rd.setRelationItemId(null);
                rd.setReDataType(rlData.getReDataType());
                rd.setRefundType(rlData.getRefundType());
                rd.setDocNo(rlData.getDocNo());
                rd.setExpenseNo(rlData.getExpenseNo());
                rd.setExpenseName(rlData.getExpenseName());
                rd.setReBuckleAmount(rlData.getReBuckleAmount());
                rd.setReBuckleAmountNoTax(null);
                rd.setSplitAmount(null);
                rd.setPaidAmount(rlData.getPaidAmount());
                rd.setCurrAmount(rlData.getCurrAmount());
                rd.setAvaliableAmount(null);
                rd.setUsedAmount(null);
                rd.setBatchNo(null);
                rd.setReBatchNo(rlData.getReBatchNo());
                rd.setBu(rlData.getBu());
                rd.setBuTxt(null);
                rlList.add(rd);
            }
        }
    }
}
