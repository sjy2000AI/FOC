package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.mapper.MdmSapDelvoItemMapper;
import com.ruoyi.system.service.IMdmSapDelvoItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_delvo_item(提单项目ZSGSD005)】的数据库操作Service实现
* @createDate 2024-01-31 17:35:19
*/
@Service
public class MdmSapDelvoItemServiceImpl extends ServiceImpl<MdmSapDelvoItemMapper, MdmSapDelvoItem>
    implements IMdmSapDelvoItemService {

    @Autowired
    MdmSapDelvoItemMapper sapDelvoItemMapper;


    @Override
    public int saveOrUpdate(List<MdmSapDelvoItem> list) {
        return sapDelvoItemMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapDelvoItem> getSapDelvoItem(MdmSapDelvoItem filter) {
        //提单号
        String vbeln = filter.getVbeln();
        return sapDelvoItemMapper.selectList(
                new LambdaQueryWrapper<MdmSapDelvoItem>()
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapDelvoItem::getVbeln, vbeln)
        );
    }

    @Slave
    @Override
    public List<MdmSapDelvoItem> getSapDelvoItemBySpartList(List<String> spartList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(spartList, 1000);
        LambdaQueryWrapper<MdmSapDelvoItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoItem::getSpart, sublist);
            }
        });
        // 查询结果
        return sapDelvoItemMapper.selectList(qw);
    }

    @Slave
    @Override
    public List<MdmSapDelvoItem> getSapDelvoItemByVbelnList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoItem::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoItemMapper.selectList(qw);
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoItem::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoItemMapper.delete(qw);
    }

    @Slave
    @Override
    public List<MdmSapDelvoItem> getZdfDelvoItem(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                // charg标识当前提单号是针对哪个提单做的zdf,指原提单号
                o.or().in(MdmSapDelvoItem::getCharg, sublist);
            }
        });
        // 查询结果
        return sapDelvoItemMapper.selectList(qw);
    }

    @Slave
    @Override
    public List<MdmSapDelvoItem> getDelvoItemForAcct(List<String> spartList) {
        int batchSize = 1000; // 每批的大小
        List<MdmSapDelvoItem> finalResult = new ArrayList<>();

        for (int i = 0; i < spartList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, spartList.size());
            List<String> batchList = spartList.subList(i, end);
            // 调用 MyBatis 方法进行查询，并将结果添加到 finalResult 中
            List<MdmSapDelvoItem> batchResult = sapDelvoItemMapper.selectSapDelvoItem(batchList);
            finalResult.addAll(batchResult);
        }

        return finalResult;
    }

    @Override
    public int updateDelFlag(int delFlag, List<MdmSapDelvoHead> list) {
        return sapDelvoItemMapper.updateDelFlag(delFlag, list);
    }

    @Slave
    @Override
    public List<MdmSapDelvoItem> selectByVbeln(String vbeln) {
        if (StringUtils.isEmpty(vbeln)) {
            throw new IllegalArgumentException("提单号不能为空");
        }

        LambdaQueryWrapper<MdmSapDelvoItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapDelvoItem::getVbeln, vbeln);
        return sapDelvoItemMapper.selectList(wrapper);
    }

}




