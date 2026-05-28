package cn.wilmar.acrc.domain;

import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 票折流程物料分摊表
 * @author xinpu
 * @TableName diff_form_bill_mrtl
 */
@ApiModel("票折流程物料分摊数据")
@TableName(value = "diff_form_bill_mrtl")
@Data
public class DiffFormBillMrtl extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务单号")
    private String businessId;

    @ApiModelProperty("行项目序号;默认费用行项目，拆分从小数点第6位开始计数")
    private BigDecimal itemIndex;

    @ApiModelProperty("对账批次号")
    private String batchNo;

    @ApiModelProperty("商联流水号")
    private String slNo;

    @ApiModelProperty("拆分原始行")
    private BigDecimal splitOriginalIndex;

    @ApiModelProperty("实扣金额")
    private BigDecimal buckleAmount;

    @ApiModelProperty("拆分金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal splitAmount;

    @ApiModelProperty("物料")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mrtl;

    @ApiModelProperty("物料描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mrtlTxt;

    @ApiModelProperty("物料税率")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal mrtlTax;

    @ApiModelProperty("折前金额（含税）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal priceBefDisc;

    @ApiModelProperty("折后金额（含税）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal priceAftDisc;

    @ApiModelProperty("业务原因")
    private String busiReason;

    @ApiModelProperty("业务原因描述")
    private String busiReasonTxt;

    @ApiModelProperty(" sap订单原因")
    private String orderReason;

    @ApiModelProperty(" 订单原因描述")
    private String orderReasonTxt;

    @ApiModelProperty("分销渠道")
    private String vtweg;

    @ApiModelProperty("分销渠道名称")
    private String vtwegTxt;

    @ApiModelProperty("信贷控制范围-事业部（产线）")
    private String kkber;

    @ApiModelProperty("信贷控制范围名称")
    private String kkberTxt;

    @ApiModelProperty("生产线-产品组")
    private String prodLine;

    @ApiModelProperty("生产线名称")
    private String prodLineTxt;

    @ApiModelProperty("价格组")
    private String priceGrp;

    @ApiModelProperty(value = "是否贸易订单：X对应：02-贸易厂编；空时：01-正常厂编")
    private String mydd;

    @ApiModelProperty("币种")
    private String currency;

    @ApiModelProperty("厂编编码")
    private String csCode;

    @ApiModelProperty("厂编描述")
    private String csText;

    @ApiModelProperty("票折原始物料")
    private String feeMrtl;

    @ApiModelProperty("费用税率")
    private BigDecimal feeTax;

    @ApiModelProperty("是否显示拆分按钮-拆分原始行才显示")
    private boolean showSplit;

    @ApiModelProperty("是否有拆分行")
    private boolean hasSplit;

    @ApiModelProperty("送达方")
    private String sendTo;

    @ApiModelProperty("分组编码")
    private Integer groupNo;

    @ApiModelProperty("数据处理类型：0待分摊；1已分摊")
    private Integer dataHandleType;

    @ApiModelProperty(value = "折扣率")
    private BigDecimal deductPoint;

    @ApiModelProperty("费用产线-自动分摊物料用")
    @JsonIgnore
    @TableField(exist = false)
    private String costProdLine;

    @ApiModelProperty("待分摊金额-自动分摊物料用")
    @JsonIgnore
    @TableField(exist = false)
    private BigDecimal amountForAutoShare;

    @ApiModelProperty("虚拟序号：待分摊=行项目序号；已分摊=拆分原始行序号")
    @TableField(exist = false)
    private BigDecimal virtualIndex;

    // 借贷项数据-借贷项数据表
    @ApiModelProperty(value = "借贷项sap凭证号")
    @Excel(name = "借贷项凭证号")
    @TableField(exist = false)
    private String yhsoVbeln;

    @ApiModelProperty(value = "借贷项凭证日期")
    @Excel(name = "借贷项凭证日期", width = 30, dateFormat = "yyyy-MM-dd")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date vbelnDate;

    @ApiModelProperty(value = "开票凭证号")
    @Excel(name = "开票凭证号")
    @TableField(exist = false)
    private String vf01Invoice;

    @ApiModelProperty(value = "开票凭证日期")
    @Excel(name = "开票凭证日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(exist = false)
    private Date vf01InvoiceDate;

    @ApiModelProperty(value = "借贷项凭证处理消息")
    @Excel(name = "借贷项凭证处理消息")
    @TableField(exist = false)
    private String yhsoMessage;

    @ApiModelProperty(value = "开票凭证处理消息")
    @Excel(name = "开票凭证处理消息")
    @TableField(exist = false)
    private String vf01InvoiceMsg;

    @ApiModelProperty(value = "手工选择物料信息")
    @TableField(exist = false)
    private BillAutoMrtlDto handleMrtlData;
}