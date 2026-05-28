package cn.wilmar.work.constant;

/**
 * @author kongjie
 * @version 1.0
 * @description: 单据流转相关常量
 * @date 2024/5/15 9:36
 */
public class BillFlagConstants {
    /**
     * 审批结果推送EPM最大尝试次数
     * @author kongjie
     */
    public static final Integer MAX_TRY_TIMES_COMMIT_EPM = 10;

    /**
     * bill-flag推送和接收常量定义
     * @author shijunyi
     */
    public static final String BILL_FLAG_NOTICE = "1";
    public static final String BILL_FLAG_ACCEPT = "2";
    public static final String BILL_FLAG_CVM = "不通过";
}
