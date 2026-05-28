package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@ApiModel(value = "公司代码-销售组织，映射HR组织ID",description = "公司代码销售组织与HR组织编号的映射关系")
@TableName(value ="mdm_bukrs_vkorg_orgid")
@Data
public class MdmBukrsVkorgOrgid extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "自增id")
    @TableId(type = IdType.AUTO)
    private Long id;
    @ApiModelProperty(value = "HR组织代码")
    private String orgId ;
    @ApiModelProperty(value = "公司代码")
    private String bukrs ;
    @ApiModelProperty(value = "销售组织")
    private String vkorg ;
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}