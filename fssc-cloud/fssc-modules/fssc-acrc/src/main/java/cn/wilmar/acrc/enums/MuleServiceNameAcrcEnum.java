package cn.wilmar.acrc.enums;

/**
 * @author guofeng5
 * @version 1.0
 * @description:
 * @date 2024/1/31 16:04
 */
public enum MuleServiceNameAcrcEnum {
    //智能对账系统酝置对账数杮推逝SAP
    AR_CONFIGURATION("arConfiguration", "智能对账系统酝置对账数杮推逝SAP"),
    //赊销客户收款清账-账扣记账〝清账〝冲销接坣 (ZRFC_AR_ZHANGKOU_MULE2SAP)
    ACCOUNT_DEDUCTION("ZHANGKOU", "赊销客户收款清账-账扣记账〝清账〝冲销接坣 (ZRFC_AR_ZHANGKOU_MULE2SAP)"),
    //查询未清项
    SYN_FICO_VOUCHER("SynFicoVoucher", "查询SAP未清项"),
    CHECKVF("CHECKVF", "查询坑票清账状思"),
    //创建销售订单：CREATE_SO
    CREATE_SO("CREATE_SO", "创建销售订单"),
    //创建借贷项订单：CREATE_LOANORDER
    CREATE_LOANORDER("CREATE_LOANORDER", "创建借贷项订单"),
    //创建VF01系统发票：createInvoice
    CREATE_INVOICE("createInvoice", "创建VF01系统发票"),
    //ZDF理货：adjustQtyOnClient
    ZDF_TALLYING("adjustQtyOnClient", "ZDF理货"),
    //inventory-盘盈亏
    INVENTORY("surplusLoss", "盘盈亏"),
    //结算单对应的金税信息
    SETTLEMENT_VAT("settlementVatInfo", "查询结算单金税信息"),
    //RV单关闭状态回传SAP
    CLOSE_RV_CALL_BACK("closeRvCallBack", "RV单关闭状态回传SAP"),
    //借贷项系统发票
    LOAN_SYSTEM_INVOICE("arInvoice", "借贷项系统发票信息"),
    //提交开票
    SUBMIT_INVOICE("GET_MX", "提交金税开票接口"),
    //开票状态
    INVOICE_STATUS("VAT_INVOICE_STATUS", "金税开票状态接口"),
    //云砺财务数据回告接口
    XFORCE_FI_RESPONSE("AsynBackFico", "云砺财务数据回告接口"),
    //数仓我司未开票明细表接口
    DP_UNINVOICED_FOLLOWUPS("uninvoicedFollowups", "我司未开票明细表接口"),
    //数仓我司未开票明细表汇总接口
    DP_UNINVOICED_FOLLOWUPS_SUM("invoicesUnissued", "我司未开票汇总接口"),
    //数仓客户未对账接口
    DP_ACCT_RECNCL("customerunexecutedReconciliations", "客户未对账接口"),
    //数仓营销毛利接口
    DP_MARKET_GROSS_PROFIT("marketGrossProfit", "营销毛利表接口"),
    //合同条款冲销接口
    COTRACT_COST_WRITE_OFF("TallyContractCost", "合同条款冲销接口"),
    //提交开票
    UNCLEAR_VOUCHER("GET_OPEN_ITEMS", "获取未清凭证"),
    //账扣费用-错扣/暂扣款返还清账 (unpaidClearF32)
    STAC_BILL_FEE_CLEAR_F32("unpaidClearF32", "账扣费用-错扣/暂扣款返还清账"),
    //账扣费用-预提凭证、退货红字凭证清账 (ZRFC_EPM3_POST_CLEAR)
    STAC_BILL_FEE_PROVISION_CLEAR("clearDeduction", "账扣费用-预提凭证/退货红字凭证清账"),
    //账扣费用-修改会计凭证 (ZRFC_EPM3_DOCUMENT_CHANGE)
    STAC_BILL_FEE_DOCUMENT_CHANGE("documentChange", "账扣费用-修改会计凭证"),
    NOT_EXIST("NotExist", "服务不存在");

    /**
     * 朝务坝
     */
    private String serviceName;
    /**
     * 朝务杝述
     */
    private String serviceDescription;

    MuleServiceNameAcrcEnum(String serviceName, String serviceDescription) {
        this.serviceName = serviceName;
        this.serviceDescription = serviceDescription;
    }

    public static MuleServiceNameAcrcEnum getByServiceName(String serviceName) {
        for (MuleServiceNameAcrcEnum item : MuleServiceNameAcrcEnum.values()) {
            if (item.serviceName.equals(serviceName)) {
                return item;
            }
        }
        return NOT_EXIST;
    }

    public static String getServiceDescriptionByServiceName(String serviceName) {
        return getByServiceName(serviceName).serviceDescription;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }

    public void setServiceDescription(String serviceDescription) {
        this.serviceDescription = serviceDescription;
    }
}
