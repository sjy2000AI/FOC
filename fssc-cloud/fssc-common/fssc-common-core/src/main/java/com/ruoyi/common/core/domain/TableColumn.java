package com.ruoyi.common.core.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 导出Excel字段
 * @date 2025/2/27 16:07
 */
@Data
public class TableColumn implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 导出Excel的列名
     */
    private String label;
    /**
     * 导出Excel的列ID
     */
    private String key;
    /**
     * 导出Excel的列排序
     */
    private int index;
}
