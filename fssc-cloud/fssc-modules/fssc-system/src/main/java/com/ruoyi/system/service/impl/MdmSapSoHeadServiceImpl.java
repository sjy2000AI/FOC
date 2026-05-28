package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapSoHead;
import com.ruoyi.system.mapper.MdmSapSoHeadMapper;
import com.ruoyi.system.service.IMdmSapSoHeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static feign.Util.isNotBlank;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_so_head(销售订单抬头ZSGSD010)】的数据库操作Service实现
* @createDate 2024-01-31 17:35:19
*/
@Service
public class MdmSapSoHeadServiceImpl extends ServiceImpl<MdmSapSoHeadMapper, MdmSapSoHead>
    implements IMdmSapSoHeadService {

    @Autowired
    MdmSapSoHeadMapper mdmSapSoHeadMapper;

    @Override
    public int saveOrUpdate(List<MdmSapSoHead> list) {
        return mdmSapSoHeadMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapSoHead> getSapSoHead(MdmSapSoHead filter) throws Exception {
        //销售组织
        String vkorg = filter.getVkorg();
        //凭证号
        String vbeln = filter.getVbeln();
        //售达方
        String kunnr = filter.getKunnr();
        //产品组
        String spart = filter.getSpart();
        return mdmSapSoHeadMapper.selectList(
                new LambdaQueryWrapper<MdmSapSoHead>()
                        .eq(StringUtils.isNotEmpty(vkorg), MdmSapSoHead::getVkorg, vkorg)
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapSoHead::getVbeln, vbeln)
                        .eq(StringUtils.isNotEmpty(kunnr), MdmSapSoHead::getKunnr, kunnr)
                        .eq(StringUtils.isNotEmpty(spart), MdmSapSoHead::getSpart, spart)
        );
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapSoHead> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapSoHead::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapSoHeadMapper.delete(qw);
    }

    @Slave
    @Override
    public List<MdmSapSoHead> getSapSoHeadByVbelnList(List<String> bolList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(bolList, 1000);
        LambdaQueryWrapper<MdmSapSoHead> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapSoHead::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapSoHeadMapper.selectList(qw);
    }

    @Slave
    @Override
    public List<MdmSapSoHead> selectPageList(String vbeln) {
        LambdaQueryWrapper<MdmSapSoHead> qw = new LambdaQueryWrapper<>();
        qw.eq(isNotBlank(vbeln), MdmSapSoHead::getVbeln, vbeln);
        return baseMapper.selectList(qw);
    }
}




