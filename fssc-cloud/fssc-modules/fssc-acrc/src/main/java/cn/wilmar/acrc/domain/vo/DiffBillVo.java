package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 票折Vo
 * @Author: xinpu
 * @Date: 2024-12-11 8:31
 * @Version: v1.0
 **/
@Data
public class DiffBillVo implements Serializable {
    @ApiModelProperty(value = "表头数据", required = true)
    @Valid
    @NotNull(message = "{head}{canNotEmpty}")
    private CommCcpHead head;

    @ApiModelProperty(value = "业务对账表头数据", required = true)
    @Valid
    @NotNull(message = "{formBatchHead}{canNotEmpty}")
    private DiffFormBatchHead formBatchHead;

    @ApiModelProperty(value = "对账平台-行项目流程信息", required = true)
    @Valid
    @NotNull(message = "{itemProcesslist}{canNotEmpty}")
    private List<AcrcFormItemProcess> itemProcesslist;

    @ApiModelProperty(value = "行项目数据", required = true)
    @Valid
    @NotEmpty(message = "{items}{canNotEmpty}")
    private List<DiffFormBillItem> items;
}