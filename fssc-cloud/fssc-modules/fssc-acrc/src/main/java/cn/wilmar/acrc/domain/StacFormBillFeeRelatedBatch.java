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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 票折费用关联对账批次数据
 * @author xinpu
 * @TableName stac_form_bill_fee_related_batch
 */
@ApiModel("票折费用关联对账批次数据")
@TableName(value ="stac_form_bill_fee_related_batch")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormBillFeeRelatedBatch extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    
    @ApiModelProperty("序号")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @ApiModelProperty("业务单号")
    private String businessId;
    
    @ApiModelProperty("费用行项目序号")
    private BigDecimal itemIndex;
    
    @ApiModelProperty("关联对账批次号")
    private String relatedBatchNo;
    
    @ApiModelProperty("结算单号")
    private String docNo;
    
    @ApiModelProperty("结算单含税金额")
    private BigDecimal stmtAmt;
}