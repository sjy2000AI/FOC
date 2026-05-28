package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.vo.TaskTotalVo;
import cn.wilmar.work.mapper.TaskTotalMapper;
import cn.wilmar.work.service.TaskTotalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;

@Service
public class TaskTotalServiceImpl implements TaskTotalService {

    @Autowired
    private TaskTotalMapper taskTotalMapper;


    @Value("${schema.fop.system}")
    private String fopSystemSchema;

    @Override
    public List<LinkedHashMap<String,Object>> getTotal(TaskTotalVo taskTotalVo) {
        List<LinkedHashMap<String,Object>> datas = taskTotalMapper.getTotal(taskTotalVo,fopSystemSchema);
        return datas;
    }
}
