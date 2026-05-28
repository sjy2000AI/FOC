package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: BillDiscountMergeRuleDTO
 * @Description: 票折汇总规则信息
 * @Author: yangmingrui
 * @CreateAt: 2025-03-15 22:06
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-15 22:06
 * @Comments: 票折汇总规则信息
 * @version: V1.0
 */
@Data
@ApiModel("票折汇总规则信息DTO")
public class BillDiscountMergeRuleDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    @ApiModelProperty(value = "销售组织描述")
    private String vkorgTxt;
    @ApiModelProperty(value = "事业部")
    private String bu;
    @ApiModelProperty(value = "事业部描述")
    private String buTxt;
    @ApiModelProperty(value = "集团")
    private String konzs;
    @ApiModelProperty(value = "系统")
    private String kdgrp;
    @ApiModelProperty(value = "系统描述")
    private String ktext;
    @ApiModelProperty(value = "客户")
    private String kunnr;
    @ApiModelProperty(value = "客户名称")
    private String kutxt;
    @ApiModelProperty(value = "数据表单类型")
    private String formType;
    @ApiModelProperty(value = "数据表单类型描述")
    private String formTypeTxt;
    @ApiModelProperty(value = "单据类型")
    private String docTypeTxt;
    @ApiModelProperty(value = "是否汇总")
    private String isSum;
    @ApiModelProperty(value = "汇总规则")
    private String sumRule;
    @ApiModelProperty(value = "汇总规则描述")
    private String sumRuleTxt;
    @ApiModelProperty(value = "删除标记")
    private String delFlag;
    @ApiModelProperty(value = "创建时间")
    private java.sql.Timestamp createAt;
    @ApiModelProperty(value = "创建人")
    private String createBy;
    @ApiModelProperty(value = "创建人名称")
    private String createByTxt;
    @ApiModelProperty(value = "修改时间")
    private java.sql.Timestamp lastModifyAt;
    @ApiModelProperty(value = "修改人")
    private String lastModifyBy;
    @ApiModelProperty(value = "修改人名称")
    private String lastModifyByTxt;
    @ApiModelProperty(value = "seqNo")
    private String seqNo;
}
