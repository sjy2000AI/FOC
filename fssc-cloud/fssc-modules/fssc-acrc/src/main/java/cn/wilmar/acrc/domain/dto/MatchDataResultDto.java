package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 处理无法匹配流程结果类
 * @Author: xinpu
 * @Date: 2024-04-23 20:06
 * @Version: v1.0
 **/
@Data
public class MatchDataResultDto {
    @ApiModelProperty(value = "处理结果码：0-成功，1-失败，2-警告，3-需进一步确认")
    private int errorCode;
    @ApiModelProperty(value = "处理结果消息")
    private String errorMsg;
    @ApiModelProperty(value = "客户结算数量合计")
    private BigDecimal sumMarketAmt;
    @ApiModelProperty(value = "差异数量合计")
    private BigDecimal sumDiffAmt;
    @ApiModelProperty(value = "新分组号")
    private int newGroupNo;
    @ApiModelProperty(value = "单据号")
    private String businessId;
    @ApiModelProperty(value = "我司数据是否同一提单单位")
    private boolean sameBolUnit;
    @ApiModelProperty(value = "是否通过原数据匹配数量")
    private boolean mtchByOrigin;
    @ApiModelProperty(value = "当前步骤是否完成")
    private boolean curStepFinished;

}