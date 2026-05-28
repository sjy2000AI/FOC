package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FlowTaskInstance;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhouming
 */
public interface ITaskHistoryService extends IService<FlowTaskInstance> {

    /**
     * 新增Task记录
     *
     * @param taskInstance 任务记录
     * @return 结果
     */
    boolean addTaskInstance(FlowTaskInstance taskInstance);


    /**
     * 根据流程实例ID查询审批任务历史
     *
     * @param flowInstanceId 流程实例ID
     * @return java.util.List<cn.wilmar.flowable.domain.FlowTaskInstance>
     * @author zhanliangliang
     * @date 2024/4/11 13:35
     */
    List<FlowTaskInstance> queryTaskHistory(String flowInstanceId);

    /**
     * 根据流程号、任务id查询任务实例信息
     * @author zhoumin
     * @date 2024年6月11日 13:09
     * @return 任务信息
     */
    List<FlowTaskInstance> getTaskInfo(String flowInstanceId, String taskId);

}
