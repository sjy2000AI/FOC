package cn.wilmar.work.constant;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author kongjie
 * @version 1.0
 * @description: 接口类型常量
 * @date 2024/4/28 13:41
 */

public class JsonTypeConstants {
    /**
     * 通知审核：4
     * @author kongjie
     */
    public static final String NOTIFY_AUDIT = "4";
    public static final String NOTIFY_AUDIT_DESC = "通知CVM2智能审核";

    /**
     * 审核结果：5
     * @author kongjie
     */
    public static final String AUDIT_RESULT = "5";
    public static final String AUDIT_RESULT_DESC = "解析CVM2审核结果";

    public static final String AUDIT_RESULT_S3 = "5-1";
    public static final String AUDIT_RESULT_DESC_S3 = "接收CVM2报文S3地址";

    /**
     * 作业单据接收：10
     * @author kongjie
     */
    public static final String DOCUMENT_FETCH = "10";
    public static final String DOCUMENT_FETCH_DESC = "接收EPM单据信息";

    /**
     * 审批结果回推EPM：11
     * @author kongjie
     */
    public static final String DOCUMENT_PUSH = "11";
    public static final String DOCUMENT_PUSH_DESC = "推送EPM审批结果";


    /**
     * JSON_TYPE的映射关系
     * @author kongjie
     */
    public static final Map<String, String> JSON_TYPE_MAP = Collections.unmodifiableMap(new HashMap<String, String>() {{
        put(NOTIFY_AUDIT, NOTIFY_AUDIT_DESC);
        put(AUDIT_RESULT, AUDIT_RESULT_DESC);
        put(AUDIT_RESULT_S3, AUDIT_RESULT_DESC_S3);
        put(DOCUMENT_FETCH, DOCUMENT_FETCH_DESC);
        put(DOCUMENT_PUSH, DOCUMENT_PUSH_DESC);
    }});
}
