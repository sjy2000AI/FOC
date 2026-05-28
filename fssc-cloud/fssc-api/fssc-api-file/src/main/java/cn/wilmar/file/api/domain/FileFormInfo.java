package cn.wilmar.file.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.io.Serial;
import java.io.Serializable;

/**
 * @TableName file_form_info
 */
@ApiModel(value = "业务单据附件表")
@TableName(value = "file_form_info")
@Data
public class FileFormInfo extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 3008323549723779358L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务单号
     */
    @ApiModelProperty(value = "业务单号")
    private String businessId;

    /**
     * 附件URL
     */
    @ApiModelProperty(value = "附件的URL")
    private String fileUrl;

    /**
     * 文件名称
     */
    @ApiModelProperty(value = "附件名称")
    private String fileName;

    /**
     * 文件大小
     */
    @ApiModelProperty(value = "附件大小")
    private Long fileSize;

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
     * 业务定义的附件类型
     */
    @ApiModelProperty(value = "标识前端表单附件所属的栏位")
    private String fileBussType;

    /**
     * 附件分类(eg:合同,发票)
     */
    @ApiModelProperty(value = "附件分类(eg:合同,发票)")
    @Size(max = 20, message = "附件分类ID不能超过20位")
    private String fileGroup;

    /**
     * 标识是哪个节点上传的附件(0申请人;1共享中心)
     */
    @ApiModelProperty(value = "标识是哪个节点上传的附件(0申请人;1共享中心)")
    private String fileUploadFlag;

    /**
     * 操作的IP地址
     */
    @ApiModelProperty(value = "操作的IP地址")
    private String ipAddress;

    /**
     * 删除标记0-正常;1-删除
     */
    @ApiModelProperty(value = "删除标记")
    private Integer delFlag;

}
