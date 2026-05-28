package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;

/**
 * 税率税码关联关系实体类
 */
@TableName(value = "mdm_sap_tax_rate")
@Data
public class MdmSapTaxRate extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 税码（SAP MWSKZ）
     */
    private String taxCode;

    /**
     * 税码描述（SAP DESC）
     */
    private String taxCodeName;

    /**
     * 税率（SAP KBETR）
     */
    private String taxRate;

    /**
     * 备注
     */
    private String remark;
}
