package com.ruoyi.system.api.domain;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.utils.poi.SuccessFailConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 接口日志表
 *
 * @TableName sys_interface_log
 */
@TableName(value = "sys_interface_log")
@Data
public class SysInterfaceLog implements Serializable {
    @ApiModelProperty(value = "自增ID")
    @TableId(type = IdType.AUTO)
    @ExcelIgnore
    private Long id;

    @ApiModelProperty(value = "接口名称")
    @ExcelProperty(value = "接口名称")
    private String interfaceName;

    @ApiModelProperty(value = "接口描述")
    @Excel(name = "接口描述")
    private String interfaceDesc;

    @ApiModelProperty(value = "接口分类")
    @ExcelProperty(value = "接口分类")
    private String interfaceType;

    @ApiModelProperty(value = "muletrans_id")
    @ExcelProperty(value = "传输编号")
    private String transId;

    @ApiModelProperty(value = "目标系统")
    @ExcelProperty(value = "目标系统")
    private String targetSysId;

    @ApiModelProperty(value = "源系统")
    @ExcelProperty(value = "源系统")
    private String sourceSysId;

    @ApiModelProperty(value = "接口地址")
    @ExcelProperty(value = "接口地址")
    private String url;

    @ApiModelProperty(value = "请求类型")
    @ExcelProperty(value = "请求类型")
    private String requestMethod;

    @ApiModelProperty(value = "请求参数")
    @ExcelProperty(value = "请求参数")
    private String requestBody;

    @ApiModelProperty(value = "返回参数")
    @ExcelProperty(value = "返回参数")
    private String responseResult;

    @ApiModelProperty(value = "接口方向")
    @ExcelProperty(value = "接口方向")
    private int direction;

    @ApiModelProperty(value = "执行结果(0:成功;1:失败)")
    @ExcelProperty(value = "执行结果", converter = SuccessFailConverter.class)
    private Integer status;

    @ApiModelProperty(value = "错误消息")
    @ExcelProperty(value = "错误消息")
    private String errorMsg;

    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(25)
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "接口耗时")
    @ExcelProperty(value = "接口耗时(毫秒)")
    private Long costTime;

    @ApiModelProperty(value = "请求header")
    @ExcelProperty(value = "请求header")
    private String requestHeader;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
