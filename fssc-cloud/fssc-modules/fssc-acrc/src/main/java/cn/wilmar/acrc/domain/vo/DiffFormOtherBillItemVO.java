package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 查询其他票折费用行项目的VO
 * @date 2025/8/23 15:59
 */
@Data
public class DiffFormOtherBillItemVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前票折流程业务单号
     */
    private String businessId;
    /**
     * 查询条件中的票折业务单号
     */
    private String otherBusinessId;
    /**
     * 销售组织
     */
    private String salesOrg;
    /**
     * 事业部
     */
    private String bu;
    /**
     * 客户
     */
    private String customer;
    /**
     * 账单扣费名称
     */
    private String expenseName;
    /**
     * 费用投入小类
     */
    private String costSubType;
    /**
     * 费用投入小类描述
     */
    private String costSubTypeTxt;
    /**
     * 扣费差异审批流程号
     */
    private String diffApproveBid;
}
