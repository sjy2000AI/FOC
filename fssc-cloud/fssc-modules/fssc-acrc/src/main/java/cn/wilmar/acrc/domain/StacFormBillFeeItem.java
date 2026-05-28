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
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 账扣费用明细表
 * @author xinpu
 * @TableName stac_form_bill_fee_items
 */
@ApiModel(value ="账扣费用明细表")
@TableName(value ="stac_form_bill_fee_item")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormBillFeeItem extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("父id（回款明细获取流程账扣行ID）")
    private Long parentId;

    @ApiModelProperty("业务单号")
    private String businessId;

    @ApiModelProperty("行项目序号")
    private BigDecimal itemIndex;

    @ApiModelProperty("账单扣费名称")
    private String deductionName;

    @ApiModelProperty("扣费金额（含税）")
    private BigDecimal deductionAmount;

    @ApiModelProperty("门店")
    private String storeName;

    @ApiModelProperty("账扣单号")
    private String deductionNo;

    @ApiModelProperty("扣费区间")
    private String deductionInterval;

    @ApiModelProperty("账扣备注")
    private String deductionRemark;

    @ApiModelProperty("结算单号")
    private String docNo;

    @ApiModelProperty("成本中心")
    private String costCenter;

    @ApiModelProperty("成本中心描述")
    private String costCenterTxt;

    @ApiModelProperty("拆分金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal splitAmount;

    @ApiModelProperty("拆分原始行")
    private BigDecimal splitOriginalIndex;

    @ApiModelProperty("是否有拆分行")
    private int hasSplit;

    @ApiModelProperty("扣款类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deductionType;

    @ApiModelProperty("费用投入小类")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String costSubtype;

    @ApiModelProperty("费用投入小类描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String costSubtypeTxt;

    @ApiModelProperty("act 单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String actNo;

    @ApiModelProperty("act&cbpa 明细编码")
    @TableField(exist = false)
    private String actDetailNo;

    @ApiModelProperty("费用类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String costCategory;

    @ApiModelProperty("费用类型名称")
    @TableField(exist = false)
    private String costCategoryTxt;

    @ApiModelProperty("物料大类编码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String bigClass;

    @ApiModelProperty("物料大类描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String bigClassTxt;

    @ApiModelProperty("物料中类")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String midClass;

    @ApiModelProperty("物料中类描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String midClassTxt;

    @ApiModelProperty("合同条款编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsId;

    @ApiModelProperty("合同内部审批单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractOrderId;

    @ApiModelProperty("合同条款附加编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsSubId;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ApiModelProperty("合同费用开始日期")
    private Date contractStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ApiModelProperty("合同费用截止日期")
    private Date contractEndDate;

    @ApiModelProperty("合同费用名称（合同条款内容）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsType;

    @ApiModelProperty("合同费用可扣金额")
    private BigDecimal contractDeductibleAmount;

    @ApiModelProperty("是否建立映射")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer mappingFlag;

    @ApiModelProperty("返利达成坎级")
    private BigDecimal rebateTier;

    @ApiModelProperty("附件编码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String attachmentId;

    @ApiModelProperty("附件数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer attachmentNum;

    @ApiModelProperty("关联对账批次号")
    @TableField(exist = false)
    private String relatedAccountBatchNo;

    @ApiModelProperty("关联核销单号")
    @TableField(exist = false)
    private String relatedWriteOffNo;

    @ApiModelProperty("关联错扣审批单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String relatedReductionNo;

    @ApiModelProperty("关联特殊红字单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String relatedCreditInvoiceNo;

    @ApiModelProperty("已解决金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal resolvedAmount;

    @ApiModelProperty("解决状态 0-未解决，1-已解决，3-部分解决")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private int resolvedStatus;
    
    @ApiModelProperty("解决日期")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date resolvedDate;

    @ApiModelProperty("原因分类")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String reasonType;
    
    @ApiModelProperty("初始的扣款类型")
    @TableField(fill = FieldFill.INSERT)
    private String initDeductionType;
    
    @ApiModelProperty("处理方式")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String handMethod;

    @ApiModelProperty("核销单号")
    @TableField(exist = false)
    private String writeOffNo;

    @ApiModelProperty("账扣凭证编号")
    @TableField(exist = false)
    private String belnrJz;
    
    @ApiModelProperty("账扣凭证行项目")
    @TableField(exist = false)
    private String buzeiJz;

    @ApiModelProperty("账扣凭证财年")
    @TableField(exist = false)
    private String gjahrJz;

    @ApiModelProperty("账扣凭证返回消息")
    @TableField(exist = false)
    private String msgJz;

    @ApiModelProperty("账扣凭证编号-反向")
    @TableField(exist = false)
    private String belnrJzFx;

    @ApiModelProperty("账扣凭证行项目-反向")
    @TableField(exist = false)
    private String buzeiJzFx;

    @ApiModelProperty("账扣凭证财年-反向")
    @TableField(exist = false)
    private String gjahrJzFx;

    @ApiModelProperty("账扣凭证返回消息-反向")
    @TableField(exist = false)
    private String msgJzFx;

    @ApiModelProperty("账扣凭证编号-更新")
    @TableField(exist = false)
    private String belnrZk;

    @ApiModelProperty("账扣凭证行项目-更新")
    @TableField(exist = false)
    private String buzeiZk;

    @ApiModelProperty("账扣凭证财年-更新")
    @TableField(exist = false)
    private String gjahrZk;

    @ApiModelProperty("账扣凭证返回消息-更新")
    @TableField(exist = false)
    private String msgZk;

    @ApiModelProperty("直销预提凭证编号")
    @TableField(exist = false)
    private String belnrYt;

    @ApiModelProperty("直销预提凭证行项目")
    @TableField(exist = false)
    private String buzeiYt;

    @ApiModelProperty("直销预提凭证财年")
    @TableField(exist = false)
    private String gjahrYt;

    @ApiModelProperty("直销预提凭证返回消息")
    @TableField(exist = false)
    private String msgYt;

    @ApiModelProperty("清账-直销预提凭证编号")
    @TableField(exist = false)
    private String belnrQzYt;

    @ApiModelProperty("清账-直销预提凭证行项目")
    @TableField(exist = false)
    private String buzeiQzYt;

    @ApiModelProperty("清账-直销预提凭证返回消息")
    @TableField(exist = false)
    private String msgQzYt;

    @ApiModelProperty("清账-账扣凭证编号")
    @TableField(exist = false)
    private String belnrQzZk;

    @ApiModelProperty("清账-账扣凭证编号行项目")
    @TableField(exist = false)
    private String buzeiQzZk;

    @ApiModelProperty("清账-账扣凭证返回消息")
    @TableField(exist = false)
    private String msgQzZk;
    
    @ApiModelProperty("合同条款扣费方式：01-有条件返利")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsCostType;
    
    @ApiModelProperty("合同条款费用分类：01-合约内费用 02-合约内标准")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contractTermsSimplify;

    @ApiModelProperty("达成条件是否需人工确认：01 是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String rebateNeedConfirm;

    @ApiModelProperty("记账标识：0-账扣，1-反向，2-更新")
    private Integer jzFlag;

    @ApiModelProperty("清账标识：0-预提清账，1-账扣清账")
    private Integer qzFlag;
    
    // 下面字段为前端和导出的特用字段
    @ApiModelProperty("扣款类型描述")
    @TableField(exist = false)
    private String deductionTypeTxt;

    @ApiModelProperty("处理方式描述")
    @TableField(exist = false)
    private String handMethodTxt;

    @ApiModelProperty("原因分类描述")
    @TableField(exist = false)
    private String reasonTypeTxt;

    @ApiModelProperty("账扣费用凭证号-前端显示")
    @TableField(exist = false)
    private String belnr;

    @ApiModelProperty("记账返回消息-前端显示")
    @TableField(exist = false)
    private String belnrMsg;

    @ApiModelProperty("清账返回消息-前端显示")
    @TableField(exist = false)
    private String belnrQzMsg;

    @ApiModelProperty("所属单据事业部代码")
    @TableField(exist = false)
    private String bu;

    @ApiModelProperty("所属单据事业部名称")
    @TableField(exist = false)
    private String buTxt;

    @ApiModelProperty("待关联金额（扣费金额或拆分金额 - 已解决金额）")
    @TableField(exist = false)
    private BigDecimal pendingRelateAmount;
    
    @ApiModelProperty("提交报销金额")
    private BigDecimal writeOffAmount;
    
    @ApiModelProperty("差异确认标识：0-否 1-是")
    private Integer discrepancyConfirmFlag;

    @ApiModelProperty("厂编编码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String csCode;

    @ApiModelProperty("厂编名称")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String csName;

    @ApiModelProperty("ACT单流程类型（E02/E07/E11/E17）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String actProcType;

    @ApiModelProperty("ACT单费用类型（DS-直销费;PT-促销费）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String actExpenseType;
    
    @ApiModelProperty("ACT单产线编码")
    private String actPrdLineCode;

    @ApiModelProperty("展示顺序（用于前端固化排序）")
    private int displayOrder;
    
    @ApiModelProperty("拆分原始行ID")
    private Long splitOriginalId;
    
    @ApiModelProperty("活动单开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date actStartDate;

    @ApiModelProperty("活动单截止日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date actEndDate;

    @ApiModelProperty("活动单费用投入小类编码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String actCostSubtype;

    @ApiModelProperty("活动单费用投入小类名称")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String actCostSubtypeTxt;

    @ApiModelProperty("CBPA 归属项目组")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String cbpaProjectGroup;

    @ApiModelProperty("ACT 月")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String actMonth;
    
    @ApiModelProperty(value = "信贷范围")
    private String kkber;

    @ApiModelProperty("扣费差异审批单formId")
    @TableField(exist = false)
    private Integer relateDeductionFormId;

    @ApiModelProperty("是否手工关联报销单：0-否 1-是，初始为空")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isManualRelateReimb;

    @ApiModelProperty("关联的活动单明细")
    @TableField(exist = false)
    private List<StacFormBillFeeAct> actList;

    @ApiModelProperty("是否生成调整凭证 0-否 1-是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isAdjustVoucher;

    @ApiModelProperty("是否预提凭证 0-否 1-是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isProvisionVoucher;

    @ApiModelProperty("是否过度凭证 0-否 1-是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isTransitionVoucher;
}