package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;

/**
 * WBS主数据实体类
 */
@TableName(value = "mdm_sap_wbs")
@Data
public class MdmSapWbs extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * wbs要素
     */
    private String pspnr;

    /**
     * wbs元素
     */
    private String posid;

    /**
     * 短描述
     */
    private String post1;

    /**
     * wbs元素公司代码
     */
    private String pbukr;

    /**
     * 删除标识符，LOEVM=X表示删除
     */
    @TableField(exist = false)
    private String loevm;

    /**
     * 删除标识
     */
    private Integer isDel;
}
