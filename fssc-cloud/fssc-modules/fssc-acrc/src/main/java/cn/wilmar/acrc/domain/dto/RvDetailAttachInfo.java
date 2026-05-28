package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: RvDetailAttachInfo
 * @description: 用于更新RV单附件信息
 * @author: guofeng5
 * @createAt: 2024-02-23 9:24
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-23 9:24
 * @comments: 用于更新RV单附件信息
 * @version: V1.0
 */
@ApiModel(value = "RvDetailAttachInfo",description = "用于更新RV单附件信息")
@Data
public class RvDetailAttachInfo implements Serializable {
    @ApiModelProperty(value = "附件编号，上传附件时，包含附件编号，删除附件时，附件编号为空")
    @Length(max = 30, message = "{attachmentId}{Length30}")
    private String attachmentId;

    @ApiModelProperty(value = "附件数量，上传附件时，包含附件数量，删除附件时，附件数量为空，或为0")
    private Integer attachmentNum;

    @ApiModelProperty(value = "RV单信息")
    @NotEmpty(message = "{formRvData}{canNotEmpty}")
    private List<Long> rvIdList;
}