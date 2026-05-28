package cn.wilmar.flowable.api;

import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.api.factory.RemoteFlowInstanceFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * @author zhoum
 * @version v1.0
 * @description 启动流程实例外部服务
 * @date 2024年3月25日 16:38
 **/
@FeignClient(contextId = "remoteFlowInstanceService", value = ServiceNameConstants.FLOW_SERVICE, fallbackFactory = RemoteFlowInstanceFallbackFactory.class)
public interface RemoteFlowInstanceService {

    /**
     * @param data   单据数据
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @description 启动流程实例
     * @author zhouming
     * @date 2024-01-22 9:56
     */
    @PostMapping("/instance/start")
    R<String> startProc(@RequestBody FlowStartVo data, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param data   单据数据
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @description 启动流程实例
     * @author zhouming
     * @date 2024-01-22 9:56
     */
    @PostMapping("/instance/startProcWithFormData")
    R<String> startProcWithFormData(@RequestBody FlowStartVo data, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param businessId 单据号
     * @param source     请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @description 获取流程状态
     * @author zhouming
     * @date 2024-01-22 9:56
     */
    @GetMapping("/instance/{businessId}/state")
    R<String> getProcState(@PathVariable("businessId") String businessId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param businessIds 单据号集合
     * @param source      请求来源
     * @return com.ruoyi.common.core.domain.R<cn.wilmar.flowable.api.domain.FlowInstance>
     * @description 根据多个单据号获取流程实例
     * @author zhouming
     * @date 2024-01-22 9:56
     */
    @GetMapping("/instance/list/{businessIds}")
    R<List<FlowInstance>> getProcInstByBIds(@PathVariable("businessIds") String[] businessIds, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param flowInstanceId 流程实例号
     * @param source      请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @description 根据流程号重新走审批流程
     * @author zhouming
     * @date 2024年4月21日 12:08
     */
    @GetMapping("/instance/{flowInstanceId}/submit")
    R<String> submitProcById(@PathVariable("flowInstanceId") String flowInstanceId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @description 根据流程号先撤回再作废流程
     * @param flowInstanceId 流程实例号
     * @param source      请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @author zhouming
     * @date 2024年4月21日 12:08
     */
    @GetMapping("/instance/{flowInstanceId}/cancel")
    R<String> cancelProcess(@PathVariable("flowInstanceId") String flowInstanceId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @description 根据任务参数作废流程
     * @param taskVo 任务参数
     * @param source      请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @author zhouming
     * @date 2024年4月21日 12:08
     */
    @PostMapping("/instance/cancelProcessByTask")
    R<String> cancelProcessByTask(@RequestBody FlowTaskVo taskVo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param flowInstanceId  流程号
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<List<FlowPreviewVo>>
     * @description 审批链预览
     * @author zhouming
     * @date 2024-01-22 9:56
     */
    @PostMapping("/instance/{flowInstanceId}/preview")
    R<List<FlowPreviewVo>> preview(@PathVariable("flowInstanceId") String flowInstanceId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);


    /**
     * @MethodName: getProcInstInfo
     * @Description: 获取流程实例信息包含当前节点信息
     * @Author: yangmingrui
     * @Date: 2025/3/15 20:43
     * @param: businessId 单据号
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.flowable.api.domain.FlowInstance>
     */
    @GetMapping(value = "/instance/{businessId}")
    R<FlowInstance> getProcInstInfo(@PathVariable("businessId") String businessId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据流程ID获取流程实例")
    @GetMapping("/instance/instById/{flowInstanceId}")
    R<FlowInstance> getInstanceByFlowId(@PathVariable("flowInstanceId") String flowInstanceId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
