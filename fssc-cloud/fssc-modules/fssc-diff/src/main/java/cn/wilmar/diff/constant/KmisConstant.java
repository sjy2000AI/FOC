package cn.wilmar.diff.constant;

import cn.hutool.core.date.DatePattern;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @Description: KMIS常量
 * @Author: xinpu
 * @Date: 2024-01-26 13:48
 * @Version: v1.0
 **/
public class KmisConstant {
    private KmisConstant() {
    }

    /**接收系统*/
    public static final String CCP_SYSTEM_ID = "CCP";

    /**消息成功编码*/
    public static final String MESSAGE_CODE_SUCCESS = "S";

    /**消息失败编码*/
    public static final String MESSAGE_CODE_ERROR = "E";

    /**日志入库成功状态编码*/
    public static final int LOG_STATUS_SUCCESS = 1;

    /**厂编财年判断月份，默认6*/
    public static final int KMIS_CS_MONTH = 6;

    /**实销实补价策-费用投入小类，只读list*/
    public static final List<String> SPREAD_PS_EXCLUDE_LITTLE_CLASS = List.of("10169", "10172", "10176", "10178");

    /**数据类型：厂编*/
    public static final String KMIS_DATA_TYPE_CS = "cs";
    /**数据类型：价策单*/
    public static final String KMIS_DATA_TYPE_PS = "ps";
    /**数据类型：价策活动单，仅家乐氏*/
    public static final String KMIS_DATA_TYPE_PSACT = "psact";
    /**同步失败消息代码*/
    public static final String RECEIVED_MESSAGE = "mule.kmis.cs.receivedFail";
    /**返回日期格式：yyyy-MM-dd HH:mm:ss*/
    public static final DateTimeFormatter BACK_DATE_FORMATTER = DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN);

    /**
     * CCP2接收厂编地址
     */
    public static final String DIFF_CCP2_URL_CS = "diff.ccp2.url.cs";
    /**
     * CCP2接收价策地址
     */
    public static final String DIFF_CCP2_URL_PS = "diff.ccp2.url.ps";
    /**
     * CCP2接收价策活动单地址
     */
    public static final String DIFF_CCP2_URL_PSACT = "diff.ccp2.url.psact";
    /**
     * CCP2服务接口账号
     */
    public static final String CCP2_SERVICE_UID = "ccp2.service.userid";
    /**
     * CCP2服务账号密码
     */
    public static final String CCP2_SERVICE_PWD = "ccp2.service.password";

    /**活动价策单接收成功*/
    public static final int MESSAGE_PSACT_SUCCESS = 1;

    /**活动价策单接收失败*/
    public static final int MESSAGE_PSACT_ERROR = 0;

    /**家乐氏销售组织*/
    public static final String VKORG_YJSO = "YJSO";
    
    /**系统来源-中台*/
    public static final String DATA_SOURCE_MDP = "MDP";

}