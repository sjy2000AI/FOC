package cn.wilmar.flowable.common.enums;

import com.ruoyi.common.core.utils.MessageUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * 流程消息通知类型
 *
 * @author zhouming
 * @date 2024年10月8日 20:42
 */
public enum NotificationType {
    CC("0", "抄送邮件"),
    REJECT_TO_APPL("1", "驳回至申请人邮件"),
    CC_TO_APPL("2",	"审批完成后抄送申请人"),
    CC_TO_APPR("3", "抄送审批人"),
    PAYMENT_DONE("4", "付款完成通知"),
    CHANGE_EXP_PAY_DATE("5", "修改期望付款日通知"),
    CHANGE_PAYMENT_MOTHOD("6", "修改付款方式提醒"),
    PAYMENT_FREEZE("7", "冻结提醒"),
    CANCEL_PAYMENT("8", "取消支付提醒"),
    PAYMENT_BACK_TO_APPLICANT("9", "退回申请人提醒"),
    CANCEL_PAYMENT_PART("10", "部分取消支付提醒"),
    REJECT_TO_OTHER("11", "驳回至其它系统通知"),
    ;
    private String state;
    private String name;

    public String getState() {
        return state;
    }

    public String getName() {
        return MessageUtil.getMessage(name);
    }

    private NotificationType(String state, String name) {
        this.state = state;
        this.name = name;
    }

}
