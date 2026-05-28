package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 物料小小类
 *
 * @TableName mdm_material_sub_small_class
 */
@TableName(value = "mdm_material_sub_small_class")
@Data
public class MdmMaterialSubSmallClass extends BaseEntity implements Serializable {
    /**
     * 物料小小类
     */
    @TableId
    private String subSmallClass;

    /**
     * 物料小小类描述
     */
    private String subSmallClassTxt;

    /**
     * 物料小类编码
     */
    private String smallClass;

    /**
     * 物料中类编码
     */
    private String midClass;

    /**
     * 物料大类编码
     */
    private String bigClass;

    /**
     * 删除标记
     */
    private Integer deleteFlag;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
