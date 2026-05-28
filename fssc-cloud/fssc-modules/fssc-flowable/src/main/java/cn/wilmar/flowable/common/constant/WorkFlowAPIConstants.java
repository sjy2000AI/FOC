package cn.wilmar.flowable.common.constant;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 与IT PORTAL待办中心交互的常量
 * @date 2026/2/9 10:38
 */
public class WorkFlowAPIConstants {
    /**
     * 同意
     */
    public static final String ACTION_AGREE = "agree";
    /**
     * 拒绝
     */
    public static final String ACTION_REJECT = "reject";

    /**
     * 审批来源
     */
    public static final String APPROVE_FROM = "ITP";

    /**
     * MULE接口地址:推送移动端节点信息到IT Portal
     */
    public static final String MULE_URL_NODE_INFO = "flowable.mule.url.nodeInfo";
}
