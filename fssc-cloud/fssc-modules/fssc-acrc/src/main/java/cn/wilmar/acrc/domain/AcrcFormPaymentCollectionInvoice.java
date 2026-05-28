package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 回款明细获取流程发票信息
 * @TableName acrc_form_payment_collection_invoice
 */
@TableName(value ="acrc_form_payment_collection_invoice")
@ApiModel(value = "AcrcFormPaymentCollectionInvoice", description = "回款明细获取流程账扣信息")
@Data
public class AcrcFormPaymentCollectionInvoice extends BaseEntity implements Serializable {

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
     * 金税发票号
     */
    @ApiModelProperty(value = "金税发票号")
    @Excel(name = "金税发票号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String vatNum;

    /**
     * 结算单号
     */
    @ApiModelProperty(value = "结算单号")
    @Excel(name = "结算单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String docNo;

    /**
     * 发票金额（含税）
     */
    @ApiModelProperty(value = "发票金额（含税）")
    @Excel(name = "发票金额（含税）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal vatAmount;

    /**
     * 是否部分清账，1是，0否
     */
    @ApiModelProperty(value = "是否部分清账，1是，0否")
    @Excel(name = "是否部分清账，1是，0否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer partStac;

    /**
     * 清账金额
     */
    @ApiModelProperty(value = "清账金额")
    @Excel(name = "清账金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal clearAmount;

    /**
     * 金税发票日期
     */
    @ApiModelProperty(value = "金税发票日期")
    @Excel(name = "金税发票日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date vatDate;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String salesOrg;

    @ApiModelProperty(value = "销售组织描述")
    @Excel(name = "销售组织")
    @TableField(exist = false)
    private String salesOrgTxt;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String kkber;

    @ApiModelProperty(value = "信贷范围描述")
    @Excel(name = "信贷范围")
    @TableField(exist = false)
    private String kkberTxt;

    /**
     * 客户
     */
    @ApiModelProperty(value = "客户")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String cust;

    @ApiModelProperty(value = "客户描述")
    @Excel(name = "客户")
    @TableField(exist = false)
    private String custTxt;

    @ApiModelProperty(value = "事业部")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String bu;

    @ApiModelProperty(value = "事业部描述")
    @Excel(name = "事业部")
    @TableField(exist = false)
    private String buTxt;

    @ApiModelProperty(value = "清账流程业务单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String stacBusinessId;

    @ApiModelProperty(value = "是否包含尾差，1包含，0不包含")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer hasLimitAmount;

    @ApiModelProperty(value = "是否包含尾差描述")
    @TableField(exist = false)
    private String hasLimitAmountTxt;

    @ApiModelProperty(value = "清账数据编号",notes = "单清账数据编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String subProcBusid;

    @ApiModelProperty(value = "调用SAP服务时传送的行号",notes = "调用SAP服务时传送的行号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String toeccLinenum ;

    @ApiModelProperty(value = "共享修正金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal shareAmount;

    @ApiModelProperty(value = "sap记账清账接口返回type",notes = "sap记账清账接口返回type")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String toeccType ;

    @ApiModelProperty(value = "sap接口返回消息",notes = "sap接口返回消息")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String toeccMsg ;

    @ApiModelProperty(value = "sap记账返回type",notes = "sap记账返回type")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String toeccTypeJz;

    @ApiModelProperty(value = "sap记账返回消息",notes = "sap记账返回消息")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String toeccMsgJz;

    @ApiModelProperty(value = "清账凭证编号",notes = "清账凭证编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String belnrQz ;

    @ApiModelProperty(value = "清账凭证财年",notes = "清账凭证财年")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String gjahrQz ;

    @ApiModelProperty(value = "记账凭证编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String belnrZq;

    @ApiModelProperty(value = "记账凭证财年")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String gjahrZq ;

    @ApiModelProperty(value = "通过记账凭证返回凭证号、预提号生产SID,用于冲销操作")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String sid;

    @ApiModelProperty(value = "SAP入账日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date vbelnDate;

    @ApiModelProperty(value = "SAP发票金额（含税）")
    @Excel(name = "SAP发票金额（含税）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal sapVatAmount;

    @TableField(exist = false)
    @ApiModelProperty(value = "用于记录行项目中使用的金额")
    private BigDecimal usedAmount;

    @TableField(exist = false)
    private Integer payId ;

    @TableField(exist = false)
    @ApiModelProperty(value = "单据类型",notes = "单据类型1金税票号")
    private String doctyp;

}
