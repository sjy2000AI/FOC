package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.CfgRppiRelation;
import cn.wilmar.acrc.mapper.CfgRppiRelationMapper;
import cn.wilmar.acrc.service.ICfgRppiRelationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.List;

import static feign.Util.isNotBlank;

/**
* @author xinpu
* @description 针对表【cfg_rppi_relation(强制关联价策配置表)】的数据库操作Service实现
* @createDate 2024-05-14 15:43:07
*/
@Service
public class CfgRppiRelationServiceImpl extends ServiceImpl<CfgRppiRelationMapper, CfgRppiRelation>
    implements ICfgRppiRelationService {

    @Override
    public boolean isRppiRelation(String vkorg, String bu, String busType, String kvgr3, String zkhxldm) {
        return !CollUtil.isEmpty(list(new LambdaQueryWrapper<CfgRppiRelation>()
                .and(wrapper -> wrapper.eq(CfgRppiRelation::getVkorg, vkorg).or().eq(CfgRppiRelation::getVkorg, SpreadConstant.CFG_WILMAR))
                .and(wrapper -> wrapper.eq(CfgRppiRelation::getBu, bu).or().eq(CfgRppiRelation::getBu, SpreadConstant.CFG_WILMAR))
                .and(wrapper -> wrapper.eq(CfgRppiRelation::getBusType, busType).or().eq(CfgRppiRelation::getBusType, SpreadConstant.CFG_WILMAR))
                .and(wrapper -> wrapper.eq(CfgRppiRelation::getKvgr3, kvgr3).or().eq(CfgRppiRelation::getKvgr3, SpreadConstant.CFG_WILMAR))
                .and(wrapper -> wrapper.eq(CfgRppiRelation::getZkhxldm, zkhxldm).or().eq(CfgRppiRelation::getZkhxldm, SpreadConstant.CFG_WILMAR))));
    }


    @Slave
    @Override
    public List<CfgRppiRelation> selectPageList(String vkorg, String bu) {
        return this.lambdaQuery()
                .eq(isNotBlank(vkorg),CfgRppiRelation::getVkorg, vkorg)
                .eq(isNotBlank(bu),CfgRppiRelation::getBu, bu)
                .list();
    }

    @Override
    public boolean insertCfgRppiRelation(CfgRppiRelation cfgRppiRelation) {
        return save(cfgRppiRelation);
    }

    @Override
    public boolean updateCfgRppiRelation(CfgRppiRelation cfgRppiRelation) {
        return updateById(cfgRppiRelation);
    }

    @Override
    public boolean deleteCfgRppiRelationById(Long id) {
        return removeById(id);
    }
}




