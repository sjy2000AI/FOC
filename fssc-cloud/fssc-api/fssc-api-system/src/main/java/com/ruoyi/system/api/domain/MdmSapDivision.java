package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * 产品组TSPAT
 *
 * @TableName mdm_sap_division
 */
@TableName(value = "mdm_sap_division")
@Data
public class MdmSapDivision extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 产品组
     */
    private String spart;

    /**
     * 名称
     */
    private String vtext;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
