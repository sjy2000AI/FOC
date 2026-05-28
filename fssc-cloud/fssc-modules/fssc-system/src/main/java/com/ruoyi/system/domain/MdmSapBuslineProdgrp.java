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
 * 业务线和产品组关联关系
 *
 * @TableName mdm_sap_busline_prodgrp
 */
@TableName(value = "mdm_sap_busline_prodgrp")
@Data
public class MdmSapBuslineProdgrp extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = -8655332075111491521L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务线
     */
    private String businessLine;

    /**
     * 产品组
     */
    private String productGroup;

    /**
     * 删除标记(0:正常;1:删除)
     */
    private Integer deleteFlag;


}
