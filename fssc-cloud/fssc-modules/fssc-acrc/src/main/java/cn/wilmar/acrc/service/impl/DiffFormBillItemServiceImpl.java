package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.vo.DiffFormOtherBillItemVO;
import cn.wilmar.acrc.mapper.DiffFormBillItemMapper;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IDiffFormBillItemService;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【diff_form_bill_item(票折流程费用行项目表)】的数据库操作Service实现
 * @createDate 2024-12-12 14:25:08
 */
@Service
public class DiffFormBillItemServiceImpl extends ServiceImpl<DiffFormBillItemMapper, DiffFormBillItem>
        implements IDiffFormBillItemService {

    private final DiffFormBillItemMapper diffFormBillItemMapper;

    private final IAcrcMdmService mdmService;

    @Autowired
    public DiffFormBillItemServiceImpl(DiffFormBillItemMapper diffFormBillItemMapper, IAcrcMdmService mdmService) {
        this.diffFormBillItemMapper = diffFormBillItemMapper;
        this.mdmService = mdmService;
    }

    @Slave
    @Override
    public List<DiffFormBillItem> getOtherItemList(DiffFormOtherBillItemVO filter) {
        /*
         * 先查出满足以下条件的票折费用明细
         *数据范围：与本单相同销售组织+事业部+客户编码的其他票折流程费用明细行项目（非本流程）
         *①是否错扣=非错扣，且费用投入小类包含与本流程所选数据提炼出的费用投入小类
         *②是否错扣≠非错扣，且处理方式=费用报销的行，扣费差异审批流程“流程状态”为已审批
         *③解决状态≠已解决
         */
        if(ObjectUtil.isEmpty( filter)){
            return Collections.emptyList();
        }
        List<DiffFormBillItem> billItemList = this.diffFormBillItemMapper.getOtherItemList(filter);
        //查询是否错扣≠非错扣，且处理方式=费用报销的行，扣费差异审批流程“流程状态”为已审批
        if (CollUtil.isNotEmpty(billItemList)) {
            //
            TicketDiscountUtils.convertBillItemDesc(billItemList);
            //提炼费用投入小类
            List<String> costSubTypeList = TicketDiscountUtils.extractCostSubType(filter.getCostSubTypeTxt());
            //非错扣的行,要求费用投入小类包含与本流程所选数据提炼出的费用投入小类
            List<DiffFormBillItem> nonCkItemList = new ArrayList<>();
            if (CollUtil.isNotEmpty(costSubTypeList)) {
                nonCkItemList = billItemList.stream()
                        .filter(item -> {
                            if (!StringUtils.equals(item.getDeductionType(), DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION)
                                    || 1 == NumberUtil.nullToZero(item.getManualReimbFlag())
                                    || 1 == NumberUtil.nullToZero(item.getManualLoanFlag())) {
                                return false;
                            }

                            if (StringUtils.isBlank(item.getCostSubTypeTxt())) {
                                return false;
                            }

                            // 将逗号分隔的字符串拆分为列表
                            List<String> itemCostSubTypes = Arrays.asList(
                                    item.getCostSubTypeTxt().split(",")
                            );

                            // 检查是否有交集
                            return costSubTypeList.stream()
                                    .anyMatch(costSubType ->
                                            itemCostSubTypes.stream()
                                                    .anyMatch(itemType ->
                                                            StringUtils.equals(itemType.trim(), costSubType.trim())
                                                    )
                                    );
                        })
                        .collect(Collectors.toList());
            }
            //是否错扣=非错扣，且费用投入小类包含与本流程所选数据提炼出的费用投入小类且是否手工维护报销单号≠是，且是否手工维护企业借贷项≠是
            //是否错扣≠非错扣，且处理方式=费用报销且是否手工维护报销单不等于是的行，扣费差异审批流程“流程状态”为已审批
            List<DiffFormBillItem> reimbItemList = billItemList.stream()
                    .filter(item -> !StringUtils.equals(item.getDeductionType(), DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION)
                            && StringUtils.equals(item.getRefundType(), DiscountConstant.AR05_HANDE_MODE_EPM_REIMB)
                            && 1 != NumberUtil.nullToZero(item.getManualReimbFlag()) )
                    .toList();
            List<String> diffApproveBidList = reimbItemList.stream()
                    .map(DiffFormBillItem::getDiffApproveBid)
                    .toList();
            List<FlowInstance> flowInstanceList = mdmService.queryProcStatusMap(diffApproveBidList);
            if (CollUtil.isNotEmpty(flowInstanceList)) {
                //找出审批完成的单据
                List<String> completedBusinessIdList = flowInstanceList.stream()
                        .filter(flowInstance -> ProcessConstants.Status.COMPLETED.getState().equals(flowInstance.getStatus()))
                        .map(FlowInstance::getBusinessId)
                        .toList();
                //然后跟非错扣行合并
                if (CollUtil.isNotEmpty(completedBusinessIdList)) {
                    nonCkItemList.addAll(
                            reimbItemList.stream()
                                    .filter(billItem -> completedBusinessIdList.contains(billItem.getBusinessId()))
                                    .toList()
                    );
                }
            }
            if (CollUtil.isNotEmpty(nonCkItemList)) {
                //转换扣款类型、原因分类、处理方式描述
                Map<String, Map<String, String>> dictDataMap = DictUtil.getDictDataMap(
                        false,
                        DiscountConstant.DEDUCTION_TYPE,
                        DiscountConstant.CAUSE_CATEGORY,
                        DiscountConstant.AR05_HANDE_MODE);
                //扣款类型
                Map<String, String> deductionTypeMap = dictDataMap.get(com.ruoyi.common.core.utils.StringUtils.toCamelCase(DiscountConstant.DEDUCTION_TYPE));
                //原因分类
                Map<String, String> causeCategoryMap = dictDataMap.get(com.ruoyi.common.core.utils.StringUtils.toCamelCase(DiscountConstant.CAUSE_CATEGORY));
                //处理方式
                Map<String, String> handModeMap = dictDataMap.get(com.ruoyi.common.core.utils.StringUtils.toCamelCase(DiscountConstant.AR05_HANDE_MODE));
                nonCkItemList.forEach(detail -> {
                    detail.setDeductionTypeTxt(deductionTypeMap.get(detail.getDeductionType()));
                    detail.setReasonTypeTxt(causeCategoryMap.get(detail.getReasonType()));
                    detail.setRefundTypeTxt(handModeMap.get(detail.getRefundType()));
                });
                TicketDiscountUtils.convertBillItemDesc(nonCkItemList);
                return nonCkItemList;
            }
        }
        return ListUtil.empty();
    }

    @Slave
    @Override
    public List<DiffFormBillItem> getRelateReturnItemList(boolean isNeg, CommCcpHead filter) {
        List<DiffFormBillItem> result = new ArrayList<>();
        //①处理方式=结算单返还，扣费金额或者拆分金额为负数，扣费差异审批流程“流程状态”为已审批；或者处理方式=结算单返还，扣费金额或者拆分金额为正数；
        //②扣费金额（含税）/拆分金额的正负数属性与本流程勾选数据合计金额相反（例如勾选的票折流程中金额合计正数则只能选择负数进行关联）
        List<DiffFormBillItem> billItemList = this.diffFormBillItemMapper.getRelateReturnItemList(filter);
        if (CollUtil.isNotEmpty(billItemList)) {
            if(isNeg){
                result = billItemList.stream()
                        .filter(billItem -> NumberUtil.nullToZero(billItem.getBuckleAmount()).compareTo(BigDecimal.ZERO) > 0
                        || NumberUtil.nullToZero(billItem.getSplitAmount()).compareTo(BigDecimal.ZERO) > 0)
                        .toList();
            }else{
                List<String> diffApproveBidList = billItemList.stream()
                        .filter(billItem -> NumberUtil.nullToZero(billItem.getBuckleAmount()).compareTo(BigDecimal.ZERO) < 0
                                || NumberUtil.nullToZero(billItem.getSplitAmount()).compareTo(BigDecimal.ZERO) < 0)
                        .map(DiffFormBillItem::getDiffApproveBid)
                        .toList();
                List<FlowInstance> flowInstanceList = mdmService.queryProcStatusMap(diffApproveBidList);
                if (CollUtil.isNotEmpty(flowInstanceList)) {
                    List<String> completedBusinessIdList = flowInstanceList.stream()
                            .filter(flowInstance -> ProcessConstants.Status.COMPLETED.getState().equals(flowInstance.getStatus()))
                            .map(FlowInstance::getBusinessId)
                            .toList();
                    result = billItemList.stream()
                            .filter(billItem -> completedBusinessIdList.contains(billItem.getDiffApproveBid()))
                            .toList();
                }
            }
        }

        //取还有未解决金额的，并且没有拆分的行
        return CollUtil.isEmpty(result) ? Collections.emptyList() : result.stream().filter(item -> {
            BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
            BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
            BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
            BigDecimal resolvedAmt = NumberUtil.nullToZero(item.getResolvedAmount());
            return feeAmt.abs().compareTo(resolvedAmt.abs()) > 0 && !item.isHasSplit();
        }).toList();
    }
}




