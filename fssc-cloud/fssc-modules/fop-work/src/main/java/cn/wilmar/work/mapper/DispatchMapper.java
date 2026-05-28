package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.vo.DispatchVo;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;
import java.util.List;

public interface DispatchMapper {
    List<LinkedHashMap<String, Object>> getDispatch(@Param("dispatchVo")DispatchVo  dispatchVo,@Param("fopSystemSchema") String fopSystemSchema);
}
