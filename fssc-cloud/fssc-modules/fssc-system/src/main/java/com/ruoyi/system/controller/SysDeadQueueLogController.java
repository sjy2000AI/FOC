package com.ruoyi.system.controller;

import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.domain.vo.SysDeadQueueLogVo;
import com.ruoyi.system.rabbitmq.DeadQueueMessageProducer;
import com.ruoyi.system.service.ISysDeadQueueLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import java.util.Arrays;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: TODO
 * @date 2024/5/21 15:27
 */
@Api(tags = "死信队列的日志控制器")
@RestController
@RequestMapping("/dead-queue-log")
public class SysDeadQueueLogController extends BaseController {

    private final ISysDeadQueueLogService sysDeadQueueLogService;
    private final DeadQueueMessageProducer producer;

    @Autowired
    public SysDeadQueueLogController(ISysDeadQueueLogService sysDeadQueueLogService, DeadQueueMessageProducer producer) {
        this.sysDeadQueueLogService = sysDeadQueueLogService;
        this.producer = producer;
    }

    @ApiOperation(value = "分页查询死信队列日志")
    @RequiresPermissions("system:queuelog:list")
    @PostMapping("/listByPage")
    public TableDataInfo<SysDeadQueueLog> listByFilter(@ApiParam(value = "查询条件")
                                                       @RequestBody SysDeadQueueLogVo filter) {
        startPage();
        return getDataTable(sysDeadQueueLogService.list(filter));
    }

    /**
     * 保存死信队列日志
     *
     * @param sysDeadQueueLog
     * @return
     */
    @ApiOperation(value = "保存死信队列日志")
    @PostMapping("/save")
    public R<Void> save(@RequestBody SysDeadQueueLog sysDeadQueueLog) {
        if (sysDeadQueueLogService.save(sysDeadQueueLog)) {
            return R.ok();
        }
        return R.fail("保存死信队列日志失败!");
    }

    /**
     * 根据ID批量删除死信队列日志
     *
     * @param ids ID数组
     * @return:
     * @author: zhanliangliang
     * @time: 2024/5/21 15:55
     */
    @ApiOperation(value = "根据ID批量删除死信队列日志")
    @RequiresPermissions("system:queuelog:delete")
    @DeleteMapping("/deleteByIds/{ids}")
    public R<Void> deleteByIds(@ApiParam(value = "ID数组")
                               @PathVariable("ids") Long[] ids) {
        if (sysDeadQueueLogService.removeByIds(Arrays.stream(ids).toList())) {
            return R.ok();
        }
        return R.fail("删除死信队列日志失败!");
    }

    @ApiOperation(value = "死信队列的消息重新入队列")
    @RequiresPermissions("system:queuelog:requeue")
    @PostMapping("/requeue")
    public R<Void> reQueue(@RequestBody @Validated ValidateList<SysDeadQueueLog> logs) {
        logs.forEach(log -> {
            JSONConfig config = JSONConfig.create().setIgnoreNullValue(true);
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(log.getMessageEntity(), config, RabbitmqMessageEntity.class);
            messageEntity.setRoutingKey(log.getRoutingKey());
            producer.sendToMQ(log.getExchangeName(), messageEntity);
        });
        sysDeadQueueLogService.removeBatchByIds(logs.stream().map(SysDeadQueueLog::getId).toList());
        return R.ok();
    }

    @ApiOperation(value = "按日期归档日志", notes = "删除指定日期前的日志数据")
    @RequiresPermissions("system:queuelog:archive")
    @PostMapping("/archive")
    public R<Integer> archiveLogs(
            @ApiParam(name = "beforeDate", value = "归档截止日期(YYYY-MM-DD)", required = true)
            @NotEmpty(message = "归档日期不能为空") @RequestParam String beforeDate) {
        try {
            int archivedCount = sysDeadQueueLogService.archiveByDate(beforeDate);
            return R.ok(archivedCount);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

}
