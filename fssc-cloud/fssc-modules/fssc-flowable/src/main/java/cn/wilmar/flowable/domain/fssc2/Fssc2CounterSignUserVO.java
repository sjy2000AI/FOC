package cn.wilmar.flowable.domain.fssc2;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.domain.fssc2
 * @ClassName: Fssc2CounterSignUserVO
 * @Description: 2.0加签人信息
 * @Author: yangmingrui
 * @CreateAt: 2025-05-07 17:58
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-07 17:58
 * @Comments: 2.0加签人信息
 * @version: V1.0
 */
@Data
@ApiModel(value = "2.0移动端加签人员信息", description = "2.0移动端加签人员信息")
public class Fssc2CounterSignUserVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户名")
    @JsonProperty("UserName")
    @Alias("UserName")
    private String userName;

    @ApiModelProperty(value = "用户ID")
    @JsonProperty("UserId")
    @Alias("UserId")
    private String userId;

    @ApiModelProperty(value = "组织名称")
    @JsonProperty("DeptName")
    @Alias("DeptName")
    private String deptName;
}
