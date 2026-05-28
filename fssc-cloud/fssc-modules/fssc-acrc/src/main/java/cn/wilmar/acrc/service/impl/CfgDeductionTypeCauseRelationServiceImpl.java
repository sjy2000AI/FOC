package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.CfgDeductionTypeCauseRelation;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.mapper.CfgDeductionTypeCauseRelationMapper;
import cn.wilmar.acrc.service.ICfgDeductionTypeCauseRelationService;
import cn.wilmar.acrc.util.DictUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author yangmingrui
* @description 针对表【cfg_deduction_type_cause_relation(扣款类型及原因分类关联关系配置)】的数据库操作Service实现
* @createDate 2024-11-06 13:16:07
*/
@Service
@Slf4j
public class CfgDeductionTypeCauseRelationServiceImpl extends ServiceImpl<CfgDeductionTypeCauseRelationMapper, CfgDeductionTypeCauseRelation>
    implements ICfgDeductionTypeCauseRelationService {

    @Slave
    @Override
    public List<CfgDeductionTypeCauseRelation> listAll() {
        return super.list();
    }

    @Override
    public Map<String, List<DicDataDto>> getPageInitData() {
        return DictUtil.getDicData(
                DiscountConstant.DEDUCTION_TYPE,
                DiscountConstant.CAUSE_CATEGORY);
    }

    @Slave
    @Override
    public String checkSaveUnique(List<CfgDeductionTypeCauseRelation> list) {
        //判断新增的数据是否已经存在
        StringBuilder sbf = new StringBuilder();
        if (CollUtil.isNotEmpty(list)) {
            //判断input内部数据是否重复
            Map<String, List<CfgDeductionTypeCauseRelation>> groupedByFields = list.stream()
                    .collect(Collectors.groupingBy(obj ->
                            String.join(AcrcConstant.STR_CONNECTOR, obj.getProcType(), obj.getDeductionTypeCode(),
                                    obj.getCauseCategoryCode())));
            if(groupedByFields.values().stream()
                    .anyMatch(group -> group.size() > 1)){
                sbf.append("要新增或修改的数据重复，请检查！");
            }
            //获取数据已有数据
            List<CfgDeductionTypeCauseRelation> allList = super.list();
            if (CollUtil.isNotEmpty(allList)) {
                Map<String, Long> map = allList.stream().collect(
                        Collectors.toMap(obj ->
                                        String.join(AcrcConstant.STR_CONNECTOR, obj.getProcType(), obj.getDeductionTypeCode(),
                                                obj.getCauseCategoryCode()),
                                CfgDeductionTypeCauseRelation::getId,
                                (oldValue, newValue) -> oldValue));
                for (CfgDeductionTypeCauseRelation bean : list) {
                    String key = String.join(AcrcConstant.STR_CONNECTOR, bean.getProcType(), bean.getDeductionTypeCode(),
                            bean.getCauseCategoryCode());
                    //id为空的是新增的
                    if (null == bean.getId() && map.containsKey(key)) {
                        sbf.append(MessageFormat.format("流程类型：{0}，扣款类型：{1}，原因分类：{2}已经存在，不能新增",
                                bean.getProcType(),
                                bean.getDeductionTypeCode(),bean.getCauseCategoryCode()));
                    }
                }
            }
        }

        return sbf.toString();
    }
}




