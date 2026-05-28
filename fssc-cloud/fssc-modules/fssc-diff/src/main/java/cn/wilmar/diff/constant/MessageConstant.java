package cn.wilmar.diff.constant;

/**
 * @Description: 消息常量类
 * @Author: xinpu
 * @Date: 2024-03-04 14:46
 * @Version: v1.0
 **/
public class MessageConstant {
    private MessageConstant() {
    }

    /**
     * saveSuccess=保存成功！
     */
    public static final String SAVE_SUCCESS = "saveSuccess";
    /**
     * saveFailed=保存失败！
     */
    public static final String SAVE_FAILED = "saveFailed";
    /**
     * deleteSuccess=删除成功！
     */
    public static final String DELETE_SUCCESS = "deleteSuccess";
    /**
     * deleteFailed=删除失败！
     */
    public static final String DELETE_FAILED = "deleteFailed";
    /**
     * handleSuccess=处理成功！
     */
    public static final String HANDLE_SUCCESS = "handleSuccess";
    /**
     * handleFailed=处理失败！
     */
    public static final String HANDLE_FAILED = "handleFailed";
    /**
     * verificationFailed=检查失败：
     */
    public static final String VERIFICATION_FAILED = "verificationFailed";
    /**
     * haveNotMatchData=还有未匹配数据
     */
    public static final String HAVE_NOT_MATCH_DATA = "haveNotMatchData";
    /**
     * canNotEmpty=不能为空
     */
    public static final String CAN_NOT_EMPTY = "canNotEmpty";
    /**
     * decimalMiniError=不能小于0.001!
     */
    public static final String DECIMAL_MINI_ERROR = "decimalMiniError";
    /**
     * mustPositive=必须为正数
     */
    public static final String MUST_POSITIVE = "mustPositive";
    /**
     * head=表头数据
     */
    public static final String HEAD = "head";
    /**
     * formBatchHead=对账业务表头数据
     */
    public static final String FORM_BATCH_HEAD = "formBatchHead";
    /**
     * items=行项目数据
     */
    public static final String ITEMS = "items";
    /**
     * sapCompany=销售组织对应公司代码
     */
    public static final String SAP_COMPANY = "sapCompany";
    /**
     * businessid=业务单号
     */
    public static final String BUSINESS_ID = "businessid";
    /**
     * itemId=行项目编码
     */
    public static final String ITEM_ID = "itemId";
    /**
     * batchNo=对账批次号
     */
    public static final String BATCH_NO = "batchNo";
    /**
     * batchId=对账批次ID
     */
    public static final String BATCH_ID = "batchId";
    /**
     * dataType=数据类型
     */
    public static final String DATA_TYPE = "dataType";
    /**
     * vkorg=销售组织
     */
    public static final String VKORG = "vkorg";
    /**
     * bu=事业部
     */
    public static final String BU = "bu";
    /**
     * kunnr=客户编码
     */
    public static final String KUNNR = "kunnr";
    /**
     * bolNo=提单号
     */
    public static final String BOL_NO = "bolNo";
    /**
     * bolNoItem=提单行项目号
     */
    public static final String BOL_NO_ITEM = "bolNoItem";
    /**
     * sysInvoice=系统发票
     */
    public static final String SYS_INVOICE = "sysInvoice";
    /**
     * invoiceItem=发票行项目
     */
    public static final String INVOICE_ITEM = "invoiceItem";
    /**
     * spart=产品组
     */
    public static final String SPART = "spart";
    /**
     * mrtl=物料编码
     */
    public static final String MRTL = "mrtl";
    /**
     * coefficient=转换系数
     */
    public static final String COEFFICIENT = "coefficient";
    /**
     * vtweg=分销渠道
     */
    public static final String VTWEG = "vtweg";
    /**
     * gjahr=财年
     */
    public static final String GJAHR = "gjahr";
    /**
     * transmissionId=传输流水号
     */
    public static final String TRANSMISSION_ID = "transmissionId";
    /**
     * timeStamp=时间戳
     */
    public static final String TIME_STAMP = "timeStamp";
    /**
     * acrc.formItemProcess=对账平台行项目流程信息
     */
    public static final String ACRC_FORM_ITEM_PROCESS = "acrc.formItemProcess";


