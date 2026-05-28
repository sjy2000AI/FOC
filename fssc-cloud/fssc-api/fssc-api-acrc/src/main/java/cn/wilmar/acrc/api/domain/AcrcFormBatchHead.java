package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 对账平台-抬头表
 *
 * @author yangmingrui
 * @TableName acrc_form_batch_head
 */
@TableName(value = "acrc_form_batch_head")
@Data
public class AcrcFormBatchHead extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对账批次号生成日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "对账批次号生成日期")
    private Date batchDate;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    /**
     * 客户
     */
    @ApiModelProperty(value = "客户代码")
    private String cust;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    private String custTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    private String grp;

    /**
     * 是否分配流水号:1-是;0-否
     */
    @ApiModelProperty(value = "是否分配流水号")
    private Integer isDistserNo;

    /**
     * 是否已开金税:1-是;0-否
     */
    @ApiModelProperty(value = "是否已开金税")
    private Integer isInvoice;

    /**
     * 销售组织
     */
    @ApiModelProperty(value = "销售组织")
    private String salesOrg;

    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;

    /**
     * 系统
     */
    @ApiModelProperty(value = "系统")
    private String sys;

    /**
     * 系统名称
     */
    @ApiModelProperty(value = "系统名称")
    private String sysTxt;

    /**
     * 对账人
     */
    @ApiModelProperty(value = "对账人")
    private String acctPers;

    /**
     * 对账人姓名
     */
    @ApiModelProperty(value = "对账人姓名")
    private String acctPersTxt;

    /**
     * 事业部
     */
    @ApiModelProperty(value = "事业部")
    private String bu;

    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称")
    private String buTxt;

    /**
     * 销售组织对应的公司代码
     */
    @ApiModelProperty(value = "销售组织对应的公司代码")
    private String cpyToSo;

    /**
     * 是否已提交金税开票:1-是;0-否
     */
    @ApiModelProperty(value = "是否已提交金税开票")
    private Integer isSubmit;

    /**
     * 是否退货:1-是;0-否
     */
    @ApiModelProperty(value = "是否退货")
    private Integer isSalesReturn;

    /**
     * 是否对账完成:1-是;0-否
     */
    @ApiModelProperty(value = "是否对账完成")
    private Integer isComplete;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String comments;

    /**
     * 提交金税开票日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "提交金税开票日期")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date submitDate;

    /**
     * 出具账单日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "出具账单日期")
    private Date billDate;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团(反查时使用)")
    private String grpRep;

    /**
     * 系统
     */
    @ApiModelProperty(value = "系统(反查时使用)")
    private String sysRep;

    /**
     * 系统描述
     */
    @ApiModelProperty(value = "系统描述(反查时使用)")
    private String sysTxtRep;

    /**
     * 客户
     */
    @ApiModelProperty(value = "客户(反查时使用)")
    private String custRep;

    /**
     * 客户描述
     */
    @ApiModelProperty(value = "客户描述(反查时使用)")
    private String custTxtRep;

    /**
     * 所属对账组编码
     */
    @ApiModelProperty(value = "所属对账组编码")
    private String groupId;

    /**
     * 所属对账组描述
     */
    @ApiModelProperty(value = "所属对账组描述")
    private String groupName;

    /**
     * 公司名称
     */
    @ApiModelProperty(value = "公司名称")
    private String cpyTxt;

    /**
     * 组织编码
     */
    @ApiModelProperty(value = "组织编码")
    private String orgId;

    /**
     * 组织描述
     */
    @ApiModelProperty(value = "组织描述")
    private String orgTxt;

    /**
     * 是否为退货批次:1-是;0-否
     */
    @ApiModelProperty(value = "是否为退货批次")
    private Integer isReturnBatch;

    /**
     * 对账信息来源
     */
    @ApiModelProperty(value = "对账信息来源")
    private String balanceAccountSource;

    /**
     * 对账类型
     */
    @ApiModelProperty(value = "对账类型")
    private String balanceAccountType;

    /**
     * 对账规则
     */
    @ApiModelProperty(value = "对账规则")
    private String balanceAccountRule;

    /**
     * 对账数量比较
     */
    @ApiModelProperty(value = "对账数量比较")
    private String balanceCompareNumberType;

    /**
     * 对账金额比较
     */
    @ApiModelProperty(value = "对账金额比较")
    private String balanceCompareAmountType;

    /**
     * pgi日期
     */
    @ApiModelProperty(value = "pgi日期")
    private String pgiDay;

    /**
     * 收票容差金额起
     */
    @ApiModelProperty(value = "收票容差金额起")
    private BigDecimal ticketToleranceL;

    /**
     * 收票容差金额止
     */
    @ApiModelProperty(value = "收票容差金额止")
    private BigDecimal ticketToleranceH;

    /**
     * 收票容差类型
     */
    @ApiModelProperty(value = "收票容差类型")
    private String ticketToleranceType;

    /**
     * 收票容差维度
     */
    @ApiModelProperty(value = "收票容差维度")
    private String ticketToleranceCondition;

    /**
     * 开票前置，1为是，0为否
     */
    @ApiModelProperty(value = "开票前置")
    private Integer preInvoice;

    /**
     * 推送时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "推送时间")
    private Date pushTime;

    /**
     * 账单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "账单时间")
    private Date billTime;

    /**
     * 单据编号/结算单号
     */
    @ApiModelProperty(value = "单据编号/结算单号")
    private String docNo;

    /**
     * 是否存在价差类借贷项:1-是;0-否
     */
    @ApiModelProperty(value = "是否存在价差类借贷项")
    private Integer existsPriceLoan;

    @ApiModelProperty(value = "提交开票结果")
    private String invoiceResult;

    @ApiModelProperty(value = "是否按物料匹配")
    @TableField(exist = false)
    private boolean mtchByMrtl;

    @ApiModelProperty(value = "合并批次号")
    private String mergeBatchNo;

    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    private Integer displayDiscount;

    @ApiModelProperty(value = "是否按原始数量比较")
    @TableField(exist = false)
    private boolean mtchByOrigin;

    @ApiModelProperty(value = "交票日是否按需")
    private Integer onDemondFlag;

    @ApiModelProperty(value = "交票日是否实时")
    private Integer submitRealTime;

    @ApiModelProperty("是否包含数量容差，1为是，0为否")
    private int quantityTolerance;

    @ApiModelProperty("数量容差起")
    private BigDecimal quantityToleranceL;

    @ApiModelProperty("数量容差止")
    private BigDecimal quantityToleranceH;

    @ApiModelProperty("已用容差")
    private BigDecimal usedQt;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
