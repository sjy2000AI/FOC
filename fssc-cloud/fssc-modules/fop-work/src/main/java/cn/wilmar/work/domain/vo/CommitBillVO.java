package cn.wilmar.work.domain.vo;

import lombok.Data;

/**
 * @author kongjie
 * @version 1.0
 * @description:
 * @date 2024/6/6 14:49
 */
@Data
public class CommitBillVO {
    private String pendingId;

    private String flowId;

    private String documentNumber;

    private Integer pushTimes;

    private String flowBillFlag;

    private String flowOwnerFlag;

    private String flowBussNodeId;

    private String flowBussNodeName;

    private String flowOwnerId;

    private String pendingBillFlag;

    private String pendingOwnerFlag;

    private String pendingBussNodeId;

    private String pendingBussNodeName;

    private String pendingOwnerId;

    private Integer pendingIsDeleted;

    private Integer flowIsDeleted;

    private String flowIsXcFlag;

    private String flowBillXcFlag;
}
