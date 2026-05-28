package com.ruoyi.system.api.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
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

/**
 * 报表数据权限
 *
 * @TableName sys_rpt_auth
 */
@TableName(value = "sys_rpt_auth")
@Data
@ApiModel(value = "报表权限配置表")
public class SysRptAuth extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 域账号
     */
    @ApiModelProperty(value = "域账号")
    @ExcelProperty(value = "域账号")
    @ColumnWidth(20)
    private String userName;
    /**
     * 报表ID
     */
    @ApiModelProperty(value = "报表ID")
    @ExcelProperty(value = "报表ID")
    @ColumnWidth(15)
    private String reportId;
    /**
     * 报表权限公司代码
     */
    @ApiModelProperty(value = "报表权限公司代码")
    @ExcelProperty(value = "公司代码")
    @ColumnWidth(15)
    private String bukrs;
}