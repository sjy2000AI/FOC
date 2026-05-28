package cn.wilmar.flowable.domain.oa;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * <p>OA工作流基本信息<p>
 *
 * @author zhoum
 * @date 2024年3月19日 17:28
 */
@Data
@Builder
@ApiModel("获取OA工作流--请求参数")
public class WorkflowBaseInfo {
    @ApiModelProperty("流程ID")
    private String workflowId;
    @ApiModelProperty("流程名称")
    private String workflowName;
    @ApiModelProperty("流程类型")
    private String workflowTypeId;
    @ApiModelProperty("流程类型描述")
    private String workflowTypeName;

}
