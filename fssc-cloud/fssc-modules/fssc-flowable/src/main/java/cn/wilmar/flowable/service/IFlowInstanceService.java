package cn.wilmar.flowable.service;

import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.domain.itportal.FlowInstanceDto;
import cn.wilmar.flowable.domain.itportal.FlowInstanceVo;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.exception.ServiceException;

import java.util.List;

/**
 * @author zhouming
 * @description 针对表〝flow_instance】的数据库操作Service
 * @date 2024-03-18 13:13:20
 */
public interface IFlowInstanceService extends IService<FlowInstance> {

    /**
     * @param flowStartVo 流程启动参数
     * @return 正整数，则代表流程创建成功
     * @MethodName startProc
     * @description 创建OA工作流
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    String startProc(FlowStartVo flowStartVo);

    /**
     * @param flowStartVo 流程启动参数
     * @return 正整数，则代表流程创建成功
     * @MethodName startProc
     * @description 创建OA工作流
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    String startProcWithFormData(FlowStartVo flowStartVo);

    /**
     * @param instanceIds 实例Id集合
     * @return 流程实例
     * @MethodName getProcInstByIds
     * @description 根据流程实例ID查询流程信息
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    List<FlowInstance> getProcInstByIds(List<String> instanceIds);

    /**
     * @param businessIds 业务单号集合
     * @return 流程实例
     * @MethodName getProcInstByBIds
     * @description 根据业务单号查询流程信息
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    List<FlowInstance> getProcInstByBIds(String[] businessIds);

    /**
     * @param businessId 单据号
     * @return 流程状态
     * @MethodName getStatus
     * @description 根据单据号查询流程状态
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    String getStatus(String businessId);

    /**
     * @param flowInstanceId 流程号
     * @return 流程提交次数
     * @MethodName getSubmitRound
     * @description 根据单据号查询流程提交次数
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    Integer getSubmitRound(String flowInstanceId);

    /**
     * @param flowInstanceId 流程号
     * @return 流程状态
     * @MethodName getStatus
     * @description 根据流程号查询流程状态
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    String getStatusByPid(String flowInstanceId);

    /**
     * @param businessId 业务单号
     * @return 流程数据
     * @MethodName selectInstanceByBid
     * @description 根据业务单号查询流程信息
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    FlowInstance selectInstanceByBid(String businessId);

    /**
     * @param instanceId 流程实例ID
     * @return 流程数据
     * @throws ServiceException 流程实例数据为空！
     * @MethodName getInstanceByFlowId
     * @description 根据流程实例ID查询流程信息
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    FlowInstance getInstanceByFlowId(String instanceId);

    /**
     * @param instanceId 流程实例ID
     * @return 流程数据
     * @throws ServiceException 流程实例数据为空！
     * @MethodName selectInstanceById
     * @description 根据流程实例ID查询流程信息
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    FlowInstance selectInstanceById(String instanceId);

    /**
     * @param queryVo 流程查询条件
     * @return 流程数据
     * @MethodName getMyProcess
     * @description 我的申请查询
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    List<FlowInstance> getMyProcess(FlowQueryVo queryVo);

    /**
     * 流程结束处理（审批完戝or作废）
     *
     * @param taskResult 审批结果
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/4/16 14:43
     */
    boolean completeWorkflow(FlowTaskResult taskResult);

    /**
     * @param instanceId 流程号
     * @description 提交OA工作流
     * @MethodName submitProcById
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    void submitProcById(String instanceId);

    /**
     * 取消流程
     *
     * @param taskVo 流程号
     * @return: boolean
     * @author: zhoum
     * @time: 2024年4月23日 15:37
     */
    boolean cancelWorkflow(FlowTaskVo taskVo);

    /**
     * 流程预测
     *
     * @param instanceId 流程号
     * @return List<FlowPreviewVo> 流程预测结果
     * @author zhoum
     * @date 2024年4月23日 15:37
     */
    List<FlowPreviewVo> previewWorkflow(String instanceId);


    /**
     * @param flowInstanceVo 流程实例信息
     * @return FlowInstanceDto 流程实例信息
     * @MethodName getFlowInstanceInfo
     * @description 根据流程实例信息查询流程实例信息
     * @author zhoum
     * @date 2024年4月23日 15:37
     */
    List<FlowInstanceDto> getFlowInstanceInfo(FlowInstanceVo flowInstanceVo);
}
