package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrEmplOrg;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_empl_org(IDOC推送的SAP员工的组织信息)】的数据库操作Mapper
* @createDate 2024-03-09 11:29:13
* @Entity com.ruoyi.system.domain.MdmHrEmplOrg
*/
public interface MdmHrEmplOrgMapper extends BaseMapper<MdmHrEmplOrg> {

    int saveOrUpdate(List<MdmHrEmplOrg> mdmHrEmplOrgList);
}




