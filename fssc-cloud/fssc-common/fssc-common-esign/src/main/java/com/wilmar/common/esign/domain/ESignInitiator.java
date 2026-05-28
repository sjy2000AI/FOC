package com.wilmar.common.esign.domain;

import lombok.Data;

/**
 * 电子签章发起人详细信息
 * @author zhouming
 * @date 2025年4月21日 08:47
 */
@Data
public class ESignInitiator {
    /**
     * 发起方账号ID
     */
    private String initiatorAccountId;
    /**
     * 发起方邮箱
     */
    private String initiatorEmail;
    /**
     * 发起方手机号
     */
    private String initiatorMobile;
    /**
     * 发起方姓名
     */
    private String initiatorName;
    /**
     * 发起方组织ID
     */
    private String initiatorOrganizeId;
    /**
     * 发起方组织编号
     */
    private String initiatorOrganizeNo;
    /**
     * 发起方唯一标识
     */
    private String initiatorUniqueId;

}
