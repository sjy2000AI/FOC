package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * SAP信贷控制范围主数据
 * @TableName mdm_control_areas
 */
@TableName(value ="mdm_control_areas")
@Data
public class MdmControlAreas extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 公司代码
     */
    private String bukrs;

    /**
     * 信贷控制范围
     */
    private String kkber;

    /**
     * 信贷控制范围描述
     */
    private String kkbtx;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}