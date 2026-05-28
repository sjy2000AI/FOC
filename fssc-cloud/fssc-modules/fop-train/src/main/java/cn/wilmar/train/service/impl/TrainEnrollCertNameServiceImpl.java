package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainEnrollCertName;
import cn.wilmar.train.mapper.TrainEnrollCertNameMapper;
import cn.wilmar.train.service.ITrainEnrollCertNameService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.SysDictData;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TrainEnrollCertNameServiceImpl
        extends ServiceImpl<TrainEnrollCertNameMapper, TrainEnrollCertName>
        implements ITrainEnrollCertNameService {

    private static final String DICT_TYPE = "train_certificate_name";

    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Override
    public List<TrainEnrollCertName> listAll() {
        AjaxResult res = remoteFopSystemService.dictType(DICT_TYPE);
        Object data = res != null ? res.get("data") : null;
        if (!(data instanceof List)) {
            throw new ServiceException("字典数据获取失败");
        }
        List<?> list = (List<?>) data;
        if (list.isEmpty()) return Collections.emptyList();

        return list.stream()
                .filter(x -> x instanceof Map)
                .map(x -> (Map<?, ?>) x)
                .map(m -> {
                    TrainEnrollCertName n = new TrainEnrollCertName();
                    n.setDictCode(toLong(m.get("dictCode")));
                    n.setDictValue(toStr(m.get("dictValue")));
                    n.setDictLabel(toStr(m.get("dictLabel")));
                    return n;
                })
                .filter(x -> x.getDictValue() != null && !"".equals(x.getDictValue()))
                .sorted(Comparator.comparingInt(x -> {
                    Integer i = toInt(x.getDictValue());
                    return i == null ? Integer.MAX_VALUE : i;
                }))
                .collect(Collectors.toList());
    }

    @Override
    public int syncFromDict() {
        // 旧实现会把字典镜像落库到 train_enroll_cert_name，但该表在部分环境不存在。
        // 目前改为：不落库，仅用于“刷新/校验字典可用性”。返回字典条数。
        return listAll().size();
    }

    @Override
    public int addCertName(String dictLabel) {
        if (dictLabel == null || "".equals(dictLabel.trim())) {
            throw new ServiceException("资质名称不能为空");
        }

        // 先获取当前字典，计算下一个 dictValue（按数字递增，兼容 value 存数字字符串）
        AjaxResult res = remoteFopSystemService.dictType(DICT_TYPE);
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
        dict.setDictType(DICT_TYPE);
        dict.setDictValue(String.valueOf(next));
        dict.setDictLabel(dictLabel.trim());
        remoteFopSystemService.addDictData(dict, SecurityConstants.INNER);
        return 1;
    }

    @Override
    public int renameCertName(Long dictCode, String dictValue, String newLabel) {
        if (dictCode == null || dictValue == null || "".equals(dictValue)) {
            throw new ServiceException("参数缺失");
        }
        if (newLabel == null || "".equals(newLabel.trim())) {
            throw new ServiceException("新名称不能为空");
        }
        SysDictData dict = new SysDictData();
        dict.setDictCode(dictCode);
        dict.setDictType(DICT_TYPE);
        dict.setDictValue(dictValue);
        dict.setDictLabel(newLabel.trim());
        remoteFopSystemService.editDictData(dict, SecurityConstants.INNER);
        return 1;
    }

    private static String toStr(Object o) {
        return o == null ? null : String.valueOf(o);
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
}

