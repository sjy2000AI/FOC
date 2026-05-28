package cn.wilmar.diff.constant;

/**
 * @Description: 未理货流程常量
 * @Author: xinpu
 * @Date: 2024-01-12 16:49
 * @Version: v1.0
 **/
public class TallyConstant {
    private TallyConstant() {
    }

    /**
     * 理货标识：未推送
     */
    public static final int TALLY_MARK_NO = 0;
    /**
     * 理货标识：已推送
     */
    public static final int TALLY_MARK_YES = 1;
    /**
     * 编码：理货状态：未PGI
     */
    public static final String TALLY_STATUS_NO_PGI = "no_pgi";
    /**
     * 描述：理货状态：未PGI
     */
    public static final String DESC_TALLY_STATUS_NO_PGI = "未PGI";
    /**
     * 编码：理货状态：未ZDF
     */
    public static final String TALLY_STATUS_NO_ZDF = "no_zdf";

    /**
     * 编码：理货状态：未知
     */
    public static final String TALLY_STATUS_UN_KNOWN = "un_known";

    /**
     * 描述：理货状态：未ZDF
     */
    public static final String DESC_TALLY_STATUS_NO_ZDF = "未ZDF";
    /**
     * 编码：理货状态：已ZDF
     */
    public static final String TALLY_STATUS_YES_ZDF = "yes_zdf";
    /**
     * 描述：理货状态：已ZDF
     */
    public static final String DESC_TALLY_STATUS_YES_ZDF = "已ZDF";
    /**
     * 描述：PGI状态A
     */
    public static final String PGI_STATUS_A = "A";
    /**
     * 描述：PGI状态C
     */
    public static final String PGI_STATUS_C = "C";
    /**
     * 描述：开票状态A
     */
    public static final String INVOICE_STATUS_A = "A";
    /**
     * 描述：开票状态C
     */
    public static final String INVOICE_STATUS_C = "C";
    /**
     * ZDF理货服务名
     */
    public static final String ZDF_SERVICE_NAME = "adjustQtyOnClient";
    /**
     * ZDF理货接收数据成功
     */
    public static final String CALLBACK_STATUS_SUCCESS = "S";

}
