package cn.wilmar.flowable.api.domain;

import java.util.List;

public class FlowEvent{
    //流程号
    private String flowInstanceId;
    //单据号
    private String businessId;
    //流程状态
    private String status;
    private Integer formId;
    private String formCode;
    private String businessType;
    //操作类型
    private String action;
    //单据号集合
    private List<String> multiBusinessId;

    public String getFlowInstanceId() {
        return flowInstanceId;
    }

    public void setFlowInstanceId(String flowInstanceId) {
        this.flowInstanceId = flowInstanceId;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getFormId() {
        return formId;
    }

    public void setFormId(Integer formId) {
        this.formId = formId;
    }

    public String getFormCode() {
        return formCode;
    }

    public void setFormCode(String formCode) {
        this.formCode = formCode;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public List<String> getMultiBusinessId() {
        return multiBusinessId;
    }

    public void setMultiBusinessId(List<String> multiBusinessId) {
        this.multiBusinessId = multiBusinessId;
    }
}
