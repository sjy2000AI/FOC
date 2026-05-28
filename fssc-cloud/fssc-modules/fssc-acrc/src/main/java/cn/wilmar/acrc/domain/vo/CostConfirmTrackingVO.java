package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 费用确认流程跟进表展示 VO
 * 字段名与资产接口返回的实际字段名保持一致，JSONUtil.toBean 可直接反序列化
 *
 * @author xinpu
 * @date 2026/03/31
 */
@Data
@ApiModel(value = "CostConfirmTrackingVO", description = "费用确认流程跟进表展示 VO")
public class CostConfirmTrackingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 单据号 */
    @ApiModelProperty(value = "单据号")
    private String busDocmntnum;

    /** 业务序号 */
    @ApiModelProperty(value = "业务序号")
    private Integer srlnum;

    /** 流程类型编码，如 AR05 */
    @ApiModelProperty(value = "流程类型编码")
    private String procTypCode;

    /** 流程类型描述 */
    @ApiModelProperty(value = "流程类型描述")
    private String procTypDescrptn;

    /** 业务类型编码，如 AR0501 */
    @ApiModelProperty(value = "业务类型编码")
    private String busTypCode;

    /** 业务类型描述 */
    @ApiModelProperty(value = "业务类型描述")
    private String busTypDescrptn;

    /** 公司代码 */
    @ApiModelProperty(value = "公司代码")
    private String cmpnyCode;

    /** 公司名称 */
    @ApiModelProperty(value = "公司名称")
    private String cmpnyDescrptn;

    /** 销售组织代码 */
    @ApiModelProperty(value = "销售组织代码")
    private String salesorgnztnCode;

    /** 销售组织描述 */
    @ApiModelProperty(value = "销售组织描述")
    private String salesorgnztnDescrptn;

    /** 事业部代码 */
    @ApiModelProperty(value = "事业部代码")
    private String buCode;

    /** 事业部描述 */
    @ApiModelProperty(value = "事业部描述")
    private String buDescrptn;

    /** 客户编码 */
    @ApiModelProperty(value = "客户编码")
    private String cstmrCode;

    /** 客户名称 */
    @ApiModelProperty(value = "客户名称")
    private String cstmrDescrptn;

    /** 集团 */
    @ApiModelProperty(value = "集团")
    private String grp;

    /** 系统代码 */
    @ApiModelProperty(value = "系统代码")
    private String sysCode;

    /** 系统描述 */
    @ApiModelProperty(value = "系统描述")
    private String sysDescrptn;

    /** 流程状态，如"审批中" */
    @ApiModelProperty(value = "流程状态")
    private String procSts;

    /** 结算单号 */
    @ApiModelProperty(value = "结算单号")
    private String settlmntOrdernum;

    /** 账单扣费名称 */
    @ApiModelProperty(value = "账单扣费名称")
    private String billDeductionName;

    /** 扣费金额（含税） */
    @ApiModelProperty(value = "扣费金额（含税）")
    private BigDecimal deductionAmtIncl;

    /** 错扣标记描述，如"非错扣" */
    @ApiModelProperty(value = "错扣标记描述")
    private String wrongDeductionFlagDescrptn;

    /** 是否错扣，是/否 */
    @ApiModelProperty(value = "是否错扣")
    private String isWrongDeductionFlag;

    /** 是否开票前置 */
    @ApiModelProperty(value = "是否开票前置")
    private String invcngPreset;

    /** 处理方式描述 */
    @ApiModelProperty(value = "处理方式描述")
    private String hndlWayDescrptn;

    /** 原因分类 */
    @ApiModelProperty(value = "原因分类")
    private String reasnCtgry;

    /** 是否合同内费用描述 */
    @ApiModelProperty(value = "是否合同内费用描述")
    private String isWithincontrFeeDescrptn;

    /** 合同费用名称 */
    @ApiModelProperty(value = "合同费用名称")
    private String contrFeeName;

    /** 费用投入小类编码 */
    @ApiModelProperty(value = "费用投入小类编码")
    private String feeInvstmntSubcateg;

    /** 费用投入小类描述 */
    @ApiModelProperty(value = "费用投入小类描述")
    private String feeInvstmntSubcategDescrptn;

    /** 入账日期，格式 yyyy-MM-dd */
    @ApiModelProperty(value = "入账日期")
    private String amtrcvdDate;

    /** 凭证号 */
    @ApiModelProperty(value = "凭证号")
    private String vchrnum;

    /** 报销单号 */
    @ApiModelProperty(value = "报销单号")
    private String rmbrsmntDocmntnum;

    /** 核销活动单号 */
    @ApiModelProperty(value = "核销活动单号")
    private String actvtyDocmntNum;

    /** 报销单申请日期 */
    @ApiModelProperty(value = "报销单申请日期")
    private String rmbrsmntApplctnTime;

    /** 报销单审批状态 */
    @ApiModelProperty(value = "报销单审批状态")
    private String rmbrsmntProcSts;

    /** 在途核销金额 */
    @ApiModelProperty(value = "在途核销金额")
    private BigDecimal intransVerifcancltnAmt;

    /** 已解决金额 */
    @ApiModelProperty(value = "已解决金额")
    private BigDecimal reslvdAmt;

    /** 剩余未解决金额 */
    @ApiModelProperty(value = "剩余未解决金额")
    private BigDecimal remngNotReslutnAmt;

    /** 解决状态，如"未解决" */
    @ApiModelProperty(value = "解决状态")
    private String reslvdSts;

    /** 解决日期 */
    @ApiModelProperty(value = "解决日期")
    private String reslvdDate;

    /** 解决耗时（天） */
    @ApiModelProperty(value = "解决耗时（天）")
    private Integer reslvdDurtn;

    /** 超期天数（负数表示未超期） */
    @ApiModelProperty(value = "超期天数")
    private Integer ovrduNumdays;

    /** 赊销期限代码 */
    @ApiModelProperty(value = "赊销期限代码")
    private String sellonacctDeadlnCode;

    /** 赊销期限描述 */
    @ApiModelProperty(value = "赊销期限描述")
    private String sellonacctDeadlnDescrptn;

    /** 账龄 */
    @ApiModelProperty(value = "账龄")
    private Integer agg;

    /** 系统划分 */
    @ApiModelProperty(value = "系统划分")
    private String sysCtgry;

    /** 业务员 */
    @ApiModelProperty(value = "业务员")
    private String salesman;
}
