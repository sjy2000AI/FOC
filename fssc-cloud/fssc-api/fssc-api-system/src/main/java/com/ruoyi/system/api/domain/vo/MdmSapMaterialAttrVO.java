package com.ruoyi.system.api.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 物料管理属性VO
 * @date 2025/8/27 16:09
 */
@Data
public class MdmSapMaterialAttrVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 业务线
     */
    private String zywx;
    /**
     * 属性名称
     */
    private String fieldname;
    /**
     * 属性值
     */
    private String value;
    /**
     * 属性值描述
     */
    private String vtext;
    /**
     * 属性值描述短文本
     */
    private String ddtext;
}
