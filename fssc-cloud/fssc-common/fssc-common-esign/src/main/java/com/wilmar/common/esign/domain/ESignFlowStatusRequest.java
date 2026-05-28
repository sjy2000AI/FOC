package com.wilmar.common.esign.domain;

import lombok.Data;

import java.util.List;

/**
 * 电子签章流程状态改变回调接口参数
 * @author: zhouming
 * @date: 2025年4月15日 11:19
 */
@Data
public class ESignFlowStatusRequest {
    //回调类型:SIGN_FLOW_FINISH；终结状态回调 SIGN_FLOW_UPDATE；过程状态更新 REALNAME_FOR_SIGN；实名认证
    private String action;
    private Long flowId;
    private String bizNo;
    /*
     * action 为SIGN_FLOW_FINISH时: 2 为签署完成5 为过期作废7 为拒签8 为作废(作废签署完成)
     * action 为SIGN_FLOW_UPDATE时：2 为签署完成3 为冻结4 为解冻
     */
    private Integer status;
    //Common-普通签署， Cancellation-作废签署
    private String flowType;
    private String resultDescription;
    private String signTime;
    private String createTime;
    private String endTime;
    private AccountInfo accountInfo;
    private List<FinishDocUrlBean> finishDocUrlBeans;

    @Data
    public static class AccountInfo {
        private String accountId;
        private String uniqueId;
        private String organizeNo;
        private String authOrgId;
        private String authOrgName;
        private Integer type;
        private String name;
        private String realnameFlowId;
    }

    @Data
    public static class FinishDocUrlBean {
        private Long docId;
        private String docFileKey;
        private String finishFileKey;
        private String downloadDocUrl;
    }

}
