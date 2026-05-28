package cn.wilmar.acrc.controller;

import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.service.IAcrcFlowEventService;
import cn.wilmar.flowable.api.domain.FlowEvent;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: AcrcFlowEventController
 * @Description: 对账模块流程事件处理Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-11-08 16:00
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-08 16:00
 * @Comments: 对账模块流程事件处理Controller
 * @version: V1.0
 */
@RestController
@RequestMapping("/acrcFlowEvent")
@Api(tags = "对账平台流程事件处理")
@Slf4j
public class AcrcFlowEventController {

    private final IAcrcFlowEventService acrcFlowEventService;

    @Autowired
    public AcrcFlowEventController(IAcrcFlowEventService acrcFlowEventService){
        this.acrcFlowEventService = acrcFlowEventService;
    }

    /**
     * @MethodName: verifyFlowEvent
     * @Description: 流程事件校验
     * @Author: yangmingrui
     * @Date: 2024/11/11 17:04
     * @param: flowEvent
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @ApiOperation(value = "流程事件校验", notes = "流程相关事件校验方法", httpMethod = "POST")
    @PostMapping("/verify")
    public R<String> verifyFlowEvent(@RequestBody FlowEvent flowEvent){
        log.error("AcrcFlowEventController verifyFlowEvent入参 {}", JSONUtil.toJsonStr(flowEvent));
        String checkstr = acrcFlowEventService.verifyFlowEvent(flowEvent);
        log.error("AcrcFlowEventController checkstr {}", checkstr);
        if(StringUtils.isNotEmpty(checkstr)){
            return R.fail(checkstr);
        }
        return R.ok();
    }
}
