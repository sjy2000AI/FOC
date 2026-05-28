package cn.wilmar.flowable.service;

import cn.wilmar.flowable.api.domain.FocResultRequest;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.vo.FlowNodeInfoVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import cn.wilmar.flowable.domain.vo.*;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import java.util.List;
import java.util.Map;

/**
 * @author Tony
 * @date 2021-04-03 14:42
 */
public interface IFlowTaskService {

    /**
     * 代办任务列表
     *
     * @param queryVo 请求参数
     */
    TableDataInfo<FlowTodoVo> todoList(FlowQueryVo queryVo);


    /**
     * 移动端代办任务列表
     *
     * @param queryVo 请求参数
     */
    MobileTodoVo mobileTodoList(FlowQueryVo queryVo);


    /**
     * 获取表单sso的单据信息
     *
     * @param queryVo 请求参数
     */
    FlowTodoVo formSsoTodoInfo(FormSsoQueryVo queryVo);

    Integer countMobileTodo();

    /**
     * 审批任务
     *
     * @param taskVo 请求任务参数
     */
    String complete(FlowTaskVo taskVo);

    /**
     * 根据单据号自动完成审批任务
     *
     * @param taskVo 请求任务参数
     */
    String autoComplete(FlowTaskVo taskVo);

    /**
     * 根据单据号自动完成审批任务
     *
     * @param taskVo 请求任务参数
     */
    String autoCompleteWithFormData(FlowTaskVo taskVo);

    /**
     * 根据单据号完成等待任务
     *
     * @param flowTaskVo 请求任务参数
     */
    String completeWaitTask(FlowTaskVo flowTaskVo);

    /**
     * 共享审核节点处理
     *
     * @param focResultRequest 共享审核节点审批历史
     * @return boolean
     * @author zhanliangliang
     * @date 2024/4/11 17:14
     */
    boolean handleFocTask(FocResultRequest focResultRequest);

    /**
     * 驳回任务
     *
     * @param task 任务信息参数
     */
    String taskReject(FlowTaskVo task);

    /**
     * 撤回流程
     *
     * @param flowInstanceId 流程ID
     * @return 成功、失败
     */
    boolean revokeProcess(String flowInstanceId);

    /**
     * 已办任务列表
     *
     * @param queryVo 请求参数
     * @return 成功、失败
     */
    List<FlowFinishDto> finishedList(FlowQueryVo queryVo);

    /**
     * 移动端已办任务列表
     *
     * @param mobileFilterVo 请求参数
     */
    List<FlowFinishDto> mobileFinishedList(MobileFilterVo mobileFilterVo);

    /**
     * 通知FOC审核
     *
     * @param taskResult OA广播的参数
     * @return com.ruoyi.common.core.web.domain.AjaxResult
     * @author zhanliangliang
     * @date 2024/4/11 15:23
     */
    AjaxResult notifyFocApprove(FlowTaskResult taskResult);

    /**
     * 获取节点信息
     *
     * @param businessId 单据号
     * @param taskId     任务ID
     * @return FlowNodeInfoVo 节点信息
     */
    FlowNodeInfoVo getNodeInfo(String businessId, String taskId);

    /**
     * 是否有权限审批当前节点
     * 1、根据流程号获取OA当前审批人、节点ID与当前登录人、节点ID判断
     *
     * @param flowInstanceId 流程号
     * @param nodeId         节点id
     * @return boolean
     * @author zhouming
     * @date 2024年10月17日 08:44
     */
    boolean hasAuthToApprove(String flowInstanceId, String nodeId);

    /**
     * 查询移动端和PC端的待办
     *
     * @return: java.util.Map<java.lang.String, java.lang.Integer>
     * @author: zhanliangliang
     * @time: 2025/4/22 11:14
     */
    Map<String, Integer> countMobileAndPCTodo();

    /**
     * 加签/转办/转发
     *
     * @param reqVo 请求参数
     * @return boolean
     */
    Boolean addSign(FlowForwardReqVo reqVo);
}
