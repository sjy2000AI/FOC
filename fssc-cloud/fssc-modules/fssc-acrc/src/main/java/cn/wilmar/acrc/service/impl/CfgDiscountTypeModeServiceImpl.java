package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.CfgDiscountTypeMode;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.CfgDiscountTypeModeMapper;
import cn.wilmar.acrc.service.ICfgDiscountTypeModeService;
import cn.wilmar.acrc.service.ICfgLoanBusinessReasonService;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【cfg_bill_discount_type_mode(票折扣款类型和处理方式配置表)】的数据库操作Service实现
 * @createDate 2024-11-10 16:01:40
 */
@Slf4j
@Service
public class CfgDiscountTypeModeServiceImpl extends ServiceImpl<CfgDiscountTypeModeMapper, CfgDiscountTypeMode>
        implements ICfgDiscountTypeModeService {

    private final ICfgLoanBusinessReasonService cfgLoanBusinessReasonService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;

    @Autowired
    public CfgDiscountTypeModeServiceImpl(
            ICfgLoanBusinessReasonService cfgLoanBusinessReasonService,
            IDiffFormBatchHeadService diffFormBatchHeadService) {
        this.cfgLoanBusinessReasonService = cfgLoanBusinessReasonService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
    }

    @Override
    public Map<String, Object> getPageInitData() {
        // 取字典码：扣款类型，差异承担方，处理方式，流程类型
        Map<String, Object> output = new HashMap<>(DictUtil.getDicData(true, DiscountConstant.DEDUCTION_TYPE,
                DiscountConstant.AR05_DIFF_BEARER,
                DiscountConstant.AR05_HANDE_MODE,
                DictConstant.FORM_TYPE,
                DiscountConstant.CAUSE_CATEGORY));

        int keyId = 1;
        // 金额类型：-1，0，1
        List<DicDataDto> amountTypeList = new ArrayList<>();
        amountTypeList.add(new DicDataDto((long) keyId++, DiscountConstant.AMOUNT_TYPE_UNRESTRICTED+"-正数/负数", String.valueOf(DiscountConstant.AMOUNT_TYPE_UNRESTRICTED)));
        amountTypeList.add(new DicDataDto((long) keyId++, DiscountConstant.AMOUNT_TYPE_POSITIVE+"-正数", String.valueOf(DiscountConstant.AMOUNT_TYPE_POSITIVE)));
        amountTypeList.add(new DicDataDto((long) keyId, DiscountConstant.AMOUNT_TYPE_NEGATIVE+"-负数", String.valueOf(DiscountConstant.AMOUNT_TYPE_NEGATIVE)));
        output.put("amountType", amountTypeList);
        // 订单原因
        List<CfgLoanBusinessReason> orderTypeList = getOrderTypeList();

        AtomicInteger idx = new AtomicInteger(1);
        Map<String, List<DicDataDto>> otMap = orderTypeList.stream()
                .collect(Collectors.groupingBy(
                        CfgLoanBusinessReason::getProcType,
                        Collectors.mapping(
                                reason ->
                                        new DicDataDto(
                                                (long) idx.getAndIncrement(),
                                                reason.getOrderType()+"-"+reason.getOrderTypeTxt(),
                                                reason.getOrderType()),
                                Collectors.toList()
                        )
                ));
        
        output.put("orderType", otMap);
        return output;
    }

    @Override
    public String checkData(List<CfgDiscountTypeMode> input, boolean isImport) {
        //判断新增的数据是否已经存在
        StringBuilder sbf = new StringBuilder();
        if (CollUtil.isNotEmpty(input)) {
            //判断input内部数据是否重复
            Map<String, List<CfgDiscountTypeMode>> groupedByFields = input.stream()
                    .collect(Collectors.groupingBy(obj ->
                            String.join(AcrcConstant.STR_CONNECTOR, obj.getProcType(), obj.getDeductionTypeCode(),
                                    obj.getOrderTypeCode(),obj.getDiscountModeCode(),
                                    NumberUtil.toStr(obj.getAmountTypeCode(), AcrcConstant.EMPTY_STRING))));
            if(groupedByFields.values().stream()
                    .anyMatch(group -> group.size() > 1)){
                sbf.append("要新增或修改的数据重复，请检查！");
            }
            //获取数据已有数据
            List<CfgDiscountTypeMode> allList = super.list();
            Map<String, Long> map = new HashMap<>();
            if (CollUtil.isNotEmpty(allList)) {
                map = allList.stream().collect(
                        Collectors.toMap(obj ->
                                        String.join(AcrcConstant.STR_CONNECTOR, obj.getProcType(), obj.getDeductionTypeCode(),
                                                obj.getOrderTypeCode(), obj.getDiscountModeCode()),
                                CfgDiscountTypeMode::getId,
                                (oldValue, newValue) -> oldValue));

            }
            //获取流程类型&订单原因映射关系
            List<CfgLoanBusinessReason> orderTypeList = getOrderTypeList();
            Map<String, String> otMap = new HashMap<>();
            if(CollUtil.isNotEmpty(orderTypeList)){
                otMap = orderTypeList.stream().collect(Collectors.toMap(obj ->
                        String.join(AcrcConstant.STR_CONNECTOR, obj.getProcType(),obj.getOrderType()),
                        CfgLoanBusinessReason::getOrderType,
                        (oldValue, newValue) -> oldValue));
            }
            //逐行校验
            for (CfgDiscountTypeMode bean : input) {
                String procType = bean.getProcType();
                String orderTypeCode = bean.getOrderTypeCode();
                String deductionTypeCode = bean.getDeductionTypeCode();
                String discountModeCode = bean.getDiscountModeCode();
                String key = String.join(AcrcConstant.STR_CONNECTOR, procType, deductionTypeCode, orderTypeCode, discountModeCode);
                String otKey = String.join(AcrcConstant.STR_CONNECTOR, procType, orderTypeCode);
                //id为空的是新增的
                if (null == bean.getId() && map.containsKey(key)) {
                    sbf.append(MessageFormat.format("流程类型：{0}，扣款类型：{1}，订单原因：{2}，处理方式：{3}已经存在，不能新增",
                            procType, deductionTypeCode, orderTypeCode, discountModeCode));
                }

                //如果是上传，校验流程类型&订单原因是否有效
                if (isImport) {
                    // 检查 otMap 中是否包含该流程类型&订单原因代码
                    if (!otMap.containsKey(otKey)) {
                        // 如果不包含或者不匹配，则添加错误信息
                        sbf.append(MessageFormat.format("流程类型：{0}，订单原因：{1}对应关系不存在，不能新增",
                                procType, orderTypeCode));
                    }
                }
            }
        }
        
        return sbf.toString();
    }

    @Override
    public List<CfgLoanBusinessReason> getOrderTypeDataByDeductionType(String procType, String deductionTypeCode) {
        // 根据流程编码和扣款类型查询订单原因
        return baseMapper.getOrderTypeDataByDeductionType(procType, deductionTypeCode);
    }

    @Slave
    @Override
    public List<CfgLoanBusinessReason> getOrderTypeDataByBillItem(DiffFormBillItem billItem) {
        String businessId = billItem.getBusinessId();
        DiffFormBatchHead diffHead = diffFormBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(diffHead)){
            return Collections.emptyList();
        }

        /*
         * 订单原因处理逻辑：
         * 8.1是否合同内费用为是且关联的合同条款费用类型为返利费用时，订单原因自动带出950/974，业务原因自动带出YW0021/YW0036
         * 8.2是否合同内费用为是且关联的合同条款费用类型为直销费用时，订单原因自动带出960/975，业务原因自动带出YW0032/YW0037
         * 8.3是否合同内费用为否，是否错扣为非错扣，订单原因自动带出960/975，业务原因自动带出YW0032/YW0037
         * 8.4是否合同内费用为否，是否错扣为错扣、暂扣款，订单原因自动带出977/978，业务原因自动带出YW0059
         * 8.5以上两个选项具体怎么带出：发票折扣显示不显示根据客户结算规则流程中维护的发票折扣是否显示判断
         * 订单原因：
         * 960直销卖场费折扣-发票折扣不显示	950促销奖励-发票折扣不显示	977错扣/多扣费用-发票折扣不显示
         * 975直销卖场费折扣-发票折扣显示	974促销奖励-发票折扣显示	978错扣/多扣费用-发票折扣显示
         * 业务原因：
         * YW0032从订单中票折的除返利外的卖场费用-发票折扣不显示   YW0021与返利相关的借贷项-发票折扣不显示   YW0059客户错扣/多扣费用
         * YW0037从订单中票折的除返利外的卖场费用-发票折扣显示     YW0036与返利相关的借贷项-发票折扣显示
         */

        // 是否合同内费用
        boolean isContractFee = NumberUtil.nullToZero(billItem.getContractFeeFlag()) == 1;
        //费用类型:01-返利费用;02-直销费用;03-营销费用
        String costCategory = StringUtils.isEmpty(billItem.getCostCategory()) ? StringUtils.EMPTY : billItem.getCostCategory();
        //发票折扣是否显示
        boolean displayDiscount = 1 == NumberUtil.nullToZero(diffHead.getDisplayDiscount());
        //扣款类型(01:错扣；03:暂扣款；99:非错扣)
        String deductionTypeCode = StringUtils.isEmpty(billItem.getDeductionType()) ? StringUtils.EMPTY : billItem.getDeductionType();

        log.info("isContractFee:{},costCategory:{},displayDiscount:{},deductionTypeCode:{}",
                isContractFee, costCategory, displayDiscount, deductionTypeCode);

        // 根据业务规则确定目标订单原因
        String targetOrderReason = isContractFee
                ? switch (costCategory) {
            //返利费用
            case "01" -> displayDiscount ? "974" : "950";
            //直销费用
            case "02" -> displayDiscount ? "975" : "960";
            default -> StringUtils.EMPTY;
        }
                : switch (deductionTypeCode) {
            //非错扣
            case DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION -> displayDiscount ? "975" : "960";
            //错扣、暂扣款
            case DiscountConstant.DEDUCTION_TYPE_INCORRECT_DEDUCTION,
                 DiscountConstant.DEDUCTION_TYPE_WITHHELD -> displayDiscount ? "978" : "977";
            default -> StringUtils.EMPTY;
        };

        // 根据业务规则确定目标订单原因
        String targetBizReason = isContractFee
                ? switch (costCategory) {
            //返利费用
            case "01" -> displayDiscount ? "YW0036" : "YW0021";
            //直销费用
            case "02" -> displayDiscount ? "YW0037" : "YW0032";
            default -> StringUtils.EMPTY;
        }
                : switch (deductionTypeCode) {
            //非错扣
            case DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION -> displayDiscount ? "YW0037" : "YW0032";
            //错扣、暂扣款
            case DiscountConstant.DEDUCTION_TYPE_INCORRECT_DEDUCTION,
                 DiscountConstant.DEDUCTION_TYPE_WITHHELD -> "YW0059";
            default -> StringUtils.EMPTY;
        };

        Map<String, String> orderReasonMap = new HashMap<>();
        Map<String, String> bizReasonMap = new HashMap<>();
        TicketDiscountUtils.fillOrderAndBizReasonMap(orderReasonMap, bizReasonMap);
        CfgLoanBusinessReason cfgLoanBusinessReason = new CfgLoanBusinessReason();
        cfgLoanBusinessReason.setOrderType(targetOrderReason);
        cfgLoanBusinessReason.setOrderTypeTxt(orderReasonMap.getOrDefault(targetOrderReason, AcrcConstant.EMPTY_STRING));
        cfgLoanBusinessReason.setBusiReason(targetBizReason);
        cfgLoanBusinessReason.setBusiReasonTxt(bizReasonMap.getOrDefault(targetBizReason, AcrcConstant.EMPTY_STRING));
        return new ArrayList<>(Collections.singletonList(cfgLoanBusinessReason));
    }

    List<CfgLoanBusinessReason> getOrderTypeList(){
        return cfgLoanBusinessReasonService.list(new QueryWrapper<CfgLoanBusinessReason>()
                .select("distinct proc_type, order_type, order_type_txt")
                .lambda()
                .orderByAsc(CfgLoanBusinessReason::getProcType)
                .orderByAsc(CfgLoanBusinessReason::getOrderType));
    }
}




