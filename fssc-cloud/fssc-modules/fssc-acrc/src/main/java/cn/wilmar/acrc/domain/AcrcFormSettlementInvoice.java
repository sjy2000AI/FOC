package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 云砺财务基础数据-结算单发票清单
 * @TableName acrc_form_settlement_invoice
 */
@TableName(value ="acrc_form_settlement_invoice")
@Data
public class AcrcFormSettlementInvoice implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 结算单业务Id
     */
    private String pBusinessId;

    /**
     * 行业务ID
     */
    private String pBusinessLineId;

    /**
     * 序号
     */
    private String lineNo;

    /**
     * 发票申请单号
     */
    private String invoiceRequisitionNo;

    /**
     * 发票状态
     */
    private String invoiceStatus;

    /**
     * 发票号码
     */
    private String invoiceNo;

    /**
     * 发票代码
     */
    private String invoiceCode;

    /**
     * 发票类型
     */
    private String invoiceType;

    /**
     * 发票种类
     */
    private String invoiceCategory;

    /**
     * 开票日期
     */
    private Date paperDrewDate;

    /**
     * 税率
     */
    private BigDecimal taxRate;

    /**
     * 税额
     */
    private BigDecimal taxAmt;

    /**
     * 价额
     */
    private BigDecimal amtWithoutTax;

    /**
     * 价税合计
     */
    private String amtWithTax;

    /**
     * 来源往期结算单号
     */
    private String previousSettlementNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}