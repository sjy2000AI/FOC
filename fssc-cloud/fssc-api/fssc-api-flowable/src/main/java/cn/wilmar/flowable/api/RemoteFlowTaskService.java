package cn.wilmar.flowable.api;

import cn.wilmar.flowable.api.domain.FocResultRequest;
import cn.wilmar.flowable.api.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.flowable.api.factory.RemoteFlowTaskFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.page.TableDataInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程任务外部服务
 * @date 2024/4/12 8:56
 */
@FeignClient(contextId = "remoteFlowTaskService", value = ServiceNameConstants.FLOW_SERVICE, fallbackFactory = RemoteFlowTaskFallbackFactory.class)
public interface RemoteFlowTaskService {

    /**
     * FOC审核完成通知共享3.0
     *
     * @param focResultRequest foc审核结果
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @author zhanliangliang
     * @date 2024/4/12 9:17
     */
    @PostMapping("/task/focFinish")
    R<Boolean> notifyOaOuterNode(@RequestBody FocResultRequest focResultRequest, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 自动结束当前代办
     *
     * @param flowTaskVo 请求任务参数
     * @param source
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @author zhoum
     * @date 2024/5/6 22:35
     */
    @PostMapping("/task/autoComplete")
    R<String> autoComplete(@RequestBody FlowTaskVo flowTaskVo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 结束等待任务
     * @param flowTaskVo 请求任务参数
     * @param source
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @author zhoum
     * @date 2024/5/6 22:35
     */
    @PostMapping("/task/completeWaitTask")
    R<String> completeWaitTask(@RequestBody FlowTaskVo flowTaskVo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 查询待办列表
     * @param source
     * @author shijunyi
     * @date 2025/6/6 02:10
     */
    @PostMapping("/task/todoList")
    public TableDataInfo<FlowTodoVo> getTodoList(
            @RequestParam("pageNum") String pageNum,
            @RequestParam("pageSize") String pageSize,
            @RequestBody FlowQueryVo queryVo,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source
    );

    /**
     * 结束等待任务并保存草稿数据
     * @param flowTaskVo 请求任务参数
     * @param source
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @author zhoum
     * @date 2024/5/6 22:35
     */
    @PostMapping("/task/completeWaitTaskWithFormData")
    R<String> completeWaitTaskWithFormData(@RequestBody FlowTaskVo flowTaskVo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
