package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: MergeRvInfoDTO
 * @description: 用于款项合并操作
 * @author: guofeng5
 * @createAt: 2024-02-03 16:44
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-03 16:44
 * @comments: 封装款项合并功能DTO
 * @version: V1.0
 */
@ApiModel(value = "MergeRvInfoDTO",description = "用于款项合并操作")
@Data
public class MergeRvInfoDTO implements Serializable {
    @ApiModelProperty(value = "单据号",notes = "单据号")
    @NotBlank(message = "{businessid}{canNotEmpty}")
    private String businessId ;
    @ApiModelProperty(value = "RV单信息")
    private List<Long> rvIdList;

    @ApiModelProperty(value = "合并RV单单号清单")
    @NotEmpty(message = "{mergeRvInfo}{canNotEmpty}")
    private List<String> rvList;
}