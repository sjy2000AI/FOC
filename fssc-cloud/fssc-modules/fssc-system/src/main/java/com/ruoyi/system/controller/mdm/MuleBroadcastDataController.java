package com.ruoyi.system.controller.mdm;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqCustomerDataConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqMuleIBroadcastDataConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqVendorDataConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.system.api.domain.vo.MdmCustomerDataVO;
import com.ruoyi.system.api.domain.vo.MdmVendorDataVO;
import com.ruoyi.system.domain.vo.mdm.*;
import com.ruoyi.system.enums.mdm.MuleServiceNameEnum;
import com.ruoyi.system.rabbitmq.CustomerDataProducer;
import com.ruoyi.system.rabbitmq.MuleBroadcastDataProducer;
import com.ruoyi.system.rabbitmq.VendorDataProducer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 接收MULE分发的基础数据和关联关系数据
 * @date 2024/1/31 14:53
 */
@Api(tags = "MULE广播的主数据controller")
@RestController
@RequestMapping("/mdm")
@Slf4j
public class MuleBroadcastDataController {

    private final CustomerDataProducer customerDataProducer;
    private final VendorDataProducer vendorDataProducer;
    private final MuleBroadcastDataProducer broadcastDataProducer;

    @Autowired
    public MuleBroadcastDataController(CustomerDataProducer customerDataProducer, VendorDataProducer vendorDataProducer, MuleBroadcastDataProducer broadcastDataProducer) {
        this.customerDataProducer = customerDataProducer;
        this.vendorDataProducer = vendorDataProducer;
        this.broadcastDataProducer = broadcastDataProducer;
    }

    @ExiLog(title = "MDG客户主数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存客户主数据")
    @PostMapping("/customer")
    public R<Void> saveCustomerData(@RequestBody @Validated ValidateList<MdmCustomerDataVO> customerDataVOS) {
        //收到MULE推送的客户主数据后，直接丢给MQ处理
        RabbitmqMessageEntity<List<MdmCustomerDataVO>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("客户主数据");
        messageEntity.setServiceUri("/system/mdm/customer");
        messageEntity.setSource("MDG");
        messageEntity.setRoutingKey(RabbitmqCustomerDataConfig.ROUTING_KEY);
        messageEntity.setData(customerDataVOS);
        customerDataProducer.sendCustomerData(messageEntity);
        return R.ok();
    }

    @ExiLog(title = "MDG供应商主数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存供应商主数据")
    @PostMapping("/vendor")
    public R<Void> saveVendorData(@RequestBody @Validated ValidateList<MdmVendorDataVO> vendorDataVOS) {
        //收到MULE推送的客户主数据后，直接丢给MQ处理
        RabbitmqMessageEntity<List<MdmVendorDataVO>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceName("客户主数据");
        messageEntity.setServiceUri("/system/mdm/vendor");
        messageEntity.setSource("MDG");
        messageEntity.setRoutingKey(RabbitmqVendorDataConfig.ROUTING_KEY);
        messageEntity.setData(vendorDataVOS);
        vendorDataProducer.send(messageEntity);
        return R.ok();
    }

