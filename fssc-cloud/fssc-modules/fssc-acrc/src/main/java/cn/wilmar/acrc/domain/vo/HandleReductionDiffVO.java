package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: HandleReductionDiffVO
 * @Description: 处理扣费差异审批数据VO
 * @Author: yangmingrui
 * @CreateAt: 2025-07-22 14:05
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-07-22 14:05
 * @Comments: 处理扣费差异审批数据VO
 * @version: V1.0
 */
@ApiModel(value = "HandleReductionDiffVO", description = "处理扣费差异审批数据实体类")
@Data
public class HandleReductionDiffVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "需要触发扣费差异审批的行项目数据", required = true)
    @NotEmpty(message = "{items}{canNotEmpty}")
    private List<DiffFormBillItem> itemData;
}
