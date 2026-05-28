package cn.wilmar.work.service.impl;

import cn.wilmar.work.mapper.TaskDetailMapper;
import cn.wilmar.work.service.TaskDetailService;
import cn.wilmar.work.service.user.FocUserService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;

@Service
public class TaskDetailServiceImpl implements TaskDetailService {

    @Autowired
    private TaskDetailMapper taskDetailMapper;

    @Autowired
    private FocUserService focUserService;

    @Override
    public List<LinkedHashMap<String,Object>> getTask(String dept) {
        // 获取当前用户信息
        String currentUsrCode = focUserService.getCurrentUsrCode();
        List<LinkedHashMap<String,Object>> datas = taskDetailMapper.getTask(dept,currentUsrCode);
        return datas;
    }
}
