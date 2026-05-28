package cn.wilmar.work.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: foc单据流转记录常量
 * @date 2024/6/19 9:02
 */
public class TurnoverConstants {
    public static final String FOC_SYSTEM = "FOC_SYSTEM";

    public static final String NODE_EPMPENDING = "共享任务池";

    public static final String NODE_AUDIT = "通知智能审核";

    public static final String NODE_SPLIT = "匹配分单规则";

    public static final String NODE_FIRST_POOL = "一审任务池";

    public static final String NODE_FIRST_COMMIT = "FOC一审";
    public static final String NODE_FIRST_COMMIT_ID = "1";

    public static final String NODE_SECOND_POOL = "二审任务池";

    public static final String NODE_SECOND_COMMIT = "FOC二审";
    public static final String NODE_SECOND_COMMIT_ID = "2";

    public static final String NODE_BACK_POOL = "退单任务池";

    public static final String NODE_BACK_COMMIT = "FOC退单";
    public static final String NODE_BACK_COMMIT_ID = "3";

    public static final String NODE_AUDIT_PASS = "智能审核";
    public static final String NODE_FOC_AUDIT_PASS = "FOC智能审核";
    public static final String NODE_AUDIT_PASS_ID = "0";

    public static final String TEXT_COMMIT_EPM = "审批结果推送EPM";

    // 需要后端插入的node_name
    public static final List<String> NODE_INSERT_LIST =
            Collections.unmodifiableList(Arrays.asList(NODE_EPMPENDING, NODE_AUDIT));
    // 需要后端修改的node_name
    public static final List<String> NODE_UPDATE_LIST =
            Collections.unmodifiableList(Arrays.asList(NODE_FIRST_COMMIT, NODE_SECOND_COMMIT, NODE_BACK_COMMIT));
}
