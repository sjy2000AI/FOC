package cn.wilmar.voucher.dto;

import lombok.Data;

import java.util.List;

/**
 * 条件
 */
@Data
public class Condition {
    /**
     * 条件列表
     */
    private List<ConditionItem> conditions;
    /**
     * 结果
     */
    private List<ConditionItem> results;

    /**
     * 条件详情
     */
    @Data
    public static class ConditionItem {
        /**
         * 元数据
         */
        private List<String> metadata;
        /**
         * 条件类型
         */
        private String type;
        /**
         * 条件编码
         */
        private String code;
        /**
         * 显示名称
         */
        private String name;
        /**
         * 1固定值2字段
         */
        private String valueType;
        /**
         * 前端回显用
         */
        private List<ConditionItem> includesItem;
    }
}
