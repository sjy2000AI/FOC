package cn.wilmar.work.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;
import java.util.List;

public interface TaskDetailMapper {
    List<LinkedHashMap<String,Object>> getTask(@Param("dept") String dept, @Param("userCode") String userCode);
}
