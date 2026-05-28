package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @Description: 智能对账系统配置基础信息
 * @Author: guofeng5
 * @CreateAt: 2023-12-27 17:18
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-27 17:18
 * @Comments: 智能对账系统配置基础信息，用于查询参照数据返回
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AcrcFormRuleBasisDTO", description = "智能对账系统配置基础信息，用于查询参照数据返回")
public class AcrcFormRuleBasisDTO {

    @ApiModelProperty(value = "业务单号", notes = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "销售组织代码")
    private String salesOrg;

    @ApiModelProperty(value = "事业部代码")
    private String bu;

    @ApiModelProperty(value = "事业部名称")
    private String buTxt;

    @ApiModelProperty(value = "客户代码", dataType = "String")
    private String customer;

    @ApiModelProperty(value = "客户名称", dataType = "String")
    private String customerTxt;

    @ApiModelProperty(value = "集团")
    private String grpDesc;

    @ApiModelProperty(value = "系统代码")
    private String sysCode;

    @ApiModelProperty(value = "系统名称")
    private String sysTxt;

    @ApiModelProperty(value = "审批完成日期")
    private Date completedAt;

    @ApiModelProperty(value = "排序值")
    private int tempSortValue;
}