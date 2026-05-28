package cn.wilmar.flowable.domain.oa;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class WorkflowTableField {
    @JsonProperty("browserurl")
    private String browserurl;
    @JsonProperty("edit")
    private Boolean edit;
    @JsonProperty("fieldDBType")
    private String fieldDBType;
    @JsonProperty("fieldFormName")
    private String fieldFormName;
    @JsonProperty("fieldHtmlType")
    private String fieldHtmlType;
    @JsonProperty("fieldId")
    private String fieldId;
    @JsonProperty("fieldName")
    private String fieldName;
    @JsonProperty("fieldOrder")
    private Integer fieldOrder;
    @JsonProperty("fieldShowName")
    private String fieldShowName;
    @JsonProperty("fieldShowValue")
    private String fieldShowValue;
    @JsonProperty("fieldType")
    private String fieldType;
    @JsonProperty("fieldValue")
    private String fieldValue;
    @JsonProperty("filedHtmlShow")
    private String filedHtmlShow;
    @JsonProperty("mand")
    private Boolean mand;
    @JsonProperty("selectnames")
    private List<String> selectnames;
    @JsonProperty("selectvalues")
    private List<String> selectvalues;
    @JsonProperty("view")
    private Boolean view;

    /**
     * 获取实例
     * @return
     */
    public static WorkflowTableField build(){
        WorkflowTableField tableField = new WorkflowTableField();
        tableField.setView(true);
        tableField.setEdit(true);
        tableField.setMand(true);
        return tableField;
    }

    public WorkflowTableField fieldName(String fieldName) {
        this.fieldName = fieldName;
        return this;
    }

    public WorkflowTableField fieldValue(String fieldValue) {
        this.fieldValue = fieldValue;
        return this;
    }

    public WorkflowTableField fieldOrder(Integer fieldOrder) {
        this.fieldOrder = fieldOrder;
        return this;
    }

}
