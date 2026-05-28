package cn.wilmar.flowable.factory;


import cn.wilmar.acrc.api.RemoteAcrcFlowEventService;
import cn.wilmar.api.fop.work.RemoteFopWorkService;
import cn.wilmar.flowable.service.*;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.RemoteUserService;
import freemarker.template.Configuration;
import lombok.Getter;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * flowable 引擎注入封装
 *
 * @author zhoum
 * @date 2024年4月16日 14:51
 */
@Component
@Getter
public class FlowServiceFactory {
    @Resource
    protected RedisService redisService;

    @Resource
    protected IOaService oaService;

    @Resource
    protected IFssc2Service fssc2Service;

    @Resource
    private Configuration freemarkerCfg;

    @Resource
    protected IFlowFormDefService flowFormDefService;

    @Resource
    protected IFlowContextService flowCtxService;

    @Resource
    protected ISysFormService sysFormService;

    @Resource
    protected RemoteUserService remoteUserService;

    @Resource
    protected RemoteMdmSapBukrsService remoteMdmBukrsService;

    @Resource
    protected ITaskHistoryService taskHistoryService;

    @Resource
    protected RemoteFopWorkService remoteFopWorkService;

    @Resource
    protected IFlowFormDataService flowFormDataService;

    @Resource
    protected RemoteAcrcFlowEventService remoteAcrcFlowEventService;
}
