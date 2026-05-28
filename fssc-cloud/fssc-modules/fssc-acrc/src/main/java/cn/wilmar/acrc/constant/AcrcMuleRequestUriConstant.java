package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: AcrcMuleRequestUriConstant
 * @Description: 记录Mule的请求地址
 * @Author: guofeng5
 * @CreateAt: 2024-01-12 10:15
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-12 10:15
 * @Comments: Mule的请求地址
 * @version: V1.0
 */
public class AcrcMuleRequestUriConstant {
    //请求源系统
    public static final String SOURCE_SYS_ID_CCP = "CCP3";

    //请求目标系统
    public static final String TARGET_SYS_ID_SAP = "SAP";

    //调用接口将智能对账系统配置同步至SAP
    public static final String MULE_ACRC_SYN_RULE = "acrc.syn.rule";

    //查询SAP未清项数据的接口地址
    public static final String MULE_UNPAID = "stac.unpaid";
    //用于记账、清账、冲销的接口地址
    public static final String MULE_ACCOUNT_VOUCHER = "stac.accountVoucher";
    //用于审批完成时，RV单主数据回传SAP
    public static final String MULE_CLOSE_RV_CALL_BACK = "stac.closeRvCallBack";

    /**
     * Description: 提交（撤销）金税开票接口地址系统参数
     */
    public static final String MULE_URL_INVOICE_OPER = "acrc.mule.url.submitInvoice";

    /**
     * Description: 更新开票状态接口地址系统参数
     */
    public static final String MULE_URL_INVOICE_STATUS = "acrc.mule.url.updateInvoiceStatus";
    /**
     * Description: 2.0 商联对账接口地址系统参数
     */
    public static final String CCP2_FI_ACCT_DATA_URL = "ccp2.fi.acct.data.url";
    /**
     * Description: 2.0 商联回款接口地址系统参数
     */
    public static final String CCP2_FI_PAY_DATA_URL = "ccp2.fi.pay.data.url";

    /**
     * Description: 云砺财务数据回告接口地址系统参数
     */
    public static final String MULE_URL_XFORCE_FI_RESPONSE = "acrc.mule.url.xforceFiResponse";

    /**
     * Description: 回款发票反查金税信息接口地址系统参数
     */
    public static final String MULE_URL_SETTLEMENT_VAT = "acrc.mule.url.settlementVatInfo";

    /**
     * Description: 2.0 获取关联返还信息地址系统参数
     */
    public static final String CCP2_RELATED_RETURN_DATA_URL = "ccp2.related.return.data.url";

    /**
     * Description: 2.0 获取物料毛利信息地址系统参数
     */
    public static final String CCP2_MATERAIL_GROSS_PROFIT_URL = "ccp2.material.gross.profit.query.url";

    /**
     * Description: 2.0 更新物料毛利占用信息地址系统参数
     */
    public static final String CCP2_MATERAIL_GROSS_PROFIT_UPDATE_URL = "ccp2.material.gross.profit.update.url";

    /**
     * Description: 借贷项查询系统发票接口地址系统参数
     */
    public static final String MULE_URL_LOAN_INVOICE = "acrc.mule.url.loan.system";

    /**
     * Description: 2.0 获取票折合并规则地址系统参数
     */
    public static final String CCP2_BILL_DISCOUNT_MERGE_RULE_URL = "acrc.mule.url.ccp2.merge.rule";

    /**
     * Description: 我司未开票明细表
     */
    public static final String MULE_URL_ACRC_BILL_INVCNG = "mule.url.acrc.bill.invcng";

    /**
     * Description: 我司未开票明细表汇总
     */
    public static final String MULE_URL_ACRC_BILL_INVCNG_SUM = "mule.url.acrc.bill.invcng.sum";

    /**
     * Description: 客户未对账
     */
    public static final String MULE_URL_ACRC_BILL_ACCT_RECNCL = "mule.url.acrc.bill.acct.recncl";

    /**
     * Description: 数据平台营销毛利表接口
     */
    public static final String MULE_URL_ACRC_MARKET_GROSS_PROFIT = "mule.url.acrc.market.gross.profit";

    /**
     * Description: 2.0 获取合同条款明细接口地址
     */
    public static final String CCP2_CONTRACT_TERM_DETAIL_URL = "acrc.mule.url.ccp2.contract.term.detail";

    /**
     * Description: 2.0 获取合同条款计提明细接口地址
     */
    public static final String CCP2_CONTRACT_ACCRUE_DETAIL_URL = "acrc.mule.url.ccp2.contract.accrue.detail";

    /**
     * Description: 2.0 创建合同冲销流程表单接口地址
     */
    public static final String CCP2_CONTRACT_TERM_PROC_URL = "acrc.mule.url.ccp2.contract.term.proc";

    /**
     * Description: 2.0 获取合同扣费记录接口地址
     */
    public static final String CCP2_CONTRACT_DEDUCT_DETAIL_URL = "acrc.mule.url.ccp2.contract.deduct.detail";

    /**
     * 查询EPM2.0费用投入小类接口地址
     */
    public static final String EPM2_COST_TYPE_URL = "acrc.url.epm2.cost.type";
    /**
     * 创建EPM2.0表单接口地址
     */
    public static final String EPM2_CREATE_FORM_URL = "acrc.url.epm2.create.form";

    /**
     * Description: 合同条款冲销接口地址系统参数
     */
    public static final String MULE_URL_CONTRACT_TERM_WRITE_OFF = "acrc.mule.url.contract.term.writeoff";
    /**
     * 查询活动单报销单信息接口地址
     */
    public static final String EPM2_REIMB_INFO_URL = "acrc.url.epm2.reimb.info";

    /**
     * EPM2.0域名地址
     */
    public static final String FSSC2_DOMAIN_URL = "acrc.url.fssc2.domain.url";

    /**
     * Description: 获取未清凭证接口地址系统参数
     */
    public static final String MULE_URL_UN_CLEAR_VOUCHER = "acrc.mule.url.unclear.voucher";

    /**
     * Description: MULE账扣费用-错扣暂扣款清账地址
     */
    public static final String MULE_URL_STAC_BILL_FEE_CLEARF32 = "stac.bill.fee.clearf32";

    /**
     * Description: MULE账扣费用-预提凭证、退货红字凭证清账地址 (ZRFC_EPM3_POST_CLEAR)
     */
    public static final String MULE_URL_STAC_BILL_FEE_PROVISION_CLEAR = "stac.bill.fee.provision.clear";

    /**
     * Description: MULE账扣费用-修改会计凭证接口地址 (ZRFC_EPM3_DOCUMENT_CHANGE)
     */
    public static final String MULE_URL_STAC_BILL_FEE_DOCUMENT_CHANGE = "stac.bill.fee.document.change";

    /**
     * Description: 查询EPM可关联报销单接口地址
     */
    public static final String EPM_ACCOUNT_DEDUCTION_FORM_URL = "acrc.url.epm.account.deduction.form";


    /**
     * Description: 营销回调表接口地址系统参数
     */
    public static final String MULE_URL_MARKETING_CALLBACK = "acrc.mule.url.marketing.callback";

    /**
     * Description: 费用确认流程跟进表查询接口地址系统参数
     */
    public static final String ACRC_COST_CONFIRM_TRACKING_URL = "acrc.mule.url.cost.confirm.tracking";

    private AcrcMuleRequestUriConstant() {

    }

}
