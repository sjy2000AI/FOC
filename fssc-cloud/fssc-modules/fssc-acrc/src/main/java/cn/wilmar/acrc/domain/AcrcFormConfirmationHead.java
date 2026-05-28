package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 询证函表头信息
 * @TableName acrc_form_confirmation_head
 */
@TableName(value ="acrc_form_confirmation_head")
@ApiModel(value = "询证函业务表头信息", description = "询证函业务表头信息")
@Data
public class AcrcFormConfirmationHead implements Serializable {
    /**
     * id
     */
    @ApiModelProperty(value = "id", notes = "id")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号", notes = "单据号")
    private String businessId;

    /**
     * 截止日期
     */
    @ApiModelProperty(value = "截止日期", notes = "截止日期")
    private Date deadline;

    /**
     * 客户地址
     */
    @ApiModelProperty(value = "客户地址", notes = "客户地址")
    private String custAddress;

    /**
     * 客户电话
     */
    @ApiModelProperty(value = "客户电话", notes = "客户电话")
    private String custTel;

    /**
     * 客户邮箱
     */
    @ApiModelProperty(value = "客户邮箱", notes = "客户邮箱")
    private String custEmail;

    /**
     * 邮寄信息地址
     */
    @ApiModelProperty(value = "邮寄信息地址", notes = "邮寄信息地址")
    private String address;

    /**
     * 邮寄信息电话
     */
    @ApiModelProperty(value = "邮寄信息电话", notes = "邮寄信息电话")
    private String tel;

    /**
     * 邮寄信息接收人
     */
    @ApiModelProperty(value = "邮寄信息接收人", notes = "邮寄信息接收人")
    private String receiver;

    /**
     * 询证结果
     */
    @ApiModelProperty(value = "询证结果", notes = "询证结果代码")
    private String confirmationResult;

    /**
     * 询证结果描述
     */
    @ApiModelProperty(value = "询证结果", notes = "询证结果描述")
    @TableField(exist = false)
    private String confirmationResultTxt;

    /**
     * 差异原因
     */
    @ApiModelProperty(value = "差异原因", notes = "差异原因代码")
    private String diffReason;

    /**
     * 差异原因描述
     */
    @ApiModelProperty(value = "差异原因", notes = "差异原因描述")
    @TableField(exist = false)
    private String diffReasonTxt;

    /**
     * 具体说明
     */
    @ApiModelProperty(value = "具体说明", notes = "具体说明")
    private String explanations;

    /**
     * 发送状态
     */
    @ApiModelProperty(value = "发送状态", notes = "发送状态")
    private Integer sendStatus;

    /**
     * 发送日期
     */
    @ApiModelProperty(value = "发送日期", notes = "发送日期")
    private Date sendDate;

    /**
     * 是否电子签章客户
     */
    @ApiModelProperty(value = "是否电子签章客户", notes = "1-是，0-否")
    private Integer digSealCustFlag;

    /**
     * 是否已签章
     */
    @ApiModelProperty(value = "是否已签章", notes = "1-是，0-否")
    private Integer signedFlag;

    /**
     * 客户社会信用代码
     */
    @ApiModelProperty(value = "客户社会信用代码", notes = "客户社会信用代码")
    private String custCreditCode;

    /**
     * 我司社会信用代码
     */
    @ApiModelProperty(value = "我司社会信用代码", notes = "我司社会信用代码")
    private String creditCode;

    /**
     * 应收账款
     */
    @ApiModelProperty(value = "应收账款", notes = "应收账款")
    private BigDecimal accountsReceivable;

    /**
     * 预收账款
     */
    @ApiModelProperty(value = "预收账款", notes = "预收账款")
    private BigDecimal unearnedRevenue;

    /**
     * 其他应收账款
     */
    @ApiModelProperty(value = "其他应收账款", notes = "其他应收账款")
    private BigDecimal otherReceivables;

    /**
     * 其他应付账款
     */
    @ApiModelProperty(value = "其他应付账款", notes = "其他应付账款")
    private BigDecimal otherPayables;

    /**
     * 代垫费
     */
    @ApiModelProperty(value = "代垫费", notes = "代垫费")
    private BigDecimal reimbursableExpenses;

    /**
     * 定金
     */
    @ApiModelProperty(value = "定金", notes = "定金")
    private BigDecimal earnestMoney;

    /**
     * 保证金
     */
    @ApiModelProperty(value = "保证金", notes = "保证金")
    private BigDecimal securityDeposit;

    /**
     * 押金
     */
    @ApiModelProperty(value = "押金", notes = "押金")
    private BigDecimal depositAmt;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人", notes = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", notes = "创建时间")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人", notes = "更新人")
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间", notes = "更新时间")
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}