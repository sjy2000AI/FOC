package cn.wilmar.work.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Data
public class CreditLog {
    // 退单原因编码
    private String approvalOpinionCode;

    // 退单原因描述
    private String approvalOpinion;

    // 退单原因大类
    private String approvalOpinionClass;

    // 退单原因小类
    private String approvalOpinionSubclass;

    // 退单分数
    private BigDecimal score;

    // 是否重走审批(扣分项中配置的)
    private String reAppr;

    // 扣分有效期
    private BigDecimal opinionScoreValid;

    // 是否重新计算有效期
    private String isAgainValid;

    // 创建人
    private String createBy;

    // 创建人名称
    private String createByTxt;

    // 创建时间
    private String createAt;

    public CreditLog() {
    }

    public CreditLog(String approvalOpinionCode, String approvalOpinion, String approvalOpinionClass, String approvalOpinionSubclass, BigDecimal score, String reAppr, BigDecimal opinionScoreValid, String isAgainValid, String createBy, String createByTxt, String createAt) {
        this.approvalOpinionCode = approvalOpinionCode;
        this.approvalOpinion = approvalOpinion;
        this.approvalOpinionClass = approvalOpinionClass;
        this.approvalOpinionSubclass = approvalOpinionSubclass;
        this.score = score;
        this.reAppr = reAppr;
        this.opinionScoreValid = opinionScoreValid;
        this.isAgainValid = isAgainValid;
        this.createBy = createBy;
        this.createByTxt = createByTxt;
        this.createAt = createAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CreditLog creditLog = (CreditLog) o;
        return Objects.equals(approvalOpinionCode, creditLog.approvalOpinionCode) && Objects.equals(approvalOpinionClass, creditLog.approvalOpinionClass) && Objects.equals(approvalOpinionSubclass, creditLog.approvalOpinionSubclass);
    }

    @Override
    public int hashCode() {
        return Objects.hash(approvalOpinionCode, approvalOpinionClass, approvalOpinionSubclass);
    }
}
