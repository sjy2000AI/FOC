package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Description: 已开金税查询条件
 * @Author: xinpu
 * @Date: 2025-11-28 6:03
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "IssuedGoldenTaxQueryDto", description = "已开金税查询条件")
public class IssuedGoldenTaxQueryDto {
    @ApiModelProperty("厂商编码")
    private String csCode;

    @ApiModelProperty("厂商编码描述")
    private String csText;

    @ApiModelProperty("物料产线描述")
    private String mrtlLineTxt;

    @ApiModelProperty("系统发票出具日期，格式：yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date sysInvoiceDateFrom;

    @ApiModelProperty("系统发票出具日期，格式：yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date sysInvoiceDateTo;

    @ApiModelProperty("物料号")
    private String mrtl;

    @ApiModelProperty("物料描述")
    private String mrtlTxt;
}