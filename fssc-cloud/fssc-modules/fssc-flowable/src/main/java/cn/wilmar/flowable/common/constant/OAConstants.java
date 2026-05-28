package cn.wilmar.flowable.common.constant;

import com.ruoyi.common.core.utils.MessageUtil;

public class OAConstants {
    //审批
    public static final String WORKFLOW_TYPE_SUBMIT = "submit";
    //驳回
    public static final String WORKFLOW_TYPE_REJECT = "reject";
    //创建流程请求未知
    public static final String WORKFLOW_STATE_UNKNOWN = "unknown";
    //请求出错
    public static final String WORKFLOW_SUBMIT_ERROR = "error";
    //失败
    public static final String WORKFLOW_SUBMIT_FAILED = "failed";
    //成功
    public static final String WORKFLOW_SUBMIT_SUCCESS = "success";
    //获取OA用户不存在返回值
    public static final Long OA_NOT_EXISTS_USER = -1L;

    //流程预测节点类型 0-归档，1-已经经过的节点，2-当前节点，3-预测的节点
    public static final Integer NODE_TYPE_ARCHIVE = 0;
    public static final Integer NODE_TYPE_PASSE = 1;
    public static final Integer NODE_TYPE_CURRENT = 2;
    public static final Integer NODE_TYPE_POTENTIAL = 3;

    //OA多值传输时的拼接符
    public static final String MULTIPLE_JOINER = ",";

    //OA单据字段同步拼接前缀
    public static final String FIELD_PREFIX_LABEL_NAME = "fieldLabelName";
    public static final String FIELD_PREFIX_NAME = "fieldName";
    public static final String FIELD_PREFIX_SHOW_ORDER = "showOrder";
    public static final String FIELD_PREFIX_TYPE = "fieldType";
    public static final String FIELD_PREFIX_FORM_LEN = "formLen";
    public static final String FIELD_PREFIX_ADD_INDEXES = "addIndexes";
    public static final String FIELD_PREFIX_FORM_NAME = "formName";

    public static final String FIELD_OPERATE_TYPE_INSERT = "insert";
    public static final String FIELD_OPERATE_TYPE_UPDATE = "update";

    //0 非会签，1 会签
    public static final String RECURSIVE_NODE = "1";

    /**
     * 单据新增、更新的字段类型
     *
     * @author zhoum
     * @date 2024年5月23日 14:50
     */
    public enum FieldType {
        input("input", "单行文本框"),
        textarea("textarea", "多行文本框"),
        browser("browser", "浏览按钮"),
        check("check", "check框"),
        upload("upload", "文件上传"),
        select("select", "下拉框");

        private String type;
        private String name;

        public String getType() {
            return type;
        }

        public String getName() {
            return MessageUtil.getMessage(name);
        }

        private FieldType(String type, String name) {
            this.type = type;
            this.name = name;
        }
    }
}
