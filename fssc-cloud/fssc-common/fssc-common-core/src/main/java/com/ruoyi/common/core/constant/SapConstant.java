package com.ruoyi.common.core.constant;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 跟SAP系统相关的常量类
 * @date 2024/3/14 18:15
 */
public class SapConstant {
    /**
     * X删除标记
     */
    public static final String DELETE_X = "X";
    /**
     * D删除标记
     */
    public static final String DELETE_D = "D";

    /**
     * 1 营销公司
     */
    public static final String GS_TYPE_1 = "1";
    /**
     * 公司类型-工厂
     */
    public static final int GS_TYPE_FACTORY = 0;
    /**
     * 公司类型-营销公司
     */
    public static final int GS_TYPE_MARKETING = 1;

    /**
     * SAP上线标识
     */
    public static final String SAP_ONLINE_FLAG = "X";
    /**
     * 未上SAP
     */
    public static final int SAP_ONLINE = 1;
    /**
     * 已上SAP
     */
    public static final int SAP_NOT_ONLINE = 0;

    /**
     * 组织类型
     */
    public static final String SAP_MDM_ORG_TYPE = "O";
    /**
     * 职级关系
     */
    public static final String SAP_MDM_RANK_TYPE = "S";
    /**
     * 组织上级标识
     */
    public static final String SAP_ORG_PARENT_FLAG = "A";
    /**
     * 组织下级标识
     */
    public static final String SAP_ORG_CHILDREN_FLAG = "B";
    /**
     * 003组织上下级关系
     */
    public static final String SAP_ORG_RELATION_FLAG = "002";
    /**
     * 012组织负责人
     */
    public static final String SAP_ORG_DIRECTOR_FLAG = "012";
}
