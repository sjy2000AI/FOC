package cn.wilmar.work.domain;

import cn.wilmar.work.domain.vo.CreditLog;
import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: 接口11用的foc审批记录结构
 * @date 2024/2/27 16:33
 */
@Data
public class TurnoverFoc {
    // 创建人
    private String createdBy;

    // 创建人名称
    private String createdByTxt;

    // 创建时间
//    private Date createdAt;
    private String createdAt;

    // 完成人
    private String completedBy;

    // 完成人名称
    private String completedTxt;

    // 完成人时间
//    private Date completedAt;
    private String completedAt;

    /**
     * 审批动作
     * 3-驳回申请人
     * 8-驳回至申请人不需要重走审批
     */
    private String action;

    /**
     * 审批结果
     * 审批结果:Y:同意,N:不同意
     */
    private String approveResult;

    // 审批意见
    private String approveComments;

    /**
     * 任务类型
     * T0_1: 一审，T0_2: 二审, T0_3:退单
     */
    private String taskType;

    /**
     * 处理类型
     * C:领单，A:派单，T:转单
     */
    private String fsscType;

    private List<CreditLog> creditLogs;

    /**
     * 单据打开时间
     */
    private String openedAt;

}
