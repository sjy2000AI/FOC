package cn.wilmar.acrc.domain;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 询证对接人配置表
 * @TableName cfg_confirmation_contact
 */
@TableName(value ="cfg_confirmation_contact")
@ApiModel(value = "询证函对接人配置信息", description = "询证函对接人配置信息")
@Data
public class CfgConfirmationContact implements Serializable {
    /**
     * id
     */
    @ApiModelProperty(value = "id", notes = "id")
    @ExcelIgnore
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码", notes = "公司代码")
    @Excel(name = "公司代码")
    private String bukrs;

    /**
     * 公司代码描述
     */
    @ApiModelProperty(value = "公司代码描述", notes = "公司代码描述")
    @Excel(name = "公司代码描述")
    @TableField(exist = false)
    private String bukrsTxt;

    /**
     * 对接人员工编号
     */
    @ApiModelProperty(value = "对接人员工编号", notes = "对接人员工编号（域账号）")
    @Excel(name = "对接人员工编号")
    private String empId;

    /**
     * 对接人名称
     */
    @ApiModelProperty(value = "对接人名称", notes = "对接人名称")
    @Excel(name = "对接人名称")
    private String empName;

    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话", notes = "联系电话")
    @Excel(name = "联系电话")
    private String phoneNum;

    /**
     * 地址
     */
    @ApiModelProperty(value = "地址", notes = "地址")
    @Excel(name = "地址")
    private String contactsAddress;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人", notes = "创建人")
    @Excel(name = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", notes = "创建时间")
    @Excel(name = "创建时间")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人", notes = "更新人")
    @Excel(name = "更新人")
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间", notes = "更新时间")
    @Excel(name = "更新时间")
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    @ExcelIgnore
    private static final long serialVersionUID = 1L;
}