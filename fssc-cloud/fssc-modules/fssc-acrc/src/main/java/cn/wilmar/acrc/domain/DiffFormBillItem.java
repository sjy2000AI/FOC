package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 票折流程费用行项目表
 *
 * @author xinpu
 * @TableName diff_form_bill_item
 */
@ApiModel("票折流程费用行项目数据")
@TableName(value = "diff_form_bill_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiffFormBillItem extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务单号")
    private String businessId;

    @ApiModelProperty("行项目序号")
    private BigDecimal itemIndex;

    @ApiModelProperty("对账批次号")
    private String batchNo;

    @ApiModelProperty("商联流水号")
    private String slNo;

    @ApiModelProperty("费用名称")
    private String expenseName;

    @ApiModelProperty("转换后费用名称")
    private String convertCostName;

    @ApiModelProperty("修正费用名称")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String updateCostName;

    @ApiModelProperty("实扣金额-折后含税")
    private BigDecimal buckleAmount;

    @ApiModelProperty("实扣金额-对账比较金额")
    private BigDecimal batchAmount;

    @ApiModelProperty("拆分金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal splitAmount;

    @ApiModelProperty("扣款类型(01:错扣；03:暂扣款；99:非错扣)")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deductionType;

    @ApiModelProperty("扣款类型描述")
    @TableField(exist = false)
    private String deductionTypeTxt;

    @ApiModelProperty("差异承担方")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String bear;

    @ApiModelProperty("税率")
    private BigDecimal tax;

    @ApiModelProperty("修正税率")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal upateTax;

    @ApiModelProperty("处理方式(01:合同费用；02:EPM报销；03:结算单返还；04:关联企业借贷项)")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String refundType;

    @ApiModelProperty("处理方式描述")
    @TableField(exist = false)
    private String refundTypeTxt;

    @ApiModelProperty("是否扣费差异审批")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private boolean diffApprove;

    @ApiModelProperty("扣费差异审批流程号")
    private String diffApproveBid;

    @ApiModelProperty("act单号")
    private String actNo;

    @ApiModelProperty("act&cbpa明细编码")
    private String actDetailNo;

    @ApiModelProperty("epm报销单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String epmBusinessId;

    @ApiModelProperty("epm审批状态")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String epmStatus;

    @ApiModelProperty("修正epm单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String updateEpmBid;

    @ApiModelProperty("原因分类")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String reasonType;

    @ApiModelProperty("原因分类名称")
    @TableField(exist = false)
    private String reasonTypeTxt;

    @ApiModelProperty("关联企业借贷项单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String relatedEnterpriseBid;

    @ApiModelProperty("售达方代码")
    private String saleTo;

    @ApiModelProperty("售达方名称")
    private String saleToTxt;

    @ApiModelProperty("单据编号/结算单号")
    private String docNo;

    @ApiModelProperty("费用产线")
    private String costProdLine;

    @ApiModelProperty("物料")
    private String mrtl;

    @ApiModelProperty("物料描述")
    private String mrtlTxt;

    @ApiModelProperty("费用税率")
    private BigDecimal costTax;

    @ApiModelProperty("费用单号")
    private String expenseNo;

    @ApiModelProperty("备注")
    private String comments;

    @ApiModelProperty("合同费用开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date contractStartDate;

    @ApiModelProperty("合同费用截止日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date contractEndDate;

    @ApiModelProperty(value = "冲销金额是否正确", notes = "原始行冲销金额=订单原因为950/974的拆分行（若无拆分则取原始行）的实扣金额，1-true；0-false")
    private boolean offsetAmountCorrect;

    @ApiModelProperty(value = "是否卖场一次性扣除", notes = "默认否")
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer marketOnceDeduction;

    @ApiModelProperty("数据处理类型(Tab页签)：1-待确认；0-已取消")
    private Integer dataHandleType;

    @ApiModelProperty("拆分原始行")
    private BigDecimal splitOriginalIndex;

    @ApiModelProperty("业务原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String busiReason;

    @ApiModelProperty("业务原因描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String busiReasonTxt;

    @ApiModelProperty("sap订单原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderReason;

    @ApiModelProperty("sap订单原因描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderReasonTxt;

    @ApiModelProperty("取消数据状态：0-待更新，1-已更新")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer cancelStatus;

    @ApiModelProperty("是否有拆分行")
    private boolean hasSplit;

    @ApiModelProperty("分组编码")
    private Integer groupNo;

    @ApiModelProperty("冲销金额")
    @TableField(exist = false)
    private BigDecimal offsetAmount;

    @ApiModelProperty("差异承担方描述")
    @TableField(exist = false)
    private String bearTxt;

    @ApiModelProperty("扣费金额（不含税）")
    @TableField("buckle_amount_notax")
    private BigDecimal buckleAmountNoTax;

    @ApiModelProperty("是否合同费用")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer contractFeeFlag;

    @ApiModelProperty("合同条款编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsId;

    @ApiModelProperty("合同费用名称")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsType;

    @ApiModelProperty("合同费用可扣金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal contractDeductibleAmount;

    @ApiModelProperty("费用投入小类")
    @TableField(value = "cost_subtype", updateStrategy = FieldStrategy.IGNORED)
    private String costSubType;

    @ApiModelProperty("费用投入小类名称")
    @TableField(value = "cost_subtype_txt", updateStrategy = FieldStrategy.IGNORED)
    private String costSubTypeTxt;

    @ApiModelProperty("是否建立映射")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer mappingFlag;

    @ApiModelProperty("合同条款附加编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsSubId;

    @ApiModelProperty("内部审批单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderId;

    @ApiModelProperty(value = "附件数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer attachNum;

    @ApiModelProperty(value = "业务定义的附件类型", notes = "标识前端表单附件所属的栏位")
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String fileBussType;

    @ApiModelProperty(value = "费用分类", notes = "2.0是否简化流程")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String simplify;

    @ApiModelProperty(value = "扣费差异审批状态", notes = "0-审批中，1-审批完成，3-作废，5-草稿状态")
    @TableField(exist = false)
    private String diffApproveStatus;

    @ApiModelProperty(value = "费用类型", notes = "01-返利费用;02-直销费用;03-营销费用")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String costCategory;

    @ApiModelProperty(value = "费用类型描述", notes = "01-返利费用;02-直销费用;03-营销费用")
    @TableField(exist = false)
    private String costCategoryTxt;

    @ApiModelProperty(value = "已解决金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal resolvedAmount;

    @ApiModelProperty(value = "是否已解决(0-未解决，1-已解决)")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer resolvedFlag;

    @ApiModelProperty(value = "厂编")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String cscode;

    @ApiModelProperty(value = "品牌")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String brand;

    @ApiModelProperty(value = "物料中类")
    private String mrtlMidClss;

    @ApiModelProperty("关联扣费差异审批单号")
    @TableField(exist = false)
    private String relateDeductionBizId;

    @ApiModelProperty("扣费差异审批单formId")
    @TableField(exist = false)
    private Integer relateDeductionFormId;

    @ApiModelProperty("合同冲销凭证号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractCxVoucher;

    @ApiModelProperty("合同编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractId;

    @ApiModelProperty("合同约定条款")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsTxt;

    @ApiModelProperty("合同扣费方式")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractCostType;

    @ApiModelProperty("达成坎级")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal rebateTier;

    @ApiModelProperty("达成比例")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal rebateRate;

    @ApiModelProperty("达成条件是否需人工确认")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String rebateNeedConfirm;

    @ApiModelProperty(value = "审批单年份")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractAppYear;

    @ApiModelProperty("原始费用区间是否为空")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer periodEmptyFlag;

    @ApiModelProperty("扣费金额超过合同费用可扣金额标识")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer overDeductibleFlag;

    @ApiModelProperty("手动维护关联单号标记")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer manualReimbFlag;

    @ApiModelProperty("手动维护借贷项标记")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer manualLoanFlag;

    @ApiModelProperty("解决日期")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date resolvedDate;
}
