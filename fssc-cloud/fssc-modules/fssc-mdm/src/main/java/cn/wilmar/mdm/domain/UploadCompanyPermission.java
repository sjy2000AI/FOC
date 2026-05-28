package cn.wilmar.mdm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 利润目标达成上传-用户公司代码权限
 *
 * @TableName upload_company_permission
 */
@ApiModel(value = "上传公司代码权限")
@TableName(value = "upload_company_permission")
@Data
public class UploadCompanyPermission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("用户名（域账号），与权限增删查及上传校验一致")
    private String userId;

    @ApiModelProperty("公司代码（该用户可上传的公司）")
    private String companyCode;

    @ApiModelProperty("备注，如未上线企业")
    private String remark;

    @ApiModelProperty("创建者")
    private String createBy;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新者")
    private String updateBy;

    @ApiModelProperty("更新时间")
    private Date updateTime;
}
