package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 物料大类
 *
 * @TableName mdm_material_big_class
 */
@TableName(value = "mdm_material_big_class")
@Data
public class MdmMaterialBigClass extends BaseEntity implements Serializable {
    /**
     * 物料大类编码
     */
    @TableId
    private String bigClass;

    /**
     * 物料大类描述
     */
    private String bigClassTxt;

    /**
     * 删除标记
     */
    private Integer deleteFlag;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
