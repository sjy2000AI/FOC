package com.ruoyi.common.core.constant;

/**
 * @Description: vue前端常量
 * @Author: xinpu
 * @Date: 2024-02-26 12:45
 * @Version: v1.0
 **/
public class MultiVauleFilterConstant {
    private MultiVauleFilterConstant() {
    }

    /**
     * 前端过滤类型：等于
     */
    public static final String FILTER_TYPE_EQUAL = "equal";
    /**
     * 前端过滤类型：包含
     */
    public static final String FILTER_TYPE_INCLUDE = "include";

    /**
     * 前端过滤类型：排除
     */
    public static final String FILTER_TYPE_EXCLUDE = "exclude";
    /**
     * 前端过滤类型：时间段
     */
    public static final String FILTER_TYPE_DATE_RANGE = "dateRange";
}
