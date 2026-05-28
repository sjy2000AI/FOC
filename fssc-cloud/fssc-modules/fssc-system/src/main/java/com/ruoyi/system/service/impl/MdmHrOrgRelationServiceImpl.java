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
import com.ruoyi.system.domain.MdmHrOrgRelation;
import com.ruoyi.system.mapper.MdmHrOrgRelationMapper;
import com.ruoyi.system.service.IMdmHrOrgRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_org_relation(IDOC推送的SAP组织关联关系)】的数据库操作Service实现
 * @createDate 2024-03-09 16:31:47
 */
@Service
public class MdmHrOrgRelationServiceImpl extends ServiceImpl<MdmHrOrgRelationMapper, MdmHrOrgRelation>
        implements IMdmHrOrgRelationService {

    private final MdmHrOrgRelationMapper mdmHrOrgRelationMapper;

    @Autowired
    public MdmHrOrgRelationServiceImpl(MdmHrOrgRelationMapper mdmHrOrgRelationMapper) {
        this.mdmHrOrgRelationMapper = mdmHrOrgRelationMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrOrgRelation> mdmHrOrgRelationList) {
        return mdmHrOrgRelationMapper.saveOrUpdate(mdmHrOrgRelationList);
    }

    @Slave
    @Override
    public List<MdmHrOrgRelation> getUpdatedData(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrOrgRelation>()
                        .select(MdmHrOrgRelation::getObjid)
                        .eq(MdmHrOrgRelation::getOtype, SapConstant.SAP_MDM_ORG_TYPE)//查询otype=O 表示组织信息
                        .and(wq ->
                                wq.eq(MdmHrOrgRelation::getBegda, simpleDate)//begda = someday
                                        .or()
                                        .ge(MdmHrOrgRelation::getUpdateTime, someday) //或者updateTime>=someday
                        )
        );
    }

    @Slave
    @Override
    public List<MdmHrOrgRelation> getValidOrgByOrgIds(List<String> orgIds, Date someday) {
        LambdaQueryWrapper<MdmHrOrgRelation> lqw =
                new LambdaQueryWrapper<MdmHrOrgRelation>()
                        .le(MdmHrOrgRelation::getBegda, someday)
                        .ge(MdmHrOrgRelation::getEndda, someday)
                        .eq(MdmHrOrgRelation::getOtype, SapConstant.SAP_MDM_ORG_TYPE)
                        //组织标识
                        .eq(MdmHrOrgRelation::getRelat, SapConstant.SAP_ORG_RELATION_FLAG)
                        //上级组织
                        .eq(MdmHrOrgRelation::getRsign, SapConstant.SAP_ORG_PARENT_FLAG)
                        .and(
                                CollUtil.isNotEmpty(orgIds),
                                o -> ListUtil.partition(orgIds, 500).forEach(subList -> o.or().in(MdmHrOrgRelation::getObjid, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Slave
    @Override
    public List<MdmHrOrgRelation> getValidOrgLeaderByOrgIds(List<String> orgIds, Date someday) {
        LambdaQueryWrapper<MdmHrOrgRelation> lqw =
                new LambdaQueryWrapper<MdmHrOrgRelation>()
                        .le(MdmHrOrgRelation::getBegda, someday)
                        .ge(MdmHrOrgRelation::getEndda, someday)
                        .eq(MdmHrOrgRelation::getOtype, SapConstant.SAP_MDM_RANK_TYPE)
                        //组织负责人标识
                        .eq(MdmHrOrgRelation::getRelat, SapConstant.SAP_ORG_DIRECTOR_FLAG)
                        .and(
                                CollUtil.isNotEmpty(orgIds),
                                o -> ListUtil.partition(orgIds, 500).forEach(subList -> o.or().in(MdmHrOrgRelation::getObjid, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Slave
    @Override
    public List<MdmHrOrgRelation> getSerial(List<MdmHrOrgRelation> orgRelationList, String serial) {
        LambdaQueryWrapper<MdmHrOrgRelation> lqw =
                new LambdaQueryWrapper<MdmHrOrgRelation>()
                        .ge(MdmHrOrgRelation::getSerial, serial);
        orgRelationList.forEach(org -> lqw.and(
                o -> o.or().eq(MdmHrOrgRelation::getObjid, org.getObjid())
                        .eq(MdmHrOrgRelation::getOtype, org.getOtype())
                        .eq(MdmHrOrgRelation::getBegda, org.getBegda())
                        .eq(MdmHrOrgRelation::getEndda, org.getEndda())
        ));
        return list(lqw);
    }
}




