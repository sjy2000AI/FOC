package cn.wilmar.work.service;

import cn.wilmar.work.domain.vo.DispatchVo;

import java.util.LinkedHashMap;
import java.util.List;

public interface DispatchService {
    List<LinkedHashMap<String,Object>> getDispatch(DispatchVo dispatchVo);
}
