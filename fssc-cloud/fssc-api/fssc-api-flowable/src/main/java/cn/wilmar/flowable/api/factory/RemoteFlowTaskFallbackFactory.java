package cn.wilmar.flowable.api.factory;

import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.flowable.api.domain.FocResultRequest;
import cn.wilmar.flowable.api.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.page.TableDataInfo;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程任务外部服务fallback factory
 * @date 2024/4/12 9:20
 */
@Component
public class RemoteFlowTaskFallbackFactory implements FallbackFactory<RemoteFlowTaskService> {
    @Override
    public RemoteFlowTaskService create(Throwable cause) {
        return new RemoteFlowTaskService() {
            @Override
            public R<Boolean> notifyOaOuterNode(FocResultRequest focResultRequest, String source) {
                return R.fail("FOC审批完成后通知共享3.0审核失败：{}" + cause.getMessage());
            }

            /**
             * 自动结束当前代办
             *
             * @param flowTaskVo 请求任务参数
             * @param source 请求来源
             * @return com.ruoyi.common.core.domain.R<java.lang.String>
             * @author zhoum
             * @date 2024/5/6 22:35
             */
            @Override
            public R<String> autoComplete(FlowTaskVo flowTaskVo, String source) {
                return R.fail("自动审批完成失败：{}" + cause.getMessage());
            }

            /**
             * 结束等待任务
             *
             * @param flowTaskVo 任务信息
             * @param source 请求来源
             * @return com.ruoyi.common.core.domain.R<java.lang.String>
             * @author zhoum
             * @date 2024/5/6 22:35
             */
            @Override
            public R<String> completeWaitTask(FlowTaskVo flowTaskVo, String source) {
                return R.fail("结束等待任务失败：{}" + cause.getMessage());
            }

            /**
             * 获取瑕疵待办
             *
             * @param source 请求来源
             * @author shijunyi
             * @date 2025/6/10 11:19
             */
            @Override
            public TableDataInfo<FlowTodoVo> getTodoList(String pageNum, String pageSize, FlowQueryVo queryVo, String source) {
                //默认的返回
                TableDataInfo<FlowTodoVo> rspData = new TableDataInfo<>();
                rspData.setCode(HttpStatus.ERROR);
                rspData.setMsg("查询失败");
                return rspData;
            }
            @Override
            public R<String> completeWaitTaskWithFormData(FlowTaskVo flowTaskVo, String source) {
                return R.fail("结束等待任务失败：{}" + cause.getMessage());
            }
        };
    }
}
