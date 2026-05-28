package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.EsbReturnMsg;
import cn.wilmar.acrc.domain.ResponseResult;
import cn.wilmar.acrc.domain.vo.XforceFinancialDataVO;
import cn.wilmar.acrc.rabbitmq.AcrcBatchProducer;
import cn.wilmar.acrc.service.IAcrcXforceFiDataService;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcBatchConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: AcrcXforceFiDataController
 * @Description: 云砺财务数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 16:15
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 16:15
 * @Comments: 云砺财务数据处理
 * @version: V1.0
 */
@RestController
@RequestMapping("/XforceFiData")
@Api(tags = "云砺财务数据接口")
@Slf4j
public class AcrcXforceFiDataController extends BaseController {

    private final IAcrcXforceFiDataService xforceFiDataService;
    private final AcrcBatchProducer acrcBatchProducer;

    @Autowired
    public AcrcXforceFiDataController(IAcrcXforceFiDataService xforceFiDataService,
                                      AcrcBatchProducer acrcBatchProducer){
        this.xforceFiDataService = xforceFiDataService;
        this.acrcBatchProducer = acrcBatchProducer;
    }

    @ExiLog(title = "云砺财务数据", type = InterfaceType.MARKET_DATA)
    @ApiOperation(value = "接收云砺财务数据", notes = "接收云砺抓取的客户财务基础数据", httpMethod = "POST")
    @PostMapping("/basisData")
    public EsbReturnMsg receiveXforceFiData(HttpServletRequest request, @RequestBody XforceFinancialDataVO xforceFinancialData) {
        EsbReturnMsg esbReturnMsg = new EsbReturnMsg();
        ResponseResult result = new ResponseResult();
        result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
        result.setResponseDesc("数据接收成功！");

        try {
            String transId = request.getHeader(MuleHeaderContants.TRANS_ID);
            String sourceSysId = request.getHeader(MuleHeaderContants.SOURCE_SYS_ID);
            List<String> checkList = xforceFiDataService.checkXforceFiData(transId, sourceSysId, xforceFinancialData);
//            log.info("接收云砺财务数据校验信息{}", checkList);
            if(CollUtil.isEmpty(checkList)){
                //赋值transId
                xforceFinancialData.setTransId(transId);
                xforceFinancialData.setSourceSysId(sourceSysId);
//                log.info("接收云砺财务数据信息{}", xforceFinancialData);
                //RabbitMQ处理，自动匹配
                RabbitmqMessageEntity<XforceFinancialDataVO> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(xforceFinancialData);
                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_XFORCE_FI_DATA);
                acrcBatchProducer.sendMessage(messageEntity);
            }else{
                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                result.setResponseDesc(checkList.toString());
            }
            esbReturnMsg.setRspRslt(result);
            return esbReturnMsg;
        } catch (Exception e) {
            ResponseResult response = esbReturnMsg.getRspRslt();
            response = ObjectUtil.isEmpty(response) ? new ResponseResult() : response;
            String resMsg = response.getResponseDesc();
            String message = e.getMessage();
            response.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
            response.setResponseDesc(resMsg + message);
            esbReturnMsg.setRspRslt(response);
            log.error("接收云砺财务数据报错，异常信息：{}", e.toString());
        }
        return esbReturnMsg;
    }
}
