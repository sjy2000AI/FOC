package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoPart;
import com.ruoyi.system.mapper.MdmSapDelvoPartMapper;
import com.ruoyi.system.service.IMdmSapDelvoPartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_delvo_part(提单交货单合作伙伴ZSGSD004)】的数据库操作Service实现
* @createDate 2024-01-31 17:35:19
*/
@Service
public class MdmSapDelvoPartServiceImpl extends ServiceImpl<MdmSapDelvoPartMapper, MdmSapDelvoPart>
    implements IMdmSapDelvoPartService {

    @Autowired
    MdmSapDelvoPartMapper sapDelvoPartMapper;

    @Override
    public int saveOrUpdate(List<MdmSapDelvoPart> list) {
        return sapDelvoPartMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapDelvoPart> getSapDelvoPart(MdmSapDelvoPart filter) {
        //提单号
        String vbeln = filter.getVbeln();
        //合作伙伴功能
        String parvw = filter.getParvw();
        //合作伙伴编号 合作伙伴功能PARVW=AG时，合作伙伴名称为售达方;合作伙伴功能PARVW=WE时，合作伙伴名称为送达方
        String parid = filter.getParid();
        return sapDelvoPartMapper.selectList(
                new LambdaQueryWrapper<MdmSapDelvoPart>()
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapDelvoPart::getVbeln, vbeln)
                        .eq(StringUtils.isNotEmpty(parvw), MdmSapDelvoPart::getParvw, parvw)
                        .eq(StringUtils.isNotEmpty(parid), MdmSapDelvoPart::getParid, parid)
        );
    }

    @Slave
    @Override
    public List<MdmSapDelvoPart> getSapDelvoPartByVbelnList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoPart> qw = new LambdaQueryWrapper<>();
        qw.in(MdmSapDelvoPart::getParvw, "AG", "WE", "ZW");
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoPart::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoPartMapper.selectList(qw);
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoPart> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoPart::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoPartMapper.delete(qw);
    }

    @Override
    public int updateDelFlag(int delFlag, List<MdmSapDelvoHead> list) {
        return sapDelvoPartMapper.updateDelFlag(delFlag, list);
    }
}




