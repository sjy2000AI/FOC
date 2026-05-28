package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.ruoyi.common.core.domain.R;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Description: 流程服务
 * @Author: xinpu
 * @Date: 2024-04-09 9:06
 * @version: v1.0
 **/
public interface IProcessService {
    /**
     * @Description: 根据公司编码和流程编码生成业务单号，并赋值表头数据的业务单号
     * @param: head 表头数据
     * @return: java.lang.String
     * @author: xinpu
     * @Date: 2024-04-10 13:29
     */
    String generateBusinessId(CommCcpHead head);

    /**
     * @Description: 发起流程
     * @param: head 表头数据
     * @return: boolean
     * @author: xinpu
     * @Date: 2024-04-09 9:07
     */
    boolean startProc(CommCcpHead head);

    /**
     * @Description: 发起流程
     * @param: head 表头数据
     * @param: approvers 审批人
     * @return: boolean
     * @author: guof
     * @Date: 2024年4月29日12:58:59
     */
    boolean startProc(CommCcpHead head, List<String> approvers);

    /**
     * 驳回后重新提交流程
     * @param: businessId
     * @return:
     * @author: guof
     * @Date: 2024-04-09 9:07
     */
    boolean resubmit(String businessId);

    /**
     * @description: 根据流程号先撤回再作废流程
     * @param: businessId 业务单号
     * @return: boolean
     * @author: guof
     * @Date: 2024年4月23日17:50:50
     */
    boolean cancelProcess(String businessId);

    /**
     * @Description 根据流程task对象先撤回再作废流程
     * @param taskVo 流程task对象
     * @return boolean 处理结果
     * @Author xinpu
     * @Date 2024-07-08 10:50
     */
    boolean cancelProcessByTask(FlowTaskVo taskVo);

    /**
     * 按流程实例单号查询业务单号
     * @param: flowInsId
     * @return:
     */
    Optional<CommCcpHead> queryBusinessId(String flowInsId);

    /**
     * 保存草稿
     * @param: ccpHead
     * @param: procStatus
     */
    boolean saveDraft(CommCcpHead ccpHead, String procStatus);

    /**
     * 保存草稿，替换boolean saveDraft(CommCcpHead ccpHead, String procStatus);
     * 不调用flowable接口
     *
     * @param: ccpHead
     * @param: procStatus
     */
    FlowFormData updateCommCcpHead(CommCcpHead ccpHead, String procStatus);

    /**
     * 按业务单号更新草稿表数据
     * @param: ccpHead
     * @return:
     */
    boolean updateDraft(CommCcpHead ccpHead, String procStatus);

    /**
     * @Description: 后端调用前端审批同意功能
     * @param: flowInstanceId 流程单号
     * @return: boolean
     * @Author: xinpu
     * @Date: 2024-05-13 13:25
     */
    R autoComplete(@NotEmpty String flowInstanceId);

    /**
     * 流程在等待节点，调用此方法，完成当前节点，流程继续流转
     * @param: flowInstanceId
     * @param: isFocPool 是否进入FOC任务池, Y-是, N-否
     * @return:
     * @Author: guof
     * @Date: 2024年5月23日08:57:18
     */
    R<String> completeWaitTask(String flowInstanceId, String isFocPool);

    /**
     * @Description 结束流程等待节点
     * @param taskVo 作业对象
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @Author xinpu
     * @Date 2024-07-08 9:12
     */
    boolean autoCompleteWaitTask(FlowTaskVo taskVo);

    /**
     * 结束FOC任务
     * @param: flowInstance 流程实例数据
     * @param: opinion 审批备注
     * @return:
     */
    void completeFocTask(FlowInstance flowInstance, String opinion);

    /**
     * @Description: 查询流程当前节点审批人
     * @param: flowInstanceId 流程实例号
     * @return: java.lang.String
     * @Author: xinpu
     * @Date: 2024-05-13 13:38
     */
    List<FlowPreviewVo> previewApprover(String flowInstanceId);

    /**
     * @Description 根据流程类型编码查询流程类型描述
     * @param procType 流程类型编码
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-07-12 17:01
     */
    String getProcTypeDesc(String procType);

    /**
     * @Description 根据业务类型查询业务类型描述
     * @param businessType 业务类型编码
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-07-12 17:01
     */
    String getBussTypeDesc(String businessType);

    /**
     * @Description 根据formId获取OA流程相关数据
     * @param businessId 业务单号
     * @param formId 表单ID
     * @return void
     * @Author xinpu
     * @Date 2024-07-19 15:16
     */
    Map<String, Object> handleOaProcessFields(String businessId, Integer formId);

    /**
     * @Description 调用流程引擎结束创建借贷项等待节点
     * @param businessId 业务单号
     * @param loanStatus 借贷项状态
     * @param isFocPool 是否进入FOC任务池, Y-是, N-否
     * @return boolean
     * @Author xinpu
     * @Date 2025-01-22 16:50
     */
    boolean completeLoanWaitTask(String businessId, int loanStatus, String isFocPool);
}