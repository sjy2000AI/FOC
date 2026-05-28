package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.oa.*;
import cn.wilmar.flowable.domain.vo.FlowForwardReqVo;
import cn.wilmar.flowable.domain.vo.FlowForwardRespVo;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;

import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @version V1.0
 * @Project fssc-cloud
 * @Package cn.wilmar.flowable.service
 * @InterfaceName IOaService
 * @description OA接坣API
 * @date 2024年3月17日 14:52
 */
public interface IOaService {

    /**
     * @param adAccount 域账号
     * @return oa用户ID
     * @MethodName getUserInfo
     * @description 查询OA用户信息(无密码)
     * @author zhouming
     * @date 2024年3月17日 10:45
     */
    Long getUserInfo(String adAccount);

    long getOAUser(String adAccount);

    /**
     * @return 工作流信息
     * @MethodName searchWorkflow
     * @description 获坖OA工作流信息
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    List<WorkflowBaseInfo> searchWorkflow();

    /**
     * @param workflowDto
     * @return 如果是正整数，则代表流程创建成功，且返回的数字代表该流程的requestId; 返回的是负数，查看失败原因
     * @MethodName createWorkFlow
     * @description 创建工作流程请求
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    String createWorkFlow(WorkflowDto workflowDto);

    /**
     * @param submitFlowRequest
     * @return error 请求出错 ，failed 失败，success 成功
     * @MethodName submitWorkFlow
     * @description 提交OA工作流
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    String submitWorkFlow(SubmitFlowRequest submitFlowRequest);

    /**
     * @param userId  当前登录用户
     * @param queryVo 代办查询参数
     * @return 代办列表
     * @MethodName getTodoList
     * @description 获坖OA代办列表
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    WorkflowTodoResp getTodoList(Long userId, FlowQueryVo queryVo);

    /**
     * 流程撤回
     *
     * @param userId         当前待办归属人的OA USERID
     * @param flowInstanceId 流程ID
     * @return boolean
     * @author zhanliangliang
     * @date 2024/4/15 15:54
     */
    boolean revokeWorkFlow(String userId, String flowInstanceId);

    /**
     * 根据流程ID获取OA节点信息
     *
     * @param workflowDefId oa定义的流程ID
     * @return WorkflowNodeInfoResp
     * @author zhanliangliang
     * @date 2024/4/21 13:34
     */
    WorkflowNodeInfoResp getWorkflowNodeInfo(String workflowDefId);

    /**
     * 流程删除
     *
     * @param flowInstanceId 流程ID
     * @return boolean
     * @author zhoum
     * @date 2024年4月19日 11:24
     */
    boolean cancelWorkFlow(String flowInstanceId);

    /**
     * 根据单据号删除流程(异步)
     *
     * @param businessId 单据号
     * @param workflowId 审批流程编码
     * @return boolean
     * @author zhoum
     * @date 2024年4月19日 11:24
     */
    Boolean cancelWorkFlow(String businessId, String workflowId);

    /**
     * 流程预览
     *
     * @param flowInstanceId 流程ID
     * @return boolean
     * @author zhoum
     * @date 2024年4月28日 13:52
     */
    List<PreviewFlowNodeInfo> previewWorkFlow(String flowInstanceId);

    /**
     * 流程单据新增或更新
     *
     * @return boolean
     * @author zhoum
     * @date 2024年4月19日 11:24
     */
    EditFormFieldResp editFormFields(Map<String, Object> paramMap);

    /**
     * 获取当前节点|操作者信息
     *
     * @return boolean
     * @author zhoum
     * @date 2024年4月19日 11:24
     */
    CurrentApproverResp getCurrentApprover(String flowInstanceId);

    /**
     * 流程转发、转办、意见征询
     *
     * @param reqVo
     * @return:
     * @author: zhanliangliang
     * @time: 2026/2/11 13:34
     */
    FlowForwardRespVo forward(FlowForwardReqVo reqVo);
}
