package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.util.Date;

/**
 * 审核结果2.2-校验点记录对象 work_document_audit_result_checkpoint_turnover
 * 
 * @author kongjie
 * @date 2024-02-27
 */
@Data
public class DocumentAuditResultCheckpointTurnover extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    // 推送次数
    private Integer pushTimes;

    /** 校验点id */
    @Excel(name = "校验点id")
    private String checkpointId;

    /** 当前节点 */
    @Excel(name = "当前节点")
    private String currentNode;

    /** 当前节点数字 */
    @Excel(name = "当前节点数字")
    private String currentNodeId;

    /** 认领者user_code */
    @Excel(name = "认领者user_code")
    private String ownerId;

    /** 是否通过(人工结果) */
    @Excel(name = "是否通过(人工结果)")
    private Long isPass;

    /** 过单意见 */
    @Excel(name = "过单意见")
    private String passComm;

    /** 退单大类 */
    @Excel(name = "审批意见编码")
    private String approvalOpinionCode;

    /** 退单大类 */
    @Excel(name = "退单大类")
    private String backBigType;

    /** 退单小类 */
    @Excel(name = "退单小类")
    private String backSmallType;

    /** 退单意见 */
    @Excel(name = "退单意见")
    private String backComm;

    /** 业务规范意见 */
    @Excel(name = "业务规范意见")
    private String busStanComm;

    private Date taskStartTime;

    private Date taskEndTime;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private Integer isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
