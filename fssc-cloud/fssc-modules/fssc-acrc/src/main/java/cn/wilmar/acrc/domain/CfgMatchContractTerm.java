package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 匹配合同条款配置表
 * @TableName cfg_match_contract_term
 */
@ApiModel(value = "CfgMatchContractTerm", description = "匹配合同条款配置表")
@TableName(value ="cfg_match_contract_term")
@Data
public class CfgMatchContractTerm extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "销售组织名称")
    @Excel(name = "销售组织", cellType = Excel.ColumnType.STRING, prompt = "销售组织")
    @TableField(exist = false)
    private String vkorgTxt;

    @ApiModelProperty(value = "系统")
    private String kdgrp;

    @ApiModelProperty(value = "系统名称")
    @Excel(name = "系统", cellType = Excel.ColumnType.STRING, prompt = "系统")
    @TableField(exist = false)
    private String kdgrpTxt;

    @ApiModelProperty(value = "匹配维度")
    private String matchDimension;

    @ApiModelProperty(value = "匹配维度描述")
    @Excel(name = "匹配维度", cellType = Excel.ColumnType.STRING, prompt = "匹配维度")
    @TableField(exist = false)
    private String matchDimensionTxt;

}