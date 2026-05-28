package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: StacConstant
 * @Description: 赊销客户应收清账申请常量
 * @Author: guofeng5
 * @CreateAt: 2024-01-03 10:40
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-03 10:40
 * @Comments: 赊销客户应收清账申请常量
 * @version: V1.0
 */
public class StacConstant {

    public static final String PROC_TYPE = "AR09";

    public static final String PROC_TYPE_TXT = "赊销客户应收清账申请";
    //客户明细至共享
    public static final String BUSINESS_TYPE_QZ0101 = "AR0901";
    public static final String BUSINESS_TYPE_QZ0101_TXT = "回款明细至共享";
    //客户明细至业务
    public static final String BUSINESS_TYPE_QZ0102 = "AR0902";
    public static final String BUSINESS_TYPE_QZ0102_TXT = "回款明细至企业";
    //客户无明细
    public static final String BUSINESS_TYPE_QZ0103 = "AR0903";
    public static final String BUSINESS_TYPE_QZ0103_TXT = "客户无明细";

    //单据类型
    //金税票号
    public static final String DOC_TYPE_1 = "1";

    //尾差调整
    public static final String DOC_TYPE_6 = "6";

    /**
     * Description: 客户数据类型:ACCT_DISCOUNT-回款账扣
     */
    public static final String PAY_DATA_TBTYPE_ZK = "ACCT_DISCOUNT";
    /**
     * Description: 客户数据类型:HK_INVOICE-回款发票
     */
    public static final String PAY_DATA_TBTYPE_FP = "HK_INVOICE";

    //更新标记，删除标记
    public static final String COMM_RESULT_Y = "Y";

    //未删除
    public static final String COMM_RESULT_N = "N";

    /*清账状态 状态,'1'（已清账）'2'（未处理）3、自动清账的行项目标记无需处理，4、清账失败，0-清账中 */
    public static final String STAC_DONE = "1";
    //未清账
    public static final String STAC_UN_DONE = "2";
    //自动清账的行项目标记无需处理
    public static final String STAC_UN_NEED = "3";
    //清账失败
    public static final String STAC_FAIL = "4";
    //清账中
    public static final String STAC_DOING = "0";
    //已匹配
    public static final String STAC_MATCHED = "6";

    //sap未清金额，默认为1
    public static final int SAP_WRBTRVAT = 1;
    //记账操作
    public static final String VOUCHER_OPERATE_P = "P";
    //清账操作
    public static final String VOUCHER_OPERATE_C = "C";
    //冲销操作
    public static final String VOUCHER_OPERATE_R = "R";
    //强制结束
    public static final String FORCE_END = "N";
    public static final String RV_ZTYPE = "0";
    public static final String RV_ZTYPE_TXT = "RV单";

    public static final String COMM_RESULT_S = "S";//通用结果标识-S
    public static final String COMM_RESULT_E = "E";//通用结果标识-E

    //是否包含尾差
    //包含尾差
    public static final int HAS_LIMIT_AMOUNT_1 = 1;
    //不包含尾差
    public static final int NO_LIMIT_AMOUNT_0 = 0;
    //SAP尾差标识
    public static final String SAP_LIMIT_FLAG = "X";
    //商联数据来源I是发票表
    public static final String DATA_SOURCE_I = "I";
    //商联数据来源D是账扣表
    public static final String DATA_SOURCE_D = "D";
    //商联数据来源D是邮件表
    public static final String DATA_SOURCE_E = "E";
    //当单据为子流程
    public static final int IS_SUB_PROC_TRUE = 1;
    //当单据非子流程
    public static final int IS_SUB_PROC_FALSE = 0;
    //可用
    public static final int ENABLE = 1;
    //不可用
    public static final int DISABLED = 0;

    //特别总账标记，A，为RV单
    public static final String UMSKZ_A = "A";

    //保存成功
    public static final String SAVE_SUCCESS = "saveSuccess";
    //保存成功
    public static final String SAVE_SUCCESS_BUS_ID = "saveSuccessBusId";
    //保存失败
    public static final String SAVE_FAILED = "saveFailed";
    //包含做过清账的行项目，不能发起流程
    public static final String STAC_HAS_UNDONE = "stac.hasUnDone";
    //保存成功，流程发起异常
    public static final String START_PROC_FAILED = "startProcFailed";
    //保存成功，发起流程成功
    public static final String START_PROC_SUCCESS = "startProcSuccess";
    //删除成功
    public static final String DELETE_SUCCESS = "deleteSuccess";
    //删除失败
    public static final String DELETE_FAILED = "deleteFailed";
    //更新成功
    public static final String UPDATE_SUCCESS = "updateSuccess";
    //更新失败
    public static final String UPDATE_FAILED = "updateFailed";
    //验证通过
    public static final String VERIFICATION_PASSED = "verificationPassed";
    //验证失败
    public static final String VALIDATION_FAILED = "validationFailed";
    //查询未清项，未找到数据
    public static final String UNPAID_NOT_FOUND = "unpaidNotFound";

    //客户销售信息
    public static final String CUSTOMER_SALES = "stac.check.customerSales";
    //多个客户组3
    public static final String CUSTOMER_KVGR3_MULTIPLE = "stac.check.customerKvgr3Multiple";
    //多个销售地区
    public static final String CUSTOMER_BZIRK_MULTIPLE = "stac.check.customerBzirkMultiple";
    //需要相同销售组织，客户，信贷范围
    public static final String NEED_SAME_SALES_ORG_KUNNR_KKBER = "needSameSalesOrgKunnrKkber";

