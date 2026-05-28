package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 费用关联关系表
 * @author xinpu
 * @TableName diff_form_fee_association
 */
@ApiModel("费用关联关系表")
@TableName(value = "diff_form_fee_association")
@Data
public class DiffFormFeeAssociation extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("销售组织代码")
    private String salesOrg;

    @ApiModelProperty("事业部代码")
    private String bu;

    @ApiModelProperty("客户代码")
    private String cust;

    private String businessId;

    @ApiModelProperty("行项目序号")
    private BigDecimal itemIndex;

    @ApiModelProperty("费用金额")
    private BigDecimal feeAmount;

    @ApiModelProperty("关联业务单号")
    private String relationBusId;

    @ApiModelProperty("关联行项目id")
    private BigDecimal relationItemIndex;

    @ApiModelProperty("关联行的费用金额")
    private BigDecimal reFeeAmount;

    @ApiModelProperty("当前已被关联金额")
    private BigDecimal paidAmount;

    @ApiModelProperty("本次返还金额")
    private BigDecimal currAmount;

    @ApiModelProperty("事业部")
    private String relationBu;

    @ApiModelProperty("事业部名称")
    @TableField(exist = false)
    private String relationBuTxt;

    @ApiModelProperty("关联行项目序号")
    private BigDecimal relationItemSeq;

    @ApiModelProperty("关联行费用名称")
    private String relationExpenseName;

    @ApiModelProperty("关联行的费用金额不含税")
    @TableField(value = "relation_buckle_amount_notax")
    private BigDecimal relationBuckleAmountNotax;

    @ApiModelProperty("关联行的费用金额含税")
    @TableField(value = "relation_buckle_amount")
    private BigDecimal relationBuckleAmount;

    @ApiModelProperty("关联行的拆分金额")
    @TableField(value = "relation_split_amount")
    private BigDecimal relationSplitAmount;




    @ApiModelProperty("关联行项目序号")
    private BigDecimal itemSeq;

    @ApiModelProperty("关联行费用名称")
    private String expenseName;

    @ApiModelProperty("关联行的费用金额不含税")
    @TableField(value = "buckle_amount_notax")
    private BigDecimal buckleAmountNotax;

    @ApiModelProperty("关联行的费用金额含税")
    @TableField(value = "buckle_amount")
    private BigDecimal buckleAmount;

    @ApiModelProperty("关联行的拆分金额")
    @TableField(value = "split_amount")
    private BigDecimal splitAmount;


}