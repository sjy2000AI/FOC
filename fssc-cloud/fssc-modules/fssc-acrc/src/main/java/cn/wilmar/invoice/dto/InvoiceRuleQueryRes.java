package cn.wilmar.invoice.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 销项统一规则查询响应参数
 */
@Data
public class InvoiceRuleQueryRes implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则列表
     */
    private List<InvoiceRuleItemRes> data;

    /**
     * 总记录数
     */
    private Integer total;

    /**
     * 页大小
     */
    private Integer pageSize;

    /**
     * 当前页码
     */
    private Integer pageNo;
}