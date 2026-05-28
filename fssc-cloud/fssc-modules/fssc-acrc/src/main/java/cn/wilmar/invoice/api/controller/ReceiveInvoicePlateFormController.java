package cn.wilmar.invoice.api.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.*;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.invoice.dto.*;
import cn.wilmar.invoice.dto.base.Result;
import cn.wilmar.invoice.rabbitmq.*;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "开票平台控制器")
@RestController
@RequestMapping("/receiveInvoicePlateForm")
public class ReceiveInvoicePlateFormController {

    private final RedConfirmOrderReqCallbackProducer redConfirmOrderReqCallbackProducer;

    private final AutoInvoiceCallbackProducer autoInvoiceCallbackProducer;

    private final SalesInvoiceCallbackProducer salesInvoiceCallbackProducer;

    private final ReceiveRedConfirmOrderInfoProducer receiveRedConfirmOrderInfoProducer;

    private final ManualInvoiceCallbackProducer manualInvoiceCallbackProducer;

    private final RedReversalCallbackProducer redReversalCallbackProducer;

    @Autowired
    public ReceiveInvoicePlateFormController(RedConfirmOrderReqCallbackProducer redConfirmOrderReqCallbackProducer, AutoInvoiceCallbackProducer autoInvoiceCallbackProducer, SalesInvoiceCallbackProducer salesInvoiceCallbackProducer, ReceiveRedConfirmOrderInfoProducer receiveRedConfirmOrderInfoProducer, ManualInvoiceCallbackProducer manualInvoiceCallbackProducer, RedReversalCallbackProducer redReversalCallbackProducer) {
        this.redConfirmOrderReqCallbackProducer = redConfirmOrderReqCallbackProducer;
        this.autoInvoiceCallbackProducer = autoInvoiceCallbackProducer;
        this.salesInvoiceCallbackProducer = salesInvoiceCallbackProducer;
        this.receiveRedConfirmOrderInfoProducer = receiveRedConfirmOrderInfoProducer;
        this.manualInvoiceCallbackProducer = manualInvoiceCallbackProducer;
        this.redReversalCallbackProducer = redReversalCallbackProducer;
    }

    @ApiOperation(value = "YL10032-红字确认单操作结果反馈")
    @ExiLog(title = "YL10032-红字确认单操作结果反馈", type = InterfaceType.OTHER)
    @PostMapping("/redConfirmOrderReqCallback")
    public R<Void> redConfirmOrderReqCallback(@RequestBody Result<RedConfirmOrderReqCallback> callback) {
        RabbitmqMessageEntity<Result<RedConfirmOrderReqCallback>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("YL10032-红字确认单操作结果反馈");
        messageEntity.setServiceUri("/receiveInvoicePlateForm/redConfirmOrderReqCallback");
        messageEntity.setSource(MuleHeaderContants.SYS_PYT);
        messageEntity.setRoutingKey(RedConfirmOrderReqCallbackConfig.ROUTING_KEY);
        messageEntity.setData(callback);
        redConfirmOrderReqCallbackProducer.sendMessage(messageEntity);
        return R.ok();
    }

    @ApiOperation(value = "YL10033-红字确认单反馈")
    @ExiLog(title = "YL10033-红字确认单反馈", type = InterfaceType.OTHER)
    @PostMapping("/receiveRedConfirmOrderInfo")
    public R<Void> receiveRedConfirmOrderInfo(@RequestBody RedConfirmOrderInfo callback) {
        RabbitmqMessageEntity<RedConfirmOrderInfo> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("YL10033-红字确认单反馈");
        messageEntity.setServiceUri("/receiveInvoicePlateForm/receiveRedConfirmOrderInfo");
        messageEntity.setSource(MuleHeaderContants.SYS_PYT);
        messageEntity.setRoutingKey(ReceiveRedConfirmOrderInfoConfig.ROUTING_KEY);
        messageEntity.setData(callback);
        receiveRedConfirmOrderInfoProducer.sendMessage(messageEntity);
        return R.ok();
    }

    @ApiOperation(value = "YL10020-4.0自动开具发票反馈")
    @ExiLog(title = "YL10020-4.0自动开具发票反馈", type = InterfaceType.OTHER)
    @PostMapping("/autoInvoiceCallback")
    public R<Void> autoInvoiceCallback(@RequestBody InvoiceCallback callback) {
        RabbitmqMessageEntity<InvoiceCallback> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("YL10020-4.0自动开具发票反馈");
        messageEntity.setServiceUri("/receiveInvoicePlateForm/autoInvoiceCallback");
        messageEntity.setSource(MuleHeaderContants.SYS_PYT);
        messageEntity.setRoutingKey(AutoInvoiceCallbackConfig.ROUTING_KEY);
        messageEntity.setData(callback);
        autoInvoiceCallbackProducer.sendMessage(messageEntity);
        return R.ok();
    }

    @ApiOperation(value = "YL10019-4.0销项发票反馈")
    @ExiLog(title = "YL10019-4.0销项发票反馈", type = InterfaceType.OTHER)
    @PostMapping("/salesInvoiceCallback")
    public R<Void> salesInvoiceCallback(@RequestBody SalesInvoiceCallback callback) {
        RabbitmqMessageEntity<SalesInvoiceCallback> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("YL10019-4.0销项发票反馈");
        messageEntity.setServiceUri("/receiveInvoicePlateForm/salesInvoiceCallback");
        messageEntity.setSource(MuleHeaderContants.SYS_PYT);
        messageEntity.setRoutingKey(SalesInvoiceCallbackConfig.ROUTING_KEY);
        messageEntity.setData(callback);
        salesInvoiceCallbackProducer.sendMessage(messageEntity);
        return R.ok();
    }

    @ApiOperation(value = "JC0012-业务单停留消息通知")
    @ExiLog(title = "JC0012-业务单停留消息通知", type = InterfaceType.OTHER)
    @PostMapping("/manualInvoiceCallback")
    public R<Void> manualInvoiceCallback(@RequestBody ManualInvoiceCallback callback) {
        RabbitmqMessageEntity<ManualInvoiceCallback> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("JC0012-业务单停留消息通知");
        messageEntity.setServiceUri("/receiveInvoicePlateForm/manualInvoiceCallback");
        messageEntity.setSource(MuleHeaderContants.SYS_PYT);
        messageEntity.setRoutingKey(ManualInvoiceCallbackConfig.ROUTING_KEY);
        messageEntity.setData(callback);
        manualInvoiceCallbackProducer.sendMessage(messageEntity);
        return R.ok();
    }

    @ApiOperation(value = "YL10021-4.0红冲/作废反馈")
    @ExiLog(title = "YL10021-4.0红冲/作废反馈", type = InterfaceType.OTHER)
    @PostMapping("/redReversalCallback")
    public R<Void> redReversalCallback(@RequestBody RedReversalCallback callback) {
        RabbitmqMessageEntity<RedReversalCallback> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("YL10021-4.0红冲/作废反馈");
        messageEntity.setServiceUri("/receiveInvoicePlateForm/redReversalCallback");
        messageEntity.setSource(MuleHeaderContants.SYS_PYT);
        messageEntity.setRoutingKey(RedReversalCallbackConfig.ROUTING_KEY);
        messageEntity.setData(callback);
        redReversalCallbackProducer.sendMessage(messageEntity);
        return R.ok();
    }
}
