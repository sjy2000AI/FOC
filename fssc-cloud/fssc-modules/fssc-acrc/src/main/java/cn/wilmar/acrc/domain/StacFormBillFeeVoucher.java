package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 账扣费用凭证表
 * 与 stac_form_bill_fee_item 通过 fee_item_id 关联，一条明细可包含多条凭证记录
 *
 * @author xinpu
 * @TableName stac_form_bill_fee_voucher
 */
@ApiModel(value = "账扣费用凭证表")
@TableName(value = "stac_form_bill_fee_voucher")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormBillFeeVoucher extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键自增ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务单号")
    private String businessId;

    @ApiModelProperty("费用明细id（关联stac_form_bill_fee_item.id）")
    private Long feeItemId;

    @ApiModelProperty("推送记账业务序号")
    private Integer acctSeqNo;

    @ApiModelProperty("凭证类型：1-初始记账 2-过度记账 3-反向记账 4-重新记账 5-预提记账")
    private Integer voucherType;

    @ApiModelProperty("凭证号")
    private String belnr;

    @ApiModelProperty("凭证财年")
    private String gjahr;

    @ApiModelProperty("借项行项目号")
    private String buzeiDb;

    @ApiModelProperty("贷项行项目号")
    private String buzeiCr;

    @ApiModelProperty("分配")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String zuonr;

    @ApiModelProperty("借项特别总账标识")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String teshubiaoshiDb;

    @ApiModelProperty("贷项特别总账标识")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String teshubiaoshiCr;

    @ApiModelProperty("凭证创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date voucherCreateTime;
    
    @ApiModelProperty("凭证错误返回消息")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String msg;
    
    @ApiModelProperty("记账申请uuid")
    private String applyUuid;
}
