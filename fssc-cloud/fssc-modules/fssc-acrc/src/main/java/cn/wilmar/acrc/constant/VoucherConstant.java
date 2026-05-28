package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: VoucherConstant
 * @Description: 记账引擎凭证常量类
 * @Author: yangmingrui
 * @CreateAt: 2025-11-27 9:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-27 9:49
 * @Comments: 记账引擎凭证常量类
 * @version: V1.0
 */
public class VoucherConstant {

    private VoucherConstant() {
    }

    /**
     * 凭证状态:GEN_FAIL-生成失败
     */
    public static final String VOUCHER_STATUS_GEN_FAIL = "GEN_FAIL";

    /**
     * 凭证状态:NON_PUSH-已生成未推送
     */
    public static final String VOUCHER_STATUS_NON_PUSH = "NON_PUSH";

    /**
     * 凭证状态:PUSHING-推送中
     */
    public static final String VOUCHER_STATUS_PUSHING = "PUSHING";

    /**
     * 凭证状态:ACCOUNTING-已推送记账中
     */
    public static final String VOUCHER_STATUS_ACCOUNTING = "ACCOUNTING";

    /**
     * 凭证状态:ACCOUNT_SUCCESS-已推送记账成功
     */
    public static final String VOUCHER_STATUS_ACCOUNT_SUCCESS = "ACCOUNT_SUCCESS";

    /**
     * 凭证状态:ACCOUNT_FAIL-已推送记账失败
     */
    public static final String VOUCHER_STATUS_ACCOUNT_FAIL = "ACCOUNT_FAIL";

    /**
     * 凭证状态:PUSH_FAIL-推送失败
     */
    public static final String VOUCHER_STATUS_PUSH_FAIL = "PUSH_FAIL";

    /**
     * 凭证类型:6-总账(General Ledger)
     */
    public static final String VOUCHER_TYPE_GL = "6";

    /**
     * 凭证操作类型:DEL-删除凭证数据
     */
    public static final String OPERATE_TYPE_DEL = "DEL";

    /**
     * 凭证操作类型:PUSH-推送sap
     */
    public static final String OPERATE_TYPE_PUSH = "PUSH";



}
