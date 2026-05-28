package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt;
import com.ruoyi.system.mapper.MdmSapDelvoHeadTxtMapper;
import com.ruoyi.system.service.IMdmSapDelvoHeadTxtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_delvo_head_txt(提单抬头文本ZSGSD002)】的数据库操作Service实现
* @createDate 2024-01-31 17:35:19
*/
@Service
public class MdmSapDelvoHeadTxtServiceImpl extends ServiceImpl<MdmSapDelvoHeadTxtMapper, MdmSapDelvoHeadTxt>
    implements IMdmSapDelvoHeadTxtService {

    @Autowired
    MdmSapDelvoHeadTxtMapper sapDelvoHeadTxtMapper;

    @Override
    public int saveOrUpdate(List<MdmSapDelvoHeadTxt> list) {
        return sapDelvoHeadTxtMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapDelvoHeadTxt> getSapDelvoHeadTxt(MdmSapDelvoHeadTxt filter) {
        //提单号
        String vbeln = filter.getVbeln();
        return  sapDelvoHeadTxtMapper.selectList(
                new LambdaQueryWrapper<MdmSapDelvoHeadTxt>()
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapDelvoHeadTxt::getVbeln, vbeln)
        );
    }

    @Slave
    @Override
    public List<MdmSapDelvoHeadTxt> getSapDelvoHeadTxtByVbelnList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoHeadTxt> qw = new LambdaQueryWrapper<>();
        qw.in(MdmSapDelvoHeadTxt::getTdid, Arrays.asList("YBZH", "Z010", "YDZH"));
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoHeadTxt::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoHeadTxtMapper.selectList(qw);
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoHeadTxt> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoHeadTxt::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoHeadTxtMapper.delete(qw);
    }

    @Override
    public int updateDelFlag(int delFlag, List<MdmSapDelvoHead> list) {
        return sapDelvoHeadTxtMapper.updateDelFlag(delFlag, list);
    }
}




