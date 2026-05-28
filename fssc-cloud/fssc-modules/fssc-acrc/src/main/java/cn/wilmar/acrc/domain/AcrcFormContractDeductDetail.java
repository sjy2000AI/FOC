package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 合同费用扣费记录明细
 * @TableName acrc_form_contract_deduct_detail
 */
@TableName(value = "acrc_form_contract_deduct_detail")
@Data
public class AcrcFormContractDeductDetail extends BaseEntity {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务编号
     */
    private String businessId;

    /**
     * 流程编号
     */
    private String processId;

    /**
     * 行项目编号
     */
    private String itemId;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 客户编码(售达方)
     */
    private String kunnr;

    /**
     * 合同编号
     */
    private String contractId;

    /**
     * 合同条款编号
     */
    private String contractTermsId;

    /**
     * 合同条款附加编号
     */
    private String contractTermsSubId;

    /**
     * 内部审批单号
     */
    private String orderId;

    /**
     * 应扣金额
     */
    private BigDecimal amount;

    /**
     * 扣款金额
     */
    private BigDecimal deduction;

    /**
     * 申请单状态
     */
    private String status;

    /**
     * 所属系统代码
     */
    private String kdgrp;

    /**
     * 所属系统名称
     */
    private String ktext;

    /**
     * 所属期间
     */
    private String deductionRange;

    /**
     * 会计凭证号码
     */
    private String belnr;

    /**
     * 会计凭证行项目
     */
    private String buzei;

    /**
     * 财年
     */
    private String gjahr;

    /**
     * 报销单号
     */
    private String eaNo;

    /**
     * 报销单行号
     */
    private String eaItemNo;

    /**
     * 报销时间
     */
    private Date eaDate;

    /**
     * EPM业务单据类型（描述）
     */
    private String eaType;

    /**
     * EPM业务单据报销金额
     */
    private BigDecimal eaAmount;

    /**
     * CCP流程类型
     */
    private String ccpProcType;

    /**
     * 费用名称
     */
    private String costName;

    /**
     * EPM活动单号
     */
    private String eaOrderNo;

    /**
     * EPM报销单提交日期
     */
    private Date eaCreateAt;

    /**
     * EPM报销单状态最后修改
     */
    private Date eaLastModifyAt;

    /**
     * EPM支付方式
     */
    private String eaPayType;

    /**
     * 是否可用，Y不可用，N可用，默认为N
     */
    private String valid;

    /**
     * 上传人
     */
    private String uploadBy;

    /**
     * 上传时间
     */
    private Date uploadAt;

    /**
     * 扣费起始日期
     */
    private Date chargesDateFrom;

    /**
     * 扣费截止日期
     */
    private Date chargesDateTo;

    /**
     * 计提/占用月份
     */
    private String occupyMonth;

    /**
     * 计算区间
     */
    private String calcuSection;

    @ApiModelProperty("达成条件是否需人工确认")
    private String rebateNeedConfirm;

    @ApiModelProperty("合同费用可扣金额")
    private BigDecimal contractDeductibleAmount;
    
    @ApiModelProperty("本期达成比例")
    private BigDecimal achievementRate;
}