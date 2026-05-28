package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: NotifyInvoiceDTO
 * @description: 检查批次号是否已开金税，如已开金税，则更新备注
 * @author: guofeng5
 * @createAt: 2024-04-29 15:58
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 15:58
 * @comments: 检查批次号是否已开金税，如已开金税，则更新备注
 * @version: V1.0
 */
@ApiModel(value = "检查批次号是否已开金税", description = "检查批次号是否已开金税，如已开金税，则更新备注")
@Data
public class NotifyInvoiceDTO implements Serializable {
    @ApiModelProperty(value = "单据号")
    private String businessId ;
    @ApiModelProperty(value = "对账批次号")
    private String batchNo ;
    @ApiModelProperty(value = "备注")
    private String remarks ;
}