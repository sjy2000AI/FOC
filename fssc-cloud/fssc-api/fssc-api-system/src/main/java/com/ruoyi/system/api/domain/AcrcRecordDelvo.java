package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 提单行项目对账记录
 * @TableName acrc_record_delvo
 */
@TableName(value ="acrc_record_delvo")
@Data
public class AcrcRecordDelvo extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售和分销凭证号
     */
    private String vbeln;

    /**
     * 销售和分销凭证的项目号
     */
    private String posnr;

    /**
     * 销售和分销凭证的项目号
     */
    private String batchNo;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}