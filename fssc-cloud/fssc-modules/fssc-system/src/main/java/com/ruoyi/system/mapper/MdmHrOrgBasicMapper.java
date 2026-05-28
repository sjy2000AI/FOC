package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrOrgBasic;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_org_basic(IDOC推送的SAP组织基本信息)】的数据库操作Mapper
* @createDate 2024-03-09 16:31:47
* @Entity com.ruoyi.system.domain.MdmHrOrgBasic
*/
public interface MdmHrOrgBasicMapper extends BaseMapper<MdmHrOrgBasic> {

    int saveOrUpdate(List<MdmHrOrgBasic> mdmHrOrgBasicList);
}




