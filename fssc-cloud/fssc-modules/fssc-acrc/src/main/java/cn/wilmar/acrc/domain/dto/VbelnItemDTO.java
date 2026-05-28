package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * SAP 返回错扣暂扣款清账结果行项目 DTO
 *
 * <p>凭证类型（vbelnType）说明：
 * <ul>
 *   <li>C - 创建凭证</li>
 *   <li>R - 冲销凭证</li>
 *   <li>B - DZ11记账凭证</li>
 *   <li>D - DZ11冲销预提凭证</li>
 * </ul>
 *
 * <p>消息类型（TYPE）说明：
 * <ul>
 *   <li>S - 成功</li>
 *   <li>E - 错误</li>
 *   <li>W - 警告</li>
 *   <li>I - 信息</li>
 *   <li>A - 中断</li>
 * </ul>
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "VbelnItemDTO", description = "SAP返回错扣暂扣款清账结果行项目")
@Data
public class VbelnItemDTO {

    @ApiModelProperty("业务单据号（流程单号）")
    @NotBlank(message = "业务单据号不能为空")
    private String businessId;

    @ApiModelProperty("行项目号")
    private BigDecimal itemNum;

    @ApiModelProperty("SAP凭证号")
    private String vbeln;

    @ApiModelProperty("SAP凭证消息")
    private String vbelnMsg;

    @ApiModelProperty("行号")
    private String index;

    @ApiModelProperty("凭证类型：创建凭证C  冲销凭证R  记账凭证B  冲销预提凭证D")
    private String vbelnType;

    @ApiModelProperty("消息类型：S 成功，E 错误，W 警告，I 信息，A 中断")
    private String type;
}
