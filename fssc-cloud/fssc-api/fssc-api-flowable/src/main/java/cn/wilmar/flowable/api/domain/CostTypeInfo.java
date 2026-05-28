package cn.wilmar.flowable.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 表单公共字段-营销费用投入大小类
 * @date 2024/4/14 9:29
 */
@ApiModel(value = "营销费用投入类型信息")
@Data
public class CostTypeInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 2380581973917421510L;

    /**
     * 费用投入大类
     */
    @ApiModelProperty(value = "费用投入大类")
    private String costType;
    /**
     * 费用投入大类名称
     */
    @ApiModelProperty(value = "费用投入大类名称")
    private String costTypeTxt;
    /**
     * 费用投入中类
     */
    @ApiModelProperty(value = "费用投入中类")
    private String costMidType;
    /**
     * 费用投入中类名称
     */
    @ApiModelProperty(value = "费用投入中类名称")
    private String costMidTypeTxt;
    /**
     * 费用投入小类
     */
    @ApiModelProperty(value = "费用投入小类")
    private String costSubType;
    /**
     * 费用投入小类名称
     */
    @ApiModelProperty(value = "费用投入小类名称")
    private String costSubTypeTxt;
}
