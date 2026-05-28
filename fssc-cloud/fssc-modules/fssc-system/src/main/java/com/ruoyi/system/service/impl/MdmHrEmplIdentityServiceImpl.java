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
import com.ruoyi.system.domain.MdmHrEmplIdentity;
import com.ruoyi.system.mapper.MdmHrEmplIdentityMapper;
import com.ruoyi.system.service.IMdmHrEmplIdentityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_identity(IDOC推送的SAP员工的身份证件信息)】的数据库操作Service实现
 * @createDate 2024-03-09 13:53:13
 */
@Service
public class MdmHrEmplIdentityServiceImpl extends ServiceImpl<MdmHrEmplIdentityMapper, MdmHrEmplIdentity>
        implements IMdmHrEmplIdentityService {

    private final MdmHrEmplIdentityMapper mdmHrEmplIdentityMapper;

    @Autowired
    public MdmHrEmplIdentityServiceImpl(MdmHrEmplIdentityMapper mdmHrEmplIdentityMapper) {
        this.mdmHrEmplIdentityMapper = mdmHrEmplIdentityMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrEmplIdentity> mdmHrEmplIdentityList) {
        return mdmHrEmplIdentityMapper.saveOrUpdate(mdmHrEmplIdentityList);
    }

    @Slave
    @Override
    public List<MdmHrEmplIdentity> getBySomeday(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrEmplIdentity>()
                        .select(MdmHrEmplIdentity::getPernr)
                        .eq(MdmHrEmplIdentity::getBegda, simpleDate)
                        .or()
                        .ge(MdmHrEmplIdentity::getUpdateTime, someday) //或者updateTime>=someday

        );
    }

    @Slave
    @Override
    public List<MdmHrEmplIdentity> getValidUserByHrUserId(List<String> hrUserIds, Date someday) {
        LambdaQueryWrapper<MdmHrEmplIdentity> lqw =
                new LambdaQueryWrapper<MdmHrEmplIdentity>()
                        .le(MdmHrEmplIdentity::getBegda, someday)
                        .ge(MdmHrEmplIdentity::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(hrUserIds),
                                o -> ListUtil.partition(hrUserIds, 500).forEach(subList -> o.or().in(MdmHrEmplIdentity::getPernr, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Override
    public boolean deleteByUserIds(List<String> userIds) {
        LambdaQueryWrapper<MdmHrEmplIdentity> lwq = new LambdaQueryWrapper<>();
        List<List<String>> partitionList = ListUtil.partition(userIds, 500);
        partitionList.forEach(subList -> lwq.or().in(MdmHrEmplIdentity::getPernr, subList));
        return remove(lwq);
    }

    @Slave
    @Override
    public List<MdmHrEmplIdentity> getSerialByUserIds(List<String> userIds, String serial) {
        return list(
                new LambdaQueryWrapper<MdmHrEmplIdentity>()
                        .ge(MdmHrEmplIdentity::getSerial, serial)
                        .in(MdmHrEmplIdentity::getPernr, userIds)
        );
    }
}




