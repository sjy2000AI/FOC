package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDivision;
import com.ruoyi.system.mapper.MdmSapDivisionMapper;
import com.ruoyi.system.service.IMdmSapDivisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_division(产品组TSPAT)】的数据库操作Service实现
* @createDate 2024-01-31 17:35:19
*/
@Service
public class MdmSapDivisionServiceImpl extends ServiceImpl<MdmSapDivisionMapper, MdmSapDivision>
    implements IMdmSapDivisionService {

    @Autowired
    MdmSapDivisionMapper sapDivisionMapper;

    @CacheEvict(value = CacheConstants.MDM_SPART, allEntries = true)
    @Override
    public int saveOrUpdate(List<MdmSapDivision> list) {
        return sapDivisionMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapDivision> getSapDivision(MdmSapDivision filter) {
        String spart = filter.getSpart();
        String vtext = filter.getVtext();
        return sapDivisionMapper.selectList(
                new LambdaQueryWrapper<MdmSapDivision>()
                        .eq(StringUtils.isNotEmpty(spart), MdmSapDivision::getSpart, spart)
                        .like(StringUtils.isNotEmpty(vtext), MdmSapDivision::getVtext, vtext)
        );
    }

    @Slave
    @Override
    public List<MdmSapDivision> listSapDivision(MdmSapDivision filter) {
        String spart = filter.getSpart();
        String vtext = filter.getVtext();
        return sapDivisionMapper.selectList(
                new LambdaQueryWrapper<MdmSapDivision>()
                        .like(StringUtils.isNotEmpty(spart), MdmSapDivision::getSpart, spart)
                        .like(StringUtils.isNotEmpty(vtext), MdmSapDivision::getVtext, vtext)
        );
    }

    @Override
    public int delete(List<String> spartList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(spartList, 1000);
        LambdaQueryWrapper<MdmSapDivision> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDivision::getSpart, sublist);
            }
        });
        // 查询结果
        return sapDivisionMapper.delete(qw);
    }

    @Cacheable(value = CacheConstants.MDM_SPART, key="'list'")
    @Slave
    @Override
    public List<MdmSapDivision> listAll() {
        return super.list();
    }
}




