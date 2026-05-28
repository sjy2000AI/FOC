package cn.wilmar.work.service;

import cn.wilmar.work.domain.vo.TaskTotalVo;

import java.util.LinkedHashMap;
import java.util.List;

public interface TaskTotalService {
    List<LinkedHashMap<String,Object>> getTotal(TaskTotalVo taskTotalVo);
}
