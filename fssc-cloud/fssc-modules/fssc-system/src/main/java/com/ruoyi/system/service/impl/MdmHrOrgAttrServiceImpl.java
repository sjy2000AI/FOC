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
import com.ruoyi.system.domain.MdmHrOrgAttr;
import com.ruoyi.system.mapper.MdmHrOrgAttrMapper;
import com.ruoyi.system.service.IMdmHrOrgAttrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_org_attr(IDOC推送的SAP组织属性)】的数据库操作Service实现
 * @createDate 2024-03-09 16:31:47
 */
@Service
public class MdmHrOrgAttrServiceImpl extends ServiceImpl<MdmHrOrgAttrMapper, MdmHrOrgAttr>
        implements IMdmHrOrgAttrService {

    private final MdmHrOrgAttrMapper mdmHrOrgAttrMapper;

    @Autowired
    public MdmHrOrgAttrServiceImpl(MdmHrOrgAttrMapper mdmHrOrgAttrMapper) {
        this.mdmHrOrgAttrMapper = mdmHrOrgAttrMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmHrOrgAttr> mdmHrOrgAttrList) {
        return mdmHrOrgAttrMapper.saveOrUpdate(mdmHrOrgAttrList);
    }

    @Override
    @Slave
    public List<MdmHrOrgAttr> getUpdatedData(Date someday) {
        String simpleDateStr = DateUtil.format(someday, DatePattern.NORM_DATE_FORMAT);
        DateTime simpleDate = DateUtil.parseDate(simpleDateStr);
        return list(
                new LambdaQueryWrapper<MdmHrOrgAttr>()
                        .select(MdmHrOrgAttr::getObjid)
                        .eq(MdmHrOrgAttr::getOtype, SapConstant.SAP_MDM_ORG_TYPE)//查询otype=O 表示组织信息
                        .and(wq ->
                                wq.eq(MdmHrOrgAttr::getBegda, simpleDate)//begda = someday
                                        .or()
                                        .ge(MdmHrOrgAttr::getUpdateTime, someday) //或者updateTime>=someday
                        )
        );
    }

    @Slave
    @Override
    public List<MdmHrOrgAttr> getValidOrgByOrgIds(List<String> orgIds, Date someday) {
        LambdaQueryWrapper<MdmHrOrgAttr> lqw =
                new LambdaQueryWrapper<MdmHrOrgAttr>()
                        .le(MdmHrOrgAttr::getBegda, someday)
                        .ge(MdmHrOrgAttr::getEndda, someday)
                        .and(
                                CollUtil.isNotEmpty(orgIds),
                                o -> ListUtil.partition(orgIds, 500).forEach(subList -> o.or().in(MdmHrOrgAttr::getObjid, subList))
                        );
        //SQL语句处理不等于还要考虑NULL的情况，不如直接在程序中处理掉
        return list(lqw).stream()
                .filter(f -> ObjectUtil.notEqual(f.getOpera(), SapConstant.DELETE_D))
                .toList();
    }

    @Slave
    @Override
    public List<MdmHrOrgAttr> getSerial(List<MdmHrOrgAttr> originAttrList, String serial) {
        LambdaQueryWrapper<MdmHrOrgAttr> lqw =
                new LambdaQueryWrapper<MdmHrOrgAttr>()
                        .ge(MdmHrOrgAttr::getSerial, serial);
        originAttrList.forEach(org -> lqw.and(
                o -> o.or().eq(MdmHrOrgAttr::getObjid, org.getObjid())
                        .eq(MdmHrOrgAttr::getOtype, org.getOtype())
                        .eq(MdmHrOrgAttr::getBegda, org.getBegda())
                        .eq(MdmHrOrgAttr::getEndda, org.getEndda())
        ));
        return list(lqw);
    }
}




