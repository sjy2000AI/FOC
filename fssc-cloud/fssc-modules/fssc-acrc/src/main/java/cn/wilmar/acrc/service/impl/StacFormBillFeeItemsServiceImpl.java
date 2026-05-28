package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.Fssc2ReimbInfo;
import cn.wilmar.acrc.api.domain.Fssc2StacDeductionVoucher;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.DiffFormBillReimbRelation;
import cn.wilmar.acrc.service.IDiffFormBillReimbRelationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import cn.wilmar.acrc.service.IStacFormBillFeeItemService;
import cn.wilmar.acrc.mapper.StacFormBillFeeItemMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【stac_form_bill_fee_items(账扣费用明细表)】的数据库操作Service实现
 * @createDate 2026-03-02 15:02:29
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class StacFormBillFeeItemsServiceImpl extends ServiceImpl<StacFormBillFeeItemMapper, StacFormBillFeeItem>
        implements IStacFormBillFeeItemService {

    private final IDiffFormBillReimbRelationService reimbRelationService;

    /**
     * @Description 处理2.0账扣报销单流程信息回写
     * @param fssc2ReimbInfo 2.0报销单流程信息
     * @return boolean
     */
    @Override
    public boolean handleBillReimburseProc(Fssc2ReimbInfo fssc2ReimbInfo) {
        log.info("处理2.0账扣报销单回写，入参：{}", fssc2ReimbInfo);
        // EPM报销单状态：0:审批中,1:审批完成,2:退回,3:作废,4:暂停,5:填单状态,6:历史状态
        String status = fssc2ReimbInfo.getStatus();
        // CCP3（3.0）业务单号
        String ccp3BusinessId = fssc2ReimbInfo.getCcp3BusinessId();
        // EPM（2.0）报销单号
        String reimbBizId = fssc2ReimbInfo.getBusinessId();
        // 账扣凭证信息列表
        List<Fssc2StacDeductionVoucher> voucherList = fssc2ReimbInfo.getStacDeductionVoucherList();
        // 付款方式字段
        String paymentMethod = fssc2ReimbInfo.getPaymentMethod();
        String paymentMethodTxt = fssc2ReimbInfo.getPaymentMethodTxt();

        // 参数校验
        if (StringUtils.isEmpty(reimbBizId) || StringUtils.isEmpty(ccp3BusinessId)) {
            throw new ServiceException("2.0报销单号和3.0流程单号不能为空！");
        }

        // step1：同步账扣凭证信息到关联关系表
        syncVoucherToReimbRelation(ccp3BusinessId, reimbBizId, voucherList, paymentMethod, paymentMethodTxt);

        // step2：更新关联关系表中的EPM报销单状态，status为空时标记删除
        updateReimbRelationStatus(reimbBizId, status, paymentMethod, paymentMethodTxt);

        // step3：排除已删除的关联关系，更新账扣费用行项目的已解决金额和已解决状态
        updateStacFeeItemResolvedInfo(ccp3BusinessId, reimbBizId);

        return true;
    }

    /**
     * @Description 同步账扣凭证信息到票折费用与报销单关联关系表：
     *              存在时更新报销金额；不存在时从账扣费用行项目表查找并插入关系记录；
     *              若行项目中也未找到则记录日志
     * @param ccp3BusinessId CCP3业务单号
     * @param reimbBizId EPM报销单号
     * @param voucherList 账扣凭证信息列表
     */
    private void syncVoucherToReimbRelation(String ccp3BusinessId, String reimbBizId,
                                            List<Fssc2StacDeductionVoucher> voucherList,
                                            String paymentMethod, String paymentMethodTxt) {
        if (CollUtil.isEmpty(voucherList)) {
            return;
        }

        // 查询当前报销单在关联关系表中的所有记录（不区分 delete_flag）
        List<DiffFormBillReimbRelation> existRelationList = reimbRelationService.list(
                new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getReimbBusinessId, reimbBizId));

        // 以 reimbBizId&belnr&buzei&gjahr 为 key 构建已存在关系 Map
        Map<String, DiffFormBillReimbRelation> existRelationMap = existRelationList.stream()
                .filter(r -> StringUtils.isNotEmpty(r.getBelnr())
                        && StringUtils.isNotEmpty(r.getBuzei())
                        && StringUtils.isNotEmpty(r.getGjahr()))
                .collect(Collectors.toMap(
                        r -> String.join(AcrcConstant.STR_CONNECTOR,
                                r.getReimbBusinessId(), r.getBelnr(), r.getBuzei(), r.getGjahr()),
                        Function.identity(),
                        (v1, v2) -> v1
                ));

        List<DiffFormBillReimbRelation> toUpdateList = new ArrayList<>();
        List<DiffFormBillReimbRelation> toInsertList = new ArrayList<>();
        // 未能匹配到账扣费用行项目的凭证，记录日志用
        List<String> notFoundVoucherKeys = new ArrayList<>();

        for (Fssc2StacDeductionVoucher voucher : voucherList) {
            String voucherKey = String.join(AcrcConstant.STR_CONNECTOR,
                    reimbBizId,
                    StringUtils.defaultString(voucher.getVoucherNo()),
                    StringUtils.defaultString(voucher.getVoucherItemNo()),
                    StringUtils.defaultString(voucher.getVoucherYear()));
            DiffFormBillReimbRelation existRelation = existRelationMap.get(voucherKey);
            if (ObjectUtil.isNotEmpty(existRelation)) {
                // 2.3：已存在，更新报销金额和付款方式
                existRelation.setReimbAmount(voucher.getVerAmount());
                if (StringUtils.isNotEmpty(paymentMethod)) {
                    existRelation.setPaymentMethod(paymentMethod);
                }
                if (StringUtils.isNotEmpty(paymentMethodTxt)) {
                    existRelation.setPaymentMethodTxt(paymentMethodTxt);
                }
                toUpdateList.add(existRelation);
            } else {
                // 2.4：不存在，从账扣费用行项目表查找
                StacFormBillFeeItem feeItem = findFeeItemByVoucher(voucher.getVoucherNo(), voucher.getVoucherItemNo(), voucher.getVoucherYear());
                if (feeItem != null) {
                    DiffFormBillReimbRelation newRelation = buildReimbRelation(reimbBizId, feeItem, voucher, paymentMethod, paymentMethodTxt);
                    toInsertList.add(newRelation);
                } else {
                    // 2.4.1：未找到匹配数据，记录日志
                    notFoundVoucherKeys.add(voucherKey);
                }
            }
        }

        if (CollUtil.isNotEmpty(notFoundVoucherKeys)) {
            log.warn("同步账扣凭证到关联关系表：以下凭证在账扣费用行项目表中未找到匹配数据，reimbBizId={}，凭证Key列表={}",
                    reimbBizId, notFoundVoucherKeys);
        }
        if (CollUtil.isNotEmpty(toUpdateList)) {
            reimbRelationService.updateBatchById(toUpdateList);
            log.info("同步账扣凭证到关联关系表：更新{}条记录", toUpdateList.size());
        }
        if (CollUtil.isNotEmpty(toInsertList)) {
            reimbRelationService.saveBatch(toInsertList);
            log.info("同步账扣凭证到关联关系表：新增{}条记录", toInsertList.size());
        }
    }

    /**
     * @Description 根据凭证号、行项目号、财年从账扣费用行项目表中查找匹配行项目
     *              匹配字段：belnr_jz=voucherNo，buzei_jz=voucherItemNo，gjahr_jz=voucherYear，business_id=ccp3BusinessId
     * @param voucherNo 凭证号
     * @param voucherItemNo 凭证行项目号
     * @param voucherYear 财年
     * @return StacFormBillFeeItem 匹配的行项目，未找到时返回 null
     */
    private StacFormBillFeeItem findFeeItemByVoucher(String voucherNo, String voucherItemNo, String voucherYear) {
        StacFormBillFeeItem item = getOne(new LambdaQueryWrapper<StacFormBillFeeItem>()
                .eq(StringUtils.isNotEmpty(voucherNo), StacFormBillFeeItem::getBelnrJz, voucherNo)
                .eq(StringUtils.isNotEmpty(voucherItemNo), StacFormBillFeeItem::getBuzeiJz, voucherItemNo)
                .eq(StringUtils.isNotEmpty(voucherYear), StacFormBillFeeItem::getGjahrJz, voucherYear)
                .last("LIMIT 1"));
        return item;
    }

    /**
     * @Description 构建新的票折费用与报销单关联关系记录
     * @param reimbBizId EPM报销单号
     * @param feeItem 账扣费用行项目
     * @param voucher 账扣凭证信息
     * @return DiffFormBillReimbRelation 新关联关系记录
     */
    private DiffFormBillReimbRelation buildReimbRelation(String reimbBizId,
                                                         StacFormBillFeeItem feeItem,
                                                         Fssc2StacDeductionVoucher voucher,
                                                         String paymentMethod, String paymentMethodTxt) {
        DiffFormBillReimbRelation relation = new DiffFormBillReimbRelation();
        relation.setBillBusinessId(feeItem.getBusinessId());
        relation.setBillItemId(feeItem.getId());
        relation.setReimbBusinessId(reimbBizId);
        relation.setBelnr(voucher.getVoucherNo());
        relation.setBuzei(voucher.getVoucherItemNo());
        relation.setGjahr(voucher.getVoucherYear());
        relation.setReimbAmount(voucher.getVerAmount());
        relation.setDeleteFlag(0);
        if (StringUtils.isNotEmpty(paymentMethod)) {
            relation.setPaymentMethod(paymentMethod);
        }
        if (StringUtils.isNotEmpty(paymentMethodTxt)) {
            relation.setPaymentMethodTxt(paymentMethodTxt);
        }
        return relation;
    }

    /**
     * @Description 更新票折费用与报销单关联关系表中的EPM报销单状态：
     *              status 不为空时更新 proc_status；status 为空时标记 delete_flag=1
     * @param reimbBizId EPM报销单号
     * @param status EPM报销单状态
     * @param paymentMethod 付款方式编码
     * @param paymentMethodTxt 付款方式描述
     */
    private void updateReimbRelationStatus(String reimbBizId, String status,
                                           String paymentMethod, String paymentMethodTxt) {
        LambdaUpdateWrapper<DiffFormBillReimbRelation> updateWrapper =
                new LambdaUpdateWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getReimbBusinessId, reimbBizId);
        if (StringUtils.isEmpty(status)) {
            // status 为空：标记删除
            reimbRelationService.update(updateWrapper.set(DiffFormBillReimbRelation::getDeleteFlag, 1));
            log.info("更新关联关系状态：reimbBizId={}，status为空，标记删除", reimbBizId);
        } else {
            String procStatus = convertProcStatus(status);
            reimbRelationService.update(updateWrapper
                    .set(DiffFormBillReimbRelation::getProcStatus, procStatus)
                    .set(DiffFormBillReimbRelation::getDeleteFlag, 0)
                    .set(StringUtils.isNotEmpty(paymentMethod), DiffFormBillReimbRelation::getPaymentMethod, paymentMethod)
                    .set(StringUtils.isNotEmpty(paymentMethodTxt), DiffFormBillReimbRelation::getPaymentMethodTxt, paymentMethodTxt));
            log.info("更新关联关系状态：reimbBizId={}，status={}，procStatus={}", reimbBizId, status, procStatus);
        }
    }

    /**
     * @Description 将EPM状态码转换为中文状态描述
     * @param status EPM状态码
     * @return 中文状态描述
     */
    private String convertProcStatus(String status) {
        return switch (status) {
            case "0" -> "审批中";
            case "1" -> "审批完成";
            case "2" -> "退回";
            case "3" -> "作废";
            case "4" -> "暂停";
            case "5" -> "填单状态";
            case "6" -> "历史状态";
            default -> status;
        };
    }

    /**
     * @Description 根据CCP3业务单号查询账扣费用行项目对应的关联关系，排除 delete_flag=1 的记录，
     *              汇总 reimbAmount 更新行项目的已解决金额；
     *              若该行项目所有关联报销单均为"审批完成"，则设置 resolved_status=1；
     *              若该行项目下所有关联报销单的 delete_flag 均为1（全部删除），
     *              则清空账扣费用明细表的 is_manual_relate_reimb 字段
     * @param ccp3BusinessId CCP3业务单号
     * @param reimbBizId EPM报销单号（用于日志）
     */
    private void updateStacFeeItemResolvedInfo(String ccp3BusinessId, String reimbBizId) {
        // 查询该3.0单据下所有非删除的关联关系
        List<DiffFormBillReimbRelation> validRelationList = reimbRelationService.list(
                new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillBusinessId, ccp3BusinessId)
                        .eq(DiffFormBillReimbRelation::getDeleteFlag, 0));

        // 查询该3.0单据下所有的关联关系（含已删除），用于判断是否全部删除
        List<DiffFormBillReimbRelation> allRelationList = reimbRelationService.list(
                new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillBusinessId, ccp3BusinessId));

        // 按 billItemId 分组：所有关联关系（含已删除）
        Map<Long, List<DiffFormBillReimbRelation>> allRelationByItemId = allRelationList.stream()
                .filter(r -> r.getBillItemId() != null)
                .collect(Collectors.groupingBy(DiffFormBillReimbRelation::getBillItemId));

        if (CollUtil.isEmpty(validRelationList)) {
            log.info("更新账扣费用已解决信息：ccp3BusinessId={}，无有效关联关系记录", ccp3BusinessId);
            // 无有效关联关系时，检查是否需要清空 isManualRelateReimb
            if (CollUtil.isNotEmpty(allRelationByItemId)) {
                clearManualRelateReimbIfAllDeleted(ccp3BusinessId, allRelationByItemId);
            }
            return;
        }

        // 按 billItemId 分组，汇总 reimbAmount
        Map<Long, List<DiffFormBillReimbRelation>> relationByItemId = validRelationList.stream()
                .filter(r -> r.getBillItemId() != null)
                .collect(Collectors.groupingBy(DiffFormBillReimbRelation::getBillItemId));

        if (relationByItemId.isEmpty()) {
            // 有效关联关系为空但存在已删除关联关系时，检查是否需要清空 isManualRelateReimb
            if (CollUtil.isNotEmpty(allRelationByItemId)) {
                clearManualRelateReimbIfAllDeleted(ccp3BusinessId, allRelationByItemId);
            }
            return;
        }

        // 合并所有需要查询的 billItemId（有效 + 全量）
        List<Long> itemIdList = new ArrayList<>(allRelationByItemId.keySet());
        List<StacFormBillFeeItem> feeItemList = new ArrayList<>();
        ListUtil.partition(itemIdList, 1000).forEach(subList ->
                feeItemList.addAll(list(new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .in(StacFormBillFeeItem::getId, subList)))
        );

        if (CollUtil.isEmpty(feeItemList)) {
            log.warn("更新账扣费用已解决信息：未查询到账扣费用行项目，ccp3BusinessId={}", ccp3BusinessId);
            return;
        }

        StacFormBillFeeItemsServiceImpl aopProxy = SpringUtils.getAopProxy(this);
        List<StacFormBillFeeItem> toUpdateList = new ArrayList<>();

        for (StacFormBillFeeItem feeItem : feeItemList) {
            // 检查该 billItemId 下是否所有关联报销单均已删除，若是则清空 isManualRelateReimb
            List<DiffFormBillReimbRelation> allItemRelations = allRelationByItemId.get(feeItem.getId());
            if (CollUtil.isNotEmpty(allItemRelations)) {
                boolean allDeleted = allItemRelations.stream()
                        .allMatch(r -> r.getDeleteFlag() == 1);
                if (allDeleted) {
                    log.info("清空isManualRelateReimb：itemId={}，该行项目下所有关联报销单均已删除", feeItem.getId());
                    feeItem.setIsManualRelateReimb(null);
                    feeItem.setResolvedStatus(0);
                    feeItem.setResolvedDate(null);
                    toUpdateList.add(feeItem);
                    continue;
                }
            }

            // 有效关联关系处理
            List<DiffFormBillReimbRelation> itemRelations = relationByItemId.get(feeItem.getId());
            if (CollUtil.isEmpty(itemRelations)) {
                continue;
            }
            // 汇总该行项目下所有有效关联报销单的报销金额
            BigDecimal totalReimbAmount = itemRelations.stream()
                    .map(r -> NumberUtil.nullToZero(r.getReimbAmount()))
                    .reduce(BigDecimal.ZERO, NumberUtil::add);

            // 判断是否所有关联报销单均已审批完成
            boolean allCompleted = itemRelations.stream()
                    .allMatch(r -> "审批完成".equals(r.getProcStatus()));

            // 扣费金额（优先取拆分金额，无拆分取扣费金额）
            BigDecimal splitAmt = feeItem.getSplitAmount();
            BigDecimal buckleAmt = NumberUtil.nullToZero(feeItem.getDeductionAmount());
            BigDecimal feeAmt = splitAmt != null ? splitAmt : buckleAmt;

            log.info("更新账扣费用已解决信息：itemId={}，feeAmt={}，totalReimbAmount={}，allCompleted={}",
                    feeItem.getId(), feeAmt, totalReimbAmount, allCompleted);

            feeItem.setResolvedAmount(totalReimbAmount);
            if (allCompleted && feeAmt.abs().compareTo(totalReimbAmount.abs()) <= 0) {
                feeItem.setResolvedStatus(1);
                feeItem.setResolvedDate(DateUtils.getNowDate());
            } else {
                feeItem.setResolvedStatus(0);
                feeItem.setResolvedDate(null);
            }
            toUpdateList.add(feeItem);
        }

        if (CollUtil.isNotEmpty(toUpdateList)) {
            log.info("更新账扣费用已解决信息：更新{}条行项目，reimbBizId={}", toUpdateList.size(), reimbBizId);
            aopProxy.saveOrUpdateBatch(toUpdateList);
        }
    }

    /**
     * @Description 当某个 billItemId 下所有关联报销单的 deleteFlag 均为1（全部删除）时，
     *              清空对应账扣费用明细表的 is_manual_relate_reimb 字段
     * @param ccp3BusinessId CCP3业务单号（用于日志）
     * @param allRelationByItemId 按 billItemId 分组的全量关联关系（含已删除）
     */
    private void clearManualRelateReimbIfAllDeleted(String ccp3BusinessId,
                                                     Map<Long, List<DiffFormBillReimbRelation>> allRelationByItemId) {
        // 找出所有关联报销单均已删除的 billItemId
        List<Long> allDeletedItemIds = allRelationByItemId.entrySet().stream()
                .filter(entry -> entry.getValue().stream().allMatch(r -> r.getDeleteFlag() == 1))
                .map(Map.Entry::getKey)
                .toList();

        if (CollUtil.isEmpty(allDeletedItemIds)) {
            return;
        }

        log.info("清空isManualRelateReimb：ccp3BusinessId={}，全部删除的billItemId列表={}", ccp3BusinessId, allDeletedItemIds);

        // 查询对应的账扣费用行项目
        List<StacFormBillFeeItem> feeItemList = new ArrayList<>();
        ListUtil.partition(allDeletedItemIds, 1000).forEach(subList ->
                feeItemList.addAll(list(new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .in(StacFormBillFeeItem::getId, subList)))
        );

        if (CollUtil.isEmpty(feeItemList)) {
            return;
        }

        StacFormBillFeeItemsServiceImpl aopProxy = SpringUtils.getAopProxy(this);
        // 已解决信息和是否手工关联报销单
        feeItemList.forEach(item -> {
            item.setIsManualRelateReimb(null);
            item.setResolvedAmount(BigDecimal.ZERO);
            item.setResolvedStatus(0);
            item.setResolvedDate(null);
        });
        aopProxy.saveOrUpdateBatch(feeItemList);
        log.info("清空isManualRelateReimb：ccp3BusinessId={}，已清空{}条行项目", ccp3BusinessId, feeItemList.size());
    }

}




