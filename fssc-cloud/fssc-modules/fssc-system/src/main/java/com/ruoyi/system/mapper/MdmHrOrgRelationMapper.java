package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrOrgRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_org_relation(IDOC推送的SAP组织关联关系)】的数据库操作Mapper
* @createDate 2024-03-09 16:31:47
* @Entity com.ruoyi.system.domain.MdmHrOrgRelation
*/
public interface MdmHrOrgRelationMapper extends BaseMapper<MdmHrOrgRelation> {

    int saveOrUpdate(List<MdmHrOrgRelation> mdmHrOrgRelationList);
}




