package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrEmplBasic;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_empl_basic(IDOC推送的SAP员工的个人信息)】的数据库操作Mapper
* @createDate 2024-03-09 11:29:13
* @Entity com.ruoyi.system.domain.MdmHrEmplBasic
*/
public interface MdmHrEmplBasicMapper extends BaseMapper<MdmHrEmplBasic> {

    int saveOrUpdate(List<MdmHrEmplBasic> mdmHrEmplBasicList);
}




