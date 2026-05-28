package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.AcrcManualInvoiceHongqiConfig;
import cn.wilmar.acrc.mapper.AcrcManualInvoiceHongqiConfigMapper;
import cn.wilmar.acrc.service.IAcrcManualInvoiceHongqiConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class AcrcManualInvoiceHongqiConfigServiceImpl extends ServiceImpl<AcrcManualInvoiceHongqiConfigMapper, AcrcManualInvoiceHongqiConfig> implements IAcrcManualInvoiceHongqiConfigService {

    @Override
    public String checkValid(AcrcManualInvoiceHongqiConfig config) {
        if(ObjectUtil.isEmpty(config) || StringUtils.isEmpty(config.getType()) || CollUtil.isEmpty(config.getMidClassList())){
            return "配置数据不能为空！";
        }

        String type = config.getType();
        List<String> midClassList = config.getMidClassList();
        String midClass = String.join(",", midClassList);
        List<AcrcManualInvoiceHongqiConfig> allList = super.list();

        if(CollUtil.isNotEmpty(allList)){
            // 校验数据不重复
            String keyStr = String.join(AcrcConstant.STR_CONNECTOR, type, midClass);
            if(allList.stream().anyMatch(item ->
                    keyStr.equals(String.join(AcrcConstant.STR_CONNECTOR, item.getType(), item.getMidClass())))){
                return "配置数据已存在！";
            }

            // 物料中类不能跨类型存在
            // 检查当前配置的物料中类是否在其他类型的配置中存在
            boolean hasCrossTypeConflict = allList.stream().anyMatch(item -> {
                // 跳过相同类型的配置
                if(type.equals(item.getType())) {
                    return false;
                }

                // 获取已有配置的物料中类列表
                String existingMidClass = item.getMidClass();
                if (StringUtils.isEmpty(existingMidClass)) {
                    return false;
                }
                List<String> existingMidClasses = List.of(existingMidClass.split(","));
                if (CollUtil.isEmpty(existingMidClasses)) {
                    return false;
                }

                // 使用Set提高查找效率
                Set<String> currentSet = new HashSet<>(midClassList);
                Set<String> existingSet = new HashSet<>(existingMidClasses);

                // 检查是否有交集
                for(String mid : currentSet) {
                    if(existingSet.contains(mid)) {
                        return true;
                    }
                }
                return false;
            });

            if(hasCrossTypeConflict) {
                return "物料中类不能跨类型存在！";
            }
        }

        return StringUtils.EMPTY;
    }
}