    /**
     * tally.toSapSuccess=成功推送SAP理货！
     */
    public static final String TALLY_TO_SAP_SUCCESS = "tally.toSapSuccess";
    /**
     * tally.toSapFailed=推送SAP理货失败！
     */
    public static final String TALLY_TO_SAP_FAILED = "tally.toSapFailed";
    /**
     * tally.tallyMarkSuccess=理货标识标记成功！
     */
    public static final String TALLY_TALLY_MARK_SUCCESS = "tally.tallyMarkSuccess";
    /**
     * tally.tallyMarkFailed=理货标识标记失败！
     */
    public static final String TALLY_TALLY_MARK_FAILED = "tally.tallyMarkFailed";
    /**
     * tally.check.quantity=行项目{0}销售数量：{1}，验收数量{2}，验证失败！
     */
    public static final String TALLY_CHECK_QUANTITY = "tally.check.quantity";
    /**
     * tally.procEndFailed=还有{0}行未PIG或未ZDF数据！
     */
    public static final String TALLY_PROC_END_FAILED = "tally.procEndFailed";
    /**
     * tally.noTallyData=没有未理货数据
     */
    public static final String TALLY_NO_TALLY_DATA = "tally.noTallyData";
    /**
     * tally.noBolNoData=没有找到提单号{}的理货数据
     */
    public static final String TALLY_NO_BOL_NO_DATA = "tally.noBolNoData";
    /**
     * tally.syncTallyStatusSuccess=刷新理货状态成功！
     */
    public static final String TALLY_SYNC_TALLY_STATUS_SUCCESS = "tally.syncTallyStatusSuccess";
    /**
     * tally.syncTallyStatusFailed=刷新理货状态失败！
     */
    public static final String TALLY_SYNC_TALLY_STATUS_FAILED = "tally.syncTallyStatusFailed";
    /**
     * tally.quantity=验收数量
     */
    public static final String TALLY_QUANTITY = "tally.quantity";
    /**
     * tally.salesAmt=销售数量
     */
    public static final String TALLY_SALES_AMT = "tally.salesAmt";
    /**
     * match.groupNoList=待取消分组号清单
     */
    public static final String MATCH_GROUP_NO_LIST = "match.groupNoList";
    /**
     * match.matchReason=匹配原因清单
     */
    public static final String MATCH_MATCH_REASON = "match.matchReason";
    /**
     * mule.kmis.cs.billid=KMIS单据号
     */
    public static final String MULE_KMIS_CS_BILLID = "mule.kmis.cs.billid";
    /**
     * mule.kmis.cs.sno=KMIS系统项目ID
     */
    public static final String MULE_KMIS_CS_SNO = "mule.kmis.cs.sno";
    /**
     * mule.kmis.cs.csid=KMIS厂商编码
     */
    public static final String MULE_KMIS_CS_CSID = "mule.kmis.cs.csid";
    /**
     * mule.kmis.cs.cstype=厂商编码类型
     */
    public static final String MULE_KMIS_CS_CSTYPE = "mule.kmis.cs.cstype";
    /**
     * mule.kmis.cs.cscode=厂商编码
     */
    public static final String MULE_KMIS_CS_CSCODE = "mule.kmis.cs.cscode";
    /**
     * mule.kmis.cs.cstext=厂商编码描述
     */
    public static final String MULE_KMIS_CS_CSTEXT = "mule.kmis.cs.cstext";
    /**
     * mule.kmis.cs.ztype=类型
     */
    public static final String MULE_KMIS_CS_ZTYPE = "mule.kmis.cs.ztype";
    /**
     * mule.kmis.cs.receivedSuccess=接收时间：{0}；接收数据信息：共{1}条表头数据，共{2}条行项目数据。
     */
    public static final String MULE_KMIS_CS_RECEIVED_SUCCESS = "mule.kmis.cs.receivedSuccess";
    /**
     * mule.kmis.ps.receivedSuccess=接收时间：{0}；接收数据信息：共{1}条行项目数据。
     */
    public static final String MULE_KMIS_PS_RECEIVED_SUCCESS = "mule.kmis.ps.receivedSuccess";

    /**
     * mule.errorInterfaceUrl=获取{0}接口地址失败
     */
    public static final String MULE_ERROR_INTERFACE_URL = "mule.errorInterfaceUrl";
    /**
     * match.cantRestoreMatchStatus=分组{}是系统匹配数据，不能恢复卖场对账数据待对账状态！
     */
    public static final String MATCH_CANT_RESTORE_MATCH_STATUS = "match.cantRestoreMatchStatus";
}