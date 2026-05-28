package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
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
 * 回款明细获取流程抬头表
 * @TableName acrc_form_payment_collection_head
 */
@TableName(value ="acrc_form_payment_collection_head")
@ApiModel(value = "AcrcFormPaymentCollectionHead", description = "回款明细获取流程抬头表")
@Data
public class AcrcFormPaymentCollectionHead extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 序号
     */
    @ApiModelProperty(value = "序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务单号
     */
    @ApiModelProperty(value = "业务单号")
    private String businessId;

    /**
     * 发票金额合计
     */
    @ApiModelProperty(value = "发票金额合计")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal totalInvoiceAmount;

    /**
     * 账扣金额合计
     */
    @ApiModelProperty(value = "账扣金额合计")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal totalZkAmount;

    @ApiModelProperty(value = "回款明细信息来源")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String inforSources;

    @ApiModelProperty(value = "清账流程业务单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String stacBusinessId;

    @ApiModelProperty(value = "金额合计", notes = "金额合计：账扣金额为正数=发票金额合计-账扣金额合计；账扣金额为负数=发票金额合计+账扣金额合计")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "是否来自清账流程", notes = "0:否;1:是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer fromStacFlag;

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer existAccountDeduction;

}
