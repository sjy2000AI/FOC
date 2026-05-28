package cn.wilmar.flowable.listener.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FlowEvent;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.listener.FlowListener;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.listener.impl
 * @ClassName: FlowEventAcrcListener
 * @Description: 对账模块流程中事件处理
 * @Author: yangmingrui
 * @CreateAt: 2024-11-08 15:46
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-08 15:46
 * @Comments: 对账模块流程中事件处理
 * @version: V1.0
 */
@Component
@Slf4j
public class FlowEventAcrcListener implements FlowListener {

    private final FlowServiceFactory flowServiceFactory;

    @Autowired
    public FlowEventAcrcListener(FlowServiceFactory flowServiceFactory) {
        this.flowServiceFactory = flowServiceFactory;
    }


    @Override
    public R<String> handleEvent(FlowEvent flowEvent) {
        // 对账模块流程事件校验逻辑
        return flowServiceFactory.getRemoteAcrcFlowEventService().verifyFlowEvent(flowEvent, SecurityConstants.INNER);
    }
}
