package cn.wilmar.voucher.factory.service;

import java.util.Map;

public interface ICalculateFieldValueService {
    /**
     * 计算字段值
     *
     * @param params  参数
     * @param fieldId 字段ID
     * @param rule    取值规则
     * @return 计算结果
     */
    Object calculate(Map<String, Object> params, String fieldId, String rule);
}
