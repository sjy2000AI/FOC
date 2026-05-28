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
import com.ruoyi.system.domain.MdmHrEmplComm;
import com.ruoyi.system.mapper.MdmHrEmplCommMapper;
import com.ruoyi.system.service.IMdmHrEmplCommService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_comm(IDOC推送的SAP员工的通讯信息)】的数据库操作Service实现
 * @createDate 2024-03-09 11:29:13
 */
@Service
public class MdmHrEmplCommServiceImpl extends ServiceImpl<MdmHrEmplCommMapper, MdmHrEmplComm>
        implements IMdmHrEmplCommService {

    private MdmHrEmplCommMapper mdmHrEmplCommMapper;

    @Override
    public int saveOrUpdate(List<MdmHrEmplComm> mdmHrEmplCommList) {
        return mdmHrEmplCommMapper.saveOrUpdate(mdmHrEmplCommList);
    }

    @Slave
    @Override
    public List<MdmHrEmplComm> getBySomeday(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrEmplComm>()
                        .select(MdmHrEmplComm::getPernr)
                        .eq(MdmHrEmplComm::getBegda, simpleDate)
                        .or()
                        .ge(MdmHrEmplComm::getUpdateTime, someday) //或者updateTime>=someday

        );
    }

    @Slave
    @Override
    public List<MdmHrEmplComm> getValidUserByHrUserId(List<String> hrUserIds, Date someday) {
        LambdaQueryWrapper<MdmHrEmplComm> lqw =
                new LambdaQueryWrapper<MdmHrEmplComm>()
                        .le(MdmHrEmplComm::getBegda, someday)
                        .ge(MdmHrEmplComm::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(hrUserIds),
                                o -> ListUtil.partition(hrUserIds, 500).forEach(subList -> o.or().in(MdmHrEmplComm::getPernr, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Override
    public boolean deleteByUserIds(List<String> userIds) {
        LambdaQueryWrapper<MdmHrEmplComm> lwq = new LambdaQueryWrapper<>();
        List<List<String>> partitionList = ListUtil.partition(userIds, 500);
        partitionList.forEach(subList -> lwq.or().in(MdmHrEmplComm::getPernr, subList));
        return remove(lwq);
    }

    @Slave
    @Override
    public List<MdmHrEmplComm> getSerialByUserIds(List<String> userIds, String serial) {
        return list(
                new LambdaQueryWrapper<MdmHrEmplComm>()
                        .ge(MdmHrEmplComm::getSerial, serial)
                        .in(MdmHrEmplComm::getPernr, userIds)
        );
    }
}




