package cn.wilmar.voucher.dto;

public interface DynamicClassField {

    /**
     * 字段
     */
    String getDynamicField();

    /**
     * 字段
     */
    default String getDynamicFieldName() {
        return getDynamicField();
    }

    /**
     * 字段值
     */
    default Object getFieldValue() {
        return null;
    }

    /**
     * 排序
     *
     * @return
     */
    default Integer getSort() {
        return Integer.MAX_VALUE;
    }

    /**
     * 获取缓存键
     *
     * @return String
     */
    String getCacheKey();

    /**
     * 字段
     */
    default Class<?> getType() {
        return Object.class;
    }

    /**
     * 字段
     */
    default String getPrompt() {
        return "";
    }
}
