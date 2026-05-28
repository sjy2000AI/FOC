package cn.wilmar.voucher.api.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqBussOprConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqSapCallbackVoucherConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqVoucherConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.voucher.api.domain.BussOperatorDto;
import cn.wilmar.voucher.domain.BussDataBase;
import cn.wilmar.voucher.domain.VoucherDataInfo;
import cn.wilmar.voucher.dto.VoucherPostingResultDTO;
import cn.wilmar.voucher.enums.VoucherStatusEnum;
import cn.wilmar.voucher.rabbitmq.ReceiveBussDataProducer;
import cn.wilmar.voucher.rabbitmq.ReceiveBussOprProducer;
import cn.wilmar.voucher.rabbitmq.SapCallbackVoucherProducer;
import cn.wilmar.voucher.service.IVoucherDataInfoService;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 接收业务数据controller
 */
@Api(tags = "接收业务数据controller")
@RestController
@RequestMapping("/buss")
@Slf4j
public class ReceiveBussDataController {
    private final ReceiveBussDataProducer receiveBussDataProducer;
    private final SapCallbackVoucherProducer sapCallbackVoucherProducer;
    private final ReceiveBussOprProducer receiveBussOprProducer;
    private final IVoucherDataInfoService voucherDataInfoService;

    @Autowired
    public ReceiveBussDataController(ReceiveBussDataProducer receiveBussDataProducer, ReceiveBussOprProducer receiveBussOprProducer, SapCallbackVoucherProducer sapCallbackVoucherProducer, IVoucherDataInfoService voucherDataInfoService) {
        this.receiveBussDataProducer = receiveBussDataProducer;
        this.sapCallbackVoucherProducer = sapCallbackVoucherProducer;
        this.receiveBussOprProducer = receiveBussOprProducer;
        this.voucherDataInfoService = voucherDataInfoService;
    }

    @ExiLog(title = "接收业务单据数据", type = InterfaceType.SAP_VOUCHER)
    @ApiOperation(value = "接收业务单据数据")
    @PostMapping("/revBussData")
    public R<Void> revBussData(@RequestBody BussDataBase bussDataBase) {
        RabbitmqMessageEntity<BussDataBase> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("接收业务单据数据");
        messageEntity.setServiceUri("/voucher/buss/revBussData");
        messageEntity.setSource(MuleHeaderContants.SYS_SAP);
        messageEntity.setRoutingKey(RabbitmqVoucherConfig.ROUTING_KEY_VOUCHER_BUSS_DATA);
        messageEntity.setData(bussDataBase);
        receiveBussDataProducer.send(messageEntity);
        return R.ok();
    }

    @ExiLog(title = "接收业务单据操作指令", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "接收业务单据操作指令")
    @PostMapping("/revBussOpr")
    public R<Void> revBussOpr(@RequestBody BussOperatorDto bussOperatorDto) {
        RabbitmqMessageEntity<BussOperatorDto> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("接收业务单据操作指令");
        messageEntity.setServiceUri("/voucher/buss/revBussOpr");
        messageEntity.setSource(MuleHeaderContants.SYS_SAP);
        messageEntity.setRoutingKey(RabbitmqBussOprConfig.ROUTING_KEY_VOUCHER_BUSS_OPR);
        messageEntity.setData(bussOperatorDto);
        receiveBussOprProducer.send(messageEntity);
        return R.ok();
    }

    /**
     * SAP推送记账结果给记账引擎
     */
    @ExiLog(title = "SAP推送记账结果给记账引擎", type = InterfaceType.SAP_CALLBACK_VOUCHER)
    @ApiOperation(value = "SAP推送记账结果给记账引擎", httpMethod = "POST")
    @PostMapping("/revSapVoucherResult")
    public R<Void> revSapVoucherResult(@RequestBody List<VoucherPostingResultDTO> voucherPostingResultDTOList) {
        RabbitmqMessageEntity<List<VoucherPostingResultDTO>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("SAP推送记账结果给记账引擎");
        messageEntity.setServiceUri("/voucher/buss/revSapVoucherResult");
        messageEntity.setSource(MuleHeaderContants.SYS_SAP);
        messageEntity.setRoutingKey(RabbitmqSapCallbackVoucherConfig.SAP_VOUCHER_RESULT_CALLBACK_ROUTING_KEY);
        messageEntity.setData(voucherPostingResultDTOList);
        sapCallbackVoucherProducer.send(messageEntity);
        return R.ok();
    }

    /**
     * 是否允许删除凭证数据
     */
    @ExiLog(title = "是否允许删除凭证数据", type = InterfaceType.SAP_CALLBACK_VOUCHER)
    @ApiOperation(value = "是否允许删除凭证数据", httpMethod = "POST")
    @PostMapping("/isAllowedDelete")
    public R<Boolean> isAllowedDelete(@RequestParam("uuid") String uuid) {
        VoucherDataInfo voucherDataInfo = voucherDataInfoService.lambdaQuery()
                .eq(VoucherDataInfo::getUuid, uuid)
                .one();
        if (Objects.isNull(voucherDataInfo)) {
            return R.ok(false);
        }
        if (StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.PUSHING.getCode())
                || StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.ACCOUNTING.getCode())) {
            return R.ok(false);
        }
        if (StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.GEN_FAIL.getCode())
                || StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.NON_PUSH.getCode())
                || StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.ACCOUNT_FAIL.getCode())
                || StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.PUSH_FAIL.getCode())) {
            return R.ok(true);
        }
        if (StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.ACCOUNT_SUCCESS.getCode())) {
            return R.fail("凭证已生成并推送记账成功");
        }
        return R.ok(false);
    }
}
