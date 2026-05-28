package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Description: 物料映射关系查询Vo
 * @Author: xinpu
 * @Date: 2024-01-17 16:28
 * @Version: v1.0
 **/
@ApiModel(value = "MrtlMapFilterVo", description = "物料映射关系查询Vo")
@Data
public class MrtlMapFilterVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织", required = true)
    @NotBlank(message = "{vkorg}{canNotEmpty}")
    private String vkorg;

    @ApiModelProperty(value = "事业部", required = true)
    @NotBlank(message = "{bu}{canNotEmpty}")
    private String bu;

    @ApiModelProperty(value = "客户编码", required = true)
    @NotBlank(message = "{kunnr}{canNotEmpty}")
    private String kunnr;

    @ApiModelProperty(value = "物料编码", required = true)
    @NotBlank(message = "{mrtl}{canNotEmpty}")
    private String mrtl;

    @ApiModelProperty(value = "数据状态")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private List<String> createTime;
}
