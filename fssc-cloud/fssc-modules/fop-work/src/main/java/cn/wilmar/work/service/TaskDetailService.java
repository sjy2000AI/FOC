package cn.wilmar.work.service;

import java.util.LinkedHashMap;
import java.util.List;

public interface TaskDetailService {
    List<LinkedHashMap<String,Object>> getTask(String dept);
}
