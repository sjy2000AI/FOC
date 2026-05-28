package com.ruoyi.system.domain.vo.mdm;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: key value对应关系
 * @date 2024/1/31 14:15
 */
@ApiModel(value = "key-value对应关系")
@Data
public class KeyPair implements Serializable {
    @Serial
    private static final long serialVersionUID = 3336171493411764000L;

    //字段1
    private String key1;
    //字段1的值
    private String value1;
    //字段2
    private String key2;
    //字段2的值
    private String value2;
}
