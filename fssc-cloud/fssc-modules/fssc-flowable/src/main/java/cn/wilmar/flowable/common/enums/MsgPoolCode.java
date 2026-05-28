package cn.wilmar.flowable.common.enums;

import com.ruoyi.common.core.utils.MessageUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * @author zhouming
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.common.enums
 * @ClassName: MsgPoolCode
 * @Description: 消息码常量
 * @date 2024年3月21日 14:11
 */
public enum MsgPoolCode {
    E_PARA_NULL("E_PARA_NULL", "参数为空！"),
    E_DATA_NULL("E_DATA_NULL", "数据为空！"),
    E_PROC_DATA_NULL("E_PROC_DATA_NULL", "流程数据为空！"),
    E_BUSINESS_ID_NULL("E_BUSINESS_ID_NULL", "单据号为空！"),
    E_FLOW_ID_NULL("E_FLOW_ID_NULL", "流程号为空！"),
    E_FLOW_CONTEXT_NULL("E_FLOW_CONTEXT_NULL", "流程上下文数据为空！"),
    E_SAVE_FLOW_CONTEXT("E_SAVE_FLOW_CONTEXT", "保存流程上下文数据失败！"),
    E_OA_USER_NOT_FOUND("E_OA_USER_NOT_FOUND", "{0}在OA中未找到，请检查传输的域账号是否有误！"),
    E_OA_USER_CONFIG("E_OA_USER_CONFIG", "配置的OA账户有误！"),
    E_GET_FLOW_FORM("E_GET_FLOW_FORM", "查询单据流程失败！"),
    E_GET_OA_FLOW("E_GET_OA_FLOW", "获取OA工作流信息失败！"),
    E_GET_OA_APPROVER("E_GET_OA_APPROVER", "获取OA当前审批人失败！"),
    E_GET_OA_ASSIGN("E_GET_OA_ASSIGN", "调用OA接口进行加签/转发/转办失败！"),
    E_EDIT_OA_FIELD("E_EDIT_OA_FIELD", "新增或更新OA表单字段失败！"),
    E_EDIT_OA_FIELD_RESULT("E_EDIT_OA_FIELD_RESULT", "编辑OA表单字段失败，{0}！"),
    E_PROCESS_NONE("E_PROCESS_NONE", "审批流程未找到，请检查配置数据！"),
    E_PROC_NOT_FOUND("E_PROC_NOT_FOUND", "未找到正确流程，请检查配置数据！"),
    E_START_FLOW("E_START_FLOW", "流程发起失败！"),
    E_FLOW_STATE_UNKNOWN("E_FLOW_STATE_UNKNOWN", "删除失败：单据号{0}已提交流程但接口超时，请重新提交！"),
    E_SUBMIT_FLOW("E_SUBMIT_FLOW", "流程提交失败！"),
    E_UPDATE_FLOW("E_UPDATE_FLOW", "流程更新失败！"),
    E_TASK_SAVE("E_TASK_SAVE", "保存任务记录失败！"),
    E_AUTO_COMPLETE_TASK("E_AUTO_COMPLETE_TASK", "系统自动结束任务失败！"),
    E_GET_TASK_NODE("E_GET_TASK_NODE", "获取流程节点信息失败！"),
    E_TASK_PARA_NULL("E_TASK_PARA_NULL", "任务相关请求参数为空！"),
    E_GET_UWL("E_GET_UWL", "获取代办异常！"),
    E_GET_SYS_FORM("E_GET_SYS_FORM", "查询单据配置失败！"),
    E_SYS_FORM_NULL("E_SYS_FORM_NULL", "单据配置数据为空！"),
    E_FLOW_FORM_NULL("E_FLOW_FORM_NULL", "流程单据配置数据为空！"),
    E_GET_NODE_INFO("E_GET_NODE_INFO", "获取OA流程节点信息失败！"),
    E_GET_CURRENT_NODE("E_GET_CURRENT_NODE", "获取当前节点信息失败，单据号{0}！"),
    E_GET_CURRENT_OPERATOR("E_GET_CURRENT_OPERATOR", "获取当前审批人信息失败，单据号{0}！"),
    E_PROC_EXISTS("E_PROC_EXISTS", "流程已成功发起，无法重复发起！"),
    E_REVOKE_FLOW("E_REVOKE_FLOW", "流程撤回失败！"),
    E_REVOKE_FOC_FLOW("E_REVOKE_FOC_FLOW", "已进入共享中心的流程不允许撤回！"),
    E_REVOKE_FLOW_NOT_IN_PROCESS("E_REVOKE_FLOW_NOT_IN_PROCESS", "单据当前流程状态不允许撤回！"),
    E_PREVIEW_FLOW("E_PREVIEW_FLOW", "获取流程预测信息失败！"),
    E_CANCEL_FOC_FLOW("E_CANCEL_FOC_FLOW", "已进入共享中心的流程不允许作废！"),
    E_AUTO_COMPLETE_FOC_TASK("E_AUTO_COMPLETE_FOC_TASK", "已进入共享中心的流程不允许自动结束！"),
    E_NOTIFY_FOC("E_NOTIFY_FOC", "通知FOC审核失败！"),
    E_SEND_WX_MESSAGE("E_SEND_WX_MESSAGE", "推送企业微信消息失败！"),
    E_FLOW_ALREADY_SUBMIT("E_FLOW_ALREADY_SUBMIT", "操作失败：单据号{0}已提交流程！"),

