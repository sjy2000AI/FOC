package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * IDOC推送的SAP组织关联关系
 *
 * @TableName mdm_hr_org_relation
 */
@ApiModel(value = "IDOC推送的SAP组织关联关系")
@TableName(value = "mdm_hr_org_relation")
@Data
public class MdmHrOrgRelation extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对象类型;只需要接O(组织) S(职位) 类型
     */
    @ApiModelProperty(value = "对象类型", notes = "只需要接O(组织) S(职位) 类型")
    private String otype;

    /**
     * 对象标识（组织ID）
     */
    @ApiModelProperty(value = "对象标识（组织ID）")
    private String objid;

    /**
     * 组织（A往上找;B往下找）
     */
    @ApiModelProperty(value = "组织", notes = "（A往上找 B往下找）")
    private String rsign;

    /**
     * 对象间的关系(003;组织上下级关系  012组织负责人)
     */
    @ApiModelProperty(value = "对象间的关系", notes = "(003组织上下级关系  012组织负责人)")
    private String relat;
    /**
     * 有效期开始日期
     */
    @ApiModelProperty(value = "有效期开始日期")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date begda;

    /**
     * 有效期结束日期
     */
    @ApiModelProperty(value = "有效期结束日期")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endda;

    /**
     * SAP更新日期
     */
    @ApiModelProperty(value = "SAP更新日期")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date aedtm;

    /**
     * 关联对象类型
     */
    @ApiModelProperty(value = "关联对象类型")
    private String sclas;

    /**
     * 关联对象的标识
     */
    @ApiModelProperty(value = "关联对象的标识")
    private String sobid;

    /**
     * 操作标识
     */
    @ApiModelProperty(value = "操作标识")
    private String opera;

    @ApiModelProperty(value = "IDOC序列号")
    private String serial;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
