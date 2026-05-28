package cn.wilmar.invoice.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 销项统一规则扩展属性
 */
@Data
public class InvoiceRuleAttributeRes implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 扩展字段英文名，例如 ext1/ext2
     */
    private String fieldName;

    /**
     * 枚举值
     */
    private String value;
}