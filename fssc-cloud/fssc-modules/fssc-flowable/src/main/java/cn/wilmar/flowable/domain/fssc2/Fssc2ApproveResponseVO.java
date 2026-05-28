package cn.wilmar.flowable.domain.fssc2;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.domain.fssc2
 * @ClassName: Fssc2ApproveResponseVO
 * @Description: 2.0移动审批结果VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-28 16:37
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-28 16:37
 * @Comments: 2.0移动审批结果VO
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "2.0移动审批结果", description = "2.0移动审批结果")
public class Fssc2ApproveResponseVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "审批结果")
    @JsonProperty(value = "Result")
    @Alias("Result")
    private boolean result;

    @ApiModelProperty(value = "审批结果消息")
    @JsonProperty(value = "Message")
    @Alias("Message")
    private String message;
}
