package cn.wilmar.flowable.domain.fssc2;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.domain.fssc2
 * @ClassName: Fssc2RoleEmplVO
 * @Description: 2.0加签人员信息
 * @Author: yangmingrui
 * @CreateAt: 2025-04-27 20:50
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-27 20:50
 * @Comments: 2.0加签人员信息
 * @version: V1.0
 */
@Data
@ApiModel(value = "2.0加签人员信息", description = "2.0加签人员信息")
public class Fssc2RoleEmplVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "角色ID")
    private String roleId;

    @ApiModelProperty(value = "角色名称")
    private String roleName;

    @ApiModelProperty(value = "key")
    private String key;

    @ApiModelProperty(value = "员工工号")
    private String emplId;

    @ApiModelProperty(value = "员工姓名")
    private String emplName;

    @ApiModelProperty(value = "keyValue")
    private String keyValue;

    @ApiModelProperty(value = "创建人")
    private String createteBy;

    @ApiModelProperty(value = "创建人姓名")
    private String createName;

    @ApiModelProperty(value = "创建时间")
    private Date createDate;

    @ApiModelProperty(value = "员工备注")
    private String emplComment;

    @ApiModelProperty(value = "部门代码")
    private String deptId;

    @ApiModelProperty(value = "部门名称")
    private String deptName;

    @ApiModelProperty(value = "任务类型")
    private String taskType;

    @ApiModelProperty(value = "公司代码")
    private String companyCode;

    @ApiModelProperty(value = "公司名称")
    private String companyTxt;

    @ApiModelProperty(value = "审批规则")
    private String ruleCountersign;

}