    /**
     * 文本
     **/
    T_FLOW_PREVIEW_CURRENT_APPL("T_FLOW_PREVIEW_CURRENT_APPL", "待提交"),
    T_FLOW_PREVIEW_CURRENT("T_FLOW_PREVIEW_CURRENT", "进行中"),
    T_FLOW_PREVIEW_ARCHIVE("T_FLOW_PREVIEW_ARCHIVE", "审批完成，已归档"),

    /**
     * 消息提示
     **/
    MSG_CONTENT_APPR_WX("MSG_CONTENT_APPR_WX", "申请人【{0}】发起的【{1}】，单据编号【{2}】需要您审批，此节点支持移动审批，可在移动端/电脑端处理。"),
    MSG_CONTENT_APPR_WITHOUT_WX("MSG_CONTENT_APPR_WITHOUT_WX", "申请人【{0}】发起的【{1}】，单据编号【{2}】需要您审批，此节点不支持移动审批，请至电脑端处理。"),
    MSG_CONTENT_CC_APPL("MSG_CONTENT_CC_APPL", "您于【{0}】发起的【{1}】，单据编号【{2}】已经审批完成。"),
    MSG_CONTENT_CC("MSG_CONTENT_CC", "申请人【{0}】发起的【{1}】，单据编号【{2}】已经审批完成，通知您关注。"),
    MSG_CONTENT_REJECT("MSG_CONTENT_REJECT", "【{0}】单据编号【{1}】已驳回至您的待办，请尽快至电脑端处理。"),
    T_FLOW_ADD_SIGN_AGREE("T_FLOW_ADD_SIGN_AGREE", "加签完成"),
    E_USER_NOT_EXISTS("E_USER_NOT_EXISTS", "用户{0}在OA系统中不存在！");

    private final String code;
    private final String message;

    MsgPoolCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getMsg() {
        String msg = MessageUtil.getMessage(code);
        if (StringUtils.isNotEmpty(msg)) {
            return msg;
        }

        return message;
    }

    /**
     * 获取消息
     *
     * @param args 消息内容参数
     * @return
     */
    public String getMsg(String... args) {
        String msg = MessageUtil.getMessageParam(code, args);
        if (StringUtils.isNotEmpty(msg)) {
            return msg;
        }

        return message;
    }

}
