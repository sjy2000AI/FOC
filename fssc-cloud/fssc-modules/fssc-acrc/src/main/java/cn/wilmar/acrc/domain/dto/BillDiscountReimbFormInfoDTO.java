package cn.wilmar.acrc.domain.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 票折费用关联的报销单信息
 * @date 2025/8/22 14:40
 */
@Data
@Builder
public class BillDiscountReimbFormInfoDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 报销单单号
     */
    private String reimbBusinessId;
    /**
     * 报销单流程类型
     */
    private String reimbProcType;
    /**
     * 报销金额
     */
    private BigDecimal reimbAmount;
    /**
     * 报销单状态(-1:草稿；0:审批中；1:审批完成；2:退回；3:作废)
     */
    private String status;
}
