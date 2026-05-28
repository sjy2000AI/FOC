package com.ruoyi.system.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Description: 接口日志查询条件类
 * @Author: xinpu
 * @Date: 2024-09-14 15:43
 * @Version: v1.0
 **/
@Data
public class InterfaceLogReportFilterVo {
    @ApiParam(name = "interfaceType", value = "接口类型")
    private String interfaceType;
    @ApiParam(name = "interfaceName", value = "接口名称")
    private String interfaceName;
    @ApiParam(name = "targetSys", value = "目标系统")
    private String targetSys;
    @ApiParam(name = "sourceSys", value = "源系统")
    private String sourceSys;
    @ApiParam(name = "transId", value = "传输ID")
    private String transId;
    @ApiParam(name = "status", value = "状态")
    private String status;
    @ApiParam(name = "direction", value = "接口方向")
    private Integer direction;
    @ApiParam(name = "requestBody", value = "接口body内容，支持模糊搜索")
    private String requestBody;
    @ApiModelProperty(value = "返回参数")
    private String responseResult;
    @ApiParam(name = "dateFrom", value = "日期从", required = true)
    @NotNull(message = "日期从不能为空")
    Date dateFrom;
    @ApiParam(name = "dateTo", value = "日期到", required = true)
    @NotNull(message = "日期到不能为空")
    Date dateTo;

}