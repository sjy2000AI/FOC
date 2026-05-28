
package cn.wilmar.invoice.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * YL10020-4.0自动开具发票反馈响应类
 */
@Data
@ApiModel(description = "自动开具发票反馈响应")
public class InvoiceCallback {

    @ApiModelProperty(value = "原始业务单号", required = true, notes = "多个会用逗号拼接起来")
    private String salesBillNos;

    @ApiModelProperty(value = "预制发票数量", required = true)
    private String preInvoiceCount;

    @ApiModelProperty(value = "状态码", required = true, notes = "1-全部成功 2-部分成功 0-全部失败")
    private String code;

    @ApiModelProperty(value = "消息", required = true)
    private String msg;

    @ApiModelProperty(value = "开票结果状态", required = true, notes = "记录失败预制发票的开票结果状态。全部成功时为空")
    private List<StatusInfo> processlist;

    @ApiModelProperty(value = "业务单扩展字段", notes = "业务单扩展字段，最大长度1000")
    private String extJson;

    /**
     * 开票结果状态信息类
     */
    @ApiModel(description = "开票结果状态信息")
    @Data
    public static class StatusInfo {
        @ApiModelProperty("预制发票 ID")
        private String pid;

        @ApiModelProperty("错误码")
        private String errorCode;

        @ApiModelProperty("错误消息")
        private String errorMessage;
    }
}