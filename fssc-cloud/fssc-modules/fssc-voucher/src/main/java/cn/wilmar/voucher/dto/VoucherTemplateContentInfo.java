package cn.wilmar.voucher.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 凭证模板内容信息
 */
@Data
public class VoucherTemplateContentInfo {
    /**
     * 凭证抬头字段列表
     */
    private List<VoucherTemplateFieldInfo> voucherHeaderData;
    /**
     * 凭证分录区信息
     */
    private List<VoucherTemplateTableFieldInfo> extraTableData;
    /**
     * 凭证分录区设置信息
     */
    private List<SettingData> extraVoucherSettingData;

    /**
     * 凭证模板分录区信息
     */
    @Data
    public static class VoucherTemplateTableFieldInfo {
        /**
         * 分录区id
         */
        private Integer id;
        /**
         * 分录区名称
         */
        private String name;
        /**
         * 分录区类型
         */
        private Integer type;
        /**
         * 序号
         */
        private Integer pos;
        /**
         * 分录区字段列表
         */
        private List<VoucherTemplateFieldInfo> columns;
        /**
         * 分录区字段列表
         */
        private List<TableData> tableData;
    }

    /**
     * 凭证模板字段信息
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VoucherTemplateFieldInfo {
        /**
         * 字段ID
         */
        private String fieldId;
        /**
         * 字段名称
         */
        private String fieldName;
        /**
         * 字段位置(1:凭证抬头；2:凭证行项目)
         */
        private Integer fieldPosition;
        /**
         * 默认值
         */
        private String defaultValue;
        /**
         * 是否必填
         */
        private boolean required;
        /**
         * 字段值
         */
        private Object fieldValue;
        /**
         * 字段值
         */
        private String sapFieldId;
    }

    /**
     * 凭证模板字段信息
     */
    @Data
    public static class TableData {
        private String id;
        private String desc;
        /**
         * 行号
         */
        private Integer itemIndex;
        private String loanTerms;
        private Object loanTermsName;
    }

    /**
     * 凭证模板字段信息
     */
    @Data
    public static class SettingData {
        /**
         * 分录区名称
         */
        private String name;
        /**
         * 分录区类型
         */
        private Integer type;
        /**
         * 是否合并分录区
         */
        private boolean isMergeExtra;
        /**
         * 汇总字段列表
         */
        private List<String> mergeExtraColumns;
        /**
         * 拼接字段列表
         */
        private List<String> joinExtraColumns;
        /**
         * 合计字段列表
         */
        private List<String> sumExtraColumns;
    }
}
