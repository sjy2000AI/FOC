package cn.wilmar.flowable.service.impl;

import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FlowTaskInstance;
import cn.wilmar.flowable.mapper.FlowTaskInstanceMapper;
import cn.wilmar.flowable.service.ITaskHistoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>审批历史相关操作<p>
 *
 * @author zhouming
 * @description 针对表【flow_task_instance】的数据库操作Service实现
 * @date 2024年5月10日 21:26
 */
@Service
@Slf4j
public class TaskHistoryServiceImpl extends ServiceImpl<FlowTaskInstanceMapper, FlowTaskInstance>
        implements ITaskHistoryService {

    /**
     * 新增Task记录
     *
     * @param taskInstance 任务记录
     * @return 结果
     */
    @Override
    public boolean addTaskInstance(FlowTaskInstance taskInstance) {
        if (taskInstance == null) {
            throw new ServiceException(MsgPoolCode.E_TASK_PARA_NULL.getMsg());
        }

        return save(taskInstance);
    }

    @Slave
    @Override
    public List<FlowTaskInstance> queryTaskHistory(String flowInstanceId) {
        if(StringUtils.isEmpty(flowInstanceId)){
            return new ArrayList<>();
        }

        //先按创建时间、再按完成时间排序
        return list(new LambdaQueryWrapper<FlowTaskInstance>()
                .eq(FlowTaskInstance::getFlowInstanceId, flowInstanceId)
                .orderByAsc(FlowTaskInstance::getCreatedAt)
                .orderByAsc(FlowTaskInstance::getCompletedAt));
    }

    /**
     * 根据流程号、任务id查询任务实例信息
     * @author zhoumin
     * @date 2024年6月11日 13:09
     * @return 任务信息
     */
    @Override
    public List<FlowTaskInstance> getTaskInfo(String flowInstanceId, String taskId) {
        if(StringUtils.isEmpty(flowInstanceId) || StringUtils.isEmpty(taskId)){
            return new ArrayList<>();
        }

        LambdaQueryWrapper<FlowTaskInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FlowTaskInstance::getFlowInstanceId, flowInstanceId);
        queryWrapper.eq(FlowTaskInstance::getTaskId, taskId);
        return list(queryWrapper);
    }

}
