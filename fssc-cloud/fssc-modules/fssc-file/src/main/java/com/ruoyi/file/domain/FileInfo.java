package com.ruoyi.file.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 文件上传后返回的文件详细信息
 * @date 2024/1/9 10:17
 */
@Data
public class FileInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = -4393976279430431329L;

    /**
     * 文件ID
     */
    @ApiModelProperty(value = "文件ID")
    private String fileId;
    /**
     * 文件名
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;
    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件Url", notes = "存放的是经过fssc-file服务包装后的URL")
    private String fileUrl;
    /**
     * s3上的file key
     */
    @ApiModelProperty(value = "s3上的file key")
    private String fileKey;
    /**
     * 文件大小
     */
    @ApiModelProperty(value = "文件大小")
    private Long fileSize;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 上传失败的错误信息
     */
    @ApiModelProperty(value = "上传失败的错误信息")
    private String errorMsg;
}
