package cn.wilmar.acrc.constant;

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
     * 消息分隔符
     */
    public static final String MSG_SPLITTER = "；";
    /**
     * saveSuccess=保存成功！
     */
    public static final String SAVE_SUCCESS = "saveSuccess";
    /**
     * saveFailed=保存失败{0}
     */
    public static final String SAVE_FAILED = "saveFailed";
    /**
     * deleteSuccess=删除成功！
     */
    public static final String DELETE_SUCCESS = "deleteSuccess";
    /**
     * deleteFailed=删除失败{0}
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
     * verificationPassed=验证通过
     */
    public static final String VERIFICATION_PASSED = "verificationPassed";
    /**
     * validationFailed=验证失败{0}
     */
    public static final String VERIFICATION_FAILED = "validationFailed";
    /**
     * canNotEmpty=不能为空
     */
    public static final String CAN_NOT_EMPTY = "canNotEmpty";
    /**
     * businessid=业务单号
     */
    public static final String BUSINESS_ID = "businessid";
    /**
     * batchNo=对账批次号
     */
    public static final String BATCH_NO = "batchNo";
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
     * tally.noTallyData=同一提单号需全部确认验收数量！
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
     * match.cantRestoreMatchStatus=分组{}是系统匹配数据，不能恢复卖场对账数据待对账状态！
     */
    public static final String MATCH_CANT_RESTORE_MATCH_STATUS = "match.cantRestoreMatchStatus";

    /**
     * inventory.diffType=盘盈亏差异类型
     */
    public static final String INVENTORY_DIFFTYPE = "inventory.diffType";
    /**
     * inventory.diffNum=盘盈亏差异数量
     */
    public static final String INVENTORY_DIFFNUM = "inventory.diffNum";
    /**
     * inventory.orderReason=盘盈亏订单类型
     */
    public static final String INVENTORY_ORDERREASON = "inventory.orderReason";
    /**
     * inventory.header=盘盈亏抬头
     */
    public static final String INVENTORY_HEADER = "inventory.header";
    /**
     * inventory.item=盘盈亏行项目
     */
    public static final String INVENTORY_ITEM = "inventory.item";
    /**
     * inventory.all=盘盈亏抬头及行项目
     */
    public static final String INVENTORY_ALL = "inventory.all";
    /**
     * inventory.inProcess=盘盈亏处理中
     */
    public static final String INVENTORY_INPROCESS = "inventory.inProcess";
    /**
     * inventory.compeleted=盘盈亏已处理完成
     */
    public static final String INVENTORY_COMPELETED = "inventory.compeleted";
    /**
     * searchFailed=查询失败
     */
    public static final String SEARCH_FAILED = "searchFailed";

    /**
     * 对账批次号:{0}未开具金税发票。
     */
    public static final String CHECK_BATCHNO_STATUS = "checkBatchNoStatus";

    /**
     * mule.errorInterfaceUrl=获取{0}接口地址失败
     */
    public static final String MULE_ERROR_INTERFACE_URL = "mule.errorInterfaceUrl";
    /**
     *未查到上传的客户结算规则批量导入模板！
     */
    public static final String NO_RULES_UPLOAD_TEMPLATE = "noRulesUploadTemplate";

    public static final String ATUO_STAC_EXIST_FIELDS = "atuo.stac.exist.fields";

    /**
     * ExcelEmpty=Excel文件为空，请重新上传！
     */
    public static final String EXCEL_EMPTY = "ExcelEmpty";

    /**
     * RULE_ORDER_CHANNEL_EMPTY=订单渠道为空，请在MDG客户主数据中补充完整!
     */
    public static final String RULE_ORDER_CHANNEL_EMPTY = "rule.order.channel.empty";

    /**
     * ACRC_RPT_MARK_DELE_SUCCESS=标记删除未对账客户数据成功！
     */
    public static final String ACRC_RPT_MARK_DELE_SUCCESS = "acrc.rpt.mark.dele.success";

    /**
     * ACRC_RPT_MARK_DELE_FAILED=标记删除未对账客户数据失败！
     */
    public static final String ACRC_RPT_MARK_DELE_FAILED = "acrc.rpt.mark.dele.failed";

    /**
     * ACRC_RPT_MARK_DELE_EXCEPTION=标记删除未对账客户数据异常！
     */
    public static final String ACRC_RPT_MARK_DELE_EXCEPTION = "acrc.rpt.mark.dele.exception";

    /**
     * ACRC_RPT_RECOVER_SUCCESS=恢复数据成功！
     */
    public static final String ACRC_RPT_RECOVER_SUCCESS = "acrc.rpt.recover.success";

    /**
     * ACRC_RPT_RECOVER_FAILED=恢复数据失败！
     */
    public static final String ACRC_RPT_RECOVER_FAILED = "acrc.rpt.recover.failed";

    /**
     * ACRC_RPT_RECOVER_EXCEPTION=恢复数据异常！
     */
    public static final String ACRC_RPT_RECOVER_EXCEPTION = "acrc.rpt.recover.exception";
    /**
     * DATA_SOURCE_SAP=我司
     */
    public static final String DATA_SOURCE_SAP = "data.source.sap";

    /**
     * DATA_SOURCE_MKT=客户
     */
    public static final String DATA_SOURCE_MKT = "data.source.mkt";

    /**
     * D01：退货提单XXX、XXX(具体提单号，有多个时用“、”隔开)未开系统票
     */
    public static final String DIFF_DES_D01 = "acrc.diff.des.return";
    /**
     * D02：销售提单XXX、XXX(具体提单号，有多个时用“、”隔开)未ZDF
     */
    public static final String DIFF_DES_D02 = "acrc.diff.des.sale";
    /**
     * D03：标准销售提单XXX、XXX(具体提单号，有多个时用“、”隔开)未开系统票
     */
    public static final String DIFF_DES_D03 = "acrc.diff.des.sale.std";
    /**
     * D04：销售数据部分匹配-我司数量比客户数量少X(X为差异数量的绝对值)
     */
    public static final String DIFF_DES_D04 = "acrc.diff.des.sale.less";
    /**
     * D05：销售数据部分匹配-我司数量比客户数量多X(X为差异数量的绝对值)
     */
    public static final String DIFF_DES_D05 = "acrc.diff.des.sale.more";
    /**
     * D06：退货数据部分匹配-我司数量比客户数量多X(X为差异数量的绝对值)
     */
    public static final String DIFF_DES_D06 = "acrc.diff.des.return.more";
    /**
     * D07：退货数据部分匹配-我司数量比客户数量少X(X为差异数量的绝对值)
     */
    public static final String DIFF_DES_D07 = "acrc.diff.des.return.less";
    /**
     * D08：完全未匹配到我司数据
     */
    public static final String DIFF_DES_D08 = "acrc.diff.des.no.match";
    /**
     * D09：线上盘盈亏进行中
     */
    public static final String DIFF_DES_D09 = "acrc.diff.des.online.profit";
    /**
     * D10：物料号XXXXXXX没有物料单位转换系数
     */
    public static final String DIFF_DES_D10 = "acrc.diff.des.no.mrtl.mapping";

    /**
     * D11：若为提单单位对账，且一个分组内我司数据存在多个销售单位：未选择客户结算单位
     */
    public static final String DIFF_DES_D11 = "acrc.diff.des.multi.unit";

}
