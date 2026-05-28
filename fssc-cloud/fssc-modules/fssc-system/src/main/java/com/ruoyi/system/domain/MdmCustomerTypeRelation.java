package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 客户组3与客户大小类关系
 *
 * @TableName mdm_customer_type_relation
 */
@TableName(value = "mdm_customer_type_relation")
@Data
public class MdmCustomerTypeRelation extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 669906955174410361L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 客户组3
     */
    private String kvgr3;

    /**
     * 业务线编码
     */
    private String zywx;

    /**
     * 客户小类代码
     */
    private String zkhxldm;

    /**
     * 客户大类代码
     */
    private String zkhdldm;

    /**
     * 删除标记
     */
    private int del;


}
