package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;
import com.ruoyi.system.mapper.MdmSapMaterialUnitMapper;
import com.ruoyi.system.service.IMdmSapMaterialUnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_material_unit(物料计量单位ZSGMM018)】的数据库操作Service实现
* @createDate 2024-03-19 21:28:42
*/
@Service
public class MdmSapMaterialUnitServiceImpl extends ServiceImpl<MdmSapMaterialUnitMapper, MdmSapMaterialUnit>
    implements IMdmSapMaterialUnitService {

    @Autowired
    MdmSapMaterialUnitMapper mdmSapmaterialUnitMapper;

    @Override
    @Slave
    public List<MdmSapMaterialUnit> getMdmSapMaterialUnit(MdmSapMaterialUnit filter) {
        //物料号
        String matnr = filter.getMatnr();
        //计量单位
        String meinh = filter.getMeinh();
        return mdmSapmaterialUnitMapper.selectList(
                new LambdaQueryWrapper<MdmSapMaterialUnit>()
                        .eq(StringUtils.isNotEmpty(matnr), MdmSapMaterialUnit::getMatnr, matnr)
                        .eq(StringUtils.isNotEmpty(meinh), MdmSapMaterialUnit::getMeinh, meinh)
        );
    }

    @Override
    @Slave
    public List<MdmSapMaterialUnit> getMdmSapMaterialUnitByList(List<String> matnrList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(matnrList, 1000);
        LambdaQueryWrapper<MdmSapMaterialUnit> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapMaterialUnit::getMatnr, sublist);
            }
        });
        // 查询结果
        return mdmSapmaterialUnitMapper.selectList(qw);
    }

    @Override
    public int saveOrUpdate(List<MdmSapMaterialUnit> list) {
        return mdmSapmaterialUnitMapper.saveOrUpdate(list);
    }

    @Override
    public int delete(List<String> matnrList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(matnrList, 1000);
        LambdaQueryWrapper<MdmSapMaterialUnit> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapMaterialUnit::getMatnr, sublist);
            }
        });
        // 查询结果
        return mdmSapmaterialUnitMapper.delete(qw);
    }

    @Slave
    @Override
    public List<MdmSapMaterialUnit> selectByMatnr(String matnr) {
        LambdaQueryWrapper<MdmSapMaterialUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapMaterialUnit::getMatnr, matnr);
        return baseMapper.selectList(wrapper);
    }
}




