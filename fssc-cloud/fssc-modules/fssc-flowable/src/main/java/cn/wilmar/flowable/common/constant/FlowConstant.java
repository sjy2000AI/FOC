package cn.wilmar.flowable.common.constant;

/**
 * @Description: 系统参数KEY常量类
 * @Author: zhoum
 * @Date: 2024年4月16日 21:04
 * @Version: v1.0
 **/
public class FlowConstant {

    //参数设置-OA流程信息对应的类型名称
    public static final String OA_FSSC3_FLOW_TYPE_NAME = "oa_fssc3_flow_type_name";

    public static final String OA_FSSC3_FLOW_TYPE_ID = "oa_fssc3_flow_type_id";

    public static final String OA_TODO_EXPORT_MAX_ROW = "oa_todo_export_max_row";

    public static final String OA_TODO_MAX_PAGE_SIZE = "oa_todo_max_page_size";

    public static final String OA_AUTO_NODE_ACCOUNT = "oa_auto_node_account";

    //共享中心OA创建的用户
    public static final String OA_FSSC3_USER = "oa_fssc_user";

    //字典管理-流程状态
    public static final String FLOW_STATUS = "flow_status";
    //字典管理-系统是否
    public static final String SYS_YES_NO = "sys_yes_no";

    //字典管理-单据类型
    public static final String FORM_TYPE = "form_type";
    //字典管理-单据分类
    public static final String FORM_CATEGORY = "form_category";
    //字典管理-单据优先级
    public static final String FORM_PRIORITY = "form_priority";
    //字典管理-显隐性设置 场景节点
    public static final String SCENARIO_NODE = "scenario_node";

    //共享中心节点
    public static final String FSSC_TASK_NODE = "ND1001";
    public static final String FSSC_TASK_NODE_NAME = "共享中心";
    //申请人节点
    public static final String APPL_TASK_NODE = "ND_APPL";
    public static final String APPL_TASK_NODE_NAME = "提单人";

    public static final String splitStr = ",";

    /**
     * FSSC2接口返回状态；0 成功；1 失败
     */
    public static final Integer FSSC2_SUCCESS = 0;
    public static final Integer FSSC2_FAIL = 1;

    // 字典管理-流程检查接口清单
    /**
     * 字典：票折流程提交前检查接口清单
     */
    public static final String FLOW_CHECK_INTERFACE_ACRC_AR05 = "acrc_ar05_check_interface";

    /**
     * 字典：价差流程提交前检查接口清单
     */
    public static final String FLOW_CHECK_INTERFACE_ACRC_AR04 = "acrc_ar04_check_interface";

    /**
     * 字典：开票流程提交前检查接口清单
     */
    public static final String FLOW_CHECK_INTERFACE_ACRC_AR08 = "acrc_ar08_check_interface";

    /**
     * 字典：回款明细获取流程提交前检查接口清单
     */
    public static final String FLOW_CHECK_INTERFACE_ACRC_AR10 = "acrc_ar10_check_interface";

    /**
     * 字典：回款明细获取流程提交前检查接口清单
     */
    public static final String FLOW_CHECK_INTERFACE_ACRC_AR16 = "acrc_ar16_check_interface";

    /**
     * 字典：客户结算规则维护流程提交前检查接口清单
     */
    public static final String FLOW_CHECK_INTERFACE_ACRC_AR01 = "acrc_ar01_check_interface";

}
