package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 校验点运行步骤对象 work_document_audit_result_checkpoint_runsteps
 * 
 * @author kongjie
 * @date 2024-02-23
 */
@TableName(value ="work_document_audit_result_checkpoint_runsteps")
@Data
public class DocumentAuditResultCheckpointRunsteps extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    // 推送次数
    private Integer pushTimes;

    /** 交易行号 */
    @Excel(name = "交易行号")
    private String itemNo;

    /** 校验点号 */
    @Excel(name = "校验点号")
    private String checkpointId;

    // 运行步骤号
    private String runStepsNo;

    /** 运算符 */
    @Excel(name = "运算符")
    private String operator;

    /** A路径 */
    @Excel(name = "A路径")
    private String aPath;

    /** A是否为值 */
    @Excel(name = "A是否为值")
    private Boolean aIsValue;

    /** A值 */
    @Excel(name = "A值")
    private String aValue;

    /** B路径 */
    @Excel(name = "B路径")
    private String bPath;

    /** B是否为值 */
    @Excel(name = "B是否为值")
    private Boolean bIsValue;

    /** B值 */
    @Excel(name = "B值")
    private String bValue;

    /** 结果值 */
    @Excel(name = "结果值")
    private String resultValue;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
