package com.ruoyi.common.core.constant;

import com.ruoyi.common.core.utils.MessageUtil;

/**
 * @author zhoum
 * @version 1.0
 * @description: 流程的常量类
 * @date 2024/3/25 15:52
 */
public class ProcessConstants {

    /**
     * 流程状态
     *
     * @author zhoum 2024年3月24日 16:52
     */
    public enum Status {
        IN_PROCESS("0", "进行中"),
        COMPLETED("1", "审批完成"),
        CANCELED("3", "作废"),
        APPL("5", "草稿状态"),
        UNKNOWN("-1", "未知状态");

        private String state;
        private String name;

        Status(String state, String name) {
            this.state = state;
            this.name = name;
        }

        public String getState() {
            return state;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * 流程操作事件
     *
     * @author zhoum
     * @date 2024年3月28日 14:28
     */
    public enum Action {
        START("1", "启动"),
        SUBMIT("2", "提交"),
        BACK("3", "驳回申请人"),
        BACK_TO("4", "指定步骤驳回"),
        CANCEL("5", "撤销"),
        SUBMIT_ONLY("6", "提交不保存数据"),
        SUBMIT_TO_SAP("7", "提交数据至SAP"),
        REJECTWITHNOAPPR("8", "驳回至申请人不需要重走审批"),
        APPL_ADD("9", "申请人加签"),
        ADD("10", "审批人加签"),
        BACK_TO_FSSC("11", "退回至审核岗"),
        BACK_TO_SAP("12", "退回至SAP"),
        SAP_RESUBMIT("13", "SAP重新提交"),
        WITHDRAW_BY_APPR("14", "审批人撤回"),
        WITHDRAW_BY_APPL("15", "申请人撤回"),
        AUTO_APPR("16", "自动审批"),
        DELETE_DRAFT("17", "删除草稿"),
        CC("18", "抄送"),
        ADD_SIGN_AGREE("20", "被加签人审批");

        private String state;
        private String name;

        Action(String state, String name) {
            this.state = state;
            this.name = name;
        }

        public String getState() {
            return state;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * 审批结果:Y:同意, N:不同意, O:任务被收回, A:选择加签, B:退回, C:作废, S:重新提交
     *
     * @author zhoum
     * @date 2024年4月7日 15:29
     */
    public enum AppResult {
        Y("Y", "MSG4"),
        N("N", "MSG5"),
        O("O", "MSG6"),
        A("A", "MSG7"),
        C("C", "MSG8"),
        B("B", "MSG9"),
        S("S", "MSG10"),
        Q("Q", "MSG11");
        private String state;
        private String name;

        AppResult(String domain, String name) {
            this.state = domain;
            this.name = name;
        }

        public static AppResult getEnum(String code) {
            for (AppResult result : values()) {
                if (result.getState().equals(code)) {
                    return result;
                }
            }

            return null;
        }

        public static String getName(String code) {
            for (AppResult result : values()) {
                if (result.getState().equals(code)) {
                    return result.getName();
                }
            }

            return "";
        }

        public String getState() {
            return state;
        }

        public String getName() {
            return MessageUtil.getMessage(name);
        }
    }

    /**
     * @author zhoum
     * @desc 节点类型
     * @date 2024年7月17日 09:55
     */
    public enum NodeType {
        START("00", "开始节点"),
        AUTO("01", "自动节点"),
        HUMAN_TASK("02", "人工审批节点"),
        APPL_TASK("03", "申请节点"),
        CC("10", "抄送节点"),
        ACCOUNT_TASK("12", "共享中心节点"),
        ADD_SIGN("07", "加签节点");

        private String state;
        private String name;

        NodeType(String domain, String name) {
            this.state = domain;
            this.name = name;
        }

        public String getState() {
            return state;
        }

        public String getName() {
            return name;
        }
    }

}
