package cn.wilmar.acrc.domain.vo;

import cn.wilmar.file.api.domain.FileFormInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通知对账流程对账数据上传VO
 * @date 2025/4/10 13:35
 */
@ApiModel(value = "通知对账流程对账数据上传VO")
@Data
public class AcctDataImportVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "上传的excel文件对应的key")
    @NotBlank(message = "上传的excel文件对应的key不能为空")
    private String acctDataKey;

    @ApiModelProperty(value = "销售组织")
    @NotBlank(message = "销售组织不能为空")
    private String salesOrg;

    @ApiModelProperty(value = "事业部")
    @NotBlank(message = "事业部不能为空")
    private String bu;

    @ApiModelProperty(value = "客户")
    @NotBlank(message = "客户不能为空")
    private String customer;

    private FileFormInfo fileFormInfo;
}
