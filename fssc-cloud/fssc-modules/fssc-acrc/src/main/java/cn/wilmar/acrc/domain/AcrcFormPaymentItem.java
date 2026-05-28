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
 * 云砺财务基础数据-付款单行项目
 * @TableName acrc_form_payment_item
 */
@TableName(value ="acrc_form_payment_item")
@Data
public class AcrcFormPaymentItem implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 付款单业务Id
     */
    private String pBusinessId;

    /**
     * 行业务ID
     */
    private String pBusinessLineId;

    /**
     * 单据类别
     */
    private String documentCategory;

    /**
     * 系统单据编号
     */
    private String pSysNo;

    /**
     * 发票申请单号
     */
    private String invoiceRequisitionNo;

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
     * 开票日期
     */
    private Date paperDrewDate;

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
     * 自定义字段1
     */
    private String attribute1;

    /**
     * 自定义字段2
     */
    private String attribute2;

    /**
     * 自定义字段3
     */
    private String attribute3;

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