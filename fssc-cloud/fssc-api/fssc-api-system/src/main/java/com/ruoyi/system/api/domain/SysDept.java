package com.ruoyi.system.api.domain;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门表 sys_dept
 *
 * @author ruoyi
 */
@ApiModel(value = "HR组织信息")
@Data
public class SysDept extends BaseEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
    private Long id;
    /**
     * 部门ID
     */
    @ApiModelProperty(value = "部门ID")
    private String deptId;

    /**
     * 父部门ID
     */
    @ApiModelProperty(value = "父部门ID")
    private String parentId;

    /**
     * 祖级列表
     */
    @ApiModelProperty(value = "祖级列表", hidden = true)
    private String ancestors;

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    @NotBlank(message = "部门名称不能为空")
    @Size(min = 0, max = 30, message = "部门名称长度不能超过40个字符")
    private String deptName;
    /**
     * 部门简称
     */
    @ApiModelProperty(value = "部门简称")
    private String deptShortName;
    /**
     * 组织层级
     */
    @ApiModelProperty(value = "组织层级")
    private String deptLevel;
    /**
     * 组织层级描述
     */
    @ApiModelProperty(value = "组织层级描述")
    private String deptLevelTxt;

    /**
     * 显示顺序
     */
    @ApiModelProperty(value = "显示顺序")
    private Integer orderNum;

    /**
     * 负责人HR工号
     */
    @ApiModelProperty(value = "负责人HR工号")
    private String leader;

    /**
     * 负责人姓名
     */
    @ApiModelProperty(value = "负责人姓名")
    private String leaderName;
    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话")
    @Size(min = 0, max = 11, message = "联系电话长度不能超过11个字符")
    private String phone;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    private String email;

    /**
     * 部门状态:0正常,1停用
     */
    @ApiModelProperty(value = "部门状态:0正常,1停用")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @ApiModelProperty(value = "删除标志（0代表存在 2代表删除）")
    private String delFlag;

    /**
     * 数据来源 HR or FSSC自建
     */
    @ApiModelProperty(value = "数据来源 HR or FSSC自建")
    private String datasource;
    /**
     * 父部门名称
     */
    @ApiModelProperty(value = "父部门名称")
    private String parentName;

    /**
     * 是否有子部门
     */
    @ApiModelProperty(value = "是否有子部门(0-否；1-是)")
    private String hasChildren;
    /**
     * 子部门
     */
    private List<SysDept> children = new ArrayList<>();


    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("deptId", getDeptId())
                .append("parentId", getParentId())
                .append("ancestors", getAncestors())
                .append("deptName", getDeptName())
                .append("orderNum", getOrderNum())
                .append("leader", getLeader())
                .append("phone", getPhone())
                .append("email", getEmail())
                .append("status", getStatus())
                .append("delFlag", getDelFlag())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .toString();
    }
}
