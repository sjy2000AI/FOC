package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 销项统一规则启用/停用变更请求参数
 */
@Data
public class InvoiceRuleStatusChangeReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 统一规则ID集合
     */
    private List<String> ids;

    /**
     * 目标状态，1-启用，0-停用
     */
    private Integer status;
}