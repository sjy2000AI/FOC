package com.ruoyi.system.mapper;

import com.ruoyi.system.api.domain.AcrcRecordDelvo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_record_delvo(提单行项目对账记录)】的数据库操作Mapper
* @createDate 2024-05-07 15:45:15
* @Entity com.ruoyi.system.api.domain.AcrcRecordDelvo
*/
public interface AcrcRecordDelvoMapper extends BaseMapper<AcrcRecordDelvo> {

    void deleteRecords(@Param("list")List<AcrcRecordDelvo> list);

}




