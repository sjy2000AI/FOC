package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * HR员工信息表
 *
 * @author zhanliangliang
 * @TableName sys_hr_user
 */
@ApiModel(value = "HR员工信息表",description = "")
@TableName(value ="sys_hr_user")
@Data
public class SysHrUser extends BaseEntity implements Serializable {


    @Serial
    private static final long serialVersionUID = 3546763078029005098L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * HR员工号
     */
    @ApiModelProperty(name = "HR员工号")
    @NotBlank(message = "HR员工工号不能为空!")
    private String userId;

    /**
     * 员工姓名
     */
    @ApiModelProperty(name = "员工姓名")
    private String userName;

    /**
     * HR部门编号
     */
    @ApiModelProperty(name = "HR部门编号")
    private String deptId;

    /**
     * 部门名称
     */
    @ApiModelProperty(name = "部门名称")
    private String deptName;

    /**
     * 直接上级
     */
    @ApiModelProperty(name = "直接上级")
    private String leaderLine;

    /**
     * 职级编码
     */
    @ApiModelProperty(name = "职级编码")
    private String stationGrades;

    /**
     * 职级描述
     */
    @ApiModelProperty(name = "职级描述")
    private String stationGradesTxt;

    /**
     * 性别
     */
    @ApiModelProperty(name = "性别")
    private String sex;

    /**
     * 电话
     */
    @ApiModelProperty(name = "电话")
    private String phone;

    /**
     * 邮箱
     */
    @ApiModelProperty(name = "邮箱")
    private String email;

    /**
     * 身份证号
     */
    @ApiModelProperty(name = "身份证号")
    private String identityCode;

    /**
     * 岗位
     */
    @ApiModelProperty(name = "岗位")
    private String mainJob;

    /**
     * 岗位描述
     */
    @ApiModelProperty(name = "岗位描述")
    private String mainJobTxt;

    /**
     * 岗位级别
     */
    @ApiModelProperty(name = "岗位级别")
    private String jobGrades;

    /**
     * 岗位级别描述
     */
    @ApiModelProperty(name = "岗位级别描述")
    private String jobGradesTxt;

    /**
     * 人事状态- 是否离职;1-是-0否
     */
    @ApiModelProperty(name = "是否离职",notes = "1-是-0否")
    private Integer hrStatus;

    /**
     * 公司代码
     */
    @ApiModelProperty(name = "公司代码")
    private String bukrs;

    /**
     * 公司名称
     */
    @ApiModelProperty(name = "公司名称")
    private String bukrsTxt;

    /**
     * 成本中心
     */
    @ApiModelProperty(name = "成本中心")
    private String costCenter;

    /**
     * 成本中心描述
     */
    @ApiModelProperty(name = "成本中心描述")
    private String costCenterTxt;

    /**
     * 员工层级
     */
    @ApiModelProperty(name = "员工层级")
    private String empLevel;

    /**
     * 员工层级描述
     */
    @ApiModelProperty(name = "员工层级描述")
    private String empLevelTxt;

    /**
     * 数据来源;HR-来源SAP；FSSC-EPM自建用户
     */
    @ApiModelProperty(name = "数据来源",notes = "HR-来源SAP；FSSC-EPM自建用户")
    private String datasource;

    /**
     * 是否删除;1-是-0否
     */
    @ApiModelProperty(name = "是否删除",notes = "1-是-0否")
    private Integer isDeleted;


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", userId=").append(userId);
        sb.append(", userName=").append(userName);
        sb.append(", deptId=").append(deptId);
        sb.append(", deptName=").append(deptName);
        sb.append(", leaderLine=").append(leaderLine);
        sb.append(", stationGrades=").append(stationGrades);
        sb.append(", stationGradesTxt=").append(stationGradesTxt);
        sb.append(", sex=").append(sex);
        sb.append(", phone=").append(phone);
        sb.append(", email=").append(email);
        sb.append(", identityCode=").append(identityCode);
        sb.append(", mainJob=").append(mainJob);
        sb.append(", mainJobTxt=").append(mainJobTxt);
        sb.append(", jobGrades=").append(jobGrades);
        sb.append(", jobGradesTxt=").append(jobGradesTxt);
        sb.append(", hrStatus=").append(hrStatus);
        sb.append(", bukrs=").append(bukrs);
        sb.append(", bukrsTxt=").append(bukrsTxt);
        sb.append(", costCenter=").append(costCenter);
        sb.append(", costCenterTxt=").append(costCenterTxt);
        sb.append(", empLevel=").append(empLevel);
        sb.append(", empLevelTxt=").append(empLevelTxt);
        sb.append(", datasource=").append(datasource);
        sb.append(", isDeleted=").append(isDeleted);
        sb.append("]");
        return sb.toString();
    }
}
