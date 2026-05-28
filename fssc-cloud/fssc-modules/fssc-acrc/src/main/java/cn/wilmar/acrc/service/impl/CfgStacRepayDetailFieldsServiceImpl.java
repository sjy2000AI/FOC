package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.CfgStacRepayDetailFields;
import cn.wilmar.acrc.mapper.CfgStacRepayDetailFieldsMapper;
import cn.wilmar.acrc.service.ICfgStacRepayDetailFieldsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MessageUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhouming
 * @description 针对表【cfg_stac_repay_detail_fields(回款明细结构化数据配置表)】的数据库操作Service实现
 * @createDate 2024-11-13 20:26:42
 */
@Service
public class CfgStacRepayDetailFieldsServiceImpl extends ServiceImpl<CfgStacRepayDetailFieldsMapper, CfgStacRepayDetailFields>
        implements ICfgStacRepayDetailFieldsService {

    /**
     * 保存回款明细结构化数据配置
     *
     * @param cfgPayDetailFields 配置数据
     * @return boolean true-成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    @Override
    public Boolean saveRepayDetailFields(List<CfgStacRepayDetailFields> cfgPayDetailFields) {

        //配置校验：若配置内容已存在，则点击保存时报错”配置内容已存在“;
        Map<String, Long> contentMap = new HashMap<>();
        String ruleId = "";
        if (CollUtil.isNotEmpty(cfgPayDetailFields)) {
            for (CfgStacRepayDetailFields fieldsItem : cfgPayDetailFields) {
                String configContent = fieldsItem.getConfigContent();
                ruleId = fieldsItem.getRuleId();
                if (contentMap.containsKey(configContent)) {
                    //数据重复
                    throw new ServiceException(MessageUtil.getMessage(MessageConstant.ATUO_STAC_EXIST_FIELDS));
                }
                contentMap.put(configContent, fieldsItem.getId());
            }
        }

        //和数据库中比对
        List<CfgStacRepayDetailFields> repayDetailFields = super.list(
                Wrappers.<CfgStacRepayDetailFields>lambdaQuery()
                        .eq(CfgStacRepayDetailFields::getRuleId, ruleId)
                        .eq(CfgStacRepayDetailFields::getDeleteFlag, CommonConstants.NORMAL)
        );
        for (CfgStacRepayDetailFields dbFieldsItem : repayDetailFields) {
            String existsContent = dbFieldsItem.getConfigContent();
            Long existsId = dbFieldsItem.getId();
            Long editId = contentMap.get(existsContent);
            if (contentMap.containsKey(existsContent) && existsId != editId) {
                //排除自身，校验数据重复
                throw new ServiceException(MessageUtil.getMessage(MessageConstant.ATUO_STAC_EXIST_FIELDS));
            }
        }
        return super.saveOrUpdateBatch(cfgPayDetailFields);
    }

    @Override
    public Map<String, List<String>> groupByConfigId() {
        // 创建 LambdaQueryWrapper 对象
        LambdaQueryWrapper<CfgStacRepayDetailFields> queryWrapper = new LambdaQueryWrapper<>();
        // 获取所有配置字段
        List<CfgStacRepayDetailFields> cfgFields = list(queryWrapper);
        return cfgFields.stream().collect(Collectors.groupingBy(
                CfgStacRepayDetailFields::getConfigId,
                Collectors.mapping(CfgStacRepayDetailFields::getConfigContent, Collectors.toList())
        ));
    }

    @Override
    public boolean deleteByIds(Long[] ids) {
        return update(Wrappers.lambdaUpdate(CfgStacRepayDetailFields.class)
                .in(CfgStacRepayDetailFields::getId, ids)
                .set(CfgStacRepayDetailFields::getDeleteFlag, CommonConstants.DELETED));
    }

    @Override
    public boolean deleteByRuleIds(List<String> ruleIds) {
        return update(Wrappers.lambdaUpdate(CfgStacRepayDetailFields.class)
                .in(CfgStacRepayDetailFields::getRuleId, ruleIds)
                .set(CfgStacRepayDetailFields::getDeleteFlag, CommonConstants.DELETED));
    }

}




