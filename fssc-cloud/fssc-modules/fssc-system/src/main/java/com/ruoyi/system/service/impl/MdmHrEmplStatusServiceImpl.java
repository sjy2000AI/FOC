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
import com.ruoyi.system.domain.MdmHrEmplStatus;
import com.ruoyi.system.mapper.MdmHrEmplStatusMapper;
import com.ruoyi.system.service.IMdmHrEmplStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_status(IDOC推送的SAP员工入离调转信息)】的数据库操作Service实现
 * @createDate 2024-03-09 11:29:13
 */
@Service
public class MdmHrEmplStatusServiceImpl extends ServiceImpl<MdmHrEmplStatusMapper, MdmHrEmplStatus>
        implements IMdmHrEmplStatusService {

    private final MdmHrEmplStatusMapper mdmHrEmplStatusMapper;

    @Autowired
    public MdmHrEmplStatusServiceImpl(MdmHrEmplStatusMapper mdmHrEmplStatusMapper) {
        this.mdmHrEmplStatusMapper = mdmHrEmplStatusMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrEmplStatus> mdmHrEmplStatusList) {
        return mdmHrEmplStatusMapper.saveOrUpdate(mdmHrEmplStatusList);
    }

    @Slave
    @Override
    public List<MdmHrEmplStatus> getBySomeday(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrEmplStatus>()
                        .select(MdmHrEmplStatus::getPernr)
                        .eq(MdmHrEmplStatus::getBegda, simpleDate)
                        .or()
                        .ge(MdmHrEmplStatus::getUpdateTime, someday) //或者updateTime>=someday

        );
    }

    @Slave
    @Override
    public List<MdmHrEmplStatus> getValidUserByHrUserId(List<String> hrUserIds, Date someday) {
        LambdaQueryWrapper<MdmHrEmplStatus> lqw =
                new LambdaQueryWrapper<MdmHrEmplStatus>()
                        .le(MdmHrEmplStatus::getBegda, someday)
                        .ge(MdmHrEmplStatus::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(hrUserIds),
                                o -> ListUtil.partition(hrUserIds, 500).forEach(subList -> o.or().in(MdmHrEmplStatus::getPernr, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Override
    public boolean deleteByUserIds(List<String> userIds) {
        LambdaQueryWrapper<MdmHrEmplStatus> lwq = new LambdaQueryWrapper<>();
        List<List<String>> partitionList = ListUtil.partition(userIds, 500);
        partitionList.forEach(subList -> lwq.or().in(MdmHrEmplStatus::getPernr, subList));
        return remove(lwq);
    }

    @Slave
    @Override
    public List<MdmHrEmplStatus> getSerialByUserIds(List<String> userIds, String serial) {
        return list(
                new LambdaQueryWrapper<MdmHrEmplStatus>()
                        .ge(MdmHrEmplStatus::getSerial, serial)
                        .in(MdmHrEmplStatus::getPernr, userIds)
        );
    }
}




