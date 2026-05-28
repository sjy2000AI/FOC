package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 回款明细获取流程账扣信息
 * @TableName acrc_form_payment_collection_zk
 */
@TableName(value ="acrc_form_payment_collection_zk")
@ApiModel(value = "AcrcFormPaymentCollectionZk", description = "回款明细获取流程账扣信息")

@Data
public class AcrcFormPaymentCollectionZk extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 序号
     */
    @ApiModelProperty(value = "序号")
    @TableId(type = IdType.AUTO)
    private Long id;


    @ApiModelProperty(value = "行项目序号")
    @TableField(exist = false)
    private Long itemIndex;

    /**
     * 业务单号
     */
    @ApiModelProperty(value = "业务单号")
    @Excel(name = "业务单号")
    private String businessId;

    /**
     * 账单扣费名称
     */
    @ApiModelProperty(value = "账单扣费名称")
    @Excel(name = "账单扣费名称")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deductionName;

    /**
     * 扣费金额（含税）
     */
    @ApiModelProperty(value = "扣费金额（含税）")
    @Excel(name = "扣费金额（含税）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal deductionAmount;

    /**
     * 结算单号
     */
    @ApiModelProperty(value = "结算单号")
    @Excel(name = "结算单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String docNo;

    /**
     * 账扣单号
     */
    @ApiModelProperty(value = "账扣单号")
    @Excel(name = "账扣单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deductionNo;

    /**
     * 账扣备注
     */
    @ApiModelProperty(value = "账扣备注")
    @Excel(name = "账扣备注")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deductionRemark;

    /**
     * 门店
     */
    @ApiModelProperty(value = "门店")
    @Excel(name = "门店")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String storeName;

    /**
     * 扣费区间
     */
    @ApiModelProperty(value = "扣费区间")
    @Excel(name = "扣费区间")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deductionInterval;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String salesOrg;

    @ApiModelProperty(value = "销售组织名称")
    @Excel(name = "销售组织")
    @TableField(exist = false)
    private String salesOrgTxt;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String kkber;

    @ApiModelProperty(value = "信贷范围名称")
    @Excel(name = "信贷范围")
    @TableField(exist = false)
    private String kkberTxt;

    /**
     * 客户
     */
    @ApiModelProperty(value = "客户")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String cust;

    @ApiModelProperty(value = "客户名称")
    @Excel(name = "客户")
    @TableField(exist = false)
    private String custTxt;

    @ApiModelProperty(value = "事业部")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String bu;

    @ApiModelProperty(value = "事业部名称")
    @Excel(name = "事业部")
    @TableField(exist = false)
    private String buTxt;

    @ApiModelProperty(value = "清账流程业务单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String stacBusinessId;

    @ApiModelProperty(value = "清账数据编号",notes = "单清账数据编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String subProcBusid;

    @ApiModelProperty(value = "账扣处理流程业务单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String zkBusinessId;

    @ApiModelProperty(value = "清账客户")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String stacCust;

    @ApiModelProperty(value = "账扣凭证编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String belnrZk;

    @ApiModelProperty(value = "账扣凭证会计年度")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String gjahrZk;

    @ApiModelProperty(value = "清账凭证编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String belnrQz;

    @ApiModelProperty(value = "清账凭证会计年度")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String gjahrQz;

    @ApiModelProperty(value = "单据类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String docType;

    @ApiModelProperty(value = "清账客户名称")
    @TableField(exist = false)
    private String stacCustTxt;

}
