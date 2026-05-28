package cn.wilmar.acrc.controller;

import cn.hutool.core.lang.UUID;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import cn.wilmar.acrc.domain.dto.SseUnMatchResponseDTO;
import cn.wilmar.acrc.service.IAcrcWebLockService;
import cn.wilmar.acrc.service.IHandleMatchService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.MatchUtil;
import cn.wilmar.sse.config.SseClient;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: SseRefreshBatchController
 * @Description: 无法匹配数据跟进流程刷新匹配数据进度通知到前端
 * @Author: yangmingrui
 * @CreateAt: 2024-12-04 15:34
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-04 15:34
 * @Comments: 无法匹配数据跟进流程刷新匹配数据进度通知到前端
 * @version: V1.0
 */
@Api(tags = "量差刷新匹配数据进度通知到前端")
@RestController
@RequestMapping("/refreshBatch-sse")
@Slf4j
public class SseRefreshBatchController {

    private final SseClient sseClient;
    private final IHandleMatchService handleMatchService;
    private final ThreadPoolTaskExecutor acrcTaskExecutor;
    private final IAcrcWebLockService webLockService;

    @Autowired
    public SseRefreshBatchController(SseClient sseClient,
                                     IHandleMatchService handleMatchService,
                                     @Qualifier("acrcTaskExecutor") ThreadPoolTaskExecutor acrcTaskExecutor,
                                     IAcrcWebLockService webLockService) {
        this.sseClient = sseClient;
        this.handleMatchService = handleMatchService;
        this.acrcTaskExecutor = acrcTaskExecutor;
        this.webLockService = webLockService;
    }

    @ApiOperation(value = "刷新匹配创建SSE链接", httpMethod = "POST")
    @CrossOrigin
    @PostMapping(value = "/create/{businessId}/{nodeId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter createSse(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                    @PathVariable("businessId") String businessId,
                                @ApiParam(name = "nodeId", value = "审批流节点id", required = true)
                                @PathVariable("nodeId") String nodeId,
                                @ApiParam(name = "sapSingleData", value = "已加入未匹配的我司单边数据", required = true)
                                    @RequestBody List<DiffFormMatchDisDto> sapSingleData) {
        log.info("开始创建刷新匹配sse连接，业务单号：{}", businessId);
        String uid = String.join("@", businessId, AcrcConstant.LOG_OP_TYPE_REFRESH_MATCH);
        SseEmitter sseEmitter = sseClient.createSse(uid);

        //先判断后台Job是否正在处理
        String batchNo = BatchFormUtils.getBatchNoByBizId(businessId);
        if(MatchUtil.isJobLocked(batchNo)){
            sseClient.sendMessage(uid, UUID.randomUUID().toString(),
                    R.fail(new ArrayList<>(), "后台Job正在处理对账数据，请稍后再试！"));
            return sseEmitter;
        }else{
            //加锁
            webLockService.newOrRestoreBatchWebLock(batchNo);
        }

        CompletableFuture
                .runAsync(() -> {
                    //执行刷新匹配方法
                    List<String> msgList = new ArrayList<>();
                    // 刷新匹配新加入对账批次的我司数据，并返回给前端
                    List<DiffFormMatchDisDto> handledData = new ArrayList<>();
                    if(handleMatchService.matchDataByBatchNo(businessId, msgList, sapSingleData, handledData)){
                        sseClient.sendMessage(uid, UUID.randomUUID().toString(),
                                R.ok(handledData, MessageFormat.format("刷新匹配数据成功，消息：{0}", msgList)));
                        log.info("刷新匹配成功，单据号：{}，消息：{}", businessId,msgList);
                    }else{
                        sseClient.sendMessage(uid, UUID.randomUUID().toString(),
                                R.fail(handledData, MessageFormat.format("刷新匹配数据失败，消息：{0}", msgList)));
                        log.info("刷新匹配失败，单据号：{}，消息：{}", businessId,msgList);
                    }
                    sseClient.sendMessage(uid, UUID.randomUUID().toString(), R.ok(
                            new SseUnMatchResponseDTO(
                                    100,
                                    "刷新匹配完成!",
                                    BatchFormUtils.currentStepFinished(businessId, nodeId)), "刷新匹配完成!"));
                }, acrcTaskExecutor);

        sseClient.sendMessage(uid, UUID.fastUUID().toString(), R.ok(
                new SseUnMatchResponseDTO(
                        0, "正在刷新客户数据", false),"正在刷新客户数据"));
        return sseEmitter;
    }

    @GetMapping("/close/{businessId}")
    public void closeSse(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @PathVariable("businessId") String businessId) {
        sseClient.closeSse(businessId);
    }
}
