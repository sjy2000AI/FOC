package cn.wilmar.invoice.dto.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询条件类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WhereCondition {
    /**
     * 查询字段
     * 非必须
     */
    private String field;

    /**
     * 操作符
     * 非必须
     */
    private String conditionOP;

    /**
     * 值
     * 当条件为单值时使用
     * 非必须
     */
    private String value;

    /**
     * 值集合
     * 当条件为值集合时使用
     * 非必须
     */
    private List<String> values;
}
