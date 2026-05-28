package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MdmHrEmplRank;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_hr_empl_rank(IDOC推送的SAP员工的职级信息)】的数据库操作Mapper
* @createDate 2024-03-09 11:29:13
* @Entity com.ruoyi.system.domain.MdmHrEmplRank
*/
public interface MdmHrEmplRankMapper extends BaseMapper<MdmHrEmplRank> {

    int saveOrUpdate(List<MdmHrEmplRank> mdmHrEmplRankList);
}




