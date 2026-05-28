package com.ruoyi.system.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqSapIdocStatusConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import com.ruoyi.system.rabbitmq.SapIdocStatusProducer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 统一接收SAP IDOC的异步返回状态
 * @date 2024/3/24 10:13
 */
@Api(tags = "统一接收SAP IDOC的异步返回状态")
@Slf4j
@RestController
@RequestMapping("/sap-idoc")
public class SapIdocStatusController {

    private final SapIdocStatusProducer sapIdocStatusProducer;

    @Autowired
    public SapIdocStatusController(SapIdocStatusProducer sapIdocStatusProducer) {
        this.sapIdocStatusProducer = sapIdocStatusProducer;
    }

    @ExiLog(title = "SAP IDOC的异步状态返回", type = InterfaceType.SAP_STATUS)
    @ApiOperation(value = "统一接收SAP IDOC的异步返回状态")
    @PostMapping("/status")
    public R receiveSapIdocStatus(@RequestHeader Map<String, String> header,
                                  @ApiParam(name = "body", value = "IDOC返回的结构")
                                  @RequestBody List<SapIdocStatusData> body) {
        RabbitmqMessageEntity<List<SapIdocStatusData>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName(header.get(MuleHeaderContants.SERVICE_NAME));
        messageEntity.setServiceDescription("SAP IDOC状态返回");
        messageEntity.setServiceUri("/system/sap-idoc/status");
        messageEntity.setSource("SAP");
        messageEntity.setRoutingKey(RabbitmqSapIdocStatusConfig.ROUTING_KEY);
        messageEntity.setData(body);
        log.info("接收SAP IDOC状态异步返回信息数据：{}", body);
        sapIdocStatusProducer.receiveSapIdocStatus(messageEntity);
        return R.ok();
    }
}