    //RV单必填字段不能为空
    public static final String RV_INFO_REQUIRED = "rvInfoRequired";
    //付款明细销售组织，客户，信贷范围与rv单不同
    public static final String DIFF_BUS_KEY_OF_RV_INFO = "diffBukKeyOfRvInfo";
    //按销售组织，客户，查询rv单
    public static final String SEARCH_RV = "stac.searchRv";
    //按销售组织，客户，查询rv单
    public static final String SEARCH_RV_ERROR = "stac.searchRv.error";
    //按销售组织，客户加载智能对账系统配置
    public static final String STAC_SEARCH_ACRC_RULE = "stac.search.arcrRule";

    public static final String STAC_HANDLE_RV = "stac.handle.rv";
    public static final String STAC_HANDLE_PAY = "stac.handle.pay";
    public static final String STAC_MERGE_RV_STATUS = "stac.merge.rv.status";
    public static final String INVOICE_NUM = "invoicenum";
    //RV单明细数据合并成功
    public static final String RV_MERGE_SUCCESS = "stac.rvMerge.success";
    public static final String RV_MERGE_FAILED = "stac.rvMerge.failed";
    //记账日期
    public static final String BUDAT = "budat";

    //检查应该明细行项目数不能过来990行
    public static final String PAY_DETAIL_ITEM = "stac.payDetailItem";
    //包含尾差，需要先记账，再清账
    public static final String HAS_TAIL_DIFFERENCE = "stac.hasTailDifference";
    public static final String VALID_CA_ATTR = "stac.caAttr";
    public static final String APPROVE_CHECK = "stac.approveCheck";
    public static final String DELIMITER = ",";
    public static final String EMPTY_STR = "";
    public static final String SPLIT_DELIMITER = "-";
    //需要发起流程
    public static final boolean NEED_START_PROC_TRUE = true;
    //不需要发起流程
    public static final boolean NEED_START_PROC_FALSE = false;
    public static final String PAY_DETAIL_SHEET_NAME = "应收明细数据";

    //接收的RV单不需要发起流程
    public static final String RV_INFO_NO_NEED_START_PROC = "rvInfoNoNeedStartProc";
    //接收的RV单需要发起流程
    public static final String RV_INFO_NEED_START_PROC = "rvInfoNeedStartProc";
    public static final String PAY_DETAIL_AMOUNT = "stac.payDetailAmount";
    //RV单合计金额与应收明细金额合计不一致，请确认是否自动修正金额
    public static final String MODIFY_SHARE_AMOUNT = "stac.modifyShareAmount";
    //RV单{0}不参与本次清账，请取消勾选
    public static final String SURPLUS_XBLNR = "stac.surplusXblnr";
    //金税票号xxxx不参与本次清账，请取消勾选或调整修正金额
    public static final String SURPLUS_VAT_NUM = "stac.surplusVatNum";
    public static final String FORM_RV_DATA = "formRvData";
    public static final String NO_ATTACHMENTS = "noAttachments";
    public static final int CHECK_STAC_AMOUNT_CODE_S = 0;
    public static final int CHECK_STAC_AMOUNT_CODE_E_1 = 1;
    public static final int CHECK_STAC_AMOUNT_CODE_E_2 = 2;
    public static final String FORM_PAY_DATA = "formPayData";
    public static final String CLEAR_MODIFY_AMOUNT = "clear";

    public static final String NOT_FIND_RULE_DATA = "包含未维护智能对账系统配置信贷范围与清账方式数据，不能发起流程";

    /**
     * 生成RV单与应收明细关联单号的序号
     */
    public static final int INDEX = 0;
    /**
     * 验证是否需要查询历史数据-查询
     */
    public static final boolean SEARCH_HIS_FLAG_TRUE = true;
    /**
     * 验证是否需要查询历史数据-不查询
     */
    public static final boolean SEARCH_HIS_FLAG_FALSE = false;
    //生成的关联单号默认3位，001
    public static final int STAC_REF_ID = 13;

    /**
     * 校验是RV单及付款明细关联关系
     */
    public static final String RV_PAY_FAILED = "stac.rvPayRelationFailed";

    /**
     * 清账失败
     */
    public static final String CLEAR_ACCOUNT_FAILED = "stac.clearAccountFailed";

    /**
     * 自动清账抽取邮件字段码表
     */
    public static final String AUTO_STAC_EMAIL_FIELDS = "auto_stac_email_fields";

    /**
     * 自动清账数据状态码表
     */
    public static final String AUTO_STAC_DATA_STATUS = "auto_stac_data_status";

    /**
     * 自动清账解析邮件附件日期格式
     */
    public static final String AUTO_STAC_DATE_PATTERNS = "auto_stac_date_patterns";

    /**
     * 自动清账每次读取邮件大小
     */
    public static final String AUTO_STAC_EMAIL_EXTRACT_SIZE = "auto_stac_email_extract_size";

    /**
     * 自动清账在线查看邮件地址前缀
     */
    public static final String AUTO_STAC_EMAIL_WEB_LINK_PREFIX = "auto_stac_email_web_link_prefix";

    /**
     * 匹配数据类型：PC-回款明细获取流程数据
     */
    public static final String MTCH_DATA_TYPE_PC = "PC";

    /**
     * SAP匹配逻辑-结算单号
     */
    public static final Integer SAP_MATCH_TYPE_DOC_NO = 1;

    private StacConstant() {
    }

    /**
     * 自动清账数据状态
     *
     * @author zhoum 2024年11月18日 15:07
     */
    public enum AutoStacStatus {
        UN_DONE("0", "未清账"),
        DONE("1", "已清账"),
        DELETED("2", "已删除"),
        INVALID("3", "数据异常");

        private String state;
        private String name;

        AutoStacStatus(String state, String name) {
            this.state = state;
            this.name = name;
        }

        public String getState() {
            return state;
        }

        public String getName() {
            return name;
        }
    }
}
