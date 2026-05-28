package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_time(智能对账账单时间及推送时间)】的数据库操作Service
 * @createDate 2023-12-26 08:40:03
 */
public interface IAcrcFormRuleTimeService extends IService<AcrcFormRuleTime> {
    @Deprecated
    List<String> queryAcrcRuleByWeek(int searchType);

    @Deprecated
    List<String> queryAcrcRuleByDay(int searchType);

    /**
     * 根据类型查询智能对账账单时间及推送时间
     * 原来的queryAcrcRuleByWeek方法虽然传入了searchType，但是并没有用，我也不知道为什么，反正是坑！就另起一个方法
     *
     * @param searchType 类型
     * @return: java.util.List<java.lang.String>
     * @author: zhanliangliang
     * @time: 2025/3/22 14:33
     */
    List<String> queryAcrcRuleOfWeekBySearchType(int searchType);

    /**
     * @MethodName: queryAcrcRuleOfWeekBySearchType
     * @Description: 根据类型查询智能对账账单时间及推送时间
     * @Author: yangmingrui
     * @Date: 2026/1/29 15:07
     * @param: searchType
     * @param: byHour 是否精确到小时
     * @return: java.util.List<java.lang.String>
     *
     */
    List<String> queryAcrcRuleOfWeekBySearchType(int searchType, boolean byHour);

    List<AcrcFormRuleTime> queryAcrcRuleOfWeekDetail(int searchType);

    /**
     * @MethodName: queryAcrcRuleOfEvenWeek
     * @Description: 根据类型查询智能对账账单时间及推送时间是双周的
     * @Author: yangmingrui
     * @Date: 2025/5/22 9:53
     * @param: searchType
     * @return: java.util.List<java.lang.String>
     */
    List<String> queryAcrcRuleOfEvenWeek(int searchType);

    /**
     * @MethodName: queryAcrcRuleOfEvenWeek
     * @Description: 根据类型查询智能对账账单时间及推送时间是双周的
     * @Author: yangmingrui
     * @Date: 2026/1/29 15:06
     * @param: searchType
     * @param: byHour 是否精确到小时
     * @return: java.util.List<java.lang.String>
     *
     */
    List<String> queryAcrcRuleOfEvenWeek(int searchType, boolean byHour);

    List<AcrcFormRuleTime> queryAcrcRuleOfEvenWeekDetail(int searchType);

    /**
     * 根据类型查询智能对账账单时间及推送时间
     * 原来的queryAcrcRuleByDay方法虽然传入了searchType，但是并没有用，我也不知道为什么，反正是坑！就另起一个方法
     *
     * @param searchType 类型
     * @return: java.util.List<java.lang.String>
     * @author: zhanliangliang
     * @time: 2025/3/22 14:33
     */
    List<String> queryAcrcRuleOfDayBySearchType(int searchType);


    /**
     * @MethodName: queryAcrcRuleOfDayBySearchType
     * @Description: 根据类型查询智能对账规则
     * @Author: yangmingrui
     * @Date: 2026/1/29 15:06
     * @param: searchType
     * @param: byHour 是否精确到小时
     * @return: java.util.List<java.lang.String>
     *
     */
    List<String> queryAcrcRuleOfDayBySearchType(int searchType, boolean byHour);

    /**
     * 根据类型查询智能对账账单时间及推送时间，若果多个联系的天数，只匹配第一个
     *
     * @param searchType 类型
     * @return: java.util.List<AcrcFormRuleTime>
     * @author: zhanliangliang
     * @time: 2025/7/1 11:05
     */
    List<AcrcFormRuleTime> queryAcrcRuleOfFirstDayDetail(int searchType);

    List<AcrcFormRuleTime> queryPushTimeByBusId(String businessId);

    List<AcrcFormRuleTime> queryBillTimeByBusId(String businessId);

    List<AcrcFormRuleTime> generateRuleTime(String strTime, String strSettlementPeriod, int category);
}
