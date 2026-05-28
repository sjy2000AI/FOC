package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacCfgTailDifference;
import cn.wilmar.acrc.mapper.StacCfgTailDifferenceMapper;
import cn.wilmar.acrc.service.IStacCfgTailDifferenceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static feign.Util.isNotBlank;

/**
* @author guofeng5
* @description 针对表【stac_cfg_tail_difference(QZ01-配置功能-赊销客户尾差金额配置)】的数据库操作Service实现
* @createDate 2024-02-19 16:07:07
*/
@Service
public class StacCfgTailDifferenceServiceImpl extends ServiceImpl<StacCfgTailDifferenceMapper, StacCfgTailDifference>
    implements IStacCfgTailDifferenceService {

    @Autowired
    StacCfgTailDifferenceMapper tailDifferenceMapper;

    @Override
    public Map<String, BigDecimal> queryTailDiffAmount(String bu) {

        List<StacCfgTailDifference> list = tailDifferenceMapper.selectList(
                new LambdaQueryWrapper<StacCfgTailDifference>().eq(StacCfgTailDifference::getBu, bu)
                        .select(StacCfgTailDifference::getBu,
                                StacCfgTailDifference::getKvgr3,
                                StacCfgTailDifference::getZkhxldm,
                                StacCfgTailDifference::getAmount));
        if(CollUtil.isEmpty(list)){
            return Collections.emptyMap();
        }
        return list.stream().collect(
                Collectors.toMap(item -> genTailDiffKey(item.getBu(), item.getKvgr3(), item.getZkhxldm()),
                        StacCfgTailDifference::getAmount, (key1, key2) -> key1));
    }

    /**
     * 按事业部+客户中类+客户小类，生成尾差配置key
     * @param: bu
     * @param: kvgr3
     * @param: zkhxldm
     * @return:
     */
    public String genTailDiffKey(String bu, String kvgr3, String zkhxldm){
        if(StringUtils.isNotEmpty(kvgr3) && StringUtils.isNotEmpty(zkhxldm)){
            // 客户中类、客户小类都不为空时，返回事业部+客户中类+客户小类
            return String.join(StacConstant.SPLIT_DELIMITER, bu, kvgr3, zkhxldm);
        } else if(StringUtils.isNotEmpty(kvgr3) && StringUtils.isEmpty(zkhxldm)){
            // 客户中类为空且客户小类不为空时，返回事业部+客户中类
            return String.join(StacConstant.SPLIT_DELIMITER, bu, kvgr3);
        }
        // 默认返回事业部
        return bu;
    }

    @Slave
    @Override
    public boolean isOnlyBuDimension(String bu) {
        List<StacCfgTailDifference> list = tailDifferenceMapper.selectList(
                new LambdaQueryWrapper<StacCfgTailDifference>().eq(StacCfgTailDifference::getBu, bu)
                        .select(StacCfgTailDifference::getBu,
                                StacCfgTailDifference::getKvgr3,
                                StacCfgTailDifference::getZkhxldm,
                                StacCfgTailDifference::getAmount));
        if(CollUtil.isEmpty(list)){
            return false;
        }

        return StringUtils.isNotEmpty(list.getFirst().getBu())
                && StringUtils.isEmpty(list.getFirst().getKvgr3())  && StringUtils.isEmpty(list.getFirst().getZkhxldm());

    }

    @Slave
    @Override
    public List<StacCfgTailDifference> selectPageList(String bu) {
        return this.lambdaQuery()
                .eq(isNotBlank(bu), StacCfgTailDifference::getBu, bu)
                .list();
    }

    @Override
    public boolean insertStacCfgTailDifference(StacCfgTailDifference stacCfgTailDifference) {
        return save(stacCfgTailDifference);
    }

    @Override
    public boolean updateStacCfgTailDifference(StacCfgTailDifference stacCfgTailDifference) {
        return updateById(stacCfgTailDifference);
    }

    @Override
    public boolean deleteStacCfgTailDifferenceById(Long id) {
        return removeById(id);
    }
}




