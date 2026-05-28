package cn.wilmar.flowable.domain.oa;

import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;

@NoArgsConstructor
@ApiModel(value = "OA通用广播接口回传")
@Data
public class OABroadcastRequest {

    @Serial
    private static final long serialVersionUID = 2229692580227399379L;

    @ApiModelProperty("OA广播的目标系统")
    private String target;

    @ApiModelProperty("OA广播的serviceName")
    private String serviceName;

    private FlowTaskResult body;

}
