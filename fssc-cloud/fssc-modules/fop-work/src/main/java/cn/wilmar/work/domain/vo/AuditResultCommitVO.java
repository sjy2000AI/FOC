package cn.wilmar.work.domain.vo;

import cn.wilmar.work.domain.TurnoverFoc;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: 接口11 审核结果回推EPM的VO
 * @date 2024/4/18 13:27
 */
@Data
public class AuditResultCommitVO {
    // 单据号
    private String documentNumber;

    // 推送轮次
    private Integer pushTimes;

    // 数据来源
    private String source;

    // 审核结果
    private String approveResult;

    // 处理人
    private String operator;

    // 审批动作
    private String action;

    // 是否重走审批(扣分项中配置的)
    private String reAppr;

    // 最后操作节点的任务类型
    private String taskType;

    // 审核意见
    private String comments;

    // 共享审核记录
    private List<TurnoverFoc> approvers;

    // 是否需要查看会计凭证
    private String isPreviewVoucher;

    // epm原单据类型编码
    private String documentType;

    // 单据扣分分值
    private BigDecimal creditScore;

    // 单据有效期（天）
    private BigDecimal creditValidity;
}
