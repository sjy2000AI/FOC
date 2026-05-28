package com.ruoyi.common.core.enums;

import lombok.Getter;

/**
 * @Description: Oa节点类型枚举类
 * @Author: xinpu
 * @Date: 2025-01-13 13:04
 * @Version: v1.0
 **/
@Getter
public enum OaNodeType {
    CREATE("0", "创建"),
    APPROVE("1", "批准"),
    COMMIT("2", "提交"),
    FILED("3", "归档");

    private final String code;
    private final String name;

    OaNodeType(String code, String name) {
        this.code = code;
        this.name = name;
    }

}