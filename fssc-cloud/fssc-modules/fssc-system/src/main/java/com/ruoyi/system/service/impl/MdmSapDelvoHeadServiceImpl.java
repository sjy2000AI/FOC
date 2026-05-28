package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.mapper.MdmSapDelvoHeadMapper;
import com.ruoyi.system.service.IMdmSapDelvoHeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_head(提单抬头ZSGSD001)】的数据库操作Service实现
 * @createDate 2024-01-31 17:35:19
 */
@Service
public class MdmSapDelvoHeadServiceImpl extends ServiceImpl<MdmSapDelvoHeadMapper, MdmSapDelvoHead>
        implements IMdmSapDelvoHeadService {

    @Autowired
    MdmSapDelvoHeadMapper sapDelvoHeadMapper;

    @Override
    public int saveOrUpdate(List<MdmSapDelvoHead> list) {
        return sapDelvoHeadMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapDelvoHead> getSapDelvoHead(MdmSapDelvoHead filter) {
        //销售组织
        String vkorg = filter.getVkorg();
        //提单号
        String vbeln = filter.getVbeln();
        //PGI日期
        Date pgiDate = filter.getWadatIst();
        //是否pgi，WBSTK=代表已pgi完成
        String wbstk = filter.getWbstk();
        //删除标记
        Integer deleFlag = filter.getDelflg();
        return sapDelvoHeadMapper.selectList(
                new LambdaQueryWrapper<MdmSapDelvoHead>()
                        .eq(StringUtils.isNotEmpty(vkorg), MdmSapDelvoHead::getVkorg, vkorg)
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapDelvoHead::getVbeln, vbeln)
                        .eq(StringUtils.isNotEmpty(wbstk), MdmSapDelvoHead::getWbstk, wbstk)
                        .eq(ObjectUtil.isNotNull(deleFlag), MdmSapDelvoHead::getDelflg, deleFlag)
                        // 是否参与对账标记：0-不参与，1-参与
                        .eq(MdmSapDelvoHead::getAccountFlag, 1)
                        .le(ObjectUtil.isNotNull(pgiDate), MdmSapDelvoHead::getWadatIst, pgiDate)
        );
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoHead> qw = new LambdaQueryWrapper<MdmSapDelvoHead>()
                .and(o -> partitionList.forEach(sublist -> o.or().in(MdmSapDelvoHead::getVbeln, sublist)));
        // 查询结果
        return sapDelvoHeadMapper.delete(qw);
    }

    @Slave
    @Override
    public List<MdmSapDelvoHead> getSapDelvoPgiStatus(List<String> vbelnList) {
        // 处理重复值和超过1000个提单号
        List<List<String>> partitionList = ListUtil.partition(vbelnList.stream().distinct().toList(), 1000);
        LambdaQueryWrapper<MdmSapDelvoHead> qw = new LambdaQueryWrapper<MdmSapDelvoHead>()
                .select(MdmSapDelvoHead::getVbeln, MdmSapDelvoHead::getWbstk, MdmSapDelvoHead::getGbstk)
                .and(o -> partitionList.forEach(sublist -> o.or().in(MdmSapDelvoHead::getVbeln, sublist)));
        return sapDelvoHeadMapper.selectList(qw);
    }

    @Override
    public int updateDelFlag(int delFlag, List<MdmSapDelvoHead> list) {
        return sapDelvoHeadMapper.updateDelFlag(delFlag, list);
    }

    @Override
    public List<MdmSapDelvoItem> queryAcctDelvo(AcctFilterVO filter) {
        return sapDelvoHeadMapper.queryAcctDelvo(filter);
    }

    @Slave
    @Override
    public List<MdmSapDelvoHead> getSapDelvoHeadByVbelnList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoHead> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoHead::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoHeadMapper.selectList(qw);
    }

    @Slave
    @Override
    public List<MdmSapDelvoHead> selectPageList(String vbeln) {
        LambdaQueryWrapper<MdmSapDelvoHead> qw = new LambdaQueryWrapper<>();
        qw.eq(isNotBlank(vbeln), MdmSapDelvoHead::getVbeln, vbeln); // 仅保留提单号条件
        return baseMapper.selectList(qw);
    }
}




