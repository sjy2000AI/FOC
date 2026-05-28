package cn.wilmar.voucher.factory.service.impl;

import cn.wilmar.voucher.factory.service.ICalculateFieldValueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 固定取值service
 */
@Slf4j
@Service
public class FixedCalculateFieldValueServiceImpl implements ICalculateFieldValueService {
    /**
     * @see #calculate(Map, String, String)
     */
    @Override
    public Object calculate(Map<String, Object> params, String fieldId, String rule) {
        log.info("固定值取值: 字段{}，规则{},上下文{},结果{}", fieldId, rule, params, rule);
        return rule;
    }
}
