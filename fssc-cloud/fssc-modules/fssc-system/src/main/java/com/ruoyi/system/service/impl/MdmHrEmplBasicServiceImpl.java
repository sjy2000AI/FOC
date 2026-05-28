package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.domain.MdmHrEmplBasic;
import com.ruoyi.system.mapper.MdmHrEmplBasicMapper;
import com.ruoyi.system.service.IMdmHrEmplBasicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_basic(IDOC推送的SAP员工的个人信息)】的数据库操作Service实现
 * @createDate 2024-03-09 11:29:13
 */
@Service
public class MdmHrEmplBasicServiceImpl extends ServiceImpl<MdmHrEmplBasicMapper, MdmHrEmplBasic>
        implements IMdmHrEmplBasicService {

    private final MdmHrEmplBasicMapper mdmHrEmplBasicMapper;

    @Autowired
    public MdmHrEmplBasicServiceImpl(MdmHrEmplBasicMapper mdmHrEmplBasicMapper) {
        this.mdmHrEmplBasicMapper = mdmHrEmplBasicMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrEmplBasic> mdmHrEmplBasicList) {
        return mdmHrEmplBasicMapper.saveOrUpdate(mdmHrEmplBasicList);
    }

    @Override
    public boolean deleteByUserIds(List<String> userIds) {
        LambdaQueryWrapper<MdmHrEmplBasic> lwq = new LambdaQueryWrapper<>();
        List<List<String>> partitionList = ListUtil.partition(userIds, 500);
        partitionList.forEach(subList -> lwq.or().in(MdmHrEmplBasic::getPernr, subList));
        return remove(lwq);
    }

    @Slave
    @Override
    public List<MdmHrEmplBasic> getBySomeday(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrEmplBasic>()
                        .select(MdmHrEmplBasic::getPernr)
                        .eq(MdmHrEmplBasic::getBegda, simpleDate)
                        .or()
                        .ge(MdmHrEmplBasic::getUpdateTime, someday) //或者updateTime>=someday

        );
    }

    @Slave
    @Override
    public List<MdmHrEmplBasic> getValidUserByHrUserId(List<String> hrUserIds, Date someday) {
        LambdaQueryWrapper<MdmHrEmplBasic> lqw =
                new LambdaQueryWrapper<MdmHrEmplBasic>()
                        .le(MdmHrEmplBasic::getBegda, someday)
                        .ge(MdmHrEmplBasic::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(hrUserIds),
                                o -> ListUtil.partition(hrUserIds, 500).forEach(subList -> o.or().in(MdmHrEmplBasic::getPernr, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Slave
    @Override
    public List<MdmHrEmplBasic> getSerialByUserIds(List<String> userIds, String serial) {
        return list(
                new LambdaQueryWrapper<MdmHrEmplBasic>()
                        .ge(MdmHrEmplBasic::getSerial, serial)
                        .in(MdmHrEmplBasic::getPernr, userIds)
        );
    }

}




