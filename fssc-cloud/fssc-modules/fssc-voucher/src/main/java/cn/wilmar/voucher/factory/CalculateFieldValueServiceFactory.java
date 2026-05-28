package cn.wilmar.voucher.factory;

import cn.wilmar.voucher.enums.RuleTypeEnum;
import cn.wilmar.voucher.factory.service.ICalculateFieldValueService;
import cn.wilmar.voucher.factory.service.impl.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 计算字段值服务工厂类
 */
@Component
public class CalculateFieldValueServiceFactory {
    /**
     * 单据取值服务
     */
    private final BussFormCalculateFieldValueServiceImpl bussFormCalculateFieldValueService;
    /**
     * 条件取值服务
     */
    private final ConditionCalculateFieldValueServiceImpl conditionCalculateFieldValueService;
    /**
     * 脚本取值服务
     */
    private final ScriptCalculateFieldValueServiceImpl scriptCalculateFieldValueService;
    /**
     * 固定值取值服务
     */
    private final FixedCalculateFieldValueServiceImpl fixedCalculateFieldValueService;
    /**
     * 配置引用取值服务
     */
    private final CfgRefCalculateFieldValueServiceImpl cfgRefCalculateFieldValueService;

    @Autowired
    public CalculateFieldValueServiceFactory(BussFormCalculateFieldValueServiceImpl bussFormCalculateFieldValueService, ConditionCalculateFieldValueServiceImpl conditionCalculateFieldValueService, ScriptCalculateFieldValueServiceImpl scriptCalculateFieldValueService, FixedCalculateFieldValueServiceImpl fixedCalculateFieldValueService, CfgRefCalculateFieldValueServiceImpl cfgRefCalculateFieldValueService) {
        this.bussFormCalculateFieldValueService = bussFormCalculateFieldValueService;
        this.conditionCalculateFieldValueService = conditionCalculateFieldValueService;
        this.scriptCalculateFieldValueService = scriptCalculateFieldValueService;
        this.fixedCalculateFieldValueService = fixedCalculateFieldValueService;
        this.cfgRefCalculateFieldValueService = cfgRefCalculateFieldValueService;
    }

    /**
     * 根据类型获取对应的计算服务
     *
     * @param type 服务类型
     * @return 对应的计算服务实例
     */
    public ICalculateFieldValueService getService(Integer type) {
        if (Objects.isNull(type)) {
            throw new IllegalArgumentException("类型不能为空");
        }
        RuleTypeEnum ruleTypeEnum = RuleTypeEnum.getByCode(type);
        return switch (Objects.requireNonNull(ruleTypeEnum)) {
            case RuleTypeEnum.FORM ->
                // 单据取值
                    bussFormCalculateFieldValueService;
            case RuleTypeEnum.FIXED ->
                // 固定值
                    fixedCalculateFieldValueService;
            case RuleTypeEnum.CONDITION ->
                // 条件取值
                    conditionCalculateFieldValueService;
            case RuleTypeEnum.MAPPING ->
                // 映射取值
                    cfgRefCalculateFieldValueService;
            case RuleTypeEnum.CODE ->
                // 代码取值
                    scriptCalculateFieldValueService;
        };
    }
}