    @ExiLog(title = "MDG物料主数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存物料主数据")
    @PostMapping("/material")
    public R<Void> saveMaterialData(@RequestBody @Validated ValidateList<SapMaterialIdoc> list) {
        //收到MULE推送的SAP物料主数据后，直接丢给MQ处理
        RabbitmqMessageEntity<List<SapMaterialIdoc>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_SAP_MAT);
        messageEntity.setServiceName("SapMaterialIdoc");
        messageEntity.setServiceDescription("SAP物料数据");
        messageEntity.setServiceUri("/system/mdm/material");
        messageEntity.setSource("SAP");
        messageEntity.setData(list);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * @MethodName: saveSapDelvoData
     * @Description: 保存SAP提单数据
     * @Author: yangmingrui
     * @Date: 2024/2/21 16:28
     * @param: input
     * @return: com.ruoyi.common.core.domain.R
     */
    @ExiLog(title = "SAP提单数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存SAP提单数据")
    @PostMapping("/delvoData")
    public R<Void> saveSapDelvoData(@RequestBody @Validated ValidateList<SapDelvoIdoc> list) {
        //收到MULE推送的SAP提单数据后，直接丢给MQ处理
        RabbitmqMessageEntity<List<SapDelvoIdoc>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_SAP_DELVO);
        messageEntity.setServiceName("SapDelvoIdoc");
        messageEntity.setServiceDescription("SAP提单数据");
        messageEntity.setServiceUri("/system/mdm/delvoData");
        messageEntity.setSource("SAP");
        messageEntity.setData(list);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * @MethodName: saveSapSoData
     * @Description: 保存SAP销售订单数据
     * @Author: yangmingrui
     * @Date: 2024/2/21 17:47
     * @param: input
     * @return: com.ruoyi.common.core.domain.R
     */
    @ExiLog(title = "SAP销售订单数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存SAP销售订单数据")
    @PostMapping("/salesOrderData")
    public R<Void> saveSapSoData(@RequestBody @Validated ValidateList<SapSoIdoc> list) {
        //收到MULE推送的SAP销售订单数据后，直接丢给MQ处理
        RabbitmqMessageEntity<List<SapSoIdoc>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_SAP_SO);
        messageEntity.setServiceName("SapSoIdoc");
        messageEntity.setServiceDescription("SAP销售订单数据");
        messageEntity.setServiceUri("/system/mdm/salesOrderData");
        messageEntity.setSource("SAP");
        messageEntity.setData(list);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    @ExiLog(title = "SAP系统发票数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存SAP系统发票数据")
    @PostMapping("/invoiceData")
    public R<Void> saveSapInvoiceData(@RequestBody @Validated ValidateList<SapInvoiceIdoc> list) {
        //收到MULE推送的SAP系统发票数据后，直接丢给MQ处理
        RabbitmqMessageEntity<List<SapInvoiceIdoc>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_SAP_INVOICE);
        messageEntity.setServiceName("SapInvoiceIdoc");
        messageEntity.setServiceDescription("SAP系统发票数据");
        messageEntity.setServiceUri("/system/mdm/invoiceData");
        messageEntity.setSource("SAP");
        messageEntity.setData(list);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * 接收MULE广播的基础项数据
     *
     * @param request 基础项数据
     * @return: com.ruoyi.common.core.domain.R
     * @author: zhanliangliang
     * @time: 2024/1/31 15:43
     */
    @ExiLog(title = "MDG基础项数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存MULE广播的基础项数据")
    @PostMapping("/basicData")
    public R<Void> receiveBasicData(@RequestBody @Validated BasicAndRelationDataRequest request) {
        RabbitmqMessageEntity<BasicAndRelationDataRequest> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_BASIC);
        messageEntity.setServiceName(request.getServiceName());
        messageEntity.setServiceDescription(MuleServiceNameEnum.getServiceDescriptionByServiceName(request.getServiceName()));
        messageEntity.setServiceUri("/system/mdm/basicData");
        messageEntity.setSource("SAP");
        messageEntity.setData(request);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * 接收MULE广播的关联关系数据
     *
     * @param request 关联关系数据
     * @return: com.ruoyi.common.core.domain.R
     * @author: zhanliangliang
     * @time: 2024/1/31 16:01
     */
    @ExiLog(title = "MDG关联关系数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "保存MULE广播的关联关系数据")
    @PostMapping("/relationData")
    public R<Void> receiveRelationData(@RequestBody BasicAndRelationDataRequest request) {
        log.info("MULE广播的关联关系数据保存队列收到数据{},数据量{}", request.getServiceName(), request.getBody().size());
        RabbitmqMessageEntity<BasicAndRelationDataRequest> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_RELATION);
        messageEntity.setServiceName(request.getServiceName());
        messageEntity.setServiceDescription(MuleServiceNameEnum.getServiceDescriptionByServiceName(request.getServiceName()));
        messageEntity.setServiceUri("/system/mdm/relationData");
        messageEntity.setSource("SAP");
        messageEntity.setData(request);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * 接收SAP IDOC推送的HR员工信息
     *
     * @param mdmHrEmplVOS HR员工信息list
     * @return: com.ruoyi.common.core.domain.R
     * @author: zhanliangliang
     * @time: 2024/3/9 17:20
     */
    @ExiLog(title = "HR员工主数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "接收SAP HR员工信息", httpMethod = "POST")
    @PostMapping("/hr-user")
    public R<Void> receiveHrUser(@RequestBody @Validated ValidateList<MdmHrEmplVO> mdmHrEmplVOS) {
        RabbitmqMessageEntity<List<MdmHrEmplVO>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_HR_USER);
        messageEntity.setServiceName("sapHrUser");
        messageEntity.setServiceDescription("SAP HR员工信息");
        messageEntity.setServiceUri("/system/mdm/hr-user");
        messageEntity.setSource("SAP");
        messageEntity.setData(mdmHrEmplVOS);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * 接收SAP IDOC推送的HR组织信息
     *
     * @param mdmHrOrgVOS HR组织信息list
     * @return: com.ruoyi.common.core.domain.R
     * @author: zhanliangliang
     * @time: 2024/3/9 17:22
     */
    @ExiLog(title = "HR组织主数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "接收SAP HR组织信息", httpMethod = "POST")
    @PostMapping("/hr-org")
    public R<Void> receiveHrOrg(@RequestBody @Validated ValidateList<MdmHrOrgVO> mdmHrOrgVOS) {
        RabbitmqMessageEntity<List<MdmHrOrgVO>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_HR_ORG);
        messageEntity.setServiceName("sapHrOrg");
        messageEntity.setServiceDescription("SAP HR组织信息");
        messageEntity.setServiceUri("/system/mdm/hr-org");
        messageEntity.setSource("SAP");
        messageEntity.setData(mdmHrOrgVOS);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * 接收IAM推送的员工信息
     *
     * @param request IAM员工信息
     * @return com.ruoyi.common.core.domain.R
     * @author zhoum
     * @date 2024年8月2日 15:33:53
     */
    @ExiLog(title = "IAM员工数据", type = InterfaceType.IAM_USER)
    @ApiOperation(value = "接收SAP HR员工信息", httpMethod = "POST")
    @PostMapping("/iam-user")
    public R<Void> receiveIamUser(@RequestBody @Validated IamUserDataRequest request) {
        RabbitmqMessageEntity<String> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_IAM_USER);
        messageEntity.setServiceName("IamUser");
        messageEntity.setServiceDescription("IAM 员工信息");
        messageEntity.setServiceUri("/system/mdm/iam-user");
        messageEntity.setSource("IAM");
        messageEntity.setData(request.getEncryptBody());
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

    /**
     * 接收MULE广播SAP金税发票VAT数据
     *
     * @param list 金税发票VAT数据
     * @return com.ruoyi.common.core.domain.R
     */
    @ExiLog(title = "SAP金税发票VAT数据", type = InterfaceType.SAP_MDM)
    @ApiOperation(value = "接收SAP金税发票VAT数据")
    @PostMapping("/vatInvoiceData")
    public R<Void> saveVatInvoiceData(@RequestBody @Validated ValidateList<SapVatInvoiceIdoc> list) {
        //收到MULE推送的SAP金税发票VAT数据后，直接丢给MQ处理
        RabbitmqMessageEntity<List<SapVatInvoiceIdoc>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqMuleIBroadcastDataConfig.ROUTING_KEY_SAP_VAT_INVOICE);
        messageEntity.setServiceName("SapVatInvoiceIdoc");
        messageEntity.setServiceDescription("SAP金税发票VAT数据");
        messageEntity.setServiceUri("/system/mdm/vatInvoiceData");
        messageEntity.setSource("SAP");
        messageEntity.setData(list);
        broadcastDataProducer.receiveBroadcastData(messageEntity);
        return R.ok();
    }

}
