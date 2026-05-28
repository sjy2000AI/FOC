package cn.wilmar.flowable.controller;


import cn.wilmar.auth.api.RemoteWxTokenService;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.service.IFlowInstanceService;
import cn.wilmar.flowable.service.IFormOaFieldService;
import cn.wilmar.flowable.util.CacheHelper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.redis.service.RedisService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Api(tags = "流程任务预览")
@RestController
@RequestMapping("/preview")
public class FlowPreviewController extends BaseController {

    private final RedisService redisService;

    private final RemoteWxTokenService remoteWxTokenService;

    @Autowired
    public FlowPreviewController(RedisService redisService, RemoteWxTokenService remoteWxTokenService) {
        this.redisService = redisService;
        this.remoteWxTokenService = remoteWxTokenService;
    }

    @ApiOperation(value = "流程历史流转记录")
    @GetMapping(value = "/chain")
    public R<String> flowRecord() {
        return remoteWxTokenService.getAccessToken(SecurityConstants.INNER);
    }

}
