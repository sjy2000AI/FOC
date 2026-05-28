package cn.wilmar.acrc.constant;

import java.util.List;

/**
 * @Description: 无法匹配流程常量
 * @Author: xinpu
 * @Date: 2024-01-12 16:48
 * @Version: v1.0
 **/
public class MatchConstant {
    /**
     * 前端标签：未开系统票(未理货)
     */
    public static final String TAB_TYPE_TALLY = "T";
    /**
     * 前端标签：待确认
     */
    public static final String TAB_TYPE_UNMATCH = "U";
    /**
     * 匹配方式，0-自动匹配（系统匹配）1-手工匹配
     */
    public static final int MTCH_MODE_AUTO = 0;
    /**
     * 匹配方式，0-自动匹配（系统匹配）1-手工匹配
     */
    public static final int MTCH_MODE_USER = 1;
    /**
     * 处理结果码：0-成功，1-失败，2-警告，3-需进一步确认
     */
    public static final int MATCH_ERROR_CODE_OK = 0;
    /**
     * 处理结果码：0-成功，1-失败，2-警告，3-需进一步确认
     */
    public static final int MATCH_ERROR_CODE_ERROR = 1;
    /**
     * 处理结果码：0-成功，1-失败，2-警告，3-需进一步确认
     */
    public static final int MATCH_ERROR_CODE_WARNING = 2;
    /**
     * 处理结果码：0-成功，1-失败，2-警告，3-需进一步确认
     */
    public static final int MATCH_ERROR_CODE_CONFIRM = 3;
    /**
     * 编码：具体匹配原因：串收（采购订单号不一致）
     */
    public static final String MATCHING_REASON_01 = "mr01";

    // 处理方式
    public static final String DESC_MATCHING_REASON_01 = "串收（采购订单号不一致）";
    /**
     * 编码：具体匹配原因：串收（提单号不一致）
     */
    public static final String MATCHING_REASON_02 = "mr02";
    /**
     * 描述：具体匹配原因：串收（提单号不一致）
     */
    public static final String DESC_MATCHING_REASON_02 = "串收（提单号不一致）";
    /**
     * 编码：具体匹配原因：扩展物料映射
     */
    public static final String MATCHING_REASON_03 = "mr03";
    /**
     * 描述：具体匹配原因：扩展物料映射
     */
    public static final String DESC_MATCHING_REASON_03 = "扩展物料映射";
    /**
     * 编码：具体匹配原因：串收（验收单号不一致）
     */
    public static final String MATCHING_REASON_04 = "mr04";
    /**
     * 描述：具体匹配原因：串收（验收单号不一致）
     */
    public static final String DESC_MATCHING_REASON_04 = "串收（验收单号不一致）";
    /**
     * 编码：具体匹配原因：串收（销售订单号不一致）
     */
    public static final String MATCHING_REASON_05 = "mr05";
    /**
     * 描述：具体匹配原因：串收（销售订单号不一致）
     */
    public static final String DESC_MATCHING_REASON_05 = "串收（销售订单号不一致）";
    /**
     * 编码：具体匹配原因：商品编码有误
     */
    public static final String MATCHING_REASON_06 = "mr06";
    /**
     * 描述：具体匹配原因：商品编码有误
     */
    public static final String DESC_MATCHING_REASON_06 = "商品编码有误";
    /**
     * 编码：具体匹配原因：条码号有误
     */
    public static final String MATCHING_REASON_07 = "mr07";
    /**
     * 描述：具体匹配原因：条码号有误
     */
    public static final String DESC_MATCHING_REASON_07 = "条码号有误";
    /**
     * 编码：具体匹配原因：送达方有误
     */
    public static final String MATCHING_REASON_08 = "mr08";
    /**
     * 描述：具体匹配原因：送达方有误
     */
    public static final String DESC_MATCHING_REASON_08 = "送达方有误";
    /**
     * 编码：具体匹配原因：客户数据错误-不改结算单（对方为准）
     */
    public static final String MATCHING_REASON_09 = "mr09";
    /**
     * 描述：具体匹配原因：客户数据错误-不改结算单（对方为准）
     */
    public static final String DESC_MATCHING_REASON_09 = "客户数据错误-不改结算单（对方为准）";
    /**
     * 编码：具体匹配原因：客户数据错误-不改结算单（我方为准）
     */
    public static final String MATCHING_REASON_10 = "mr10";
    /**
     * 描述：具体匹配原因：客户数据错误-不改结算单（我方为准）
     */
    public static final String DESC_MATCHING_REASON_10 = "客户数据错误-不改结算单（我方为准）";
    /**
     * 编码：具体匹配原因：客户数据错误-删除此行结算明细（本次不结算）
     */
    public static final String MATCHING_REASON_11 = "mr11";
    /**
     * 描述：具体匹配原因：客户数据错误-删除此行结算明细（本次不结算）
     */
    public static final String DESC_MATCHING_REASON_11 = "客户数据错误-删除此行结算明细（本次不结算）";
    /**
     * 编码：具体匹配原因：客户数据错误-修改此行结算明细
     */
    public static final String MATCHING_REASON_12 = "mr12";
    /**
     * 描述：具体匹配原因：客户数据错误-修改此行结算明细
     */
    public static final String DESC_MATCHING_REASON_12 = "客户数据错误-修改此行结算明细";
    /**
     * 编码：具体匹配原因：客户数据错误-重出结算单
     */
    public static final String MATCHING_REASON_13 = "mr13";
    /**
     * 描述：具体匹配原因：客户数据错误-重出结算单
     */
    public static final String DESC_MATCHING_REASON_13 = "客户数据错误-重出结算单";
    /**
     * 编码：具体匹配原因：票折差异承担方选择承担-重出结算
     */
    public static final String MATCHING_REASON_14 = "mr14";
    /**
     * 描述：具体匹配原因：票折差异承担方选择承担-重出结算
     */
    public static final String DESC_MATCHING_REASON_14 = "客户承担-重出结算单";

    /**
     * 编码：具体匹配原因：客户数据部分结算
     */
    public static final String MATCHING_REASON_15 = "mr15";
    /**
     * 描述：具体匹配原因：客户数据部分结算
     */
    public static final String DESC_MATCHING_REASON_15 = "客户数据部分结算";
    
    /**
     * 编码：具体匹配原因：验收时间差
     */
    public static final String MATCHING_REASON_16 = "mr16";

    /**
     * 系统触发盘盈亏
     */
    public static final String INVENTORY_TYPE_SYS = "1";
    /**
     * 批量触发盘盈亏
     */
    public static final String INVENTORY_TYPE_BATCH = "0";
    /**
     * 处理类型-拆分
     */
    public static final String HANDLE_TYPE_SPLIT = "split";
    /**
     * 处理类型-盘盈亏
     */
    public static final String HANDLE_TYPE_INVENTORY = "inventory";
    /**
     * 打开页面类型：我的待办
     */
    public static final String OPEN_BY_UWL_MYTODO = "myTodo";
    /**
     * 可用于作为参照数据创建盘盈亏的订单类型：**10、**11、**13、**14
     */
    public static final List<String> INVENTORY_VALID_ORDER_TYPE_LIST = List.of("10", "11", "13", "14");

    private MatchConstant() {

    }
}
