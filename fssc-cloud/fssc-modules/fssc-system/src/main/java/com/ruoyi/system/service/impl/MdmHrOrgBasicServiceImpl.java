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
import com.ruoyi.system.domain.MdmHrOrgBasic;
import com.ruoyi.system.mapper.MdmHrOrgBasicMapper;
import com.ruoyi.system.service.IMdmHrOrgBasicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_org_basic(IDOC推送的SAP组织基本信息)】的数据库操作Service实现
 * @createDate 2024-03-09 16:31:47
 */
@Service
public class MdmHrOrgBasicServiceImpl extends ServiceImpl<MdmHrOrgBasicMapper, MdmHrOrgBasic>
        implements IMdmHrOrgBasicService {

    private final MdmHrOrgBasicMapper mdmHrOrgBasicMapper;

    @Autowired
    public MdmHrOrgBasicServiceImpl(MdmHrOrgBasicMapper mdmHrOrgBasicMapper) {
        this.mdmHrOrgBasicMapper = mdmHrOrgBasicMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrOrgBasic> mdmHrOrgBasicList) {
        return mdmHrOrgBasicMapper.saveOrUpdate(mdmHrOrgBasicList);
    }

    @Override
    @Slave
    public List<MdmHrOrgBasic> getUpdatedData(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrOrgBasic>()
                        .select(MdmHrOrgBasic::getObjid)
                        .eq(MdmHrOrgBasic::getOtype, SapConstant.SAP_MDM_ORG_TYPE)//查询otype=O 表示组织信息
                        .and(wq -> wq.eq(MdmHrOrgBasic::getBegda, simpleDate)//查询今天开始生效的数据
                                .or()
                                .ge(MdmHrOrgBasic::getUpdateTime, someday))//或者updateTime>=someday

        );
    }

    @Slave
    @Override
    public List<MdmHrOrgBasic> getValidOrgByOrgIds(List<String> orgIds, Date someday) {
        LambdaQueryWrapper<MdmHrOrgBasic> lqw =
                new LambdaQueryWrapper<MdmHrOrgBasic>()
                        .le(MdmHrOrgBasic::getBegda, someday)
                        .ge(MdmHrOrgBasic::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(orgIds),
                                o -> ListUtil.partition(orgIds, 500).forEach(subList -> o.or().in(MdmHrOrgBasic::getObjid, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Slave
    @Override
    public List<MdmHrOrgBasic> getSerial(List<MdmHrOrgBasic> originBasicList, String serial) {
        LambdaQueryWrapper<MdmHrOrgBasic> lqw =
                new LambdaQueryWrapper<MdmHrOrgBasic>()
                        .ge(MdmHrOrgBasic::getSerial, serial);
        originBasicList.forEach(orgBasic -> lqw.and(
                o -> o.or().eq(MdmHrOrgBasic::getObjid, orgBasic.getObjid())
                        .eq(MdmHrOrgBasic::getOtype, orgBasic.getOtype())
                        .eq(MdmHrOrgBasic::getBegda, orgBasic.getBegda())
                        .eq(MdmHrOrgBasic::getEndda, orgBasic.getEndda())
        ));
        return list(lqw);
    }
}




