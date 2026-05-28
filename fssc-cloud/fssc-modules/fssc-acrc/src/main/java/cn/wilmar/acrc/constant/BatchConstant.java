package cn.wilmar.acrc.constant;

import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 对账常量
 * @Author: xinpu
 * @Date: 2024-01-23 15:18
 * @Version: v1.0
 **/
public class BatchConstant {
    private BatchConstant() {

    }

    /**
     * 是否前置流程：0-非前置，1-前置
     */
    public static final int ADVANCE_NO_PROCESS = 0;
    /**
     * 是否前置流程文本：1.0-非前置
     */
    public static final String ADVANCE_NO_PROCESS_STR = "1.0";

    /**
     * 是否前置流程：0-非前置，1-前置
     */
    public static final int ADVANCE_PROCESS = 1;
    /**
     * 是否前置流程文本：2.0-前置
     */
    public static final String ADVANCE_PROCESS_STR = "2.0";
    /**
     * 对账规则分隔符
     */
    public static final String BALANCE_RULE_DELIMITER = ",";
    /**
     * 分组号转换正则表达式
     */
    public static final String REGEX_GROUP_ID = "F%06d";
    /**
     * 厂编财年配置月
     */
    public static final String KMIS_CS_MONTH = "kmis_cs_month";
    /**
     * 数据类型：0-我方数据，1-卖方数据
     */
    public static final int DATA_TYPE_SAP = 0;

    /**
     * 数据类型：0-我方数据，1-卖方数据
     */
    public static final int DATA_TYPE_MARKET = 1;

    /**
     * 数据分类（S:我方数据；M:卖场数据）
     */
    public static final String DATA_CATEGORIZE_SAP = "S";
    /**
     * 数据分类（S:我方数据；M:卖场数据）
     */
    public static final String DATA_CATEGORIZE_MARKET = "M";

    // 对账规则对账字段常量：送达方， 客户采购订单号，客户验收单号，我司销售订单号，我司提单号，条码号，商品编码，物料号
    /**
     * 对账字段：送达方
     */
    public static final String RULE_SEND_TO = "sendTo";

    /**
     * 对账字段：采购订单
     */
    public static final String RULE_PO_NO = "poNo";
    /**
     * 对账字段：验收单号=收货单号
     */
    public static final String RULE_MR_NO = "mrNo";
    /**
     * 对账字段：销售订单号
     */
    public static final String RULE_SALES_ORDER = "salesOrder";
    /**
     * 对账字段：提单号
     */
    public static final String RULE_BOL_NO = "bolNo";
    /**
     * 对账字段：条码号
     */
    public static final String RULE_BAR_CODE = "barCode";
    /**
     * 对账字段：商品编码
     */
    public static final String RULE_GOODS = "goods";
    /**
     * 对账字段：物料
     */
    public static final String RULE_MRTL = "mrtl";

    /**
     * 对账字段：送达方采购订单号
     */
    public static final String RULE_SEND_PO = "recipientPo";

    /**金额小数位数*/
    public static final int AMOUNT_SCALE = 2;

    /**金额舍入模式*/
    public static final RoundingMode AMOUNT_ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * 对账金额编码和字段对应关系
     */
    public static final Map<String, String> BALANCE_RULE_TYPE_MAP = new HashMap<>();
    // 对账规则对账字段常量：送达方， 客户采购订单号，客户验收单号，销售订单号，提单号，条码号，商品编码，物料号
    static {
        BALANCE_RULE_TYPE_MAP.put(RULE_SEND_TO, "送达方");
        BALANCE_RULE_TYPE_MAP.put(RULE_PO_NO, "采购订单号");
        BALANCE_RULE_TYPE_MAP.put(RULE_MR_NO, "验收单号");
        BALANCE_RULE_TYPE_MAP.put(RULE_SALES_ORDER, "销售订单号");
        BALANCE_RULE_TYPE_MAP.put(RULE_BOL_NO, "提单号");
        BALANCE_RULE_TYPE_MAP.put(RULE_BAR_CODE, "条码号");
        BALANCE_RULE_TYPE_MAP.put(RULE_GOODS, "商品编码");
        BALANCE_RULE_TYPE_MAP.put(RULE_MRTL, "物料号");
        BALANCE_RULE_TYPE_MAP.put(RULE_SEND_PO, "送达方采购订单号");
    }
}