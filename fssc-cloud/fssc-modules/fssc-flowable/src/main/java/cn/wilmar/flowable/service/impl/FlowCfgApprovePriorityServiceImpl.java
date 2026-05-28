package cn.wilmar.flowable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.flowable.domain.FlowCfgApprovePriority;
import cn.wilmar.flowable.service.IFlowCfgApprovePriorityService;
import cn.wilmar.flowable.mapper.FlowCfgApprovePriorityMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【flow_cfg_approve_priority(流程优先审批设置)】的数据库操作Service实现
* @createDate 2024-08-28 17:35:02
*/
@Service
public class FlowCfgApprovePriorityServiceImpl extends ServiceImpl<FlowCfgApprovePriorityMapper, FlowCfgApprovePriority>
    implements IFlowCfgApprovePriorityService {

    @Override
    public List<FlowCfgApprovePriority> queryByUser(String userName) {
        return list(new LambdaQueryWrapper<FlowCfgApprovePriority>()
                .eq(FlowCfgApprovePriority::getUserName, userName)
                //按优先级倒序排序
                .orderByDesc(FlowCfgApprovePriority::getPriorityOrder));
    }

    @Override
    public boolean deleteByUser(String userName) {
        return remove(new LambdaQueryWrapper<FlowCfgApprovePriority>().eq(FlowCfgApprovePriority::getUserName, userName));
    }
}




