package cn.wilmar.flowable.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 流程转发、转办、意见征询请求VO
 */
@Data
public class FlowForwardReqVo {
    /**
     * 标识 {@link cn.wilmar.flowable.common.enums.FlowForwardFlagEnum#getValue()}
     * 转发：1；加签：2；转办：3
     */
    private String forwardFlag;
    /**
     * 转办接收人id
     */
    private String forwardResourceIds;
    /**
     * 加签接收人id
     */
    private List<String> addSignUsers;
    /**
     * 流程编号
     */
    private String requestId;
    /**
     * 签字意见
     */
    private String remark;
    /**
     * 转发转办人id
     */
    private String userId;
}
