package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.mapper.AcrcFormRuleTimeMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleTimeService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_time(智能对账账单时间及推送时间)】的数据库操作Service实现
 * @createDate 2023-12-26 08:40:03
 */
@Slf4j
@Service
public class AcrcFormRuleTimeServiceImpl extends ServiceImpl<AcrcFormRuleTimeMapper, AcrcFormRuleTime>
        implements IAcrcFormRuleTimeService {

    @Autowired(required = false)
    AcrcFormRuleTimeMapper ruleTimeMapper;

    /**
     * @MethodName: convertRuleTime
     * @Description: 转换推送时间/账单时间的一条记录
     * 格式：d:1&t:13;d:2&t:13,14;w:5&t:8
     * @Author: guofeng5
     * @Date: 2024/1/8 19:12
     * @param: strTime
     * @return: cn.wilmar.acrc.domain.AcrcFormRuleTime
     */
    public static AcrcFormRuleTime convertRuleTime(String strTime) {
        //&拆分日期/周，时间
        String[] split2 = strTime.split(AcrcRuleConstant.SPECIAL_DELIMITER);
        if (split2.length < 2) {
            log.error(strTime + MessageUtil.getMessage(AcrcRuleConstant.INCORRECT_FORMAT));
        }
        AcrcFormRuleTime ruleTime = new AcrcFormRuleTime();
        String item = split2[0];
        String itemData = "";
        //D日期，W周，T时间
        if (item.contains(AcrcRuleConstant.SPECIAL_COLON)) {
            itemData = item.substring(item.indexOf(AcrcRuleConstant.SPECIAL_COLON) + 1, StringUtils.length(item));
        }
        if (item.contains("dw") || item.contains("DW")) {
            ruleTime.setEvenWeeks(getRuleTimeValue(itemData));
        } else if (item.contains("d") || item.contains("D")) {
            ruleTime.setDays(getRuleTimeValue(itemData));
        } else if (item.contains("w") || item.contains("W")) {
            ruleTime.setWeeks(getRuleTimeValue(itemData));
        }
        String itemTime = split2[1];
        if (itemTime.contains(AcrcRuleConstant.SPECIAL_COLON)) {
            itemTime = itemTime.substring(itemTime.indexOf(AcrcRuleConstant.SPECIAL_COLON) + 1, StringUtils.length(itemTime));
            ruleTime.setTimes(getRuleTimeValue(itemTime));
        }
        return ruleTime;
    }

    /**
     * 解析推送时间、账单时间的值
     *
     * @param: itemTime
     * @return:
     */
    @Deprecated
    public static String getRuleTimeValue(String itemTime) {
        if (itemTime.contains(AcrcRuleConstant.DELIMITER)) {
            StringBuilder builder = new StringBuilder();
            Arrays.stream(itemTime.split(AcrcRuleConstant.DELIMITER))
                    .forEach(item -> builder.append(analysis(item)).append(AcrcRuleConstant.DELIMITER));
            // 移除最后一个逗号
            String str = builder.toString();
            itemTime = StringUtils.substring(str, 0, str.length() - 1);
        } else {
            return analysis(itemTime);
        }
        return itemTime;
    }

    /**
     * 处理单一分组的值
     *
     * @param: itemTime
     * @return:
     */
    public static String analysis(String itemTime) {

        // 如果输入字符串包含特殊短划线，进行处理
        if (itemTime.contains(AcrcRuleConstant.SPECIAL_SHORT_LINE)) {
            String[] split = itemTime.split(AcrcRuleConstant.SPECIAL_SHORT_LINE);
            // 检查分割后是否得到两个部分
            if (CollUtil.size(split) == 2) {
                String start = split[0];
                String end = split[1];
                // 验证起始和结束时间是否为数字
                if (StringUtils.isNumeric(start) && StringUtils.isNumeric(end)) {
                    int startInt = Integer.parseInt(start);
                    int endInt = Integer.parseInt(end);
                    // 确保开始时间小于结束时间
                    if (startInt < endInt) {
                        StringBuilder builder = new StringBuilder();
                        for (int i = startInt; i <= endInt; i++) {
                            builder.append(i).append(AcrcRuleConstant.DELIMITER);
                        }
                        // 移除最后一个逗号
                        String str = builder.toString();
                        itemTime = StringUtils.substring(str, 0, str.length() - 1);
                    }
                }
            }
        }
        return itemTime;
    }

    /**
     * @MethodName: getRuleTimeValueV2
     * @Description: 解析推送时间、账单时间的值
     * @Author: yangmingrui
     * @Date: 2025/5/29 21:59
     * @param: str
     * @return: java.lang.String
     */
    public static List<String> getRuleTimeValueList(String str) {
        /*
         * 有一个str字符串，可能存在以下格式
         * 格式1：20-30
         * 格式2：4-5,22-23
         * 格式3：5,20-30
         * 格式4：3,7,10,14,17,21,25,29
         * 格式5：10
         * 现在需要一个java方法对str做以上处理
         *  按,分隔形成数组arr1[]
         * 针对数组中的每一个元素再判断是否包含-（只会包含一个-并且-两边都有数字不需要额外检验），如果包含-，则需要累出-两端数字之间所有的数字；
         * 如果不包含-，则直接返回元素中的数字；
         * 将数组中每个元素处理后的结果返回list
         * 示例：
         * 格式1输出结果20,21,22,23,24,25,26,27,28,29,30
         * 格式2输出结果4,5和22,23
         * 格式3输出结果5和20,21,22,23,24,25,26,27,28,29,30
         * 格式4输出结果3,7,10,14,17,21,25,29
         * 格式5输出结果10
         */
        if (StringUtils.isEmpty(str)) {
            return Collections.emptyList();
        }
        List<String> rs = new ArrayList<>();
        String[] parts = str.split(AcrcRuleConstant.DELIMITER);
        for (String part : parts) {
            part = part.trim();
            if (part.contains(AcrcRuleConstant.SPECIAL_SHORT_LINE)) {
                String[] range = part.split(AcrcRuleConstant.SPECIAL_SHORT_LINE);
                int start = Integer.parseInt(range[0].trim());
                int end = Integer.parseInt(range[1].trim());
                List<String> numbers = new ArrayList<>();
                for (int i = start; i <= end; i++) {
                    numbers.add(i + StringUtils.EMPTY);
                }
                rs.add(String.join(AcrcRuleConstant.DELIMITER, numbers));
            } else {
                rs.add(part);
            }
        }

        return rs;
    }

    /**
     * @MethodName: queryRuleTimeByBusId
     * @Description: 按周、小时返回当前需要对账客户的业务单号
     * @Author: guofeng5
     * @Date: 2023/12/27 17:45
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormRuleTime>
     */
    @Slave
    @Override
    public List<String> queryAcrcRuleByWeek(int searchType) {
        List<String> busIdList = new ArrayList<>();
        Date date = new Date();
        int dayfWeek = DateUtil.dayOfWeek(date);
        // 西方日历每周日为第一天，
        // 国内每周一为第一天，
        // 在获取当前日期为一周第几天时，
        // 如获取到的是1，按西方日历为一周的第一天，即周日，需要转换成国内的周日，7
        // 如果获取到的是2，按西方日历为一周的第二天，即周一，需要转换成国内的周一，1
        if (dayfWeek == 1) {
            dayfWeek = 7;
        } else {
            dayfWeek = dayfWeek - 1;
        }
        // 按周几+时间，获取生效的智能对账配置业务单号
        int hour = DateUtil.hour(date, true);
        List<AcrcFormRuleTime> acrcFormRuleTimes = ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>()
                        .like(AcrcFormRuleTime::getWeeks, dayfWeek + "")
                        // 精确匹配小时 (hour)
                        .apply("FIND_IN_SET({0}, times)", hour)
                        .eq(AcrcFormRuleTime::getRuleStatus, "A"));
        if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
            busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }
        return busIdList;
    }

    @Override
    public List<String> queryAcrcRuleOfWeekBySearchType(int searchType) {
        List<String> busIdList = new ArrayList<>();
        List<AcrcFormRuleTime> acrcFormRuleTimes = queryAcrcRuleOfWeekDetail(searchType);
        if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
            busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }
        return busIdList;
    }

    @Override
    public List<String> queryAcrcRuleOfWeekBySearchType(int searchType, boolean byHour) {
        List<String> busIdList = new ArrayList<>();
        List<AcrcFormRuleTime> acrcFormRuleTimes = queryAcrcRuleOfWeekDetail(searchType, byHour);
        if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
            busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }
        return busIdList;
    }

    @Slave
    @Override
    public List<AcrcFormRuleTime> queryAcrcRuleOfWeekDetail(int searchType) {
        Date date = new Date();
        int dayfWeek = DateUtil.dayOfWeek(date);
        // 西方日历每周日为第一天，
        // 国内每周一为第一天，
        // 在获取当前日期为一周第几天时，
        // 如获取到的是1，按西方日历为一周的第一天，即周日，需要转换成国内的周日，7
        // 如果获取到的是2，按西方日历为一周的第二天，即周一，需要转换成国内的周一，1
        if (dayfWeek == 1) {
            dayfWeek = 7;
        } else {
            dayfWeek = dayfWeek - 1;
        }
        // 按周几+时间，获取生效的智能对账配置业务单号
        int hour = DateUtil.hour(date, true);
        return ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>()
                        .like(AcrcFormRuleTime::getWeeks, dayfWeek + "")
                        // 精确匹配小时 (hour)
                        .apply("FIND_IN_SET({0}, times)", hour)
                        .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                        .eq(AcrcFormRuleTime::getCategory, searchType));
    }

    private List<AcrcFormRuleTime> queryAcrcRuleOfWeekDetail(int searchType, boolean byHour) {
        Date date = new Date();
        int dayOfWeek = DateUtil.dayOfWeek(date);

        // 转换西方日历到国内日历（周日:1->7，周一:2->1，以此类推）
        if (dayOfWeek == 1) {
            dayOfWeek = 7;
        } else {
            dayOfWeek--;
        }

        // 构建查询条件
        LambdaQueryWrapper<AcrcFormRuleTime> wrapper = new LambdaQueryWrapper<AcrcFormRuleTime>()
                .like(AcrcFormRuleTime::getWeeks, String.valueOf(dayOfWeek))
                .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .eq(AcrcFormRuleTime::getCategory, searchType);

        // 根据byHour参数决定是否按小时筛选
        if (byHour) {
            int hour = DateUtil.hour(date, true);
            wrapper.apply("FIND_IN_SET({0}, times)", hour);
        }

        return ruleTimeMapper.selectList(wrapper);
    }

    @Override
    public List<String> queryAcrcRuleOfEvenWeek(int searchType) {
        List<String> busIdList = new ArrayList<>();
        if (AcrcRuleUtil.isEvenWeek()) {
            List<AcrcFormRuleTime> acrcFormRuleTimes = queryAcrcRuleOfEvenWeekDetail(searchType);
            if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
                busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
            }
        }
        return busIdList;
    }

    @Override
    public List<String> queryAcrcRuleOfEvenWeek(int searchType, boolean byHour) {
        List<String> busIdList = new ArrayList<>();
        if (AcrcRuleUtil.isEvenWeek()) {
            List<AcrcFormRuleTime> acrcFormRuleTimes = queryAcrcRuleOfEvenWeekDetail(searchType, byHour);
            if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
                busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
            }
        }
        return busIdList;
    }

    @Slave
    @Override
    public List<AcrcFormRuleTime> queryAcrcRuleOfEvenWeekDetail(int searchType) {
        Date date = new Date();
        int dayfWeek = DateUtil.dayOfWeek(date);
        // 西方日历每周日为第一天，
        // 国内每周一为第一天，
        // 在获取当前日期为一周第几天时，
        // 如获取到的是1，按西方日历为一周的第一天，即周日，需要转换成国内的周日，7
        // 如果获取到的是2，按西方日历为一周的第二天，即周一，需要转换成国内的周一，1
        if (dayfWeek == 1) {
            dayfWeek = 7;
        } else {
            dayfWeek = dayfWeek - 1;
        }
        // 按周几+时间，获取生效的智能对账配置业务单号
        int hour = DateUtil.hour(date, true);
        return ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>()
                        .like(AcrcFormRuleTime::getEvenWeeks, dayfWeek + "")
                        // 精确匹配小时 (hour)
                        .apply("FIND_IN_SET({0}, times)", hour)
                        .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                        .eq(AcrcFormRuleTime::getCategory, searchType));
    }

    private List<AcrcFormRuleTime> queryAcrcRuleOfEvenWeekDetail(int searchType, boolean byHour) {
        Date date = new Date();
        int dayOfWeek = DateUtil.dayOfWeek(date);
        // 西方日历每周日为第一天，
        // 国内每周一为第一天，
        // 在获取当前日期为一周第几天时，
        // 如获取到的是1，按西方日历为一周的第一天，即周日，需要转换成国内的周日，7
        // 如果获取到的是2，按西方日历为一周的第二天，即周一，需要转换成国内的周一，1
        dayOfWeek = dayOfWeek == 1 ? 7 : dayOfWeek - 1;

        int hour = DateUtil.hour(date, true);

        LambdaQueryWrapper<AcrcFormRuleTime> queryWrapper = new LambdaQueryWrapper<AcrcFormRuleTime>()
                .like(AcrcFormRuleTime::getEvenWeeks, String.valueOf(dayOfWeek))
                .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .eq(AcrcFormRuleTime::getCategory, searchType);

        // 根据byHour参数决定是否添加小时查询条件
        if (byHour) {
            queryWrapper.apply("FIND_IN_SET({0}, times)", hour);
        }

        return ruleTimeMapper.selectList(queryWrapper);
    }

    @Slave
    @Override
    public List<String> queryAcrcRuleOfDayBySearchType(int searchType) {
        List<String> busIdList = new ArrayList<>();
        Date date = new Date();
        //获取当前时期是几号
        int dayfMonth = DateUtil.dayOfMonth(date);
        //获取当前小时
        int hour = DateUtil.hour(date, true);
        // 按当前日期是几号+时间，获取生效的智能对账配置业务单号
        List<AcrcFormRuleTime> acrcFormRuleTimes = ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>()
                        // 精确匹配天 (dayOfMonth)
                        .apply("FIND_IN_SET({0}, days)", dayfMonth)
                        // 精确匹配小时 (hour)
                        .apply("FIND_IN_SET({0}, times)", hour)
                        .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                        .eq(AcrcFormRuleTime::getCategory, searchType)
        );
        if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
            busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }
        return busIdList;
    }

    @Override
    public List<String> queryAcrcRuleOfDayBySearchType(int searchType, boolean byHour) {
        List<String> busIdList = new ArrayList<>();
        Date date = new Date();
        //获取当前时期是几号
        int dayfMonth = DateUtil.dayOfMonth(date);
        //获取当前小时
        int hour = DateUtil.hour(date, true);
        // 按当前日期是几号+时间，获取生效的智能对账配置业务单号
        List<AcrcFormRuleTime> acrcFormRuleTimes;
        LambdaQueryWrapper<AcrcFormRuleTime> queryWrapper = new LambdaQueryWrapper<AcrcFormRuleTime>()
                // 精确匹配天 (dayOfMonth)
                .apply("FIND_IN_SET({0}, days)", dayfMonth)
                .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .eq(AcrcFormRuleTime::getCategory, searchType);

        if (byHour) {
            // 精确匹配小时 (hour)
            queryWrapper.apply("FIND_IN_SET({0}, times)", hour);
        }

        acrcFormRuleTimes = ruleTimeMapper.selectList(queryWrapper);
        if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
            busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }
        return busIdList;
    }

    @Slave
    @Override
    public List<AcrcFormRuleTime> queryAcrcRuleOfFirstDayDetail(int searchType) {
        List<String> busIdList = new ArrayList<>();
        Date date = new Date();
        //获取当前时期是几号
        int dayOfMonth = DateUtil.dayOfMonth(date);
        //获取当前小时
        int hour = DateUtil.hour(date, true);

        // 按当前日期是几号+时间，获取生效的智能对账配置业务单号
        List<AcrcFormRuleTime> list = ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>()
                        .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                        .eq(AcrcFormRuleTime::getCategory, searchType)
        );

        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }

        // 过滤出满足条件的规则
        return list.stream()
                .filter(rule -> isMatchFirstDayAndHour(rule, dayOfMonth, hour))
                .collect(Collectors.toList());
    }

    /**
     * 判断规则是否匹配当前日期和时间的首个连续区间
     */
    private boolean isMatchFirstDayAndHour(AcrcFormRuleTime rule, int currentDay, int currentHour) {
        // 解析days字段
        List<Integer> days = parseStringToIntList(rule.getDays());
        // 解析times字段
        List<Integer> times = parseStringToIntList(rule.getTimes());

        if (CollUtil.isEmpty(days) || CollUtil.isEmpty(times)) {
            return false;
        }

        // 获取days的所有连续区间首个数字
        Set<Integer> firstDaysOfSegments = getFirstNumbersOfContinuousSegments(days);
        // 获取times的所有连续区间首个数字
        Set<Integer> firstHoursOfSegments = getFirstNumbersOfContinuousSegments(times);

        // 判断当前day和hour是否分别在对应的首个数字集合中
        return firstDaysOfSegments.contains(currentDay) && firstHoursOfSegments.contains(currentHour);
    }

    /**
     * 将逗号分隔的字符串解析为整数列表
     */
    private List<Integer> parseStringToIntList(String str) {
        if (StrUtil.isBlank(str)) {
            return new ArrayList<>();
        }

        return Arrays.stream(str.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    /**
     * 获取连续区间的首个数字集合
     * 例如：[2,3,4,7,8,9] -> [2,7]
     *      [7,8,9,15,16,18,20] -> [7,15,18,20]
     */
    private Set<Integer> getFirstNumbersOfContinuousSegments(List<Integer> numbers) {
        if (CollUtil.isEmpty(numbers)) {
            return new HashSet<>();
        }

        List<Integer> sortedNumbers = numbers.stream()
                .sorted()
                .collect(Collectors.toList());

        Set<Integer> firstNumbers = new HashSet<>();
        firstNumbers.add(sortedNumbers.getFirst());

        IntStream.range(1, sortedNumbers.size())
                .filter(i -> sortedNumbers.get(i) != sortedNumbers.get(i - 1) + 1)
                .forEach(i -> firstNumbers.add(sortedNumbers.get(i)));

        return firstNumbers;
    }

    /**
     * @MethodName: queryRuleTimeByBusId
     * @Description: 按日期、小时返回当前需要对账客户的业务单号
     * @Author: guofeng5
     * @Date: 2023/12/27 17:45
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormRuleTime>
     */
    @Slave
    @Override
    public List<String> queryAcrcRuleByDay(int searchType) {
        List<String> busIdList = new ArrayList<>();
        Date date = new Date();
        //获取当前时期是几号
        int dayfMonth = DateUtil.dayOfMonth(date);
        //获取当前小时
        int hour = DateUtil.hour(date, true);
        // 按当前日期是几号+时间，获取生效的智能对账配置业务单号
        List<AcrcFormRuleTime> acrcFormRuleTimes = ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>()
                        // 精确匹配天 (dayfMoth)
                        .apply("FIND_IN_SET({0}, days)", dayfMonth)
                        // 精确匹配小时 (hour)
                        .apply("FIND_IN_SET({0}, times)", hour)
                        .eq(AcrcFormRuleTime::getRuleStatus, "A")
        );
        if (CollUtil.isNotEmpty(acrcFormRuleTimes)) {
            busIdList = acrcFormRuleTimes.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }
        return busIdList;
    }

    /**
     * @MethodName: queryRuleTimeByBusId
     * @Description: 按业务单号获取账单时间、推送时间数据信息
     * @Author: guofeng5
     * @Date: 2023/12/27 17:45
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormRuleTime>
     */
    @Slave
    @Override
    public List<AcrcFormRuleTime> queryPushTimeByBusId(String businessId) {
        List<AcrcFormRuleTime> list = new ArrayList<>();
        if (StringUtils.isEmpty(businessId)) {
            return list;
        }
        list = ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>().
                        eq(AcrcFormRuleTime::getBusinessId, businessId)
                        .eq(AcrcFormRuleTime::getCategory, AcrcRuleConstant.ACRC_RULE_PUSH_TIME));
        return list;
    }

    @Slave
    @Override
    public List<AcrcFormRuleTime> queryBillTimeByBusId(String businessId) {
        List<AcrcFormRuleTime> list = new ArrayList<>();
        if (StringUtils.isEmpty(businessId)) {
            return list;
        }
        list = ruleTimeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleTime>().
                        eq(AcrcFormRuleTime::getBusinessId, businessId)
                        .eq(AcrcFormRuleTime::getCategory, AcrcRuleConstant.ACRC_RULE_BILL_TIME));
        return list;
    }

    /**
     * @MethodName: generateRuleTime
     * @Description: 将推送时间，账单时间转换为ruleTime信息
     * 格式：d:1&t:13;d:2&t:13,14;w:5&t:8
     * @Author: guofeng5
     * @Date: 2024/1/8 19:07
     * @param: strTime
     * @param: strSettlementPeriod
     * @param: category
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormRuleTime>
     */
    @Override
    public List<AcrcFormRuleTime> generateRuleTime(String strTime, String strSettlementPeriod, int category) {
        List<AcrcFormRuleTime> tempList = new ArrayList<>();
        if (StringUtils.isEmpty(strTime)) {
            return tempList;
        }

        // 1. 处理实时交票的特殊情况
        if (category == AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME) {
            if (StringUtils.equals(strTime, AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR)) {
                AcrcFormRuleTime ruleTime = new AcrcFormRuleTime();
                ruleTime.setTimeType(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ANYTIME);
                ruleTime.setCategory(category);
                tempList.add(ruleTime);
                return tempList;
            } 
            // #6597 #7174 只有对账类型=直挂直对，才可以选择按需
            if (StringUtils.equals(strTime, AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR_ONDEMAND)){
                AcrcFormRuleTime ruleTime = new AcrcFormRuleTime();
                ruleTime.setTimeType(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ONDEMAND);
                ruleTime.setCategory(category);
                tempList.add(ruleTime);
                return tempList;
            }
            
            
        }

        // 2. 统一处理单组和多组规则
        if (category == AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME) {
            // 处理交票时间的特殊情况
            if (strTime.contains(AcrcRuleConstant.SEMICOLON)) {
                for (String segment : strTime.split(AcrcRuleConstant.SEMICOLON)) {
                    tempList.addAll(parseRuleSegment(segment, category));
                }
            } else {
                tempList.addAll(parseRuleSegmentForInvoice(strTime, category));
            }
        } else {
            // 处理其他类型时间规则
            if (strTime.contains(AcrcRuleConstant.SEMICOLON)) {
                for (String segment : strTime.split(AcrcRuleConstant.SEMICOLON)) {
                    if (segment.contains(AcrcRuleConstant.SPECIAL_DELIMITER)) {
                        tempList.addAll(parseRuleSegment(segment, category));
                    }
                }
            } else if (strTime.contains(AcrcRuleConstant.SPECIAL_DELIMITER)) {
                tempList.addAll(parseRuleSegment(strTime, category));
            }
        }


        // 3. 处理结算周期
        if (category == AcrcRuleConstant.ACRC_RULE_BILL_TIME &&
                StringUtils.isNotEmpty(strSettlementPeriod) &&
                !tempList.isEmpty()) {

            if (strSettlementPeriod.contains(AcrcRuleConstant.SEMICOLON)) {
                String[] periods = strSettlementPeriod.split(AcrcRuleConstant.SEMICOLON);
                int maxIndex = Math.min(tempList.size(), periods.length);
                for (int i = 0; i < maxIndex; i++) {
                    tempList.get(i).setSettlementPeriod(periods[i]);
                }
            } else {
                tempList.getFirst().setSettlementPeriod(strSettlementPeriod);
            }
        }

        return tempList;
    }

    /**
     * @MethodName: parseRuleSegment
     * @Description: 处理分段的时间
     * @Author: yangmingrui
     * @Date: 2025/5/30 14:29
     * @param: segment
     * @param: category
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormRuleTime>
     */
    private List<AcrcFormRuleTime> parseRuleSegment(String segment, int category) {
        if(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME  != category){

        }
        String[] parts = segment.split(AcrcRuleConstant.SPECIAL_DELIMITER, 2);
        if (parts.length < 2) {
            log.error("{} {}", segment, MessageUtil.getMessage(AcrcRuleConstant.INCORRECT_FORMAT));
            return Collections.emptyList();
        }

        // 解析日期/周部分
        String dayPart = parts[0];
        String dayValues = StringUtils.EMPTY;
        int dayColonIndex = dayPart.indexOf(AcrcRuleConstant.SPECIAL_COLON);
        if (dayColonIndex != -1) {
            dayValues = dayPart.substring(dayColonIndex + 1);
        }
        List<String> daysList = getRuleTimeValueList(dayValues);

        // 解析时间部分
        String timePart = parts[1];
        String timeValues = StringUtils.EMPTY;
        int timeColonIndex = timePart.indexOf(AcrcRuleConstant.SPECIAL_COLON);
        if (timeColonIndex != -1) {
            timeValues = timePart.substring(timeColonIndex + 1);
        }
        List<String> timesList = getRuleTimeValueList(timeValues);

        if (CollUtil.isEmpty(daysList)) {
            return Collections.emptyList();
        }

        List<AcrcFormRuleTime> result = new ArrayList<>();
        int daySize = daysList.size();
        for (int i = 0; i < daysList.size(); i++) {
            AcrcFormRuleTime ruleTime = new AcrcFormRuleTime();
            ruleTime.setCategory(category);

            // 根据前缀设置日期/周类型
            String dayValue = daysList.get(i);
            if (dayPart.contains("dw") || dayPart.contains("DW")) {
                ruleTime.setEvenWeeks(dayValue);
            } else if (dayPart.contains("d") || dayPart.contains("D")) {
                ruleTime.setDays(dayValue);
            } else if (dayPart.contains("w") || dayPart.contains("W")) {
                ruleTime.setWeeks(dayValue);
            }
            // 开票时间对应类型为2, 去掉时间部分 保留日期
                // 设置对应时间（如有）
                if (daySize == 1) {
                    if (CollUtil.isNotEmpty(timesList)) {
                        ruleTime.setTimes(String.join(AcrcRuleConstant.DELIMITER, timesList));
                    }
                } else {
                    if (1 == timesList.size()) {
                        ruleTime.setTimes(timesList.getFirst());
                    } else {
                        if (i < timesList.size()) {
                            ruleTime.setTimes(timesList.get(i));
                        }
                    }
                }

            result.add(ruleTime);
        }
        return result;
    }

    private List<AcrcFormRuleTime> parseRuleSegmentForInvoice(String segment, int category) {

        // 解析日期/周部分
        String dayValues = StringUtils.EMPTY;
        int dayColonIndex = segment.indexOf(AcrcRuleConstant.SPECIAL_COLON);
        if (dayColonIndex != -1) {
            dayValues = segment.substring(dayColonIndex + 1);
        }
        List<String> daysList = getRuleTimeValueList(dayValues);

        if (CollUtil.isEmpty(daysList)) {
            return Collections.emptyList();
        }

        List<AcrcFormRuleTime> result = new ArrayList<>();
        for (int i = 0; i < daysList.size(); i++) {
            AcrcFormRuleTime ruleTime = new AcrcFormRuleTime();
            ruleTime.setCategory(category);

            // 根据前缀设置日期/周类型
            String dayValue = daysList.get(i);
            if (segment.contains("dw") || segment.contains("DW")) {
                ruleTime.setEvenWeeks(dayValue);
            } else if (segment.contains("d") || segment.contains("D")) {
                ruleTime.setDays(dayValue);
            } else if (segment.contains("w") || segment.contains("W")) {
                ruleTime.setWeeks(dayValue);
            }
            result.add(ruleTime);
        }
        return result;
    }
}
