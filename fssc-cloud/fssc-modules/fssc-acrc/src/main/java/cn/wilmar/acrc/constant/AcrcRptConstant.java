package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: AcrcRptConstant
 * @Description: 对账报表常量
 * @Author: yangmingrui
 * @CreateAt: 2025-06-25 11:14
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-06-25 11:14
 * @Comments: 对账报表常量
 * @version: V1.0
 */
public class AcrcRptConstant {

    /**
     * Description: 对账数据查询报表-对账状态：0-对账中
     */
    public static final String ACRC_RPT_ACCT_STATUS_ACCTING = "0";

    /**
     * Description: 对账数据查询报表-对账状态：1-对账完成
     */
    public static final String ACRC_RPT_ACCT_STATUS_COMPLETE = "1";

    /**
     * Description: 对账数据查询报表-对账状态：3-未对账
     */
    public static final String ACRC_RPT_ACCT_STATUS_UNACCT = "3";

    /**
     * Description: 对账数据查询报表-对账状态：4-标记删除
     */
    public static final String ACRC_RPT_ACCT_STATUS_DELETE = "4";

    private AcrcRptConstant(){}
}
