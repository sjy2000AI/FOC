package cn.wilmar.flowable.api.factory;

import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description 流程实例外部服务降级处理
 * @author xinpu
 * @date 2024-01-22 9:48
 * @version v1.0
 **/
@Component
public class RemoteFlowInstanceFallbackFactory implements FallbackFactory<RemoteFlowInstanceService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteFlowInstanceFallbackFactory.class);

    @Override
    public RemoteFlowInstanceService create(Throwable throwable) {
        log.error("启动流程服务调用失败:{}", throwable.getMessage());

        return new RemoteFlowInstanceService() {

            @Override
            public R<String> startProc(FlowStartVo data, String source) {
                return R.fail("启动流程服务调用失败:" + throwable.getMessage());
            }

            @Override
            public R<String> startProcWithFormData(FlowStartVo data, String source) {
                return R.fail("启动流程服务调用失败:" + throwable.getMessage());
            }

            @Override
            public R<String> getProcState(String businessId, String source) {
                return R.fail("获取流程状态失败:" + throwable.getMessage());
            }

            @Override
            public R<List<FlowInstance>> getProcInstByBIds(String[] businessIds, String source) {
                return R.fail("获取流程实例失败:" + throwable.getMessage());
            }

            /**
             * @param flowInstanceId 流程实例号
             * @param source         请求来源
             * @return com.ruoyi.common.core.domain.R<java.lang.String>
             * @description 根据流程号重新走审批流程
             * @author zhouming
             * @date 2024年4月21日 12:08
             */
            @Override
            public R<String> submitProcById(String flowInstanceId, String source) {
                return R.fail("重新提交流程失败:" + throwable.getMessage());
            }

            /**
             * @param flowInstanceId 流程实例号
             * @param source         请求来源
             * @return com.ruoyi.common.core.domain.R<java.lang.String>
             * @description 根据流程号先撤回再作废流程
             * @author zhouming
             * @date 2024年4月21日 12:08
             */
            @Override
            public R<String> cancelProcess(String flowInstanceId, String source) {
                return R.fail("作废流程失败:" + throwable.getMessage());
            }

            /**
             * 根据任务参数作废流程
             * @param taskVo 任务参数
             * @param source 请求来源
             * @return com.ruoyi.common.core.domain.R<java.lang.String>
             * @description 根据流程号先撤回再作废流程
             * @author zhouming
             * @date 2024年4月21日 12:08
             */
            @Override
            public R<String> cancelProcessByTask(FlowTaskVo taskVo, String source) {
                return R.fail("作废流程失败:" + throwable.getMessage());
            }

            /**
             * @param flowInstanceId 流程号
             * @param source         请求来源
             * @return com.ruoyi.common.core.domain.R<List<FlowPreviewVo>>
             * @description 审批链预测
             * @author zhouming
             * @date 2024年5月11日 14:44
             */
            @Override
            public R<List<FlowPreviewVo>> preview(String flowInstanceId, String source) {
                return R.fail("获取审批链失败:" + throwable.getMessage());
            }

            @Override
            public R<FlowInstance> getProcInstInfo(String businessId, String source) {
                return R.fail("根据单据号获取流程信息失败:" + throwable.getMessage());
            }

            @Override
            public R<FlowInstance> getInstanceByFlowId(String flowInstanceId, String source) {
                return R.fail("根据流程实例号获取流程信息失败:" + throwable.getMessage());
            }

        };
    }

}
