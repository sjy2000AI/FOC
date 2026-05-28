package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrOrgAttr;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_org_attr(IDOC推送的SAP组织属性)】的数据库操作Mapper
* @createDate 2024-03-09 16:31:47
* @Entity com.ruoyi.system.domain.MdmHrOrgAttr
*/
public interface MdmHrOrgAttrMapper extends BaseMapper<MdmHrOrgAttr> {

    int saveOrUpdate(List<MdmHrOrgAttr> mdmHrOrgAttrList);
}




