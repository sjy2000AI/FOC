package cn.wilmar.flowable.listener;

import cn.wilmar.flowable.api.domain.FlowEvent;
import com.ruoyi.common.core.domain.R;

public interface FlowListener{

    R<String> handleEvent(FlowEvent flowEvent);

}
