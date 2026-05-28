package com.ruoyi.common.core.constant;

/**
 * @Description: Fssc2常量类
 * @Author: zhoum
 * @Date: 2024年4月16日 21:04
 * @Version: v1.0
 **/
public class Fssc2Constant {

    /**
     * FSSC2接口返回状态；0 成功；1 失败
     */
    public static final Integer SUCCESS = 0;

    public static final Integer FAIL = 1;

    /** 2.0 查询财务经理待支付任务池接口 */
    public static final String FSSC2_PAY_MANAGER_URL = "fssc2.pay.manager.url";

    public static final String FSSC2_PAY_MODIFY_DATE_URL = "fssc2.pay.modify.payment.date.url";

    public static final String FSSC2_PAY_MODIFY_PAYMENT_TYPE_URL = "fssc2.pay.modify.payment.type.url";

    public static final String FSSC2_PAY_PAYMENT_METHOD_URL = "fssc2.pay.payment.method.url";

    public static final String FSSC2_PAY_BUKRS_URL = "fssc2.pay.bukrs.url";

    public static final String FSSC2_PAY_MANAGER_APPROVE_URL = "fssc2.pay.manager.approve.url";

    public static final String FSSC2_PAY_MANAGER_CANCEL_APPROVE_URL = "fssc2.pay.manager.cancel.approve.url";

    public static final String FSSC2_PAY_MANAGER_FREEZE_URL = "fssc2.pay.manager.freeze.url";

    public static final String FSSC2_PAY_MANAGER_APPROVED_BALANCE_URL = "fssc2.pay.manager.approved.balance.url";

    public static final String FSSC2_PAY_MANAGER_SUBMIT_CASHIER_URL = "fssc2.pay.manager.submit.cashier.url";

    //字典管理-系统是否
    public static final String SYS_YES_NO = "sys_yes_no";

    //字典管理-期望付款日来源
    public static final String PAY_MODIFY_SOURCE = "pay_modify_source";

    /** 2.0 EPM系统域名 */
    public static final String FSSC2_EPM_HOST_URL = "fssc2.epm.host.url";

    /** 2.0 AES算法加密秘钥 */
    public static final String FSSC2_AES_ENCRYPT_KEY = "fssc2.aes.encrypt.key";

}
