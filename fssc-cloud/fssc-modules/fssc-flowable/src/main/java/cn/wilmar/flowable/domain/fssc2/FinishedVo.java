package cn.wilmar.flowable.domain.fssc2;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * fssc2流程已办列表数据
 *
 * @author zhouming
 */
@Data
public class FinishedVo {
    //单据号
    private String businessId;
    //流程实例编号
    private String procInstanceId;
    //公司
    private java.lang.String bukrs;
    private String bukrsTxt;
    //流程名称
    private java.lang.String procDisplayName;
    private java.sql.Timestamp createdAt;
    private java.lang.String createdBy;
    private java.lang.String createdByTxt;
    private java.sql.Timestamp completedAt;
    private java.sql.Timestamp canceledAt;
    private java.lang.String canceledBy;
    private java.lang.String canceledByTxt;
    //审批回合数
    private Integer submitRound = 0;
    private String pcd;
    private String url;
    private String procType;
    private String procTypeName;
    //业务类型
    private String businessType;
    //业务类型描述
    private String businessTypeTxt;
    //申请人
    private String applicant;
    private String applicantTxt;
    //流程状态
    private String status;
    private String dcCode;
    private String dcName;
    //系统来源 zhoum 2020-07-16 09:38
    private String sourceSystem;
    private String taskType;
    private String taskCreatedAt;
    private String taskCompletedAt;
    //已办总数
    private BigDecimal total;

}
