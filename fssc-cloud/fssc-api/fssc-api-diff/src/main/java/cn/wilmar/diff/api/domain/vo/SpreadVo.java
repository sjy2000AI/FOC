package cn.wilmar.diff.api.domain.vo;

import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.diff.api.domain.DiffFormBatchHead;
import cn.wilmar.diff.api.domain.DiffFormSpreadBatch;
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
 * @Description: 价差Vo
 * @Author: xinpu
 * @Date: 2024-01-22 19:34
 * @Version: v1.0
 **/
@ApiModel(value = "无法匹配单据Vo", description = "包含表头数据和未理货数据")
@Data
public class SpreadVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value= "表头数据", required = true)
    @Valid
    @NotNull(message = "{head}{canNotEmpty}")
    private CommCcpHead head;

    @ApiModelProperty(value= "业务对账表头数据", required = true)
    @Valid
    @NotNull(message = "{formBatchHead}{canNotEmpty}")
    private DiffFormBatchHead formBatchHead;

    @ApiModelProperty(value= "对账平台-行项目流程信息", required = true)
    @Valid
    @NotNull(message = "{itemProcesslist}{canNotEmpty}")
    private List<AcrcFormItemProcess> itemProcesslist;

    @ApiModelProperty(value= "行项目数据", required = true)
    @Valid
    @NotEmpty(message = "{items}{canNotEmpty}")
    private List<DiffFormSpreadBatch> items;
}