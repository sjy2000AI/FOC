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
 * IDOC推送的SAP员工的身份证件信息
 *
 * @TableName mdm_hr_empl_identity
 */
@ApiModel(value = "IDOC推送的SAP员工的身份证件信息")
@TableName(value = "mdm_hr_empl_identity")
@Data
public class MdmHrEmplIdentity extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * HR人员编号
     */
    @ApiModelProperty(value = "HR人员编号")
    private String pernr;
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
     * 标识类型;(IC 类型)
     */
    @ApiModelProperty(value = "标识类型", notes = "(IC类型 01身份证;02护照;03台湾身份证号码)")
    private String ictyp;
    /**
     * 标识编号
     */
    @ApiModelProperty(value = "标识编号(身份证)")
    private String icnum;
    /**
     * 护照号
     */
    @ApiModelProperty(value = "护照号")
    private String zhrhzh;
    /**
     * 台湾身份证号码
     */
    @ApiModelProperty(value = "台湾身份证号码")
    private String zhrtwid;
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
