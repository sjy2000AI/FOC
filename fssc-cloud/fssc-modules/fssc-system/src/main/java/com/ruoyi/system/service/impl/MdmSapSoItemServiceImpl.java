package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapSoItem;
import com.ruoyi.system.mapper.MdmSapSoItemMapper;
import com.ruoyi.system.service.IMdmSapSoItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_so_item(销售订单行项目ZSGSD011)】的数据库操作Service实现
* @createDate 2024-03-07 11:28:00
*/
@Service
public class MdmSapSoItemServiceImpl extends ServiceImpl<MdmSapSoItemMapper, MdmSapSoItem>
    implements IMdmSapSoItemService {

    @Autowired
    MdmSapSoItemMapper mdmSapSoItemMapper;

    @Override
    public int saveOrUpdate(List<MdmSapSoItem> list) {
        return mdmSapSoItemMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapSoItem> getSapSoItem(MdmSapSoItem filter) {
        String vbeln = filter.getVbeln();
        String posnr = filter.getPosnr();
        return mdmSapSoItemMapper.selectList(
                new LambdaQueryWrapper<MdmSapSoItem>()
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapSoItem::getVbeln, vbeln)
                        .eq(StringUtils.isNotEmpty(posnr), MdmSapSoItem::getPosnr, posnr)
        );

    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapSoItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapSoItem::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapSoItemMapper.delete(qw);
    }

    @Slave
    @Override
    public List<MdmSapSoItem> getSapSoItemByList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapSoItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapSoItem::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapSoItemMapper.selectList(qw);
    }

    @Slave
    @Override
    public List<MdmSapSoItem> selectByVbeln(String vbeln) {
        if (StringUtils.isEmpty(vbeln)) {
            throw new IllegalArgumentException("订单号不能为空");
        }

        LambdaQueryWrapper<MdmSapSoItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapSoItem::getVbeln, vbeln);
        return mdmSapSoItemMapper.selectList(wrapper);
    }
}




