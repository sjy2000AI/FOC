package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.AcrcFormConfirmationHead;
import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: ConfirmationFormVO
 * @Description: 询证函表单VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-08 16:24
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-08 16:24
 * @Comments: 询证函表单VO
 * @version: V1.0
 */
@ApiModel(value = "询证函表单", description = "询证函表单VO：包含公共表头、业务表头数据和行项目数据")
@Data
public class ConfirmationFormVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "公共表头数据", required = true)
    @Valid
    @NotNull(message = "{head}{canNotEmpty}")
    private CommCcpHead commHead;

    @ApiModelProperty(value = "业务员表头数据")
    private AcrcFormConfirmationHead head;

    @ApiModelProperty(value = "行项目数据", required = true)
    @Valid
    @NotEmpty(message = "{items}{canNotEmpty}")
    private List<AcrcFormConfirmationItem> items;
}
