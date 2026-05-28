package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.service.ILineCategoryDictService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 产线类别从系统字典读取；缓存未加载时不做产线类别校验（放行）。
 */
@Service
public class LineCategoryDictServiceImpl implements ILineCategoryDictService {

    @Override
    public Set<String> getAllowedValues(String dictType) {
        if (dictType == null || dictType.isEmpty()) {
            return Collections.emptySet();
        }
        List<SysDictData> list = DictUtils.getDictCache(dictType);
        if (list == null || list.isEmpty()) {
            return Collections.emptySet();
        }
        return list.stream()
                .map(SysDictData::getDictValue)
                .filter(v -> v != null && !v.trim().isEmpty())
                .map(String::trim)
                .collect(Collectors.toSet());
    }

    @Override
    public List<String> getOrderedValues(String dictType) {
        return getOrderedFromCache(dictType, SysDictData::getDictValue);
    }

    @Override
    public List<String> getOrderedLabels(String dictType) {
        return getOrderedFromCache(dictType, SysDictData::getDictLabel);
    }

    private List<String> getOrderedFromCache(String dictType, java.util.function.Function<SysDictData, String> mapper) {
        if (dictType == null || dictType.isEmpty()) {
            return Collections.emptyList();
        }
        List<SysDictData> list = DictUtils.getDictCache(dictType);
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream()
                .sorted(Comparator.comparing(SysDictData::getDictSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(mapper)
                .filter(v -> v != null && !v.trim().isEmpty())
                .map(String::trim)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isValueInDict(String dictType, String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        Set<String> allowedValues = getAllowedValues(dictType);
        if (allowedValues.isEmpty()) {
            return true;
        }
        String trimmed = value.trim();
        if (allowedValues.contains(trimmed)) {
            return true;
        }
        List<SysDictData> list = DictUtils.getDictCache(dictType);
        if (list == null || list.isEmpty()) {
            return true;
        }
        boolean labelMatch = list.stream()
                .map(SysDictData::getDictLabel)
                .filter(l -> l != null && !l.trim().isEmpty())
                .anyMatch(l -> l.trim().equals(trimmed));
        return labelMatch;
    }

    @Override
    public String getDictValueByLabelOrValue(String dictType, String labelOrValue) {
        if (labelOrValue == null || dictType == null || dictType.isEmpty()) {
            return labelOrValue != null ? labelOrValue : "";
        }
        String trimmed = labelOrValue.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        List<SysDictData> list = DictUtils.getDictCache(dictType);
        if (list == null || list.isEmpty()) {
            return trimmed;
        }
        for (SysDictData d : list) {
            String v = d.getDictValue();
            String l = d.getDictLabel();
            if (v != null && v.trim().equals(trimmed)) {
                return v.trim();
            }
            if (l != null && l.trim().equals(trimmed)) {
                return v != null ? v.trim() : trimmed;
            }
        }
        return trimmed;
    }
}
