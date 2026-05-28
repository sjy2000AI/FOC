package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainEnrollExamDateConfig;
import cn.wilmar.train.domain.TrainEnrollRegister;
import cn.wilmar.train.mapper.TrainEnrollExamDateConfigMapper;
import cn.wilmar.train.mapper.TrainEnrollRegisterMapper;
import cn.wilmar.train.service.ITrainEnrollExamDateConfigService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.OfflineTrainNoticeReq;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrainEnrollExamDateConfigServiceImpl
        extends ServiceImpl<TrainEnrollExamDateConfigMapper, TrainEnrollExamDateConfig>
        implements ITrainEnrollExamDateConfigService {

    @Resource
    private TrainEnrollExamDateConfigMapper mapper;
    @Resource
    private TrainEnrollRegisterMapper registerMapper;
    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Override
    public Map<String, Object> getConfigView() {
        TrainEnrollExamDateConfig cfg = getOrInit();
        Map<String, Object> m = new HashMap<>();
        m.put("mode", cfg.getMode());
        m.put("monthlyDay", cfg.getMonthlyDay());
        List<String> dates = parseCustomDates(cfg.getCustomDatesJson());
        m.put("customDate", dates.isEmpty() ? null : dates.get(0));
        m.put("signupDeadlineDays", cfg.getSignupDeadlineDays());
        m.put("holidayDelay", cfg.getHolidayDelay() != null && cfg.getHolidayDelay() == 1);
        m.put("lastExamDate", toDateStr(cfg.getLastExamDate()));
        return m;
    }

    @Override
    public void saveConfig(Map<String, Object> body) {
        if (body == null) throw new ServiceException("参数缺失");
        String mode = str(body.get("mode"));
        if (!"MONTHLY".equals(mode) && !"CUSTOM".equals(mode)) {
            throw new ServiceException("mode不合法");
        }

        Integer monthlyDay = toInt(body.get("monthlyDay"));
        Integer signupDeadlineDays = toInt(body.get("signupDeadlineDays"));
        Boolean holidayDelay = toBool(body.get("holidayDelay"));

        if (signupDeadlineDays == null || signupDeadlineDays < 0) {
            signupDeadlineDays = 0;
        }

        String customDate = str(body.get("customDate"));
        List<String> customDates = normalizeDateList(customDate == null ? Collections.emptyList() : Collections.singletonList(customDate));

        if ("MONTHLY".equals(mode)) {
            if (monthlyDay == null || monthlyDay < 1 || monthlyDay > 31) {
                throw new ServiceException("monthlyDay必须在1-31");
            }
        } else {
            // CUSTOM：允许为空
            monthlyDay = null;
        }

        TrainEnrollExamDateConfig cfg = getOrInit();
        String oldExamDate = toDateStr(cfg.getLastExamDate());
        Integer oldSignupDeadlineDays = cfg.getSignupDeadlineDays();
        cfg.setMode(mode);
        cfg.setMonthlyDay(monthlyDay);
        cfg.setCustomDatesJson(toJson(customDates));
        cfg.setSignupDeadlineDays(signupDeadlineDays);
        cfg.setHolidayDelay(Boolean.TRUE.equals(holidayDelay) ? 1 : 0);

        Date last = calcLastExamDate(cfg);
        cfg.setLastExamDate(last);

        if (cfg.getId() == null) {
            cfg.setId(IdWorker.getId());
            mapper.insert(cfg);
        } else {
            mapper.updateById(cfg);
        }

        String newExamDate = toDateStr(cfg.getLastExamDate());
        if (!Objects.equals(oldExamDate, newExamDate) && oldExamDate != null && newExamDate != null) {
            notifyExamDateChanged(oldExamDate, newExamDate, oldSignupDeadlineDays, cfg.getSignupDeadlineDays());
        }
    }

    private void notifyExamDateChanged(String oldExamDate, String newExamDate, Integer oldDeadlineDays, Integer newDeadlineDays) {
        LocalDate oldDate = parseDate(oldExamDate);
        LocalDate newDate = parseDate(newExamDate);
        if (oldDate == null || newDate == null) {
            return;
        }
        Date oldExamDateObj = Date.from(oldDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        List<TrainEnrollRegister> affected = registerMapper.selectList(
                new LambdaQueryWrapper<TrainEnrollRegister>()
                        .eq(TrainEnrollRegister::getPlanExamDate, oldExamDateObj)
        );
        if (affected == null || affected.isEmpty()) {
            return;
        }

        LocalDate newDeadline = subtractWorkDays(newDate, nonNegative(newDeadlineDays));
        Date newExamDateObj = Date.from(newDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date newDeadlineObj = Date.from(newDeadline.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date now = new Date();
        String updateBy = safeOperator();
        for (TrainEnrollRegister row : affected) {
            row.setPlanExamDate(newExamDateObj);
            row.setRegisterDeadline(newDeadlineObj);
            row.setUpdateTime(now);
            row.setUpdateBy(updateBy);
            registerMapper.updateById(row);
        }

        Map<String, List<String>> certByUser = affected.stream()
                .filter(r -> r.getUserCode() != null && !r.getUserCode().trim().isEmpty())
                .collect(Collectors.groupingBy(
                        r -> r.getUserCode().trim(),
                        Collectors.mapping(TrainEnrollRegister::getCertificateName, Collectors.toList())
                ));
        if (certByUser.isEmpty()) {
            return;
        }
        LocalDate oldDeadline = subtractWorkDays(oldDate, nonNegative(oldDeadlineDays));
        for (Map.Entry<String, List<String>> e : certByUser.entrySet()) {
            String userCode = e.getKey();
            List<String> certList = e.getValue().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            String content = buildExamDateChangeContent(oldDate, newDate, oldDeadline, newDeadline, certList);
            OfflineTrainNoticeReq req = new OfflineTrainNoticeReq();
            req.setTitle("培训变更");
            req.setContent(content);
            req.setUserCodes(Collections.singletonList(userCode));
            req.setCreateBy(updateBy);
            req.setRemindType("SEND");
            remoteFopSystemService.offlineTrainNotifyBatch(req, SecurityConstants.INNER);
        }
    }

    private static int nonNegative(Integer v) {
        return v == null || v < 0 ? 0 : v;
    }

    private static LocalDate subtractWorkDays(LocalDate base, int workDays) {
        if (base == null || workDays <= 0) {
            return base;
        }
        LocalDate d = base;
        int left = workDays;
        while (left > 0) {
            d = d.minusDays(1);
            DayOfWeek w = d.getDayOfWeek();
            if (w != DayOfWeek.SATURDAY && w != DayOfWeek.SUNDAY) {
                left--;
            }
        }
        return d;
    }

    private static String safeOperator() {
        try {
            if (FopSecurityUtils.getLoginUser() != null
                    && FopSecurityUtils.getLoginUser().getSysUser() != null
                    && FopSecurityUtils.getLoginUser().getSysUser().getNickName() != null) {
                return FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            }
        } catch (Exception ignored) {
        }
        return "sys";
    }

    private static String buildExamDateChangeContent(LocalDate oldDate,
                                                     LocalDate newDate,
                                                     LocalDate oldDeadline,
                                                     LocalDate newDeadline,
                                                     List<String> certList) {
        String certText = (certList == null || certList.isEmpty()) ? "-" : String.join("、", certList);
        StringBuilder sb = new StringBuilder(256);
        sb.append("{");
        sb.append("\"scene\":\"EXAM_DATE_CHANGE\",");
        sb.append("\"noticeDate\":\"").append(LocalDate.now()).append("\",");
        sb.append("\"message\":\"您报名的岗位资质考试日期已调整\",");
        sb.append("\"oldExamDate\":\"").append(oldDate).append("\",");
        sb.append("\"newExamDate\":\"").append(newDate).append("\",");
        sb.append("\"oldDeadline\":\"").append(oldDeadline).append("\",");
        sb.append("\"newDeadline\":\"").append(newDeadline).append("\",");
        sb.append("\"certificates\":\"").append(escapeJson(certText)).append("\"");
        sb.append("}");
        return sb.toString();
    }

    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private TrainEnrollExamDateConfig getOrInit() {
        TrainEnrollExamDateConfig cfg = mapper.selectOne(new LambdaQueryWrapper<>());
        if (cfg != null) return cfg;

        TrainEnrollExamDateConfig d = new TrainEnrollExamDateConfig();
        d.setId(IdWorker.getId());
        d.setMode("MONTHLY");
        d.setMonthlyDay(15);
        d.setCustomDatesJson("[]");
        d.setSignupDeadlineDays(5);
        d.setHolidayDelay(1);
        d.setLastExamDate(calcLastExamDate(d));
        mapper.insert(d);
        return d;
    }

    private Date calcLastExamDate(TrainEnrollExamDateConfig cfg) {
        // “最近考试”：
        // - CUSTOM：直接取配置的考试日（自定义日期列表中的第一个）
        // - MONTHLY：系统按规则自动计算（本月未过则本月，否则下月）
        LocalDate today = LocalDate.now();
        boolean delay = cfg.getHolidayDelay() != null && cfg.getHolidayDelay() == 1;

        if ("MONTHLY".equals(cfg.getMode())) {
            int day = cfg.getMonthlyDay() == null ? 15 : cfg.getMonthlyDay();
            LocalDate candThisMonth = safeDate(today.getYear(), today.getMonthValue(), day);
            candThisMonth = delay ? adjustIfWeekend(candThisMonth) : candThisMonth;
            LocalDate next;
            if (!candThisMonth.isBefore(today)) {
                next = candThisMonth;
            } else {
                LocalDate nm = today.plusMonths(1);
                LocalDate candNextMonth = safeDate(nm.getYear(), nm.getMonthValue(), day);
                candNextMonth = delay ? adjustIfWeekend(candNextMonth) : candNextMonth;
                next = candNextMonth;
            }
            return Date.from(next.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } else {
            List<String> dates = parseCustomDates(cfg.getCustomDatesJson());
            if (dates == null || dates.isEmpty()) return null;
            // CUSTOM：只允许一个日期，取第一条作为“最近考试”
            LocalDate d = parseDate(dates.get(0));
            if (d == null) return null;
            d = delay ? adjustIfWeekend(d) : d;
            return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
        }
    }

    private static LocalDate safeDate(int y, int m, int day) {
        // 超出当月天数时，取当月最后一天
        LocalDate first = LocalDate.of(y, m, 1);
        int max = first.lengthOfMonth();
        int d = Math.min(Math.max(day, 1), max);
        return LocalDate.of(y, m, d);
    }

    private static LocalDate adjustIfWeekend(LocalDate d) {
        DayOfWeek w = d.getDayOfWeek();
        if (w == DayOfWeek.SATURDAY) return d.plusDays(2);
        if (w == DayOfWeek.SUNDAY) return d.plusDays(1);
        return d;
    }

    private static LocalDate parseDate(String s) {
        try { return LocalDate.parse(s); } catch (Exception e) { return null; }
    }

    private static List<String> parseCustomDates(String json) {
        if (json == null || "".equals(json.trim())) return new ArrayList<>();
        // 极简解析：存储格式由本服务保证为 ["YYYY-MM-DD",...]
        String t = json.trim();
        if ("[]".equals(t)) return new ArrayList<>();
        t = t.replace("[", "").replace("]", "").trim();
        if ("".equals(t)) return new ArrayList<>();
        String[] parts = t.split(",");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String x = p.trim();
            if (x.startsWith("\"")) x = x.substring(1);
            if (x.endsWith("\"")) x = x.substring(0, x.length() - 1);
            if (!"".equals(x)) out.add(x);
        }
        return normalizeDateList(out);
    }

    private static List<String> normalizeDateList(List<String> list) {
        if (list == null) return new ArrayList<>();
        Set<String> set = new HashSet<>();
        for (String s : list) {
            if (s == null) continue;
            String t = s.trim();
            if ("".equals(t)) continue;
            // 只保留合法日期
            if (parseDate(t) != null) set.add(t);
        }
        List<String> out = new ArrayList<>(set);
        Collections.sort(out);
        return out;
    }

    private static String toJson(List<String> list) {
        List<String> l = list == null ? Collections.emptyList() : list;
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < l.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(l.get(i).replace("\"", "")).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String toDateStr(Date d) {
        if (d == null) return null;
        return LocalDate.ofInstant(d.toInstant(), ZoneId.systemDefault()).toString();
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static Integer toInt(Object o) {
        if (o == null) return null;
        try { return Integer.valueOf(String.valueOf(o)); } catch (Exception e) { return null; }
    }

    private static Boolean toBool(Object o) {
        if (o == null) return null;
        if (o instanceof Boolean) return (Boolean) o;
        String s = String.valueOf(o);
        if ("true".equalsIgnoreCase(s) || "1".equals(s)) return true;
        if ("false".equalsIgnoreCase(s) || "0".equals(s)) return false;
        return null;
    }

    @SuppressWarnings("unchecked")
    private static List<String> toStrList(Object o) {
        if (o == null) return new ArrayList<>();
        if (o instanceof List) {
            List<?> l = (List<?>) o;
            List<String> out = new ArrayList<>();
            for (Object x : l) {
                if (x != null) out.add(String.valueOf(x));
            }
            return out;
        }
        return new ArrayList<>();
    }
}

