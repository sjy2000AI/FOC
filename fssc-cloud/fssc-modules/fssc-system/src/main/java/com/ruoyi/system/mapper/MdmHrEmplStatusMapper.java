package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrEmplStatus;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_empl_status(IDOC推送的SAP员工入离调转信息)】的数据库操作Mapper
* @createDate 2024-03-09 11:29:13
* @Entity com.ruoyi.system.domain.MdmHrEmplStatus
*/
public interface MdmHrEmplStatusMapper extends BaseMapper<MdmHrEmplStatus> {

    int saveOrUpdate(List<MdmHrEmplStatus> mdmHrEmplStatusList);
}




