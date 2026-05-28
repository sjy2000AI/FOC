package cn.wilmar.diff.constant;

/**
 * @Description: 字典码KEY常量类
 * @Author: xinpu
 * @Date: 2024-01-05 16:48
 * @Version: v1.0
 **/
public class DictConstant {

    private DictConstant() {
    }

    /**
     * 配置通配符号
     */
    public static final String CFG_WILDCARD_CHARACTERS = "*";

    /**
     * ACRC是否
     */
    public static final String ARCR_YES_NO = "acrc_yes_no";
    /**
     * 理货状态
     */
    public static final String TALLY_STATUS = "ar_dz24_tally_status";

    /**
     * 匹配原因
     */
    public static final String MATCHING_REASON = "ar_dz16_match_reason";

    /**
     * 价差：差异承担方
     */
    public static final String SPREAD_DIFF_BEARER = "ar_dz08_diff_bearer";

    /**
     * 价差：匹配原因
     */
    public static final String SPREAD_DIFF_REASONS = "ar_dz08_diff_reasons";

    /**
     * 价差：强制关联价策配置表
     */
    public static final String SPREAD_CFG_RPPI = "ar_dz08_rppi_cfg";

    /**
     * 价差：强制关联价策配置表
     */
    public static final String SPREAD_CFG_TAIL = "ar_dz08_tail_cfg";

    /**
     * MULE接口地址：创建SAP借贷项订单
     */
    public static final String URL_CREATE_YH_SO = "diff.mule.url.create.so";

    /**
     * MULE接口地址：创建SAP发票
     */
    public static final String URL_CREATE_YH_INVOICE = "diff.mule.url.create.invoice";

    /**
     * MULE接口地址：ZDF理货
     */
    public static final String URL_CREATE_ZDF_TALLY = "diff.mule.url.zdf.tally";

    /**
     * MULE接口地址：回写KMIS厂编同步消息
     */
    public static final String URL_BACK_CS = "diff.mule.url.back.cs";

    /**
     * MULE接口地址：回写KMIS价策同步消息
     */
    public static final String URL_BACK_PS = "diff.mule.url.back.ps";

    /**
     * MULE接口地址：回写中台价策同步消息
     */
    public static final String URL_BACK_MDP_PS = "diff.mule.url.back.mdp.ps";

}
