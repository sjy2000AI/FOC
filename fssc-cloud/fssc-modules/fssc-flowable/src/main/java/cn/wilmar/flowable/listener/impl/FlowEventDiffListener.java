package cn.wilmar.flowable.listener.impl;

import cn.wilmar.flowable.api.domain.FlowEvent;
import cn.wilmar.flowable.listener.FlowListener;
import com.ruoyi.common.core.domain.R;
import org.springframework.stereotype.Component;

@Component
public class FlowEventDiffListener implements FlowListener {

    @Override
    public R<String> handleEvent(FlowEvent flowEvent) {
        return R.ok("执行diff服务逻辑");
    }

}
