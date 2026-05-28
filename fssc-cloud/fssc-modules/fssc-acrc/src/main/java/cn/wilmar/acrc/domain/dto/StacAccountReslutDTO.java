package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.StacFormPayDetail;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacAccountReslutDTO
 * @description: 返回清账失败单据明细信息
 * @author: guofeng5
 * @createAt: 2024-02-23 14:38
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-23 14:38
 * @comments: 返回清账失败单据明细信息
 * @version: V1.0
 */
@ApiModel(value = "StacAccountReslutDTO",description = "清账失败单据明细信息")
@Data
public class StacAccountReslutDTO {
    @ApiModelProperty(value = "记账日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date budat;
    @ApiModelProperty(value = "清账成功数据")
    private List<StacFormPayDetail> successList;
    @ApiModelProperty(value = "清账失败数据")
    private List<StacFormPayDetail> errList;
}