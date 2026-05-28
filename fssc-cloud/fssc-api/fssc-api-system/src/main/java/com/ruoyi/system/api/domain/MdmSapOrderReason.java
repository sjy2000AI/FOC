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
 * SAP订单原因
 *
 * @TableName mdm_sap_order_reason
 */
@TableName(value = "mdm_sap_order_reason")
@Data
public class MdmSapOrderReason extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单原因
     */
    private String augru;

    /**
     * 描述
     */
    private String bezei;

    /**
     * 营销公司可选
     */
    private Integer yx;

    /**
     * 营销公司借贷可选
     */
    private Integer yxjd;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
