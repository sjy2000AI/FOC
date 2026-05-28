package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 通知对账结算信息表
 *
 * @TableName acrc_form_notify_acct
 */
@TableName(value = "acrc_form_notify_acct")
@Data
public class AcrcFormNotifyAcct extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号")
    private String businessId;
    /**
     * 账单日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "账单日期")
    private Date billDate;
    /**
     * 数据结算区间
     */
    @ApiModelProperty(value = "结算数据区间")
    private String settlementPeriod;
    /**
     * 未结算账单时间及区间
     */
    @ApiModelProperty(value = "未结算账单时间及区间")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String unsettledDatePeriod;
    /**
     * 是否结算（0:是，1:否）
     */
    @ApiModelProperty(value = "是否结算", notes = "0:是，1:否")
    private String settlementFlag;

    @ApiModelProperty(value = "未结算原因")
    private String unsettleReason;

    /**
     * 对账明细是否至共享（0:是，1:否）
     */
    @ApiModelProperty(value = "对账明细是否至共享", notes = "0:是，1:否")
    private Integer acctInfoShare;
    /**
     * 对账信息来源
     */
    @ApiModelProperty(value = "对账信息来源")
    private String balanceAccountSource;

    @ApiModelProperty(value = "对账信息来源描述")
    @TableField(exist = false)
    private String balanceAccountSourceTxt;
    /**
     * 是否共享审批，1共享审批，0不需要共享审批
     */
    @ApiModelProperty(value = "是否共享审批", notes = "1共享审批，0不需要共享审批")
    private Integer fsscAppr;

    @ApiModelProperty(value = "对账批次号")
    private String batchNo;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remarks;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "预计结算时间")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date estimatedSettlementDate;

    @ApiModelProperty(value = "是否已按预计结算时间触发流程", notes = "0:是，1:否")
    private Integer estimatedSettlementFlag;
}
