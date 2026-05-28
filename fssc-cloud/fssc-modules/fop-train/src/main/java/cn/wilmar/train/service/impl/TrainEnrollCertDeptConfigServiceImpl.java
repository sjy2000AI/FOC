package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainEnrollCertDeptConfig;
import cn.wilmar.train.mapper.TrainEnrollCertDeptConfigMapper;
import cn.wilmar.train.service.ITrainEnrollCertDeptConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.SysDictData;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 报名管理-岗位资质配置 ServiceImpl
 */
@Service
public class TrainEnrollCertDeptConfigServiceImpl
        extends ServiceImpl<TrainEnrollCertDeptConfigMapper, TrainEnrollCertDeptConfig>
        implements ITrainEnrollCertDeptConfigService {

    @Resource
    private TrainEnrollCertDeptConfigMapper mapper;

    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Override
    public List<TrainEnrollCertDeptConfig> selectList(TrainEnrollCertDeptConfig query) {
        LambdaQueryWrapper<TrainEnrollCertDeptConfig> qw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getDeptId() != null) {
                qw.eq(TrainEnrollCertDeptConfig::getDeptId, query.getDeptId());
            }
            if (query.getDeptName() != null && !"".equals(query.getDeptName())) {
                qw.like(TrainEnrollCertDeptConfig::getDeptName, query.getDeptName());
            }
            if (query.getTeamName() != null && !"".equals(query.getTeamName())) {
                qw.like(TrainEnrollCertDeptConfig::getTeamName, query.getTeamName());
            }
            if (query.getCertificateValue() != null && !"".equals(query.getCertificateValue())) {
                qw.eq(TrainEnrollCertDeptConfig::getCertificateValue, query.getCertificateValue());
            }
        }
        qw.orderByDesc(TrainEnrollCertDeptConfig::getUpdateTime, TrainEnrollCertDeptConfig::getCreateTime);
        List<TrainEnrollCertDeptConfig> list = mapper.selectList(qw);
        // 每次刷新列表时：对齐字典（到期插入/过期删除）并回填value；同时计算状态供前端展示
        reconcileDictAndStatus(list);
        return list;
    }

    @Override
    public int insertConfig(TrainEnrollCertDeptConfig config) {
        validateUnique(config, null);
        ensureDictValueAndLabel(config);
        return mapper.insert(config);
    }

    @Override
    public int updateConfig(TrainEnrollCertDeptConfig config) {
        if (config == null || config.getId() == null || "".equals(config.getId())) {
            throw new ServiceException("参数缺失：id");
        }
        validateUnique(config, config.getId());

        TrainEnrollCertDeptConfig old = mapper.selectById(config.getId());
        if (old == null) {
            throw new ServiceException("记录不存在");
        }

        ensureDictValueAndLabel(config);

        // 若资质名称（label）发生变化，同步更新字典（train_certificate_name）
        if (config.getCertificateValue() != null
                && config.getCertificateLabel() != null
                && !config.getCertificateLabel().equals(old.getCertificateLabel())) {
            syncDictLabel(config.getCertificateValue(), config.getCertificateLabel());
        }

        return mapper.updateById(config);
    }

    @Override
    public int deleteByIds(String[] ids) {
        if (ids == null || ids.length == 0) return 0;
        int n = 0;
        for (String id : ids) {
            if (id == null || "".equals(id)) continue;
            TrainEnrollCertDeptConfig cfg = mapper.selectById(id);
            if (cfg != null) {
                // 若该资质不再被其它配置引用，则同步删除字典项
                String dictValue = norm(cfg.getCertificateValue());
                String dictLabel = norm(cfg.getCertificateLabel());

                if (dictValue != null) {
                    Long cnt = mapper.selectCount(new LambdaQueryWrapper<TrainEnrollCertDeptConfig>()
                            .eq(TrainEnrollCertDeptConfig::getCertificateValue, dictValue)
                            .ne(TrainEnrollCertDeptConfig::getId, id));
                    if (cnt == null || cnt == 0) {
                        Long dictCode = findDictCode("train_certificate_name", dictValue);
                        if (dictCode != null) {
                            remoteFopSystemService.removeDictData(new Long[]{dictCode}, SecurityConstants.INNER);
                        }
                    }
                } else if (dictLabel != null) {
                    Long cnt = mapper.selectCount(new LambdaQueryWrapper<TrainEnrollCertDeptConfig>()
                            .eq(TrainEnrollCertDeptConfig::getCertificateLabel, dictLabel)
                            .ne(TrainEnrollCertDeptConfig::getId, id));
                    if (cnt == null || cnt == 0) {
                        DictItem item = findDictByLabel("train_certificate_name", dictLabel);
                        if (item != null && item.dictCode != null) {
                            remoteFopSystemService.removeDictData(new Long[]{item.dictCode}, SecurityConstants.INNER);
                        }
                    }
                }
            }

            n += mapper.deleteById(id);
        }
        return n;
    }

    @Override
    public int syncFromDict() {
        AjaxResult res = remoteFopSystemService.dictType("train_certificate_name");
        Object data = res != null ? res.get("data") : null;
        if (!(data instanceof List)) {
            throw new ServiceException("字典数据获取失败");
        }
        List<?> list = (List<?>) data;
        if (list.isEmpty()) return 0;

        int inserted = 0;
        for (Object o : list) {
            if (!(o instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) o;
            String dictValue = m.get("dictValue") == null ? null : String.valueOf(m.get("dictValue"));
            String dictLabel = m.get("dictLabel") == null ? null : String.valueOf(m.get("dictLabel"));
            if (norm(dictValue) == null || norm(dictLabel) == null) continue;

            // 如果配置表已存在相同 value 或相同 label，则不插入
            Long cnt = mapper.selectCount(new LambdaQueryWrapper<TrainEnrollCertDeptConfig>()
                    .and(q -> q.eq(TrainEnrollCertDeptConfig::getCertificateValue, dictValue)
                            .or()
                            .eq(TrainEnrollCertDeptConfig::getCertificateLabel, dictLabel)));
            if (cnt != null && cnt > 0) continue;

            TrainEnrollCertDeptConfig cfg = new TrainEnrollCertDeptConfig();
            cfg.setId(java.util.UUID.randomUUID().toString());
            cfg.setCertificateValue(dictValue);
            cfg.setCertificateLabel(dictLabel);
            // 部门/组别/岗位类型/有效期 留空，后续在页面里绑定
            cfg.setCreateTime(new Date());
            inserted += mapper.insert(cfg);
        }
        return inserted;
    }

    /**
     * 唯一性：
     * - 若已绑定（部门/组别 任意一个填写），则按 部门+组别+资质名称 唯一
     * - 若未绑定（部门/组别 都未填），则按 资质名称 唯一（避免重复新增“空绑定”行）
     */
    private void validateUnique(TrainEnrollCertDeptConfig config, String selfId) {
        if (config == null) throw new ServiceException("参数缺失");
        if (config.getCertificateLabel() == null && (config.getCertificateValue() == null || "".equals(config.getCertificateValue()))) {
            throw new ServiceException("资质名称不能为空");
        }

        String deptName = norm(config.getDeptName());
        String teamName = norm(config.getTeamName());
        boolean hasBinding = (deptName != null) || (teamName != null);

        LambdaQueryWrapper<TrainEnrollCertDeptConfig> qw = new LambdaQueryWrapper<>();
        if (hasBinding) {
            if (deptName != null) qw.eq(TrainEnrollCertDeptConfig::getDeptName, deptName);
            else qw.isNull(TrainEnrollCertDeptConfig::getDeptName);

            if (teamName != null) qw.eq(TrainEnrollCertDeptConfig::getTeamName, teamName);
            else qw.isNull(TrainEnrollCertDeptConfig::getTeamName);
        } else {
            qw.isNull(TrainEnrollCertDeptConfig::getDeptName);
            qw.isNull(TrainEnrollCertDeptConfig::getTeamName);
        }

        if (config.getCertificateValue() != null && !"".equals(config.getCertificateValue())) {
            qw.eq(TrainEnrollCertDeptConfig::getCertificateValue, config.getCertificateValue());
        } else {
            qw.eq(TrainEnrollCertDeptConfig::getCertificateLabel, config.getCertificateLabel().trim());
        }
        if (selfId != null && !"".equals(selfId)) {
            qw.ne(TrainEnrollCertDeptConfig::getId, selfId);
        }
        Long cnt = mapper.selectCount(qw);
        if (cnt != null && cnt > 0) {
            if (hasBinding) {
                throw new ServiceException("该部门/组别/资质名称已存在配置，请勿重复");
            }
            throw new ServiceException("该资质名称已存在（未绑定部门/组别），请勿重复新增");
        }
    }

    // deptName/teamName 由配置页面手工维护，不再从组织树回填

    /**
     * 处理资质名称与系统字典 train_certificate_name 的同步：
     * - 前端可传 certificateValue（优先）或仅传 certificateLabel
     * - 若 dict 中不存在且当前在有效期内，则自动新增字典项，并回填 certificateValue
     * - 最终保证 certificateValue/certificateLabel 都有值
     */
    private void ensureDictValueAndLabel(TrainEnrollCertDeptConfig config) {
        if (config == null) return;

        String dictValue = config.getCertificateValue();
        String label = config.getCertificateLabel();

        if ((dictValue == null || "".equals(dictValue)) && (label == null || "".equals(label.trim()))) {
            throw new ServiceException("资质名称不能为空");
        }

        // 若只传了 label，先尝试用 label 反查 dictValue
        if (dictValue == null || "".equals(dictValue)) {
            DictItem item = findDictByLabel("train_certificate_name", label.trim());
            if (item != null) {
                config.setCertificateValue(item.dictValue);
                config.setCertificateLabel(item.dictLabel);
                return;
            }
            // dict 不存在：未到生效期允许先落配置，不插字典、不报错；到了生效期在列表刷新时再插入
            if (isEffectiveNow(config.getEffectiveStart(), config.getEffectiveEnd())) {
                String newValue = addDictItem("train_certificate_name", label.trim());
                config.setCertificateValue(newValue);
                config.setCertificateLabel(label.trim());
            } else {
                config.setCertificateLabel(label.trim());
            }
            return;
        }

        // 传了 dictValue：补齐 label（并确保 label 与 dict 一致，除非用户显式传了 label）
        String dictLabel = findDictLabel("train_certificate_name", dictValue);
        if (dictLabel != null && (label == null || "".equals(label.trim()))) {
            config.setCertificateLabel(dictLabel);
        } else if (label != null && !"".equals(label.trim()) && dictLabel == null) {
            // dictValue 不存在，且用户传了 label：未到生效期允许先落配置；到生效期再插字典
            if (isEffectiveNow(config.getEffectiveStart(), config.getEffectiveEnd())) {
                // 这里不复用传入的 dictValue（可能冲突），直接按字典最大值+1 生成
                String newValue = addDictItem("train_certificate_name", label.trim());
                config.setCertificateValue(newValue);
                config.setCertificateLabel(label.trim());
            } else {
                config.setCertificateValue(null);
                config.setCertificateLabel(label.trim());
            }
        }
    }

    private void syncDictLabel(String dictValue, String newLabel) {
        // 查 dictCode，然后 PUT /dict/data
        Long dictCode = findDictCode("train_certificate_name", dictValue);
        if (dictCode == null) {
            // 字典里还没有（可能未到生效期），不阻断配置修改
            return;
        }
        SysDictData dict = new SysDictData();
        dict.setDictCode(dictCode);
        dict.setDictType("train_certificate_name");
        dict.setDictValue(dictValue);
        dict.setDictLabel(newLabel);
        remoteFopSystemService.editDictData(dict, SecurityConstants.INNER);
    }

    private boolean isEffectiveNow(Date start, Date end) {
        // 未配置日期时，视为立即生效
        Date now = new Date();
        if (start != null && now.before(start)) return false;
        if (end != null && now.after(end)) return false;
        return true;
    }

    private void reconcileDictAndStatus(List<TrainEnrollCertDeptConfig> list) {
        if (list == null || list.isEmpty()) return;
        LocalDate today = LocalDate.now();
        for (TrainEnrollCertDeptConfig cfg : list) {
            if (cfg == null) continue;

            LocalDate start = toLocalDate(cfg.getEffectiveStart());
            LocalDate end = toLocalDate(cfg.getEffectiveEnd());

            boolean notStarted = start != null && today.isBefore(start);
            boolean expired = end != null && today.isAfter(end);
            boolean active = !notStarted && !expired;
            boolean expiring = active && end != null && !today.isAfter(end) && !today.isBefore(end.minusDays(89));

            if (notStarted) cfg.setStatus("not_started");
            else if (expired) cfg.setStatus("expired");
            else if (expiring) cfg.setStatus("expiring");
            else cfg.setStatus("active");

            // 到生效期：若字典不存在则插入，并回填 certificateValue
            if (active) {
                if (norm(cfg.getCertificateValue()) == null && norm(cfg.getCertificateLabel()) != null) {
                    DictItem item = findDictByLabel("train_certificate_name", cfg.getCertificateLabel().trim());
                    if (item != null && norm(item.dictValue) != null) {
                        cfg.setCertificateValue(item.dictValue);
                        mapper.updateById(cfg);
                    } else {
                        String newValue = addDictItem("train_certificate_name", cfg.getCertificateLabel().trim());
                        cfg.setCertificateValue(newValue);
                        mapper.updateById(cfg);
                    }
                }
            }

            // 过失效期：若字典存在则删除（按 dictCode 删除）
            if (expired) {
                String dictValue = norm(cfg.getCertificateValue());
                if (dictValue != null) {
                    Long dictCode = findDictCode("train_certificate_name", dictValue);
                    if (dictCode != null) {
                        remoteFopSystemService.removeDictData(new Long[]{dictCode}, SecurityConstants.INNER);
                    }
                }
            }
        }
    }

    private static LocalDate toLocalDate(Date d) {
        if (d == null) return null;
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Long findDictCode(String dictType, String dictValue) {
        AjaxResult res = remoteFopSystemService.dictType(dictType);
        Object data = res != null ? res.get("data") : null;
        if (!(data instanceof List)) return null;
        List<?> list = (List<?>) data;
        for (Object o : list) {
            if (o instanceof Map) {
                Map<?, ?> m = (Map<?, ?>) o;
                Object v = m.get("dictValue");
                if (dictValue != null && dictValue.equals(v)) {
                    Object c = m.get("dictCode");
                    if (c instanceof Number) return ((Number) c).longValue();
                    if (c != null) return Long.valueOf(String.valueOf(c));
                }
            }
        }
        return null;
    }

    private String findDictLabel(String dictType, String dictValue) {
        AjaxResult res = remoteFopSystemService.dictType(dictType);
        Object data = res != null ? res.get("data") : null;
        if (!(data instanceof List)) return null;
        List<?> list = (List<?>) data;
        for (Object o : list) {
            if (o instanceof Map) {
                Map<?, ?> m = (Map<?, ?>) o;
                Object v = m.get("dictValue");
                if (dictValue != null && dictValue.equals(v)) {
                    Object l = m.get("dictLabel");
                    return l == null ? null : String.valueOf(l);
                }
            }
        }
        return null;
    }

    private DictItem findDictByLabel(String dictType, String dictLabel) {
        if (dictLabel == null || "".equals(dictLabel)) return null;
        AjaxResult res = remoteFopSystemService.dictType(dictType);
        Object data = res != null ? res.get("data") : null;
        if (!(data instanceof List)) return null;
        List<?> list = (List<?>) data;
        for (Object o : list) {
            if (o instanceof Map) {
                Map<?, ?> m = (Map<?, ?>) o;
                Object l = m.get("dictLabel");
                if (dictLabel.equals(l)) {
                    DictItem item = new DictItem();
                    item.dictCode = toLong(m.get("dictCode"));
                    item.dictValue = m.get("dictValue") == null ? null : String.valueOf(m.get("dictValue"));
                    item.dictLabel = dictLabel;
                    return item;
                }
            }
        }
        return null;
    }

    private String addDictItem(String dictType, String dictLabel) {
        AjaxResult res = remoteFopSystemService.dictType(dictType);
        Object data = res != null ? res.get("data") : null;
        if (!(data instanceof List)) {
            throw new ServiceException("字典数据获取失败");
        }
        List<?> list = (List<?>) data;
        int next = list.stream()
                .filter(x -> x instanceof Map)
                .map(x -> (Map<?, ?>) x)
                .map(m -> toInt(m.get("dictValue")))
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(0) + 1;

        SysDictData dict = new SysDictData();
        dict.setDictType(dictType);
        dict.setDictValue(String.valueOf(next));
        dict.setDictLabel(dictLabel);
        remoteFopSystemService.addDictData(dict, SecurityConstants.INNER);
        return String.valueOf(next);
    }

    private void addDictItemWithValue(String dictType, String dictValue, String dictLabel) {
        SysDictData dict = new SysDictData();
        dict.setDictType(dictType);
        dict.setDictValue(dictValue);
        dict.setDictLabel(dictLabel);
        remoteFopSystemService.addDictData(dict, SecurityConstants.INNER);
    }

    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return "".equals(t) ? null : t;
    }

    private static Long toLong(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).longValue();
        try { return Long.valueOf(String.valueOf(o)); } catch (Exception e) { return null; }
    }

    private static Integer toInt(Object o) {
        if (o == null) return null;
        try { return Integer.valueOf(String.valueOf(o)); } catch (Exception e) { return null; }
    }

    private static class DictItem {
        Long dictCode;
        String dictValue;
        String dictLabel;
    }
}

