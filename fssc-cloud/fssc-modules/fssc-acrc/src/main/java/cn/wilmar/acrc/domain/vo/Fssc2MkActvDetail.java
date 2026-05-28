package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: E11营销活动明细表
 * @date 2025/8/21 19:47
 */
@Data
public class Fssc2MkActvDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 单据号
     */
    private String businessId;
    /**
     * 流程类型
     */
    private String procType;
    /**
     * 业务线
     */
    private String businessLineCode;
    /**
     * 业务线描述
     */
    private String businessLineTxt;
    /**
     * kmis活动申请单ID
     */
    private String actvApplyId;
    /**
     * kmis活动申请单号
     */
    private String actvApplyNo;
    /**
     * kmis营销活动费明细ID
     */
    private String actvMkActvDetailId;
    /**
     * kmis营销活动费明细编号
     */
    private String actvMkActvDetailNo;
    /**
     * 城市
     */
    private String city;
    /**
     * 城市描述
     */
    private String cityTxt;
    /**
     * 实际开展城市
     */
    private String actualCity;
    /**
     * 实际开展城市描述
     */
    private String actualCityTxt;
    /**
     * 费用投入大类
     */
    private String bigClass;
    /**
     * 费用投入大类描述
     */
    private String bigClassTxt;
    /**
     * 费用投入中类
     */
    private String middleClass;
    /**
     * 费用投入中类描述
     */
    private String middleClassTxt;
    /**
     * 费用投入小类
     */
    private String littleClass;
    /**
     * 费用投入小类描述
     */
    private String littleClassTxt;
    /**
     * 产线
     */
    private String prdLine;
    /**
     * 产线描述
     */
    private String prdLineTxt;
    /**
     * 品牌
     */
    private String brand;
    /**
     * 品牌描述
     */
    private String brandTxt;
    /**
     * 客户类型
     */
    private String customerType;
    /**
     * 客户类型描述
     */
    private String customerTypeTxt;
    /**
     * 产品线
     */
    private String sapTyxl;
    /**
     * 产品线描述
     */
    private String sapTyxlTxt;
    /**
     * 收款人类型
     */
    private String vendorType;
    /**
     * 收款人
     */
    private String vendor;
    /**
     * 收款人描述
     */
    private String vendorTxt;
    /**
     * 活动开始日期
     */
    private Date actvStartDate;
    /**
     * 活动结束日期
     */
    private Date actvEndDate;
    /**
     * 实际开始日期
     */
    private Date actualStartDate;
    /**
     * 实际结束日期
     */
    private Date actualEndDate;
    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;
    /**
     * 报销说明
     */
    private String reimbDesc;
    /**
     * 报销金额
     */
    private BigDecimal reimbAmount;
    /**
     * 税率
     */
    private String taxRate;
    /**
     * 税率描述
     */
    private String taxRateTxt;
    /**
     * 税码
     */
    private String taxCode;
    /**
     * 税额
     */
    private BigDecimal taxAmount;
    /**
     * 报销金额（不含税）
     */
    private BigDecimal reimbAmountNoTax;
    /**
     * 促销品领用方式
     */
    private String receiveMethod;
    /**
     * 促销品领用方式描述
     */
    private String receiveMethodTxt;
    /**
     * 产品类别
     */
    private String productType;
    /**
     * 产品类别描述
     */
    private String productTypeTxt;
    /**
     * 票税金额
     */
    private BigDecimal virtualInvoiceTaxAmount;

    //20200221 餐饮经销商 shimin
    /**
     * 客户分摊明细ID
     */
    private BigDecimal custDetailId;
    //20220829 增加业务项目 shimin
    /**
     * 业务项目ID
     */
    private String businessItemID;
    /**
     * 业务项目名称
     */
    private String businessItemName;
}
