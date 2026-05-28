package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.vo.TaskTotalVo;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;
import java.util.List;


public interface TaskTotalMapper {
    List<LinkedHashMap<String, Object>> getTotal(@Param("taskTotalVo")TaskTotalVo taskTotalVo,@Param("fopSystemSchema") String fopSystemSchema);
}
