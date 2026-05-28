package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 流程日志表
 * @TableName acrc_form_operation_log
 */
@TableName(value ="acrc_form_operation_log")
@Data
public class AcrcFormOperationLog extends BaseEntity implements Serializable  {
    /**
     * 自增id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    private String businessId;

    /**
     * 流程类型
     */
    private String procType;

    /**
     * 流程类型描述
     */
    private String procTypeTxt;

    /**
     * 销售组织
     */
    private String salesOrg;

    /**
     * 客户
     */
    private String customer;

    /**
     * 事业部
     */
    private String bu;

    /**
     * 操作类型
     */
    private String operateType;

    /**
     * 消息内容
     */
    private String message;

    /**
     * 状态
     */
    private String status;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 消息类型
     */
    private String msgType;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}