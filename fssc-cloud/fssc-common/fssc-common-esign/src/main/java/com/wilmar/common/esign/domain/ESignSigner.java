package com.wilmar.common.esign.domain;

import lombok.Data;

import java.util.List;

/**
 * 签署人详细信息
 * @author zhouming
 * @date 2025年4月21日 08:47
 */
@Data
public class ESignSigner {
    /**
     * 签署人账号ID
     */
    private String accountId;
    /**
     * 账号类型（1个人/2企业）
     */
    private Integer accountType;
    /**
     * 授权组织ID
     */
    private String authorizationOrganizeId;
    /**
     * 授权组织编号
     */
    private String authorizationOrganizeNo;
    /**
     * 是否自动签署
     */
    private Boolean autoSign;
    /**
     * 联系电话
     */
    private String contactMobile;
    /**
     * 法人章签署标识
     */
    private Integer legalSignFlag;
    /**
     * 文档签署明细
     */
    private List<ESignFlows.SignDocDetail> signDocDetails;
    /**
     * 签署顺序
     */
    private Integer signOrder;
    /**
     * 签署人唯一标识
     */
    private String uniqueId;

}
