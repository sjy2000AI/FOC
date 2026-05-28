package cn.wilmar.voucher.factory.service.impl;

import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.factory.service.ICalculateFieldValueService;
import cn.wilmar.voucher.utils.MvelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 条件取值service
 */
@Slf4j
@Service
public class ConditionCalculateFieldValueServiceImpl implements ICalculateFieldValueService {
    /**
     * @see #calculate(Map, String, String)
     */
    @Override
    public Object calculate(Map<String, Object> params, String fieldId, String rule) {
        if (StringUtils.isNotBlank(fieldId) && !params.containsKey(fieldId)) {
            params.put(fieldId, null);
        }

        if (StringUtils.isNotBlank(fieldId) && fieldId.split("\\$")[1].equals("2")) {
            Object code = params.get("relFieldId");
            if (Objects.nonNull(code) && params.get(code.toString()) instanceof List list) {
                //List list = (List) params.get(code.toString());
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
                    //paramsCopy.put(code.toString(), item);

                    MvelUtils.execute(rule, paramsCopy);
                    Object o = paramsCopy.get(fieldId);
                    result.add(o);
                }
                params.put(fieldId, result);
                return result;
            }
        }

        // 兼容分录区字段
        this.handleField(params);
        MvelUtils.execute(rule, params);
        log.info("条件取值: 字段{}，规则{},上下文{},结果{}", fieldId, rule, params, params.get(fieldId));
        return params.get(fieldId);
    }

    private void handleField(Map<String, Object> params) {
        Set<String> keySet = params.keySet();
        Map<String, List<String>> map = new HashMap<>();
        keySet.forEach(key -> {
            String[] parts = key.split("\\$");
            if (parts.length > 2 && parts[1].equals("2")) {
                String key1 = parts[0] + CommonConstants.DOLLAR + parts[1];
                if (map.containsKey(key1)) {
                    map.get(key1).add(key);
                } else {
                    List<String> list = new ArrayList<>();
                    list.add(key);
                    map.put(key1, list);
                }
            }
        });

        map.forEach((key, value) -> {
            List values = value.stream().map(params::get).toList();
            params.put(key, values);
        });
    }
}
