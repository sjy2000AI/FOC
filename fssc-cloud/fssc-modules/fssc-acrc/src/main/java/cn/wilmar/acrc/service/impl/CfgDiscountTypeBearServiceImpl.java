package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.CfgDiscountTypeBear;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.mapper.CfgDiscountTypeBearMapper;
import cn.wilmar.acrc.service.ICfgDiscountTypeBearService;
import cn.wilmar.acrc.util.DictUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【cfg_discount_type_bear(票折扣款类型和差异承担方配置表)】的数据库操作Service实现
 * @createDate 2024-11-18 23:35:02
 */
@Service
public class CfgDiscountTypeBearServiceImpl extends ServiceImpl<CfgDiscountTypeBearMapper, CfgDiscountTypeBear>
        implements ICfgDiscountTypeBearService {

    @Override
    public String isCfgKeyExisted(List<CfgDiscountTypeBear> input) {
        //判断新增的数据是否已经存在
        StringBuilder sbf = new StringBuilder();
        if (CollUtil.isNotEmpty(input)) {
            //判断input内部数据是否重复
            Map<String, List<CfgDiscountTypeBear>> groupedByFields = input.stream()
                    .collect(Collectors.groupingBy(obj ->
                            String.join(AcrcConstant.STR_CONNECTOR, obj.getProcType(), obj.getDeductionTypeCode(),
                                    obj.getBearCode())));
            if(groupedByFields.values().stream()
                    .anyMatch(group -> group.size() > 1)){
                sbf.append("要新增或修改的数据重复，请检查！");
            }
            //获取数据已有数据
            List<CfgDiscountTypeBear> allList = super.list();
            if (CollUtil.isNotEmpty(allList)) {
                Map<String, Long> map = allList.stream().collect(
                        Collectors.toMap(obj ->
                                        String.join(AcrcConstant.STR_CONNECTOR, obj.getProcType(), obj.getDeductionTypeCode(),
                                                obj.getBearCode()),
                                CfgDiscountTypeBear::getId,
                                (oldValue, newValue) -> oldValue));
                for (CfgDiscountTypeBear bean : input) {
                    String key = String.join(AcrcConstant.STR_CONNECTOR, bean.getProcType(), bean.getDeductionTypeCode(),
                            bean.getBearCode());
                    //id为空的是新增的
                    if (null == bean.getId() && map.containsKey(key)) {
                        sbf.append(MessageFormat.format("流程类型：{0}，扣款类型：{1}，差异承担方：{2}已经存在，不能新增",
                                bean.getProcType(),
                                bean.getDeductionTypeCode(),bean.getBearCode()));
                    }
                }
            }
        }

        return sbf.toString();
    }

    @Override
    public List<DicDataDto> getBearByFilter(String procType, String deductionTypeCode) {
        // 获取字典码配置
        Map<String, String> bearMap = DictUtil.getDictDataMap(false, DiscountConstant.AR05_DIFF_BEARER).get(StringUtils.toCamelCase(DiscountConstant.AR05_DIFF_BEARER));
        return lambdaQuery()
                .eq(CfgDiscountTypeBear::getProcType, procType)
                .eq(CfgDiscountTypeBear::getDeductionTypeCode, deductionTypeCode)
                .list()
                .stream()
                .map(item -> new DicDataDto(item.getId(), bearMap.get(item.getBearCode()), item.getBearCode()))
                .toList();
    }
}




