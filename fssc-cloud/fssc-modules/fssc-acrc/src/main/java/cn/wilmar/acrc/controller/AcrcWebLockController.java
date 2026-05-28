package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.service.IAcrcWebLockService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @Description: 前端锁接口
 * @Author: xinpu
 * @Date: 2024-10-29 14:13
 * @Version: v1.0
 **/
@Api(tags = "前端锁接口")
@RestController
@RequestMapping("/webLock")
public class AcrcWebLockController extends BaseController {
    private final IAcrcWebLockService webLockService;

    @Autowired
    public AcrcWebLockController(IAcrcWebLockService webLockService) {
        this.webLockService = webLockService;
    }

    @ApiOperation(value = "获取对账前端锁", httpMethod = "GET")
    @GetMapping("/{batchNo}")
    public R<Map<String, String>> getBatchWebLock(@PathVariable String batchNo) {
        return R.ok(webLockService.getBatchWebLock(batchNo));
    }

    @ApiOperation(value = "解锁对账前端锁", httpMethod = "DELETE")
    @DeleteMapping("/{batchNo}")
    public R deleteBatchWebLock(@PathVariable String batchNo) {
        if (webLockService.deleteBatchWebLock(batchNo)) {
            return R.ok(null, "解锁成功！");
        }
        return R.fail("解锁失败！");
    }

    @ApiOperation(value = "新增/续期对账前端锁", httpMethod = "POST")
    @PostMapping("/{batchNo}")
    public R<Map<String, String>> newOrRestoreBatchWebLock(@PathVariable String batchNo) {
        return R.ok(webLockService.newOrRestoreBatchWebLock(batchNo));
    }

    @ApiOperation(value = "新增/续期业务锁", httpMethod = "POST")
    @PostMapping("/bizLock/{lockKey}")
    public R newOrRestoreLock(@PathVariable String lockKey) {
        return R.ok(webLockService.newOrRestoreLock(lockKey, null));
    }

    @ApiOperation(value = "解锁业务锁", httpMethod = "DELETE")
    @DeleteMapping("/bizLock/{lockKey}")
    public R deleteLock(@PathVariable String lockKey) {
        webLockService.deleteLock(lockKey);
        return R.ok(null, "解锁成功！");
    }
}