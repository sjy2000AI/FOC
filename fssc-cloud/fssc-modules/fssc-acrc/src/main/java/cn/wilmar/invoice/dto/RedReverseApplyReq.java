package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 红冲申请请求参数
 */
@Data
public class RedReverseApplyReq extends BaseReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 发票代码（12位）
     * 全电时不用填
     */
    private String invoiceCode;

    /**
     * 发票号码（20位）
     * 必填
     */
    @NotBlank(message = "发票号码不能为空")
    private String invoiceNo;

    /**
     * 系统来源（20位）
     */
    private String source;

    /**
     * 红冲原因（32位）
     * 税控普票时强校验必填，其他场景下可不填。
     * 枚举值：sales_return(销货退回), making_error(开票有误), taxable_service_end(应税服务终止), sales_allowance(发生销售折让)
     */
    private String reverseReason;

    /**
     * 红冲备注（50位）
     */
    private String remark;

    /**
     * 红字信息编号/红字确认单编号（16位）
     * 税控：专票不填时，会生成红字预制发票
     * 全电：有值时，自动红冲；没有值时，先申请红字确认单，再红冲
     */
    private String redLetterNumber;

    /**
     * 终端编号（30位）
     * 没有填时，系统将根据税号自动选择一个终端
     * 全电时为开票人
     */
    private String terminalNo;

    /**
     * 释放模式（2位）
     * 必填
     * 1: 释放预制发票
     * 3: 不释放预制发票或业务单
     */
    @NotBlank(message = "释放模式不能为空")
    private String releaseType;

    /**
     * 释放蓝票备注（200位）
     */
    private String blueRemark;

    /**
     * 发票类型（10位）
     * 以指定发票类型去红冲蓝票。注意：专票冲专票、普票冲普票。
     * 当前支持：数电可以冲税控。
     * 该值为空时，以平台的规则为准；该值不为空时，以传入的为主。
     * 平台的默认规则是税控冲税控。
     * 数电冲税控时，支持的类型为：qc、qs、sz、cz
     */
    private String invoiceType;
}
