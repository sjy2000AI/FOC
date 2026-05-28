package cn.wilmar.flowable.common.enums;

import com.ruoyi.common.core.utils.MessageUtil;

public enum OAErrorType {
    E_START_FLOW("-1", "E_START_FLOW"),
    E_START_NO_AUTH("-2", "E_START_NO_AUTH"),
    E_START_FLOW_3("-3", "E_START_FLOW_3"),
    E_FLOW_TABLE_FIELDS("-4", "E_FLOW_TABLE_FIELDS"),
    E_UPDATE_FLOW("-5", "E_UPDATE_FLOW"),
    E_CREATE_TASK("-6", "E_CREATE_TASK"),
    E_TASK_NONE("-7", "E_TASK_NONE"),
    E_NODE_AUTO_ASSIGN("-8", "E_NODE_AUTO_ASSIGN");

    private String result;
    private String msgCode;

    public String getResult() {
        return result;
    }

    public String getMsg() {
        return MessageUtil.getMessage(msgCode);
    }

    private OAErrorType(String result, String msgCode) {
        this.result = result;
        this.msgCode = msgCode;
    }


}
