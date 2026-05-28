package cn.wilmar.work.factory;

import cn.wilmar.work.enums.FocProcTypeEnum;
import cn.wilmar.work.factory.impl.ChangeFocStatusHandler;
import cn.wilmar.work.factory.impl.ChangeSuStatusHandler;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory
 * @description: 流程审批完成，触发业务
 * @author: guofeng5
 * @createAt: 2024-04-29 19:12
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 19:12
 * @comments: 流程审批完成，触发业务
 * @version: V1.0
 */
@Slf4j
public class FocWorkflowOperatorFactory {
    static Map<String, FocWorkflowOperator> operatorMap = new HashMap<>();

    static {
        log.info("NP01 枚举值：{}", FocProcTypeEnum.NP01.getProcType());
        log.info("NP02 枚举值：{}", FocProcTypeEnum.NP02.getProcType());
        //瑕疵流程数据归档
        operatorMap.put(FocProcTypeEnum.NP01.getProcType(),new ChangeFocStatusHandler());
        //瑕疵流程数据归档
        operatorMap.put(FocProcTypeEnum.NP02.getProcType(),new ChangeSuStatusHandler());
    }

    public static Optional<FocWorkflowOperator> getOperation(String operator) {
        log.info("传入的 procType: [{}]，映射表中的 key: {}",
                operator, operatorMap.keySet());
        // 额外：忽略大小写匹配（临时验证）
        String normalizedOperator = operator != null ? operator.trim().toUpperCase() : null;
        FocWorkflowOperator target = operatorMap.entrySet().stream()
                .filter(entry -> entry.getKey().trim().toUpperCase().equals(normalizedOperator))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
        return Optional.ofNullable(target);
    }
}
