package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.constant
 * @ClassName: InventoryConstant
 * @Description: 盘盈亏常量类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-25 9:40
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-25 9:40
 * @Comments: 盘盈亏常量类
 * @version: V1.0
 */
public class InventoryConstant {

    private InventoryConstant() {
    }

    /** Description:盘盈亏流程字典码：差异类型 */
    public static final String DICT_INVENTORY_TYPE = "ar_ar03_inventory_type";

    /** Description:盘盈亏流程服务名称：盘盈亏-inventory */
    public static final String SERVICE_NAME_INVENTORY = "surplusLoss";

    /** Description:盘盈亏接口返回结果字段：状态-EM_TYPE */
    public static final String WS_RESPONSE_FIELD_TYPE = "EM_TYPE";
    /** Description:盘盈亏接口返回结果字段：消息-EM_MSG */
    public static final String WS_RESPONSE_FIELD_MSG = "EM_MSG";

    /** Description:业务逻辑校验场景：提交-submit */
    public static final String VERIFICATION_SCENARIO_SUBMIT = "submit";

    /** Description:业务逻辑校验场景：调用盘盈亏接口-invokeWs */
    public static final String VERIFICATION_SCENARIO_INVOKE_WS = "invokeWs";

    /** Description:业务逻辑校验场景：删除-DELETE */
    public static final String VERIFICATION_SCENARIO_DELETE = "DELETE";

    /** Description:盘盈亏接口状态：处理中-0 */
    public static final String SAP_WS_STATUS_PROCESSING = "0";
    /** Description:盘盈亏接口状态描述：SAP正在处理中 */
    public static final String SAP_WS_STATUS_DESC_PROCESSING = "SAP正在处理中...";
    /** Description: MULE接口地址：盘盈亏 */
    public static final String MULE_URL_INVENTORY = "diff.mule.url.inventory";
    /** Description: 盘盈亏接口行项目SysId：CCP */
    public static final String WS_ITEM_SYSID_CCP = "CCP";

    /** Description: 盘盈亏 */
    public static final String DIFF_TYPE_PK = "PK";

    /** Description: 盘盈亏接口行项目SysId：CCP */
    public static final String DIFF_TYPE_PY = "PY";

}
