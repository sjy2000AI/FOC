package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审核结果2.1-校验点对象 work_document_audit_result_expenseline_checkpoint
 * 
 * @author kongjie
 * @date 2024-01-14
 */
@Data
public class DocumentAuditResultExpenselineCheckpoint extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentId;

    // 推送次数
    @Excel(name = "轮次")
    private Integer pushTimes;

    /** 校验点号 */
    @Excel(name = "校验点号")
    private String itemNo;

    /** 校验结果【1是 0否】 */
    @Excel(name = "校验结果", readConverterExp="1=通过,0=不通过")
    private Long checkResult;

    // 规则字符串
    @Excel(name = "规则字符串")
    private String ruleStr;

    // 校验点操作人
    @Excel(name = "校验点操作人")
    private String operator;

    /** 检验点 */
    @Excel(name = "检验点")
    private String checkPoint;

    /** 项目 */
    @Excel(name = "项目")
    private String checkProject;

    /** 报错内容 */
    @Excel(name = "报错内容")
    private String errMsg;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 过单意见 */
    @Excel(name = "过单意见")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String passComm;

    /** 退单大类 */
    @Excel(name = "退单大类")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String backBigType;

    /** 退单小类 */
    @Excel(name = "退单小类")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String backSmallType;

    /** 退单意见 */
    @Excel(name = "退单意见")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String backComm;

    /** 业务规范意见 */
    @Excel(name = "业务规范意见")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String busStanComm;

    /** 是否通过【1是 0否】 */
    @Excel(name = "是否通过", readConverterExp="1=通过,0=不通过")
    private Long isPass;

    // 校验点运行的每一步的结果
    private String runstepsdata;

    // 所有节点审批记录组合(json结构)
    private String allNodeComments;

    @Version
    private String version;

    /**
     * 按钮状态
     */
    private Long buttonStatus;

    /**
     * 校验点排序键1（第一位次）
     */
    @Excel(name = "校验点排序键1（第一位次）")
    private String sortKeyOne;

    /**
     * 校验点排序键2（第三位次）
     */
    @Excel(name = "校验点排序键2（第三位次）")
    private String sortKeyTwo;

    /**
     * 费用行排序键（第二位次）
     */
    @Excel(name = "费用行排序键（第二位次）")
    private Long expenseSortKey;

    /** 退单大类 */
    @TableField(exist = false)
    private String approvalOpinionCode;
}
