package cn.wilmar.flowable.controller;

import cn.wilmar.common.rabbitmq.config.RabbitmqOaBroadcastConfig;
import cn.wilmar.flowable.domain.fssc2.NotificationVo;
import cn.wilmar.flowable.domain.oa.OABroadcastRequest;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.rabbitmq.OaBroadcastProducer;
import cn.wilmar.flowable.service.IWeiXinService;
import cn.wilmar.flowable.util.FlowUtils;
import cn.wilmar.flowable.util.RabbitMqUtil;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>工作流外部系统服务<p>
 *
 * @author zhoum
 * @date 2024年7月16日 11:16
 */
@Slf4j
@Api(tags = "工作流外部系统服务")
@RestController
@RequestMapping("/ext-service")
public class ExternalServiceController extends BaseController {

    private final OaBroadcastProducer oaBroadcastProducer;

    private final FlowServiceFactory flowServiceFactory;

    private final IWeiXinService weiXinService;

    @Autowired
    public ExternalServiceController(OaBroadcastProducer oaBroadcastProducer, FlowServiceFactory flowServiceFactory, IWeiXinService weiXinService) {
        this.oaBroadcastProducer = oaBroadcastProducer;
        this.flowServiceFactory = flowServiceFactory;
        this.weiXinService = weiXinService;
    }

    @ApiOperation(value = "OA广播通用接口")
    @PostMapping("/oa/listener")
    @ExiLog(title = "OA广播通用接口", type = InterfaceType.OA_WORKFLOW)
    public R<String> oaBroadcastlistener(@RequestBody OABroadcastRequest broadcastRequest) {
        String routingKey = RabbitmqOaBroadcastConfig.BASIC_PREFIX + broadcastRequest.getServiceName();
        RabbitMqUtil.produceOaBroadcast(oaBroadcastProducer, broadcastRequest.getBody(), routingKey);
        return R.ok();
    }

    @ApiOperation(value = "2.0消息通知接口")
    @PostMapping("/fssc2/notification")
    @ExiLog(title = "2.0消息通知接口", type = InterfaceType.FSSC2_SERVICE)
    public R<Boolean> sendNotification(@RequestBody NotificationVo notificationVo) {
        //获取员工号对应的微信号
        String adAccountNo = notificationVo.getAdAccountNo();
        //获取微信号; 优先使用推送的微信号
        String wxUserId = notificationVo.getWxUserId();
        if(StringUtils.isEmpty(wxUserId)){
            wxUserId = FlowUtils.getWxUserIdByAd(flowServiceFactory.getRemoteUserService(), adAccountNo);
        }

        String url = notificationVo.getUrl();
        String description = notificationVo.getDescription();
        return R.ok(weiXinService.sendTextCard(wxUserId, url, description));
    }

}
