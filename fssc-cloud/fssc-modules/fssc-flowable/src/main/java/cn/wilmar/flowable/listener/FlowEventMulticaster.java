package cn.wilmar.flowable.listener;

import ch.qos.logback.classic.Logger;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FlowEvent;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Vector;


/**
 * 流程事件通知单据服务
 * @author zhouming
 */
@Component
@Slf4j
public class FlowEventMulticaster {

    private Vector<FlowListener> listeners = new Vector<>();

    @Autowired
    public FlowEventMulticaster(List<FlowListener> listeners) {
        this.listeners.addAll(listeners);
    }

    /**
     * 删除草稿通知服务
     * @param businessIds 单据号
     * @return 成功 失败
     */
    public R<String> deleteDraft(List<String> businessIds) {
        FlowEvent event = new FlowEvent();
        event.setMultiBusinessId(businessIds);
        event.setStatus(ProcessConstants.Status.APPL.getState());
        event.setAction(ProcessConstants.Action.DELETE_DRAFT.getState());
        return notifyListeners(event);
    }

    /**
     * 作废流程通知
     * @param flowInstance 流程实例
     * @return 成功 失败
     */
    public R<String> cancel(FlowInstance flowInstance) {
        FlowEvent event = new FlowEvent();
        event.setFlowInstanceId(flowInstance.getFlowInstanceId());
        event.setBusinessId(flowInstance.getBusinessId());
        event.setStatus(ProcessConstants.Status.CANCELED.getState());
        event.setFormId(flowInstance.getFormId());
        event.setFormCode(flowInstance.getFormCode());
        event.setBusinessType(flowInstance.getBusinessType());
        event.setAction(ProcessConstants.Action.CANCEL.getState());
        return notifyListeners(event);
    }

    private R<String> notifyListeners(FlowEvent event) {
        for (FlowListener processListener : listeners) {
            R<String> handleResult = processListener.handleEvent(event);
            // 当listener返回不是成功S时，不再继续执行后续的listener
            if (handleResult.getCode() != Constants.SUCCESS) {
                return handleResult;
            }
        }

        return R.ok();
    }

}
