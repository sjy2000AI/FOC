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
import com.ruoyi.system.domain.MdmHrEmplRank;
import com.ruoyi.system.mapper.MdmHrEmplRankMapper;
import com.ruoyi.system.service.IMdmHrEmplRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_rank(IDOC推送的SAP员工的职级信息)】的数据库操作Service实现
 * @createDate 2024-03-09 11:29:13
 */
@Service
public class MdmHrEmplRankServiceImpl extends ServiceImpl<MdmHrEmplRankMapper, MdmHrEmplRank>
        implements IMdmHrEmplRankService {

    private final MdmHrEmplRankMapper mdmHrEmplRankMapper;

    @Autowired
    public MdmHrEmplRankServiceImpl(MdmHrEmplRankMapper mdmHrEmplRankMapper) {
        this.mdmHrEmplRankMapper = mdmHrEmplRankMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrEmplRank> mdmHrEmplRankList) {
        return mdmHrEmplRankMapper.saveOrUpdate(mdmHrEmplRankList);
    }

    @Slave
    @Override
    public List<MdmHrEmplRank> getBySomeday(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrEmplRank>()
                        .select(MdmHrEmplRank::getPernr)
                        .eq(MdmHrEmplRank::getBegda, simpleDate)
                        .or()
                        .ge(MdmHrEmplRank::getUpdateTime, someday) //或者updateTime>=someday

        );
    }

    @Slave
    @Override
    public List<MdmHrEmplRank> getValidUserByHrUserId(List<String> hrUserIds, Date someday) {
        LambdaQueryWrapper<MdmHrEmplRank> lqw =
                new LambdaQueryWrapper<MdmHrEmplRank>()
                        .le(MdmHrEmplRank::getBegda, someday)
                        .ge(MdmHrEmplRank::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(hrUserIds),
                                o -> ListUtil.partition(hrUserIds, 500).forEach(subList -> o.or().in(MdmHrEmplRank::getPernr, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Override
    public boolean deleteByUserIds(List<String> userIds) {
        LambdaQueryWrapper<MdmHrEmplRank> lqw = new LambdaQueryWrapper<>();
        List<List<String>> partitionList = ListUtil.partition(userIds, 500);
        partitionList.forEach(subList -> lqw.or().in(MdmHrEmplRank::getPernr, subList));
        return remove(lqw);
    }

    @Slave
    @Override
    public List<MdmHrEmplRank> getSerialByUserIds(List<String> userIds, String serial) {
        return list(
                new LambdaQueryWrapper<MdmHrEmplRank>()
                        .ge(MdmHrEmplRank::getSerial, serial)
                        .in(MdmHrEmplRank::getPernr, userIds)
        );
    }
}




