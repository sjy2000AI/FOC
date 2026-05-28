package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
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
 * @Package: cn.wilmar.diff.domain.vo
 * @ClassName: InventoryFormVO
 * @Description: 盘盈亏流程VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-19 16:18
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-19 16:18
 * @Comments: 盘盈亏流程VO
 * @version: V1.0
 */
@ApiModel(value = "InventoryFormVO", description = "盘盈亏流程表单VO：包含表头数据和行项目数据")
@Data
public class InventoryFormVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Alias("businessHead")
    @ApiModelProperty(value = "表头数据", required = true)
    @Valid
    @NotNull(message = "{head}{canNotEmpty}")
    private CommCcpHead head;

    @ApiModelProperty(value = "行项目数据", required = true)
    @Valid
    @NotEmpty(message = "{items}{canNotEmpty}")
    private List<DiffFormInventoryItem> items;

    private List<AcrcFormItemProcess> itemProcList;
}
