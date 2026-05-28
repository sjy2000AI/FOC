package cn.wilmar.acrc.api.domain;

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
import java.util.Date;

/**
 * @Description: 对账业务表头数据
 * @Author: xinpu
 * @Date: 2024-01-16 15:01
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormBatchHead", description = "对账业务表头数据")
@TableName(value = "diff_form_batch_head")
@Data
public class DiffFormBatchHead extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "销售组织")
    private String salesOrg;

    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "事业部名称")
    private String buTxt;

    @ApiModelProperty(value = "客户")
    private String cust;

    @ApiModelProperty(value = "客户名称")
    private String custTxt;

    @ApiModelProperty(value = "集团")
    private String grp;

    @ApiModelProperty(value = "集团名称")
    private String grpTxt;

    @ApiModelProperty(value = "系统")
    private String sys;

    @ApiModelProperty(value = "系统名称")
    private String sysTxt;

    @ApiModelProperty(value = "对账方式")
    private String balanceAccountRule;

    @ApiModelProperty(value = "对账方式描述")
    private String balanceAccountRuleTxt;

    @ApiModelProperty(value = "对账比较金额")
    private String balanceAmountType;

    @ApiModelProperty(value = "对账比较金额描述")
    private String balanceAmountTypeTxt;

    @ApiModelProperty(value = "数量单位比较", notes = "吨，箱，最小单位和提单单位")
    private String isCompareAmount;

    @ApiModelProperty(value = "最新的对账方式")
    private String latestRule;

    @ApiModelProperty(value = "最新的对账方式描述")
    private String latestRuleTxt;

    @ApiModelProperty(value = "最新对账规则是否确认", notes = "0-未确认，1-已确认")
    private int latestRuleFlag;

    @ApiModelProperty(value = "最新对账规则确认人")
    private String latestRuleApprover;

    @ApiModelProperty(value = "最新对账规则确认时间")
    private Date latestRuleTime;

    @ApiModelProperty(value = "客户组3编码")
    private String kvgr3;

    @ApiModelProperty(value = "客户小类")
    private String zkhxldm;

    @ApiModelProperty(value = "销售地区编码")
    private String bzirk;

    @ApiModelProperty(value = "虚拟销售组织")
    private String virtualVkorg;

    @ApiModelProperty(value = "前置流程标识", notes = "0-非前置流程，1-前置流程")
    private int advance;

    @ApiModelProperty(value = "差异总金额")
    private BigDecimal totalDiff;

    @ApiModelProperty(value = "低验总金额")
    private BigDecimal totalDiffLow;

    @ApiModelProperty(value = "尾差外低验总金额")
    private BigDecimal totalDiffLowNotail;

    @ApiModelProperty(value = "特价时间差总金额")
    private BigDecimal totalDiffSotime;

    @ApiModelProperty(value = "退货差异总金额")
    private BigDecimal totalDiffReturn;

    @ApiModelProperty(value = "做单有误总金额")
    private BigDecimal totalDiffErrOrder;

    @ApiModelProperty(value = "价格有误总金额")
    private BigDecimal totalDiffErrPrice;

    @ApiModelProperty(value = "真实错扣总金额")
    private BigDecimal totalDiffRealError;

    @ApiModelProperty(value = "客户结算总金额")
    private BigDecimal totalMatchAmount;

    @ApiModelProperty(value = "结算尾差金额")
    private BigDecimal totalSettlementTail;

    @ApiModelProperty(value = "是否需要关联价策", notes = "0-false,1-true")
    private int rppiFlag;

    @ApiModelProperty(value = "借贷项是否创建完成", notes = "0-false,1-true")
    private int loanStatus;

    @ApiModelProperty(value = "是否都为尾差", notes = "0-false,1-true")
    private int allTailFlag;

    @ApiModelProperty(value = "业务员域账号")
    private String saleEmployees;

    @ApiModelProperty(value = "回写对账批次标识", notes = "0-不回写,1-准备回写，2-已回写，3-回写失败")
    private int backBatchFlag;

    @ApiModelProperty(value = "回写对账批次标识描述", notes = "0-不回写,1-准备回写，2-已回写，3-回写失败")
    @TableField(exist = false)
    private String backBatchFlagTxt;

    @ApiModelProperty(value = "是否需要调借贷项", notes = "0-false, 1-true")
    private boolean loanFlag;

    // 量差重出结算处理逻辑 USER STORY 139025	TASK 139420
    @ApiModelProperty(value = "是否整单重出结算", notes = "0-false, 1-true")
    private boolean resettlementFlag;
    
    // 票折相关字段：是否包含合同费用和对账批次收退货对账完成 TASK 134756 20241217
    @ApiModelProperty(value = "是否包含合同费用", notes = "订单原因为950/974的行，1-true；0-false")
    private boolean contractFee;

    @ApiModelProperty(value = "对账批次收退货对账完成", notes = "每一行的收退货都是已匹配状态，且不含已取消待更新数据，1-true；0-false")
    private Integer batchRgrCompleted;

    @ApiModelProperty(value = "实扣金额合计（折后含税金额）")
    private BigDecimal billTotalBuckleAmount;

    @ApiModelProperty(value = "实扣金额合计（对账比较金额）")
    private BigDecimal billTotalBuckleBatch;

    @ApiModelProperty(value = "准备推送借贷项标识，0-不推送，1-准备推送，2-推送完成，3-推送失败")
    private int yhsoFlag;

    @ApiModelProperty(value = "票折费用分摊要求配置ID")
    private Long billDiscountShare;

    @ApiModelProperty(value = "是否物料均已分摊", notes = "0-false, 1-true")
    private boolean completeMrtlFlag;

    @ApiModelProperty(value = "借贷项是否创建完成", notes = "0-false, 1-true")
    private boolean completeLoanFlag;

    @ApiModelProperty(value = "是否业务原因均已匹配", notes = "0-false, 1-true")
    private boolean completeBusiReasonFlag;

    @ApiModelProperty(value = "是否合同条款均已匹配", notes = "0-false, 1-true")
    private boolean completeContractFlag;

    @ApiModelProperty(value = "是否job处理物料分摊等待节点", notes = "0-false, 1-true")
    private boolean jobAutoMrtlFlag;
    
    @ApiModelProperty(value = "对账信息来源")
    @TableField(exist = false)
    private String balanceAccountSource;

    @ApiModelProperty(value = "对账信息来源")
    @TableField(exist = false)
    private String balanceAccountSourceTxt;

    @ApiModelProperty(value = "差异承担方是否存在客户承担修改结算", notes = " 0-false, 1-true")
    private boolean bearModifyFlag;

    @ApiModelProperty(value = "差异承担方是否存在客户承担不改结算", notes = " 0-false, 1-true")
    private boolean bearNoModifyFlag;

    @ApiModelProperty(value = "借贷项回写次数")
    private int attemptNum;

    @ApiModelProperty(value = "尾差外低验总金额-非客诉")
    private BigDecimal totalDiffLowNotailNks;

    @ApiModelProperty(value = "客诉总金额")
    private BigDecimal totalAmountKs;

    @ApiModelProperty(value = "对账数量比较")
    @TableField(exist = false)
    private String balanceCompareNumberType;

    @ApiModelProperty(value = "对账数量比较描述")
    @TableField(exist = false)
    private String balanceCompareNumberTypeTxt;

    @ApiModelProperty(value = "差异原因是否存在客诉", notes = "0-false,1-true")
    private int ksFlag;

    @ApiModelProperty(value = "借贷项数据是否完整", notes = "0-false,1-true")
    private int loanIntegrityFlag;

    @ApiModelProperty(value = "实扣金额合计（折后未税金额）")
    @TableField("total_buckle_amount_notax")
    private BigDecimal totalBuckleAmountNoTax;

    @ApiModelProperty(value = "合同条款冲销是否完成 0-false, 1-true")
    @TableField("complete_writeoff_flag")
    private Integer completeWriteoffFlag;

    @ApiModelProperty(value = "是否需要合同条款冲销 0-false, 1-true")
    @TableField("writeoff_flag")
    private Integer writeoffFlag;

    @ApiModelProperty(value = "结算单号")
    private String settlementNo;

    @ApiModelProperty(value = "是否包含错扣 0-false, 1-true")
    private Integer ckFlag;

    @ApiModelProperty(value = "需人工确认合同费用 0-false, 1-true")
    private Integer contractConfirmFlag;

    @ApiModelProperty(value = "实扣金额大于可扣金额 0-false, 1-true")
    private Integer deductionAmtFlag;

    @ApiModelProperty(value = "所有收退货数据已匹配 0-false, 1-true")
    private Integer rrDataMtchFlag;

    @ApiModelProperty(value = "是否包含暂扣款 0-false, 1-true")
    private Integer zkFlag;

    @ApiModelProperty(value = "修改是否错扣/处理方式 0-false, 1-true")
    private Integer modifyCkFlag;

    @ApiModelProperty(value = "是否手工关联核销单号 0-false, 1-true")
    private Integer manualReimbFlag;

    @ApiModelProperty(value = "成本中心")
    private String costCenter;

    @ApiModelProperty(value = "成本中心名称")
    private String costCenterTxt;

    @ApiModelProperty(value = "是否存在超可扣金额的合同费用 0-false, 1-true")
    private Integer excessAmountFlag;

    @ApiModelProperty(value = "是否新增合同费用（计提） 0-false, 1-true")
    private Integer contractAccrueFlag;

    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    private Integer displayDiscount;

    @ApiModelProperty(value = "审批标记，1为是，0为否", notes = "票折：是否差异处理节点")
    private Integer approveFlag;

}