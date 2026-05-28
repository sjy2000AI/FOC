package com.ruoyi.common.core.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.LambdaUtils;
import com.baomidou.mybatisplus.core.toolkit.support.ColumnCache;
import com.ruoyi.common.core.constant.MultiVauleFilterConstant;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 前端过滤处理类
 * @Author: xinpu
 * @Date: 2024-03-08 8:48
 * @Version: v1.0
 **/
public class MultiVauleFilterUtil {

    private MultiVauleFilterUtil() {

    }

    public static <T> LambdaQueryWrapper<T> buildFilterConditions(Map<String, MultiVauleFilterVo> filters, Class<T> clz) {
        QueryWrapper<T> qw = new QueryWrapper<>();
        if (CollUtil.isNotEmpty(filters)) {
            // 使用一次性获取所有字段信息的方式优化性能
            final Map<String, ColumnCache> columnMap = LambdaUtils.getColumnMap(clz);
            if (CollUtil.isNotEmpty(filters)) {
                // 使用Java 8 Stream API优化代码可读性和性能
                Map<String, MultiVauleFilterVo> inCloudMap = new HashMap<>();
                Map<String, MultiVauleFilterVo> equalMap = new HashMap<>();
                Map<String, MultiVauleFilterVo> exCloudMap = new HashMap<>();
                Map<String, MultiVauleFilterVo> dateRangeMap = new HashMap<>();
                filters.entrySet().stream()
                        .filter(entry -> isFilterValueNotEmpty(entry.getValue(), entry.getValue().getFilterValues()))
                        .forEach(entry -> {
                            String filterType = entry.getValue().getFilterType();
                            String key = entry.getKey();
                            if (MultiVauleFilterConstant.FILTER_TYPE_INCLUDE.equals(filterType)) {
                                inCloudMap.put(key, entry.getValue());
                            } else if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(filterType)) {
                                exCloudMap.put(key, entry.getValue());
                            } else if (MultiVauleFilterConstant.FILTER_TYPE_EQUAL.equals(filterType)) {
                                equalMap.put(key, entry.getValue());
                            } else if (MultiVauleFilterConstant.FILTER_TYPE_DATE_RANGE.equals(filterType)) {
                                dateRangeMap.put(key, entry.getValue());
                            }
                        });
                if (CollUtil.isNotEmpty(inCloudMap)) {
                    inCloudMap.forEach((key, value) -> {
                        Optional.ofNullable(columnMap.get(LambdaUtils.formatKey(key)))
                                .ifPresent(colum -> {
                                    String columnSelect = colum.getColumnSelect();
                                    applyIncludeFilter(qw, columnSelect, value.getFilterValues());
                                });
                    });
                }
                if (CollUtil.isNotEmpty(exCloudMap)) {
                    //过滤掉不存在的字段
                    Map<String, MultiVauleFilterVo> newExCloudMap = exCloudMap.entrySet().stream()
                            .filter(entry -> ObjectUtil.isNotNull(columnMap.get(LambdaUtils.formatKey(entry.getKey()))))
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                    if (CollUtil.isNotEmpty(newExCloudMap)) {
                        qw.and(o ->
                                newExCloudMap.forEach((key, value) -> {
                                    String columnSelect = columnMap.get(LambdaUtils.formatKey(key)).getColumnSelect();
                                    applyExcludeFilter(o, columnSelect, value.getFilterValues());
                                })
                        );
                    }
                }
                if (CollUtil.isNotEmpty(equalMap)) {
                    //过滤掉不存在的字段
                    Map<String, MultiVauleFilterVo> newEqualMap = equalMap.entrySet().stream()
                            .filter(entry -> ObjectUtil.isNotNull(columnMap.get(LambdaUtils.formatKey(entry.getKey()))))
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                    if (CollUtil.isNotEmpty(newEqualMap)) {
                        qw.and(o ->
                                newEqualMap.forEach((key, value) -> {
                                    String columnSelect = columnMap.get(LambdaUtils.formatKey(key)).getColumnSelect();
                                    applyEqualFilter(o, columnSelect, value.getFilterValues());
                                })
                        );
                    }
                }
                if (CollUtil.isNotEmpty(dateRangeMap)) {
                    //过滤掉不存在的字段
                    Map<String, MultiVauleFilterVo> newDateRangeMap = dateRangeMap.entrySet().stream()
                            .filter(entry -> ObjectUtil.isNotNull(columnMap.get(LambdaUtils.formatKey(entry.getKey()))))
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                    if (CollUtil.isNotEmpty(newDateRangeMap)) {
                        qw.and(o ->
                                newDateRangeMap.forEach((key, value) -> {
                                    String columnSelect = columnMap.get(LambdaUtils.formatKey(key)).getColumnSelect();
                                    applyDateRangeFilter(o, columnSelect, value.getFilterValues());
                                })
                        );
                    }
                }
            }
        }
        return qw.lambda();
    }

    /**
     * @param v         过滤条件
     * @param valueList 过滤值清单
     * @return boolean
     * @Description 过滤条件是否为空
     * @Author xinpu
     * @Date 2024-03-02 10:02
     */
    public static boolean isFilterValueNotEmpty(MultiVauleFilterVo v, List<Object> valueList) {
        return v != null && CollUtil.isNotEmpty(valueList);
    }

    /**
     * @param qw           QueryWrapper
     * @param columnSelect 过滤字段id
     * @param valueList    过滤值清单
     * @Description 转换包含过滤条件
     * @Author xinpu
     * @Date 2024-03-02 10:05
     */
    private static void applyIncludeFilter(QueryWrapper<?> qw, String columnSelect, List<Object> valueList) {
        if (valueList.size() == 1) {
            qw.and(o -> o.like(columnSelect, valueList.getFirst()));
        } else {
            List<List<Object>> partitionList = ListUtil.partition(valueList, 1000);
            qw.and(o -> partitionList.forEach(sublist -> o.or().in(columnSelect, sublist)));
        }
    }

    /**
     * @param qw           QueryWrapper
     * @param columnSelect 过滤字段id
     * @param valueList    过滤值清单
     * @Description 转换排除过滤条件
     * @Author xinpu
     * @Date 2024-03-02 10:08
     */
    private static void applyExcludeFilter(QueryWrapper<?> qw, String columnSelect, List<Object> valueList) {
        List<List<Object>> partitionList = ListUtil.partition(valueList, 1000);
        for (List<Object> sublist : partitionList) {
            qw.or(o -> o.or().notIn(columnSelect, sublist));
        }
    }

    /**
     * 构建精确匹配的查询条件
     *
     * @param qw           QueryWrapper
     * @param columnSelect 过滤字段id
     * @param valueList    过滤值清单
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/4/26 13:39
     */
    private static void applyEqualFilter(QueryWrapper<?> qw, String columnSelect, List<Object> valueList) {
        if (valueList.size() == 1) {
            qw.and(o -> o.eq(columnSelect, valueList.getFirst()));
        } else {
            qw.and(wrapper -> ListUtil.partition(valueList, 1000).forEach(list -> wrapper.or().in(columnSelect, list)));
        }
    }

    /**
     * 构建按时间段查询条件
     *
     * @param qw           QueryWrapper
     * @param columnSelect 过滤字段id
     * @param valueList    过滤值清单
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/8/20 16:50
     */
    private static void applyDateRangeFilter(QueryWrapper<?> qw, String columnSelect, List<Object> valueList) {
        //dateRange只应该有2个指，开始和结束日期
        if (valueList.size() == 2) {
            List<Object> newList = valueList.stream().sorted().toList();
            DateTime firstValue = DateUtil.parse(newList.getFirst().toString());
            DateTime lastValue = DateUtil.parse(newList.getLast().toString());
            Date dateFrom = DateUtil.beginOfDay(firstValue);
            Date dateTo = DateUtil.endOfDay(lastValue);
            qw.and(o -> o.between(columnSelect, dateFrom, dateTo));
        }
    }
}
