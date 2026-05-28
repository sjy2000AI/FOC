package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleItem;
import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapOrderChannel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc
 * @ClassName: util
 * @Description: 智能对账系统配置工具类
 * @Author: guofeng5
 * @CreateAt: 2024-01-09 22:43
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-09 22:43
 * @Comments: 智能对账系统配置工具类
 * @version: V1.0
 */
public class AcrcRuleUtil {

    /**
     * @MethodName: queryKey
     * @Description: 导入excel中，将上传的数据转换成key
     * @Author: guofeng5
     * @Date: 2024/1/9 22:08
     * @param: str 需要截取的字符串
     * @return: java.lang.String
     */
    public static String queryStrKey(String str) {
        String code = str;
        if (StringUtils.isNotEmpty(str) && str.contains("-")) {
            code = str.substring(0, str.indexOf("-"));
        }
        return code;
    }

    /**
     * @MethodName: queryNumKey
     * @Description: 获取下拉选项key，默认返回0-否
     * @Author: guofeng5
     * @Date: 2024/1/10 8:45
     * @param: str
     * @return: int
     */
    public static int queryNumKey(String str) {
        int numKey = 0;
        str = queryStrKey(str);
        if (StringUtils.isNumeric(str)) {
            numKey = Integer.parseInt(str);
        }
        return numKey;
    }

    public static String queryExportFieldDesc(String value, String label) {
        if (StringUtils.isEmpty(value)) {
            return "";
        }
        String descFormat = "%s-%s";
        return String.format(descFormat, StringUtils.trimToEmpty(value), StringUtils.trimToEmpty(label));
    }

    public static String queryExportFieldDesc(Integer value, String label) {
        if (ObjectUtil.isEmpty(value)) {
            return "";
        }
        String descFormat = "%s-%s";
        return String.format(descFormat, value.toString(), StringUtils.trimToEmpty(label));
    }

