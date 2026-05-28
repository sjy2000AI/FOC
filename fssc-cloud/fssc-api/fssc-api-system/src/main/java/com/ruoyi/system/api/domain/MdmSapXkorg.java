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
 * SAP虚拟销售组织映射表
 *
 * @TableName mdm_sap_xkorg
 */
@TableName(value = "mdm_sap_xkorg")
@Data
public class MdmSapXkorg extends BaseEntity implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 客户
     */
    private String kunnr;

    /**
     * 送达方
     */
    private String kunwe;

    /**
     * 虚拟销售组织
     */
    private String xkorg;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
