package cn.wilmar.acrc.api.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 开票要求及业务单返回 DTO
 *
 * @author Lingma
 * @date 2025/01/09
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceRequireDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 开票要求
     */
    private String require;

    /**
     * 开票平台业务单号
     */
    private String invoicePlatformBizOrder;

    /**
     * 开票流程参数
     */
    private String invoiceProcParam;

    /**
     * 客户业务订单类别
     */
    private String customerBizOrderCategory;
}
