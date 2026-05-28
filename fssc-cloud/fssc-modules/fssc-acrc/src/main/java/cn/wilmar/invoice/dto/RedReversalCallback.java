package cn.wilmar.invoice.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 发票回调响应参数
 */
@Data
public class RedReversalCallback implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     * 1-成功, -1-失败
     */
    @NotBlank(message = "状态码不能为空")
    private String code;

    /**
     * 消息
     */
    @NotBlank(message = "消息不能为空")
    private String message;

    /**
     * 发票号码
     */
    @NotBlank(message = "发票号码不能为空")
    private String invoiceNo;

    /**
     * 发票代码
     */
    private String invoiceCode;
}
