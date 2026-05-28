package cn.wilmar.voucher.factory.service.impl;

import cn.wilmar.voucher.factory.service.ICalculateFieldValueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 单据取值service
 */
@Slf4j
@Service
public class BussFormCalculateFieldValueServiceImpl implements ICalculateFieldValueService {
    /**
     * @see #calculate(Map, String, String)
     */
    @Override
    public Object calculate(Map<String, Object> params, String fieldId, String rule) {
        log.info("单据取值: 字段{}，规则{},上下文{},结果{}", fieldId, rule, params, params.get(rule));
        return params.get(rule);
    }
}
