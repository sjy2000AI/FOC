package com.ruoyi.file.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;

/**
 * @TableName file_form_info
 */
@ApiModel(value = "业务单据附件查询条件")
@Data
public class FileFormInfoVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 46837035886305327L;

    /**
     * 业务单号
     */
    @ApiModelProperty(value = "业务单号")
    @NotEmpty(message = "业务单号不能为空！")
    private String businessId;


    /**
     * 文件类型
     */
    @ApiModelProperty(value = "附件类型")
    private String fileType;

    /**
     * 文件来源(SP/S3/OSS)
     */
    @ApiModelProperty(value = "文件来源(SP/S3/OSS)")
    private String fileSource;

    /**
     * S3/OSS会用到
     */
    @ApiModelProperty(value = "文件key(S3/OSS会用到)")
    private String fileKey;

    /**
     * 标识前端表单附件所属的栏位
     */
    @ApiModelProperty(value = "标识前端表单附件所属的栏位")
    private String fileBussType;

    /**
     * 附件分类(eg:合同,发票)
     */
    @ApiModelProperty(value = "附件分类(eg:合同,发票)")
    private String fileGroup;

    /**
     * 标识是哪个节点上传的附件(0申请人;1共享中心)
     */
    @ApiModelProperty(value = "标识是哪个节点上传的附件(0申请人;1共享中心)")
    private String fileUploadFlag;


}
