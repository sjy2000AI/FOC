package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 所属系统主数据表
 *
 * @TableName mdm_sap_belong_system
 */
@TableName(value = "mdm_sap_belong_system")
@Data
public class MdmSapBelongSystem extends BaseEntity implements Serializable {
    
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 2190561448810109377L;
    /**
     * 自增id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属系统代码
     */
    private String kdgrp;

    /**
     * 所属系统描述
     */
    private String ktext;

}
