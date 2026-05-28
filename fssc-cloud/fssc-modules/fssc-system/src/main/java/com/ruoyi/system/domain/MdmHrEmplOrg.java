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
 * IDOC推送的SAP员工的组织信息
 *
 * @TableName mdm_hr_empl_org
 */
@ApiModel(value = "IDOC推送的SAP员工的组织信息")
@TableName(value = "mdm_hr_empl_org")
@Data
public class MdmHrEmplOrg extends BaseEntity implements Serializable {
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
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
    /**
     * 工厂代码
     */
    @ApiModelProperty(value = "工厂代码")
    private String werks;
    /**
     * 成本中心
     */
    @ApiModelProperty(value = "成本中心")
    private String kostl;
    /**
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private String orgeh;
    /**
     * 职位
     */
    @ApiModelProperty(value = "职位")
    private String plans;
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
