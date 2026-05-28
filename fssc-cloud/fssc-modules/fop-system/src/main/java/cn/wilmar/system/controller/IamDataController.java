package cn.wilmar.system.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.system.config.RabbitmqFocIamConfig;
import cn.wilmar.system.domain.vo.iam.IamUserDataRequest;
import cn.wilmar.system.rabbitmq.MuleIamDataProducer;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "MULE IAM广播的主数据controller")
@RestController
@RequestMapping("/mule")
public class IamDataController {

    private final MuleIamDataProducer iamDataProducer;
    @Autowired
    public IamDataController(MuleIamDataProducer iamDataProducer) {
        this.iamDataProducer = iamDataProducer;
    }

    /**
     * 接收IAM推送的员工信息
     *
     * @param request IAM员工信息
     * @author shijunyi
     */
    @ExiLog(title = "IAM员工数据", type = InterfaceType.IAM_USER)
    @ApiOperation(value = "接收IAM员工信息", httpMethod = "POST")
    @PostMapping("/iam-user")
    public R<Void> receiveIamUser(@RequestBody @Validated IamUserDataRequest request) {
        RabbitmqMessageEntity<String> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqFocIamConfig.ROUTING_KEY_IAM_USER);
        messageEntity.setServiceName("IamUser");
        messageEntity.setServiceDescription("IAM 员工信息");
        messageEntity.setServiceUri("/fop-system/iam/iam-user");
        messageEntity.setSource("IAM");
        messageEntity.setData(request.getEncryptBody());
        iamDataProducer.receiveIamData(messageEntity);
        return R.ok();
    }
}
