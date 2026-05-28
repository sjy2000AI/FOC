package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrEmplComm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_empl_comm(IDOC推送的SAP员工的通讯信息)】的数据库操作Mapper
* @createDate 2024-03-09 11:29:13
* @Entity com.ruoyi.system.domain.MdmHrEmplComm
*/
public interface MdmHrEmplCommMapper extends BaseMapper<MdmHrEmplComm> {

    int saveOrUpdate(List<MdmHrEmplComm> mdmHrEmplCommList);
}