    /**
     * @MethodName: queryExportRuleTimeDesc
     * @Description: 将推送时间，账单时间，交票时间转换成相应的描述
     * @Author: guofeng5
     * @Date: 2024/1/10 21:42
     * @param: list
     * @return: java.lang.String
     */
    public static String queryExportRuleTimeDesc(List<AcrcFormRuleTime> list) {
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        // #6597 #7174 新增时间类型字段
        if (list.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getTimeType()))) {
            AcrcFormRuleTime first = list.get(0);
            if (StringUtils.equals(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ANYTIME, first.getTimeType())) {
                // #6597 #7174 新增时间类型字段替换anytime
                // 账单时间且不固定，交票时间且实时
                if (AcrcRuleConstant.ACRC_RULE_BILL_TIME == first.getCategory()) {
                    return AcrcRuleConstant.ACRC_RULE_BILL_TIME_STR;
                } else if (AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME == first.getCategory()) {
                    return AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR;
                }
            }
            if (StringUtils.equals(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ONDEMAND, first.getTimeType())
                    && AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME == first.getCategory()) {
                // #6597 #7174 只有对账类型=直挂直对，才可以选择按需
                return AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR;
            }
            
            return null;
        }
        /*
            特殊场景：每天，每月双数日，每月单数日，每周，每小时
         */
        String desc = "";
        StringBuilder builder = new StringBuilder();
        //每月5日 8:00  X /每月25日 10:00
        list.forEach(item -> {
            String days = item.getDays();
            String times = item.getTimes();
            String weeks = item.getWeeks();
            String evenWeeks = item.getEvenWeeks();
            //每小时
            List<String> ruleTimeEveryHour = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_HOUR);
            ArrayList<String> timeList = new ArrayList<>(Arrays.asList(times.split(AcrcRuleConstant.DELIMITER)));
            ruleTimeEveryHour.removeAll(timeList);
            String tempTimeDesc = "";
            if (CollUtil.isEmpty(ruleTimeEveryHour)) {
                // 每小时
                tempTimeDesc = MessageUtil.getMessage("everyHour");
            } else {
                tempTimeDesc = String.join(AcrcConstant.STR_BACKSLASH, timeList.stream()
                        .map(time -> String.format("%s:00", time))
                        .toList());
            }
            if (StringUtils.isNotEmpty(days)) {
                //每天
                List<String> ruleTimeEveryDay = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_DAY);
                //每月单数日
                List<String> ruleTimeSingularDay = new ArrayList<>(AcrcRuleConstant.RULE_TIME_SINGULAR_DAY);
                //每月双数日
                List<String> ruleTimeEvenDay = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVEN_DAY);
                ArrayList<String> dayList = new ArrayList<>(Arrays.asList(days.split(AcrcRuleConstant.DELIMITER)));
                ruleTimeEveryDay.removeAll(dayList);
                ruleTimeSingularDay.removeAll(dayList);
                ruleTimeEvenDay.removeAll(dayList);
                String tempDayDesc = "";
                if (CollUtil.isEmpty(ruleTimeEveryDay)) {
                    // 每天
                    tempDayDesc = MessageUtil.getMessage("everyDay");
                } else if (CollUtil.isEmpty(ruleTimeSingularDay)) {
                    // 每月单数日
                    tempDayDesc = MessageUtil.getMessage("singularDay");
                } else if (CollUtil.isEmpty(ruleTimeEvenDay)) {
                    // 每月双数日
                    tempDayDesc = MessageUtil.getMessage("evenDay");
                } else {
                    days = String.join(AcrcConstant.STR_BACKSLASH, dayList);
                    tempDayDesc = MessageUtil.getMessageParam("rptRuleTime", days);
                }

                builder.append(tempDayDesc).append(AcrcConstant.STR_BLANK_SPACE).append(tempTimeDesc).append(AcrcRuleConstant.SEMICOLON_CN);
            } else if (StringUtils.isNotEmpty(weeks)) {
                ArrayList<String> weekList = new ArrayList<>(Arrays.asList(weeks.split(AcrcRuleConstant.DELIMITER)));
                List<String> ruleTimeEveryWeek = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_WEEK);
                ruleTimeEveryWeek.removeAll(weekList);
                String tempWeekDesc = "";
                if (CollUtil.isEmpty(ruleTimeEveryWeek)) {
                    tempWeekDesc = MessageUtil.getMessage("everyWeek");
                } else {
                    weeks = String.join(AcrcConstant.STR_BACKSLASH, weekList.stream()
                            .map(AcrcRuleUtil::convertWeekToChinese)
                            .collect(Collectors.toList()));
                    tempWeekDesc = String.join(AcrcConstant.EMPTY_STRING, MessageUtil.getMessage("everyWeek"), weeks);
                }

                builder.append(tempWeekDesc).append(AcrcConstant.STR_BLANK_SPACE).append(tempTimeDesc).append(AcrcRuleConstant.SEMICOLON_CN);
            } else if (StringUtils.isNotEmpty(evenWeeks)) {
                ArrayList<String> evenWeekList = new ArrayList<>(Arrays.asList(evenWeeks.split(AcrcRuleConstant.DELIMITER)));
                List<String> ruleTimeEveryEvenWeek = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_WEEK);
                ruleTimeEveryEvenWeek.removeAll(evenWeekList);
                String tempWeekDesc = "";
                if (CollUtil.isEmpty(ruleTimeEveryEvenWeek)) {
                    tempWeekDesc = MessageUtil.getMessage("everyEvenWeek");
                } else {
                    evenWeeks = String.join(AcrcConstant.STR_BACKSLASH, evenWeekList.stream()
                            .map(AcrcRuleUtil::convertWeekToChinese)
                            .collect(Collectors.toList()));
                    tempWeekDesc = String.join(AcrcConstant.EMPTY_STRING, MessageUtil.getMessage("everyEvenWeek"), evenWeeks);
                }

                builder.append(tempWeekDesc).append(AcrcConstant.STR_BLANK_SPACE).append(tempTimeDesc).append(AcrcRuleConstant.SEMICOLON_CN);
            }
        });
        desc = builder.toString();
        if (desc.endsWith(AcrcRuleConstant.SEMICOLON_CN)) {
            desc = StringUtils.substring(desc, 0, desc.length() - 1);
        }
        return desc;
    }

    /**
     * 将推送时间，账单时间，交票时间转换成相应的描述(针对交票时间)
     *
     * @param list list
     * @return 处理后的结果
     */
    public static String queryExportRuleTimeDescForInvoice(List<AcrcFormRuleTime> list) {
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        // 账单时间且不固定，交票时间且实时
        // #6597 #7174 新增时间类型字段替换anytime
        if (list.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getTimeType()))) {
            AcrcFormRuleTime first = list.get(0);
            if (StringUtils.equals(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ANYTIME, first.getTimeType())) {
                if (AcrcRuleConstant.ACRC_RULE_BILL_TIME == first.getCategory()) {
                    return AcrcRuleConstant.ACRC_RULE_BILL_TIME_STR;
                } else if (AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME == first.getCategory()) {
                    return AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR;
                }
            }
            if (StringUtils.equals(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ONDEMAND, first.getTimeType()) 
                    && AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME == first.getCategory()) {
                return AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR_ONDEMAND;
            }
            return null;
        }
        /*
            特殊场景：每天，每月双数日，每月单数日，每周，每小时
         */
        String desc = "";
        StringBuilder builder = new StringBuilder();
        //每月5日 8:00  X /每月25日 10:00
        list.forEach(item -> {
            String days = item.getDays();
            String times = item.getTimes();
            String weeks = item.getWeeks();
            String evenWeeks = item.getEvenWeeks();
            //每小时
            List<String> ruleTimeEveryHour = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_HOUR);
            ArrayList<String> timeList = new ArrayList<>(Arrays.asList(times.split(AcrcRuleConstant.DELIMITER)));
            ruleTimeEveryHour.removeAll(timeList);

            if (StringUtils.isNotEmpty(days)) {
                //每天
                List<String> ruleTimeEveryDay = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_DAY);
                //每月单数日
                List<String> ruleTimeSingularDay = new ArrayList<>(AcrcRuleConstant.RULE_TIME_SINGULAR_DAY);
                //每月双数日
                List<String> ruleTimeEvenDay = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVEN_DAY);
                ArrayList<String> dayList = new ArrayList<>(Arrays.asList(days.split(AcrcRuleConstant.DELIMITER)));
                ruleTimeEveryDay.removeAll(dayList);
                ruleTimeSingularDay.removeAll(dayList);
                ruleTimeEvenDay.removeAll(dayList);
                String tempDayDesc = "";
                if (CollUtil.isEmpty(ruleTimeEveryDay)) {
                    // 每天
                    tempDayDesc = MessageUtil.getMessage("everyDay");
                } else if (CollUtil.isEmpty(ruleTimeSingularDay)) {
                    // 每月单数日
                    tempDayDesc = MessageUtil.getMessage("singularDay");
                } else if (CollUtil.isEmpty(ruleTimeEvenDay)) {
                    // 每月双数日
                    tempDayDesc = MessageUtil.getMessage("evenDay");
                } else {
                    days = String.join(AcrcConstant.STR_BACKSLASH, dayList);
                    tempDayDesc = MessageUtil.getMessageParam("rptRuleTime", days);
                }

                builder.append(tempDayDesc).append(AcrcConstant.STR_BLANK_SPACE).append(AcrcRuleConstant.SEMICOLON_CN);
            } else if (StringUtils.isNotEmpty(weeks)) {
                ArrayList<String> weekList = new ArrayList<>(Arrays.asList(weeks.split(AcrcRuleConstant.DELIMITER)));
                List<String> ruleTimeEveryWeek = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_WEEK);
                ruleTimeEveryWeek.removeAll(weekList);
                String tempWeekDesc = "";
                if (CollUtil.isEmpty(ruleTimeEveryWeek)) {
                    tempWeekDesc = MessageUtil.getMessage("everyWeek");
                } else {
                    weeks = String.join(AcrcConstant.STR_BACKSLASH,  weekList.stream()
                            .map(AcrcRuleUtil::convertWeekToChinese)
                            .collect(Collectors.toList()));
                    tempWeekDesc = String.join(AcrcConstant.EMPTY_STRING, MessageUtil.getMessage("everyWeek"), weeks);
                }

                builder.append(tempWeekDesc).append(AcrcConstant.STR_BLANK_SPACE).append(AcrcRuleConstant.SEMICOLON_CN);
            } else if (StringUtils.isNotEmpty(evenWeeks)) {
                ArrayList<String> evenWeekList = new ArrayList<>(Arrays.asList(evenWeeks.split(AcrcRuleConstant.DELIMITER)));
                List<String> ruleTimeEveryEvenWeek = new ArrayList<>(AcrcRuleConstant.RULE_TIME_EVERY_WEEK);
                ruleTimeEveryEvenWeek.removeAll(evenWeekList);
                String tempWeekDesc = "";
                if (CollUtil.isEmpty(ruleTimeEveryEvenWeek)) {
                    tempWeekDesc = MessageUtil.getMessage("everyEvenWeek");
                } else {
                    evenWeeks = String.join(AcrcConstant.STR_BACKSLASH, evenWeekList.stream()
                            .map(AcrcRuleUtil::convertWeekToChinese)
                            .collect(Collectors.toList()));
                    tempWeekDesc = String.join(AcrcConstant.EMPTY_STRING, MessageUtil.getMessage("everyEvenWeek"), evenWeeks);
                }

                builder.append(tempWeekDesc).append(AcrcConstant.STR_BLANK_SPACE).append(AcrcRuleConstant.SEMICOLON_CN);
            }
        });
        desc = builder.toString();
        if (desc.endsWith(AcrcRuleConstant.SEMICOLON_CN)) {
            desc = StringUtils.substring(desc, 0, desc.length() - 1);
        }
        return desc;
    }

    /**
     * 转中文显示
     * @param weekNumber 每周
     * @return 中文
     */
    private static String convertWeekToChinese(String weekNumber) {
        switch (weekNumber) {
            case "1": return "一";
            case "2": return "二";
            case "3": return "三";
            case "4": return "四";
            case "5": return "五";
            case "6": return "六";
            case "7": return "日";
            default: return weekNumber;
        }
    }

    /**
     * @MethodName: queryExportRuleItemDesc
     * @Description: 将对账规则转换成相应的描述
     * @Author: guofeng5
     * @Date: 2024/1/10 21:57
     * @param: ruleItemMap
     * @param: ruleItemList
     * @return: java.lang.String
     */
    public static String queryExportRuleItemDesc(Map<String, String> ruleItemMap, List<AcrcFormRuleItem> ruleItemList) {
        String desc = "";
        if (CollUtil.isEmpty(ruleItemList)) {
            return desc;
        }
        StringBuilder builder = new StringBuilder();
        ruleItemList.forEach(item ->
                builder.append(queryExportFieldDesc(
                                item.getBalanceAccountRule(),
                                ruleItemMap.get(item.getBalanceAccountRule())))
                        .append(",")
        );
        desc = builder.toString();
        if (desc.endsWith(",")) {
            desc = StringUtils.substring(desc, 0, desc.length() - 1);
        }
        return desc;
    }

    /**
     * @param: str
     * @param: scale
     * @return:
     * @Description: 字符串转数值
     * @author: guof
     * 2020年11月6日14:40:55
     */
    public static BigDecimal toDecimal(String str, int scale) {
        BigDecimal decimal = BigDecimal.ZERO;
        if (StringUtils.isNotEmpty(str)) {
            if (scale < 0) {
                scale = 0;
            }
            str = str.replace(",", "");
            str = str.trim();
            Pattern pattern = Pattern.compile("[+-]?(0|([1-9]\\d*))(\\.\\d+)?");
            if (pattern.matcher(str).matches()) {
                decimal = new BigDecimal(str);
            }
        }
        return decimal.setScale(scale, RoundingMode.HALF_UP);
    }

    /**
     * 验证key是否在下拉框的选项中
     * 返回报错：对账信息来源:1不在主数据范围内;
     * @param: key
     * @param: map
     * @param: field
     * @param: errorMsg
     * @param: notInCfgData
     */
    public static void vaildOption(String key, Map<String, String> map, String field, List<String> errorMsg, String notInCfgData) {
        if (StringUtils.isNotEmpty(key) &&
                !map.containsKey(key)) {
            errorMsg.add(field + ":" + key + notInCfgData + ";");
        }
    }

    /**
     * 判断流程状态是否为在途状态
     * @param: status
     * @return:
     */
    public static boolean isHandle(String status) {
        if (StringUtils.isEmpty(status) ||
                ProcessConstants.Status.APPL.getState().equals(status) ||
                ProcessConstants.Status.IN_PROCESS.getState().equals(status)) {
            return true;
        }
        return false;
    }

    public static String getErrMsg(List<ReturnMsg> list) {
        if (CollUtil.isEmpty(list)) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        list = list.stream().filter(item -> StacConstant.COMM_RESULT_E.equals(item.getEmType())).toList();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(item -> builder.append(item.getEmMsg()));
        }
        return builder.toString();
    }

    /**
     * 将对账规则转换为具体描述
     * @param: item
     * @param: dictMap
     * @return:
     */
    public static String getMultipleItemDesc(String item, Map<String, String> dictMap) {
        String ruleItemDesc = "";
        if (StringUtils.isNotEmpty(item)) {
            StringBuilder builder = new StringBuilder();
            if (item.contains(AcrcRuleConstant.DELIMITER)) {
                String[] split = item.split(AcrcRuleConstant.DELIMITER);
                for (String str : split) {
                    builder.append(dictMap.get(str));
                    builder.append(AcrcRuleConstant.DELIMITER);
                }
            } else {
                builder.append(dictMap.get(item));
            }
            ruleItemDesc = builder.toString();
        }
        return ruleItemDesc;
    }

    /**
     * @param: str
     * @param: totalLen
     * @return:
     * @author: guof
     */
    public static String addPreZero(String str, int totalLen) {
        if (StringUtils.isNotEmpty(str) && totalLen > str.length()) {
            // 使用StringBuilder来提高性能
            StringBuilder builder = new StringBuilder();
            int diff = totalLen - str.length();
            // 直接在StringBuilder上添加所需的0
            for (int i = 0; i < diff; i++) {
                builder.append(0);
            }
            // 将原字符串添加到StringBuilder后面
            builder.append(str);
            str = builder.toString();
        }
        return str;
    }

    /**
     * 返回客户结算配置业务类型描述
     * @param: businessType
     * @return:
     */
    public static String queryAR01BusTypeTxt(String businessType) {
        String businessTypeTxt = AcrcRuleConstant.BUS_TYPE_NEW_TXT;
        if (AcrcRuleConstant.BUS_TYPE_MODIFY.equals(businessType)) {
            businessTypeTxt = AcrcRuleConstant.BUS_TYPE_MODIFY_TXT;
        }
        return businessTypeTxt;
    }

    /**
     * 验证字符串是否是手机号或座机号
     * @param: str
     * @return:
     */
    public static boolean isMobile(String str) {
        String regex = "^(\\d{3,4}-)?\\d{6,8}$";
        return Validator.isMobile(str) || ReUtil.isMatch(regex, str);
    }

    /**
     * 返回生效及在途状态
     * @return:
     */
    public static List<String> ruleStatus() {
        List<String> list = new ArrayList<>();
        list.add(AcrcRuleConstant.RULE_STATUS_C);
        list.add(AcrcRuleConstant.RULE_STATUS_A);
        return list;
    }

    /**
     * 验证账单时间是否超过最大值
     * @param: billTimeStr
     * @param: maxDays
     * @return:
     */
    public static boolean isValidBillPushTime(String billTimeStr, int maxDays) {
        boolean allPartsValid = false;
        if (StringUtils.isEmpty(billTimeStr)) {
            return allPartsValid;
        }
        if (billTimeStr.contains(AcrcRuleConstant.DELIMITER)) {
            String[] split = billTimeStr.split(AcrcRuleConstant.DELIMITER);
            // 使用流进行转换和验证，提高代码的简洁性和可读性
            allPartsValid = Arrays.stream(split)
                    .anyMatch(item -> isValidInteger(item, maxDays));
        } else {
            allPartsValid = isValidInteger(billTimeStr, maxDays);
        }
        return allPartsValid;
    }

    /**
     * @Description 转换对账规则key为描述
     * @param balanceAccountRule 对账规则
     * @param ruleItemMap 对账规则字典Map
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-08-05 9:55
     */
    public static String convertRuleItemToDesc(String balanceAccountRule, Map<String, String> ruleItemMap) {
        if (org.apache.commons.lang3.StringUtils.isNotEmpty(balanceAccountRule)) {
            String[] split = balanceAccountRule.split(AcrcRuleConstant.DELIMITER);
            List<String> descList = new ArrayList<>();
            for (String s : split) {
                descList.add(ruleItemMap.get(s));
            }
            return String.join(AcrcRuleConstant.DELIMITER_CN, descList);
        }
        return null;
    }

    /**
     * 验证给定字符串是否是合法整数，并且不大于指定的最大天数
     * @param str 待验证的字符串
     * @param maxDays 允许的最大天数
     * @return 布尔值，表示验证是否通过
     */
    private static boolean isValidInteger(String str, int maxDays) {
        int num;
        try {
            num = Integer.parseInt(str);
            return num > maxDays;
        } catch (NumberFormatException e) {
            // 如果字符串不能转为整数，则验证失败
            return false;
        }
    }

    /**
     * @MethodName: getEarliestCompleteTime
     * @Description: 获取最早的审批完成时间
     * @Author: yangmingrui
     * @Date: 2025/1/3 13:47
     * @param: businessId 单据号
     * @return: java.util.Date
     */
    public static Date getEarliestCompleteTime(String businessId) {
        Date earliestCompleteTime = DateUtils.getNowDate();
        IAcrcFormRuleBasisService ruleBasisService = SpringUtils.getBean(IAcrcFormRuleBasisService.class);
        List<AcrcFormRuleBasis> list = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getBusinessId, businessId));
        if(CollUtil.isNotEmpty(list)){
            String vkorg = list.getFirst().getSalesOrg();
            String kunnr = list.getFirst().getCustomer();
            String bu = list.getFirst().getBu();
            earliestCompleteTime = getEarliestCompleteTime(businessId, vkorg, kunnr, bu);
        }
        return earliestCompleteTime;
    }

    /**
     * @MethodName: getEarliestCompleteTime
     * @Description: 获取最早的审批完成时间
     * @Author: yangmingrui
     * @Date: 2025/1/3 14:39
     * @param: vkorg 销售组织
     * @param: kunnr 客户
     * @param: bu 事业部
     * @return: java.util.Date
     */
    public static Date getEarliestCompleteTime(String businessId, String vkorg, String kunnr, String bu) {
        Date earliestCompleteTime = DateUtils.getNowDate();
        if(StringUtils.isNotEmpty(vkorg) && StringUtils.isNotEmpty(kunnr) && StringUtils.isNotEmpty(bu)){
            // 查询历史数据:按照销售组织+客户+事业部
            IAcrcFormRuleBasisService ruleBasisService = SpringUtils.getBean(IAcrcFormRuleBasisService.class);
            List<AcrcFormRuleBasis> hisList = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                    .eq(AcrcFormRuleBasis::getSalesOrg, vkorg)
                    .eq(AcrcFormRuleBasis::getBu, bu)
                    .eq(AcrcFormRuleBasis::getCustomer, kunnr)
                    .orderByAsc(AcrcFormRuleBasis::getId));

            //查询历史审批记录:按照销售组织+客户+事业部
            if (CollUtil.isNotEmpty(hisList)) {
                //判断有没有生效的对账规则
                boolean existEffect = hisList.stream().anyMatch(item -> AcrcRuleConstant.RULE_STATUS_A.equals(item.getRuleStatus()));
                if (existEffect) {
                    //获取生效的对账规则
                    List<AcrcFormRuleBasis> effectList = hisList.stream().filter(item -> AcrcRuleConstant.RULE_STATUS_A.equals(item.getRuleStatus())).toList();
                    earliestCompleteTime = getCompletedTimeForBusinessId(
                            effectList.getFirst().getBusinessId(), effectList.getFirst().getRptCreateTime());
                }else{
                    //如果没有生效的对账规则，则尝试获取当前单据的审批完成时间
                    earliestCompleteTime = getCompletedTimeForBusinessId(businessId, earliestCompleteTime);
                }
            }
        }
        return earliestCompleteTime;
    }

    /**
     * @MethodName: getCompletedTimeForBusinessId
     * @Description: 获取单据审批完成时间
     * @Author: yangmingrui
     * @Date: 2025/1/9 15:59
     * @param: businessId
     * @param: defaultDate
     * @return: java.util.Date
     */
    private static Date getCompletedTimeForBusinessId(String businessId, Date defaultDate) {
        RemoteFlowInstanceService flowInstanceService = SpringUtils.getBean(RemoteFlowInstanceService.class);
        R<List<FlowInstance>> result = flowInstanceService.getProcInstByBIds(new String[]{businessId}, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode()) {
            List<FlowInstance> instList = result.getData();
            if(CollUtil.isNotEmpty(instList)){
                Date time = instList.getFirst().getCompletedTime();
                return time != null ? time : defaultDate;
            }
        }
        return defaultDate;
    }

    /**
     * @MethodName: queryOrderChannelDesc
     * @Description: 获取订单渠道描述
     * @Author: yangmingrui
     * @Date: 2025/2/21 10:51
     * @param: orderChannel 订单渠道代码
     * @return: java.lang.String
     */
    public static String queryOrderChannelDesc(String orderChannel) {
        List<MdmSapOrderChannel> list = SpringUtils.getBean(IAcrcMdmService.class).getSapOrderChannelList();
        if (CollUtil.isNotEmpty(list)) {
            return list.stream()
                    .filter(item -> item.getOrderChannel().equals(orderChannel))
                    .findFirst()
                    .map(item -> item.getOrderChannel() + "-" + item.getOrderChannelTxt())
                    .orElse(null);
        }
        return null;
    }

    /**
     * @MethodName: getOrderChannelMap
     * @Description: 获取订单渠道Map
     * @Author: yangmingrui
     * @Date: 2025/2/21 12:35
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getOrderChannelMap() {
        Map<String, String> map = new HashMap<>();
        List<MdmSapOrderChannel> list = SpringUtils.getBean(IAcrcMdmService.class).getSapOrderChannelList();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(item -> {
                String key = item.getOrderChannel() ;
                String value = item.getOrderChannel() + "-" + item.getOrderChannelTxt();
                map.put(key, value);
            });
        }
        return map;
    }


    /**
     * @MethodName: transTemplateTimeFormate
     * @Description: 将时间转换为转换模板时间格式
     * @Author: yangmingrui
     * @Date: 2025/2/21 12:35
     * @param: list
     * @return: java.lang.String
     */
    public static String transTemplateTimeFormate(List<AcrcFormRuleTime> list){
        if(CollUtil.isEmpty(list)){
            return null;
        }
        /*
         * weeks代表周x，不同天数用,分开，如周一，周二，周三 week存的是1,2,3     最大数字是7
         * days代表每个月哪一天，不同天用,分隔，如每月一号，八号，十号，days存的是1,8,10
         * times代表小时，不同小时数用,分隔，24小时制，如每天10点，14点，15点，times存的是10,14,15
         * weeks和days两个字段只会有一个字段有值；
         * 现在有以下转换逻辑：
         * 1、如果days有值，并且是连续的，比如1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31
         * 则将数字转成d:1-31;(结尾加上;显示)；如果不连续，如1,10,20则转成d:1&d:10&d:20;(结尾加上;显示)
         * 2、如果weeks有值，并且是连续的，比如1,2,3,4,5,6,7 则将数字转成w:1-7;(结尾加上;显示)；
         * 如果不连续，如1,4,7则转成w:1&w:4&w:7;(结尾加上;显示)
         * 3、如果times有值，并且是连续的，比如1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,0
         * (0表示24点所以排在最后)则将数字转成t:0-23;(结尾加上;显示)如果不连续，如1,4,7则转成t:1&t:4&t:7;(结尾加上;显示)
         * 将1和2（只会有一个字段有值）的结果用&和3的结果拼接返回
         */
        StringBuilder sbd = new StringBuilder();
        Map<String, String> map = new HashMap<>();
        for(AcrcFormRuleTime bean : list){
            String dateStr = StringUtils.EMPTY;
            // #6597 #7174 新增时间类型字段替换anytime
            if(StringUtils.equals(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ANYTIME, bean.getTimeType())){
                dateStr = AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR+AcrcRuleConstant.SEMICOLON;
            } else if(StringUtils.equals(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ONDEMAND, bean.getTimeType())){
                dateStr = AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR_ONDEMAND+AcrcRuleConstant.SEMICOLON;
            }else{
                String daysResult = processDays(bean.getDays());
                String weeksResult = processWeeks(bean.getWeeks());
                String evenWeekResult = processEvenWeeks(bean.getEvenWeeks());
                String timesResult = processTimes(bean.getTimes());

                // 拼接结果（确保只取days或weeks中的一个）
                String part1 = getNotEmptyStr(daysResult, weeksResult, evenWeekResult);
                dateStr = part1 + AcrcConstant.STR_CONNECTOR + timesResult+AcrcRuleConstant.SEMICOLON;
            }
            if(!map.containsKey(dateStr)){
                sbd.append(dateStr);
                map.put( dateStr, dateStr);
            }
        }
        String rs= sbd.toString();
        if(StringUtils.isNotEmpty(rs) && rs.endsWith(AcrcRuleConstant.SEMICOLON)){
            rs = rs.substring(0, rs.length() - 1);
        }
        return rs;
    }

    /**
     * @MethodName: getNotEmptyStr
     * @Description: 获取非空字符串
     * @Author: yangmingrui
     * @Date: 2025/5/21 21:49
     * @param: str1
     * @param: str2
     * @param: str3
     * @return: java.lang.String
     */
    private static String getNotEmptyStr(String str1, String str2, String str3){
        if(StringUtils.isNotEmpty(str1)){
            return str1;
        }

        if(StringUtils.isNotEmpty(str2)){
            return str2;
        }

        if(StringUtils.isNotEmpty(str3)){
            return str3;
        }

        return StringUtils.EMPTY;
    }

    /**
     * @MethodName: processDays
     * @Description: 处理天数转换
     * @Author: yangmingrui
     * @Date: 2025/3/24 18:33
     * @param: daysStr
     * @return: java.lang.String
     */
    private static String processDays(String daysStr) {
        if (StringUtils.isEmpty(daysStr)) {
            return StringUtils.EMPTY;
        }

        List<Integer> days = Arrays.stream(daysStr.split(AcrcRuleConstant.DELIMITER))
                .map(Integer::parseInt)
                .sorted().toList();

        if(days.size()==1){
            return AcrcRuleConstant.PREFIX_CONNECTOR_DAY + days.get(0);
        }else{
//            return isConsecutive(days)
//                    ? AcrcRuleConstant.PREFIX_CONNECTOR_DAY + days.get(0)
//                    + AcrcRuleConstant.SPLIT_DELIMITER + days.get(days.size()-1)
//                    : AcrcRuleConstant.PREFIX_CONNECTOR_DAY+daysStr;
            return AcrcRuleConstant.PREFIX_CONNECTOR_DAY + AcrcRuleUtil.formatNumberRange(daysStr);
        }
    }

    /**
     * @MethodName: processWeeks
     * @Description: 处理星期转换
     * @Author: yangmingrui
     * @Date: 2025/3/24 18:34
     * @param: weeksStr
     * @return: java.lang.String
     */
    private static String processWeeks(String weeksStr) {
        if (StringUtils.isEmpty(weeksStr)) {
            return StringUtils.EMPTY;
        }

        List<Integer> weeks = Arrays.stream(weeksStr.split(AcrcRuleConstant.DELIMITER))
                .map(Integer::parseInt)
                .sorted().toList();

        if(weeks.size() == 1){
            return AcrcRuleConstant.PREFIX_CONNECTOR_WEEK + weeks.get(0);
        }else{
//            return isConsecutive(weeks)
//                    ? AcrcRuleConstant.PREFIX_CONNECTOR_WEEK + weeks.get(0)
//                    + AcrcRuleConstant.SPLIT_DELIMITER + weeks.get(weeks.size()-1)
//                    : AcrcRuleConstant.PREFIX_CONNECTOR_WEEK+weeksStr;
            return AcrcRuleConstant.PREFIX_CONNECTOR_WEEK + AcrcRuleUtil.formatNumberRange(weeksStr);
        }
    }

    /**
     * @MethodName: processEvenWeeks
     * @Description: 处理双周转换
     * @Author: yangmingrui
     * @Date: 2025/5/21 21:40
     * @param: weeksStr
     * @return: java.lang.String
     */
    private static String processEvenWeeks(String weeksStr) {
        if (StringUtils.isEmpty(weeksStr)) {
            return StringUtils.EMPTY;
        }

        List<Integer> weeks = Arrays.stream(weeksStr.split(AcrcRuleConstant.DELIMITER))
                .map(Integer::parseInt)
                .sorted().toList();

        if(weeks.size() == 1){
            return AcrcRuleConstant.PREFIX_CONNECTOR_EVEN_WEEK + weeks.get(0);
        }else{
//            return isConsecutive(weeks)
//                    ? AcrcRuleConstant.PREFIX_CONNECTOR_EVEN_WEEK + weeks.get(0)
//                    + AcrcRuleConstant.SPLIT_DELIMITER + weeks.get(weeks.size()-1)
//                    : AcrcRuleConstant.PREFIX_CONNECTOR_EVEN_WEEK+weeksStr;
            return AcrcRuleConstant.PREFIX_CONNECTOR_EVEN_WEEK + AcrcRuleUtil.formatNumberRange(weeksStr);
        }
    }



    /**
     * @MethodName: processTimes
     * @Description: 处理小时数转换
     * @Author: yangmingrui
     * @Date: 2025/3/24 18:34
     * @param: timesStr
     * @return: java.lang.String
     */
    private static String processTimes(String timesStr) {
        if (StringUtils.isEmpty(timesStr)) {
            return StringUtils.EMPTY;
        }

        List<Integer> originalTimes = Arrays.stream(timesStr.split(AcrcRuleConstant.DELIMITER))
                .map(Integer::parseInt).toList();

        if(originalTimes.size() == 1){
            return AcrcRuleConstant.PREFIX_CONNECTOR_HOUR + originalTimes.get(0);
        }else{
            // 将0转换为24处理
            List<Integer> adjustedTimes = originalTimes.stream()
                    .map(t -> t == 0 ? 24 : t)
                    .sorted().toList();

            Set<Integer> timeSet = new HashSet<>(adjustedTimes);
            Set<Integer> allHours = IntStream.rangeClosed(1, 24).boxed().collect(Collectors.toSet());

            // 检查是否覆盖全部小时
            if (timeSet.size() == 24 && timeSet.containsAll(allHours)) {
                return AcrcRuleConstant.WHOLE_DAY_HOUR;
            }

            // 检查是否连续
            if (isConsecutive(adjustedTimes)) {
                int min = adjustedTimes.get(0);
                int max = adjustedTimes.get(adjustedTimes.size()-1);

                // 转换回原始值（处理24→0的情况）
                int originalMin = min == 24 ? 0 : min;
                int originalMax = max == 24 ? 0 : max;

                return adjustedTimes.size() == 1
                        ? AcrcRuleConstant.PREFIX_CONNECTOR_HOUR + originalMin
                        : AcrcRuleConstant.PREFIX_CONNECTOR_HOUR + originalMin
                        + AcrcRuleConstant.SPLIT_DELIMITER + (originalMax == 0 ? 24 : originalMax);
            }

            // 非连续情况
            return AcrcRuleConstant.PREFIX_CONNECTOR_HOUR+timesStr;
        }
    }

    /**
     * @MethodName: isConsecutive
     * @Description: 判断数值是否连续
     * @Author: yangmingrui
     * @Date: 2025/3/24 18:33
     * @param: list
     * @return: boolean
     */
    private static boolean isConsecutive(List<Integer> list) {
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i) != list.get(i-1) + 1) {
                return false;
            }
        }
        return true;
    }

    /**
     * @MethodName: formatNumberRange
     * @Description: 处理数字
     * @Author: yangmingrui
     * @Date: 2025/5/30 10:16
     * @param: str
     * @return: java.lang.String
     */
    public static String formatNumberRange(String str) {
        /*
         * 有一个str字符串，可能存在以下格式
         * 格式1：20-30
         * 格式2：4-5,22-23
         * 格式3：5,20-30
         * 格式4：3,7,10,14,17,21,25,29
         * 格式5：10
         * 现在需要一个java方法对str做以上处理
         * 按,分隔形成数组arr1[]
         * 针对数组中的每一个元素再判断是否包含-（只会包含一个-并且-两边都有数字不需要额外检验），如果包含-，则需要累出-两端数字之间所有的数字；
         * 如果不包含-，则直接返回元素中的数字；
         * 将数组中每个元素处理后的结果用,拼接返回
         * 示例：
         * 格式1输出结果20,21,22,23,24,25,26,27,28,29,30
         * 格式2输出结果4,5,22,23
         * 格式3输出结果5,20,21,22,23,24,25,26,27,28,29,30
         * 格式4输出结果3,7,10,14,17,21,25,29
         * 格式5输出结果10
         */
        if (StringUtils.isEmpty(str)) {
            return StringUtils.EMPTY;
        }

        String[] parts = str.split(AcrcRuleConstant.DELIMITER);
        List<Integer> numbers = new ArrayList<>();
        for (String part : parts) {
            numbers.add(Integer.parseInt(part));
        }

        Collections.sort(numbers);

        List<String> result = new ArrayList<>();
        if (numbers.isEmpty()) {
            return StringUtils.EMPTY;
        }

        int start = numbers.getFirst();
        int end = start;

        for (int i = 1; i < numbers.size(); i++) {
            int current = numbers.get(i);
            if (current == end + 1) {
                end = current;
            } else {
                addRange(result, start, end);
                start = current;
                end = current;
            }
        }

        addRange(result, start, end);

        return String.join(AcrcRuleConstant.DELIMITER, result);
    }

    /**
     * @MethodName: addRange
     * @Description: 将连续数字的首尾数字用-连接起来
     * @Author: yangmingrui
     * @Date: 2025/5/30 10:14
     * @param: result
     * @param: start
     * @param: end
     */
    private static void addRange(List<String> result, int start, int end) {
        if (start == end) {
            result.add(Integer.toString(start));
        } else {
            result.add(start + AcrcRuleConstant.SPLIT_DELIMITER + end);
        }
    }

    /**
     * @MethodName: isEvenWeek
     * @Description: 判断当前日期是否是双周
     * @Author: yangmingrui
     * @Date: 2025/5/22 11:06
     * @return: boolean
     */
    public static boolean isEvenWeek() {
        LocalDate currentDate = LocalDate.now();
        int year = currentDate.getYear();
        LocalDate jan1 = LocalDate.of(year, 1, 1);
        DayOfWeek dow = jan1.getDayOfWeek();

        int firstWeekDays = 8 - dow.getValue();
        int currentDay = currentDate.getDayOfYear();

        int weekNumber = (currentDay <= firstWeekDays) ? 1 : 1 + (currentDay - firstWeekDays + 6) / 7;

        return weekNumber % 2 == 0;
    }

    // 预编译正则表达式和日期格式化器，提高性能
    private static final Pattern DATE_RANGE_PATTERN = Pattern.compile("^\\d{8}-\\d{8}$");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * @MethodName: isValidDateRangeFormat
     * @Description: 验证日期范围格式
     * @Author: yangmingrui
     * @Date: 2025/5/22 11:07
     * @param: input
     * @return: boolean
     */
    public static boolean isValidDateRangeFormat(String input) {
        // 快速失败检查
        if (input == null || input.length() != 17) {
            return false;
        }

        // 使用正则表达式快速验证格式
        if (!DATE_RANGE_PATTERN.matcher(input).matches()) {
            return false;
        }

        // 提取日期部分（避免split创建数组）
        String startDateStr = input.substring(0, 8);
        String endDateStr = input.substring(9, 17);

        // 验证日期有效性
        return isValidDate(startDateStr) && isValidDate(endDateStr);
    }

    /**
     * @MethodName: isValidDate
     * @Description: 验证日期有效性
     * @Author: yangmingrui
     * @Date: 2025/8/25 21:33
     * @param: dateStr
     * @return: boolean
     */
    private static boolean isValidDate(String dateStr) {
        try {
            LocalDate.parse(dateStr, DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * @MethodName: isValidDateRange
     * @Description: 验证日期范围有效性
     * @Author: yangmingrui
     * @Date: 2025/8/25 21:35
     * @param: input
     * @return: boolean
     */
    public static boolean isValidDateRange(String input) {
        if (!isValidDateRangeFormat(input)) {
            return false;
        }

        String startDateStr = input.substring(0, 8);
        String endDateStr = input.substring(9, 17);

        try {
            LocalDate startDate = LocalDate.parse(startDateStr, DATE_FORMATTER);
            LocalDate endDate = LocalDate.parse(endDateStr, DATE_FORMATTER);

            // 确保结束日期不早于开始日期
            return !endDate.isBefore(startDate);

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private AcrcRuleUtil() {
    }
}