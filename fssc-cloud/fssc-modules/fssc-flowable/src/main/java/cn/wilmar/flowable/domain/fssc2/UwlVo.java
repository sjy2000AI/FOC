package cn.wilmar.flowable.domain.fssc2;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class UwlVo {
    private String taskInstanceId;
    private String procInstanceId;
    private String procDisplayName;
    private Timestamp procCreatedAt;
    private String procCreatedBy;
    private String procCreatedByTxt;
    private String taskDisplayName;
    private Timestamp taskCreatedAt;
    private String taskCreatedBy;
    private String taskCreatedByTxt;
    private Timestamp delegatedAt;
    private String delegatedBy;
    private String delegatedByTxt;
    private String priority;
    private String status;
    private String taskType;
    private String businessId;
    private String procType;
    private String procTypeName;
    private String isWeiXin;
    private String bukrs;
    private String businessType;
    private String businessTypeTxt;
    private String systemCode;
    private String sourceSystem;
    private String formGroupId;
}
