package com.wilmar.common.esign.domain;

import lombok.Data;
import java.util.List;

/**
 * @author zhouming
 * @version 1.0
 * @description: esign发起签署，指定签署人，签名位置，签署文档，附属材料请求类
 * @date 2025年4月12日 14:59
 */
@Data
public class ESignFlows {
    /**
     * 附件列表
     */
    private List<ESignAttachment> attachments;
    /**
     * 业务流水号
     */
    private String bizNo;
    /**
     * 签署完成回调地址
     */
    private String callbackUrl;
    /**
     * 流程备注信息
     */
    private String comments;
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
    /**
     * 签署完成重定向地址
     */
    private String redirectUrl;
    /**
     * 签署文档列表
     */
    private List<SignDoc> signDocs;
    /**
     * 签署场景编号
     */
    private String signSceneNo;
    /**
     * 签署有效期
     */
    private String signValidity;
    /**
     * 签署人列表
     */
    private List<ESignSigner> signers;
    /**
     * 流程主题
     */
    private String subject;

    /**
     * 签署文档实体
     */
    @Data
    public static class SignDoc {
        /**
         * 文档唯一标识
         */
        private String docFilekey;
        /**
         * 文档名称
         */
        private String docName;
        /**
         * 文档排序号
         */
        private Integer docOrder;
        /**
         * 文档密码（如果有）
         */
        private String docPwd;
    }

    /**
     * 文档签署明细实体
     */
    @Data
    public static class SignDocDetail {
        /**
         * 关联文档标识
         */
        private String docFilekey;
        /**
         * 签署位置信息
         */
        private List<SignPos> signPos;
    }

    /**
     * 签署位置详细信息实体
     */
    @Data
    public static class SignPos {
        /**
         * 是否添加签署时间
         */
        private Boolean addSignTime;
        /**
         * 证书ID
         */
        private String certId;
        /**
         * 边距位置（1左 2右）
         */
        private Integer edgePosition;
        /**
         * 边距范围（像素值）
         */
        private Integer edgeScope;
        /**
         * 定位关键字
         */
        private String key;
        /**
         * 关键字索引
         */
        private Integer keyIndex;
        /**
         * 签署页码
         */
        private String posPage;
        /**
         * X轴坐标
         */
        private Integer posX;
        /**
         * Y轴坐标
         */
        private Integer posY;
        /**
         * 二维码内容
         */
        private String qrcodeContent;
        /**
         * 是否二维码签署
         */
        private Boolean qrcodeSign;
        /**
         * 印章ID
         */
        private String sealId;
        /**
         * 印章类型
         */
        private String sealType;
        /**
         * 签署日期信息
         */
        private List<SignDateInfo> signDateInfos;
        /**
         * 签署身份标识
         */
        private String signIdentity;
        /**
         * 签署方式（1关键字 2坐标）
         */
        private Integer signType;
        /**
         * 签署区域宽度
         */
        private Integer width;
    }

    /**
     * 签署日期信息实体
     */
    @Data
    public static class SignDateInfo {
        /**
         * 日期格式（如yyyy-MM-dd）
         */
        private String dateFormat;
        /**
         * 字体大小
         */
        private Integer fontSize;
        /**
         * 显示页码
         */
        private String posPage;
        /**
         * X轴坐标
         */
        private Integer posX;
        /**
         * Y轴坐标
         */
        private Integer posY;
    }

}

