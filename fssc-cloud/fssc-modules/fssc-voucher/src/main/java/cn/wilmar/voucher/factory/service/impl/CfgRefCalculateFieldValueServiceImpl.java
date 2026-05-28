package cn.wilmar.voucher.factory.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.VoucherCfgGroupRef;
import cn.wilmar.voucher.domain.VoucherCfgRefContent;
import cn.wilmar.voucher.domain.VoucherCfgRefHeader;
import cn.wilmar.voucher.domain.VoucherFieldRule;
import cn.wilmar.voucher.dto.RuleInfo;
import cn.wilmar.voucher.dto.VoucherCfgRefContentInfo;
import cn.wilmar.voucher.dto.VoucherCfgRefFieldInfo;
import cn.wilmar.voucher.factory.CalculateFieldValueServiceFactory;
import cn.wilmar.voucher.factory.service.ICalculateFieldValueService;
import cn.wilmar.voucher.service.IVoucherCfgGroupRefService;
import cn.wilmar.voucher.utils.MvelUtils;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 映射取值service
 */
@Slf4j
@Service
public class CfgRefCalculateFieldValueServiceImpl implements ICalculateFieldValueService {
    /**
     * 凭证映射配置
     */
    private final IVoucherCfgGroupRefService voucherCfgGroupRefService;
    /**
     * 计算字段值服务工厂
     */
    private final CalculateFieldValueServiceFactory calculateFieldValueServiceFactory;

    @Autowired
    public CfgRefCalculateFieldValueServiceImpl(IVoucherCfgGroupRefService voucherCfgGroupRefService, @Lazy CalculateFieldValueServiceFactory calculateFieldValueServiceFactory) {
        this.voucherCfgGroupRefService = voucherCfgGroupRefService;
        this.calculateFieldValueServiceFactory = calculateFieldValueServiceFactory;
    }

    /**
     * @see #calculate(Map, String, String)
     */
    @Override
    public Object calculate(Map<String, Object> params, String fieldId, String rule) {
        if (StringUtils.isNotBlank(fieldId) && fieldId.split("\\$")[1].equals("2")) {
            Object code = params.get("relFieldId");
            if (Objects.nonNull(code) && params.get(code.toString()) instanceof List list) {
                List result = new ArrayList<>();
                for (int i = 0; i < list.size(); i++) {
                    Map<String, Object> paramsCopy = new HashMap<>(params);
                    String position = code.toString().split("\\$")[0];
                    int finalI = i;
                    paramsCopy.forEach((k, v) -> {
                        if (k.startsWith(position) && v instanceof List list1 && list1.size() > finalI) {
                            paramsCopy.put(k, list1.get(finalI));
                        }
                    });
                    Object o = this.getValue(paramsCopy, fieldId, rule);
                    result.add(o);
                }
                params.put(fieldId, result);
                return result;
            }
        }
        return this.getValue(params, fieldId, rule);
    }

    private Object getValue(Map<String, Object> params, String fieldId, String rule) {
        VoucherCfgGroupRef voucherCfgGroupRef = voucherCfgGroupRefService.selectById(Long.valueOf(rule));
        if (Objects.isNull(voucherCfgGroupRef)) {
            log.error("映射取值: 凭证映射配置不存在{}", Long.valueOf(rule));
            throw new ServiceException("凭证映射配置不存在");
        }
        VoucherCfgRefHeader voucherCfgRefHeader = voucherCfgGroupRef.getVoucherCfgRefHeader();
        if (Objects.isNull(voucherCfgRefHeader)) {
            log.error("映射取值: 凭证映射配置表头字段不存在{}", Long.valueOf(rule));
            throw new ServiceException("凭证映射配置表头字段不存在");
        }
        List<VoucherCfgRefContent> voucherCfgRefContentList = voucherCfgGroupRef.getVoucherCfgRefContentList();
        if (CollectionUtils.isEmpty(voucherCfgRefContentList)) {
            log.error("映射取值: 凭证映射配置内容不存在{}", Long.valueOf(rule));
            throw new ServiceException("凭证映射配置内容不存在");
        }
        List<VoucherCfgRefContentInfo> voucherCfgRefContentInfoList = voucherCfgRefContentList.stream().map(VoucherCfgRefContent::getVoucherCfgRefContentInfo).collect(Collectors.toList());
        voucherCfgRefContentInfoList.sort(Comparator.comparing(VoucherCfgRefContentInfo::getPriority));
        for (VoucherCfgRefContentInfo voucherCfgRefContentInfo : voucherCfgRefContentInfoList) {
            String conditionExp = voucherCfgRefContentInfo.getCondition().getRuleExp();
            if (StringUtils.isBlank(conditionExp) || (boolean) MvelUtils.execute(conditionExp, params)) {
                List<VoucherCfgRefFieldInfo> source = voucherCfgRefContentInfo.getSource();
                // 判断源数据是否满足条件
                boolean isMatch = source.stream().allMatch(sourceField -> {
                    if (StringUtils.isBlank(sourceField.getFieldValue())) {
                        return true;
                    }
                    List<String> values = List.of(sourceField.getFieldValue().split(CommonConstants.COMMA));
                    Object value = params.get(sourceField.getFieldId());
                    if (value instanceof List<?> list) {
                        return list.stream().allMatch(item -> values.contains(item.toString()));
                    } else if (value instanceof String str) {
                        return values.contains(str);
                    }
                    return false;
                });
                // 如果业务数据满足，则取目标数据对应字段值
                if (isMatch) {
                    // 如果包含多个$，只保留第一个和第二个部分，即fieldId$position
                    String matchFieldId;
                    String[] parts = fieldId.split("\\$");
                    if (parts.length > 2) {
                        matchFieldId = parts[0] + CommonConstants.DOLLAR + parts[1];
                    } else {
                        matchFieldId = fieldId;
                    }
                    List<VoucherCfgRefFieldInfo> target = voucherCfgRefContentInfo.getTarget();
                    VoucherCfgRefFieldInfo fieldInfo = target.stream()
                            .filter(targetField -> StringUtils.equals(targetField.getFieldId(), matchFieldId))
                            .findFirst()
                            .orElse(null);
                    if (Objects.nonNull(fieldInfo)) {
                        VoucherFieldRule voucherFieldRule = JSONUtil.toBean(fieldInfo.getFieldValue(), VoucherFieldRule.class);
                        ICalculateFieldValueService calculateFieldValueService = calculateFieldValueServiceFactory.getService(voucherFieldRule.getRuleType());
                        String fieldRule;
                        if (voucherFieldRule.getRuleType() == 2) {
                            fieldRule = voucherFieldRule.getRuleExp();
                        } else {
                            fieldRule = JSONUtil.toBean(voucherFieldRule.getRule(), RuleInfo.class).getContent();
                        }
                        Object o = calculateFieldValueService.calculate(params, matchFieldId, fieldRule);
                        log.info("映射取值: 字段{}，规则{},上下文{},结果{}", fieldId, rule, params, o);
                        return o;
                    }
                    break;
                }
            }
        }
        return null;
    }
}
