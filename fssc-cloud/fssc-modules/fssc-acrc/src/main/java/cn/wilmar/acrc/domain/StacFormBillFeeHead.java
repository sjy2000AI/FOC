package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 账扣费用抬头表
 * @author xinpu
 * @TableName stac_form_bill_fee_head
 */
@ApiModel(value = "账扣费用抬头表")
@TableName(value ="stac_form_bill_fee_head")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormBillFeeHead extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务单号")
    private String businessId;

    @ApiModelProperty("合计金额")
    private BigDecimal totalAmount;

    @ApiModelProperty("账扣凭证是否记账成功 0-false, 1-true")
    private Integer zkAcctSuccessFlag;

    @ApiModelProperty("是否存在需人工确认的有条件返利 0-false, 1-true")
    private Integer contractConfirmFlag;

    @ApiModelProperty("是否存在超可扣金额的有条件返利 0-false, 1-true")
    private Integer deductionAmtFlag;

    @ApiModelProperty("是否存在暂扣款 0-false, 1-true")
    private Integer temporaryDeductionFlag;

    @ApiModelProperty("是否需记账 0-false, 1-true")
    private Integer acctFlag;

    @ApiModelProperty("预提清账/账扣更新后是否记账成功 0-false, 1-true")
    private Integer ytZkAcctSuccessFlag;
    
    @ApiModelProperty("是否存在押金/保证金0-false,1-true")
    private Integer depositFlag;

    @ApiModelProperty("当前等待节点ID，stacBillFeeInitFeeAcct-账扣费用处理记账等待节点，stacBillFeeFinalAcctAndClear-账扣费用处理记账清账等待节点")
    private String currentWaitNodeId;

    @ApiModelProperty("清账是否成功 0-false, 1-true")
    private Integer zkClearSuccessFlag;
}