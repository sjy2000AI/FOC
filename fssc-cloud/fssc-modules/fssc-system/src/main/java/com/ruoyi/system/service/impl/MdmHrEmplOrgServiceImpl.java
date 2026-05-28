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
import com.ruoyi.system.domain.MdmHrEmplOrg;
import com.ruoyi.system.mapper.MdmHrEmplOrgMapper;
import com.ruoyi.system.service.IMdmHrEmplOrgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_org(IDOC推送的SAP员工的组织信息)】的数据库操作Service实现
 * @createDate 2024-03-09 11:29:13
 */
@Service
public class MdmHrEmplOrgServiceImpl extends ServiceImpl<MdmHrEmplOrgMapper, MdmHrEmplOrg>
        implements IMdmHrEmplOrgService {

    private final MdmHrEmplOrgMapper mdmHrEmplOrgMapper;

    @Autowired
    public MdmHrEmplOrgServiceImpl(MdmHrEmplOrgMapper mdmHrEmplOrgMapper) {
        this.mdmHrEmplOrgMapper = mdmHrEmplOrgMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrEmplOrg> mdmHrEmplOrgList) {
        return mdmHrEmplOrgMapper.saveOrUpdate(mdmHrEmplOrgList);
    }

    @Slave
    @Override
    public List<MdmHrEmplOrg> getBySomeday(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrEmplOrg>()
                        .select(MdmHrEmplOrg::getPernr)
                        .eq(MdmHrEmplOrg::getBegda, simpleDate)
                        .or()
                        .ge(MdmHrEmplOrg::getUpdateTime, someday) //或者updateTime>=someday

        );
    }

    @Slave
    @Override
    public List<MdmHrEmplOrg> getValidUserByHrUserId(List<String> hrUserIds, Date someday) {
        LambdaQueryWrapper<MdmHrEmplOrg> lqw =
                new LambdaQueryWrapper<MdmHrEmplOrg>()
                        .le(MdmHrEmplOrg::getBegda, someday)
                        .ge(MdmHrEmplOrg::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(hrUserIds),
                                o -> ListUtil.partition(hrUserIds, 500).forEach(subList -> o.or().in(MdmHrEmplOrg::getPernr, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Override
    public boolean deleteByUserIds(List<String> userIds) {
        LambdaQueryWrapper<MdmHrEmplOrg> lqw = new LambdaQueryWrapper<>();
        List<List<String>> partitionList = ListUtil.partition(userIds, 500);
        partitionList.forEach(subList -> lqw.or().in(MdmHrEmplOrg::getPernr, subList));
        return remove(lqw);
    }

    @Slave
    @Override
    public List<MdmHrEmplOrg> getSerialByUserIds(List<String> userIds, String serial) {
        return list(
                new LambdaQueryWrapper<MdmHrEmplOrg>()
                        .ge(MdmHrEmplOrg::getSerial, serial)
                        .in(MdmHrEmplOrg::getPernr, userIds)
        );
    }
}




