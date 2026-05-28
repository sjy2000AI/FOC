package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrEmplIdentity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_empl_identity(IDOC推送的SAP员工的身份证件信息)】的数据库操作Mapper
* @createDate 2024-03-09 13:53:13
* @Entity com.ruoyi.system.domain.MdmHrEmplIdentity
*/
public interface MdmHrEmplIdentityMapper extends BaseMapper<MdmHrEmplIdentity> {

    int saveOrUpdate(List<MdmHrEmplIdentity> mdmHrEmplIdentityList);
}




