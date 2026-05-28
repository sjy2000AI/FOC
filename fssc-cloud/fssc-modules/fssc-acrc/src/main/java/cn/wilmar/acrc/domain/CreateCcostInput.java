package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: CreateCcostInput
 * @Description: 合同条款冲销接口请求参数
 * @Author: yangmingrui
 * @CreateAt: 2025-08-20 19:51
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-20 19:51
 * @Comments: 合同条款冲销接口请求参数
 * @version: V1.0
 */
@Data
@ApiModel("合同条款冲销接口请求参数")
public class CreateCcostInput implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("合同条款冲销接口请求参数明细")
    @JsonProperty("IT_INPUT")
    @Alias("IT_INPUT")
    private List<CreateCcostInputDetail> details;
}
