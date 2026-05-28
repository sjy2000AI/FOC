package cn.wilmar.acrc.controller;

import cn.hutool.core.lang.UUID;
import cn.wilmar.acrc.service.IAcrcBatchBizLogicService;
import cn.wilmar.sse.config.SseClient;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.validation.constraints.NotBlank;
import java.util.concurrent.CompletableFuture;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 量差刷新匹配：数据变更通知给前端
 * @date 2024/10/21 14:56
 */
@Api(tags = "量差刷新匹配数据变化后通知到前端")
@RestController
@RequestMapping("/match-sse")
public class SseMatchController {

    private final SseClient sseClient;

    private final ThreadPoolTaskExecutor acrcTaskExecutor;

    private final IAcrcBatchBizLogicService bizLogicService;

    @Autowired
    public SseMatchController(SseClient sseClient,
                              @Qualifier("acrcTaskExecutor") ThreadPoolTaskExecutor acrcTaskExecutor,
                              IAcrcBatchBizLogicService bizLogicService) {
        this.sseClient = sseClient;
        this.acrcTaskExecutor = acrcTaskExecutor;
        this.bizLogicService = bizLogicService;
    }

    @CrossOrigin
    @Log(title = "创建SSE链接", businessType = BusinessType.OTHER)
    @GetMapping(value = "/create", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter createSse(@ApiParam("域账号") @RequestParam("userName") @NotBlank String userName,
                                @ApiParam("对账批次号") @RequestParam("batchNo") @NotBlank String batchNo) {

        String uid = String.join("@",batchNo, "dataChange");
        SseEmitter sseEmitter = sseClient.createSse(uid);
        CompletableFuture
                .supplyAsync(() -> {
                    //判断对账批次数据是否发生变化
                    return bizLogicService.batchDataChanged(batchNo);
                }, acrcTaskExecutor)
                .thenAccept(result -> sseClient.sendMessage(uid, UUID.fastUUID().toString(), R.ok(result)));
        return sseEmitter;
    }

    @Log(title = "关闭SSE链接", businessType = BusinessType.OTHER)
    @GetMapping("/close")
    public void closeSse(@ApiParam("域账号") @RequestParam("userName") @NotBlank String userName,
                         @ApiParam("对账批次号") @RequestParam("batchNo") @NotBlank String batchNo) {
        String uid = userName + "@" + batchNo;
        sseClient.closeSse(uid);
    }
}
