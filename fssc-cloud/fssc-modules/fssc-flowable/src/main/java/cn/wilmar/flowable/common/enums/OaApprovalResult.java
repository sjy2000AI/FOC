package cn.wilmar.flowable.common.enums;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: OA的审批结果
 * @date 2024/4/16 14:16
 */
public enum OaApprovalResult {
    FINISH("Finish", "审批完，已归档"),
    APPROVE("Approve", "审批通过，但是流程未归档"),
    CANCEL("Cancel", "审批驳回，流程回到发起节点"),
    REJECT("Reject", "审批作废，流程直接作废");

    private final String code;
    private final String message;

    OaApprovalResult(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
