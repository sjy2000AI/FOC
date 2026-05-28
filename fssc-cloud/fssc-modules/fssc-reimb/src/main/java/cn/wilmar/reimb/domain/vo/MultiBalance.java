package cn.wilmar.reimb.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MultiBalance {
    private BigDecimal diffAmount;
    private String bukrs;
    private String bukrsTxt;
    private String bankAccount;
    private String bank;
    private BigDecimal balance;
    private BigDecimal transitAmount;
    private BigDecimal availableAmount;
    private BigDecimal paymentAmount;
    private String queryTime;
    private String IsOverDraft;
    private BigDecimal overDraftAmount;
    private BigDecimal paymentedAmount;

}
