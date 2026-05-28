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
 * IDOC推送的SAP员工的个人信息
 *
 * @TableName mdm_hr_empl_basic
 */
@ApiModel(value = "IDOC推送的SAP员工的个人信息")
@TableName(value = "mdm_hr_empl_basic")
@Data
public class MdmHrEmplBasic extends BaseEntity implements Serializable {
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
     * 姓
     */
    @ApiModelProperty(value = "姓名(中文全名)")
    private String nachn;
    /**
     * 出生姓名
     */
    @ApiModelProperty(value = "出生姓名(拼音or英文)")
    private String name2;
    /**
     * 性别代码
     */
    @ApiModelProperty(value = "性别代码(1男;2女)")
    private String gesch;
    /**
     * 出生日期
     */
    @ApiModelProperty(value = "出生日期")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date gbdat;
    /**
     * 国籍
     */
    @ApiModelProperty(value = "国籍")
    private String natio;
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
