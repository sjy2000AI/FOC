package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.Page;
import cn.wilmar.invoice.dto.base.Sort;
import cn.wilmar.invoice.dto.base.WhereCondition;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 销项统一规则查询请求参数
 */
@Data
public class InvoiceRuleQueryReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 条件集合（必填，可为空集合）
     */
    private List<WhereCondition> conditions;

    /**
     * 分页参数（选填）
     */
    private Page page;

    /**
     * 排序参数（选填，可为空集合）
     */
    private List<Sort> sorts;
}