package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: ConfirmationConstant
 * @Description: 询证函流程常量类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-08 21:30
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-08 21:30
 * @Comments: 询证函流程常量类
 * @version: V1.0
 */
public class ConfirmationConstant {

    /** 流程类型：客户询证流程-AR14 */
    public static final String PROC_TYPE = "AR14";

    /** 字典码配置：询证结果-ar_ar14_confirmation_result */
    public static final String DICT_TYPE_CONFIRMATION_RESULT = "ar_ar14_confirmation_result";

    /** 字典码配置：差异原因-ar_ar14_diff_reason */
    public static final String DICT_TYPE_DIFF_REASON = "ar_ar14_diff_reason";

    /** 字典码配置：金额类型：应收账款 */
    public static final String AMOUNT_TYPE_ACCOUNTS_RECEIVABLE = "应收账款";

    /** 字典码配置：金额类型：预收账款 */
    public static final String AMOUNT_TYPE_UNEARNED_REVENUE = "货款A";

    /** 字典码配置：金额类型：其他应收款 */
    public static final String AMOUNT_TYPE_OTHER_RECEIVABLES = "其他应收款";

    /** 字典码配置：金额类型：代垫费 */
    public static final String AMOUNT_TYPE_REIMBURSABLE_EXPENSES = "代垫费";

    /** 字典码配置：金额类型：定金 */
    public static final String AMOUNT_TYPE_EARNEST_MONEY = "定金";

    /** 字典码配置：金额类型：保证金 */
    public static final String AMOUNT_TYPE_SECURITY_DEPOSIT = "保证金";

    /** 字典码配置：金额类型：押金保证金 */
    public static final String AMOUNT_TYPE_DEPOSIT = "押金保证金";

    /** 附件类型：询证函 */
    public static final String FILE_BUSS_TYPE = "confirmation";

}
