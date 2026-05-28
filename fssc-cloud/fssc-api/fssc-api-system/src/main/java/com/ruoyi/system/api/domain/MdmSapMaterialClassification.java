package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: MdmSapMaterialClassification
 * @Description: 物料分类属性
 * @Author: yangmingrui
 * @CreateAt: 2025-06-16 21:12
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-06-16 21:12
 * @Comments: 物料分类属性-ZSGMDG50
 * @version: V1.0
 */
@Data
public class MdmSapMaterialClassification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 字段名
     */
    private String fieldName;

    /**
     * 字段名描述
     */
    private String ddText;

    /**
     * 属性值
     */
    private String value;

    /**
     * 属性值对应的描述
     */
    private String vtext;

    /**
     * 属性值对应的英文描述
     */
    @JsonProperty("VTEXT_EN")
    @Alias("VTEXT_EN")
    private String vtextEn;

}
