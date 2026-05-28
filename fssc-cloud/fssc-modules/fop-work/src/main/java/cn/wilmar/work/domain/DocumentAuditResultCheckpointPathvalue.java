package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 审核结果2.1.3-校验点pathvalue
 * @TableName work_document_audit_result_checkpoint_pathvalue
 */
@TableName(value ="work_document_audit_result_checkpoint_pathvalue")
@Data
public class DocumentAuditResultCheckpointPathvalue implements Serializable {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 单据号
     */
    @TableField(value = "document_number")
    private String documentNumber;

    /**
     * 推送次数
     */
    @TableField(value = "push_times")
    private Integer pushTimes;

    /**
     * 交易行号
     */
    @TableField(value = "item_no")
    private String itemNo;

    /**
     * 校验点id
     */
    @TableField(value = "checkpoint_id")
    private String checkpointId;

    /**
     * 对象key
     */
    @TableField(value = "item_key")
    private String itemKey;

    @TableField(value = "times")
    private Integer times;

    @TableField(value = "path_field")
    private String pathField;

    @TableField(value = "path_value")
    private String pathValue;

    // 是否重点标注
    @TableField(value = "is_marked")
    private Boolean isMarked;

    /**
     * 创建者
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新者
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 是否删除【1是 0否】
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 乐观锁版本号
     */
    @TableField(value = "version")
    private Integer version;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

}