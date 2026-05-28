package cn.wilmar.reimb.controller;

import cn.wilmar.sse.config.SseClient;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.uuid.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FSSC2.0移动端SSE
 * @date 2025/4/12 11:42
 */
@RestController
@RequestMapping("/sse-fssc2-mobile")
public class SseFssc2MobileController {

    private final SseClient sseClient;

    @Autowired
    public SseFssc2MobileController(SseClient sseClient) {
        this.sseClient = sseClient;
    }

    @CrossOrigin
    @GetMapping(value = "/create", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter createSse(@RequestParam("businessId") String businessId, @RequestParam("taskId") String taskId) {
        String uid = businessId + "@" + taskId;
        return sseClient.createSse(uid);
    }

    @PostMapping("/page/close")
    public R<Void> closePageMessage(@RequestBody Map<String, String> body) {
        String uid = body.get("businessId") + "@" + body.get("taskId");
        sseClient.sendMessage(uid, UUID.fastUUID().toString(), R.ok());
        return R.ok();
    }

    @PostMapping("/sse/close")
    public void closeSse(@RequestParam("businessId") String businessId, @RequestParam("taskId") String taskId) {
        String uid = businessId + "@" + taskId;
        sseClient.closeSse(uid);
    }
}
