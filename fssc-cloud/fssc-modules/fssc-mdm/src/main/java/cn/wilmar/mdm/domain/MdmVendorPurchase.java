package cn.wilmar.mdm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "供应商采购信息")
@TableName(value = "mdm_vendor_purchase")
@Data
public class MdmVendorPurchase extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    // 供应商代码
    private String vendorCode;

    // 记录创建日期
    private String createdDate;

    // 对象创建者的姓名
    private String createdBy;

    // 在采购级的供应商的删除标志
    private String deletionFlag;

    // 采购冻结在采购组织层
    private String purchasingBlocked;

    // 标识：基于收货的发票验证
    private String goodsReceiptBasedInvoiceVerificationFlag;

    // 采购组织
    private String purchasingOrganization;

    // 采购订单货币
    private String purchasingOrderCurrency;

    // 国际贸易条款 (部分1)
    private String internationalTradeTermPart1;

    // 国际贸易条件(部分2)
    private String internationalTradeTermPart2;

    // 基于服务的发票校验标识
    private String serviceBasedInvoiceVerificationFlag;

    // 采购组
    private String purchasingGroup;

    // 付款条件代码
    private String paymentTermsCode;

    // ABC标识
    private String abcIndicator;
}
