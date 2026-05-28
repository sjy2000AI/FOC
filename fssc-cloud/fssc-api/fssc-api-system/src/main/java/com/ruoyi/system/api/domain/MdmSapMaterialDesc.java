package com.ruoyi.system.api.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 物料销售视图数据
 */
@Data
public class MdmSapMaterialDesc implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 物料描述
     */
    private String maktx;
}
