package cn.wilmar.acrc.constant;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通知对账常量类
 * @date 2025/3/22 10:28
 */
public class NotifyAcctConstant {

    /**
     * 收退货数据校验
     */
    public static final String IMPORT_ST_CHECK = "notifyAcctImportStCheck";
    /**
     * 票折费用数据校验
     */
    public static final String IMPORT_DF_CHECK = "notifyAcctImportDfCheck";

    /**
     * 本期是否结算(是)
     */
    public static final String YES_SETTLEMENT_FLAG = "0";
    /**
     * 本期是否结算(否：无结算数据)
     */
    public static final String NO_SETTLEMENT_FLAG = "1";
    /**
     * 本期是否结算(否：暂缓结算)
     */
    public static final String DELAY_SETTLEMENT_FLAG = "2";

    public static final String ACCT_DATA_CACHE_KEY = "notify_acct_data:";
    public static final String ACCT_FILE_CACHE_KEY = "notify_acct_file:";
}
