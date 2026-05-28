package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 账扣费用活动单表
 * @author xinpu
 * @TableName stac_form_bill_fee_act
 */
@ApiModel(value = "账扣费用活动单表")
@TableName(value ="stac_form_bill_fee_act")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormBillFeeAct extends BaseEntity implements Serializable {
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
    
    @ApiModelProperty("act单号")
    private String actNo;
    
    @ApiModelProperty("act&cbpa明细编码")
    private String actDetailNo;
}