package cn.wilmar.diff.controller;

import cn.hutool.core.date.DateUtil;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import cn.wilmar.diff.constant.KmisConstant;
import cn.wilmar.diff.constant.MessageConstant;
import cn.wilmar.diff.domain.dto.KmisPsactMessageDto;
import cn.wilmar.diff.domain.vo.KmisCustomerSerialVo;
import cn.wilmar.diff.domain.vo.KmisPriceActivityOrderVo;
import cn.wilmar.diff.domain.vo.KmisPriceStrategyVo;
import cn.wilmar.diff.service.IMdmKmisCsService;
import cn.wilmar.diff.service.IMdmKmisPsService;
import cn.wilmar.diff.service.IMdmKmisPsactService;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Description: 同步KMIS主数据接口
 * @Author: xinpu
 * @Date: 2024-01-26 14:07
 * @Version: v1.0
 **/
@Api(tags = "同步KMIS主数据接口")
@RestController
@RequestMapping("/kmisMasterData")
public class KmisMasterDataController extends BaseController {
    private final IMdmKmisCsService csService;
    private final IMdmKmisPsService psService;
    private final IMdmKmisPsactService psactService;

    @Autowired
    public KmisMasterDataController(IMdmKmisCsService csService,
                                    IMdmKmisPsService psService,
                                    IMdmKmisPsactService psactService) {
        this.csService = csService;
        this.psService = psService;
        this.psactService = psactService;
    }

    @ExiLog(title = "KMIS厂编主数据", type = InterfaceType.KMIS_MDM)
    @ApiOperation(value = "同步厂编接口", httpMethod = "POST")
    @PostMapping("/customerSerial")
    public R<T> synchCustomerSerial(@ApiParam(name = "请求表头", value = "传输id")
                                    @RequestHeader Map<String, String> headers,
                                    @ApiParam(name = "data", value = "厂编数据", required = true)
                                    @RequestBody KmisCustomerSerialVo data) {
        // 新建线程处理数据，改为mq处理
        data.setTransId(headers.get(MuleHeaderContants.TRANS_ID));
        csService.receiveData(data);
        int headSize = data.getHeaders().size();
        int itemSize = data.getItems().size();
        // 返回接收和分析数据消息：接收时间：{0};；接收数据信息：共{}条表头数据，共{}条行项目数据。
        return R.ok(null,
                MessageUtil.getMessageParam(MessageConstant.MULE_KMIS_CS_RECEIVED_SUCCESS,
                        DateUtil.now(),
                        headSize,
                        itemSize));
    }

    @ExiLog(title = "KMIS价策单主数据", type = InterfaceType.KMIS_MDM)
    @ApiOperation(value = "同步价策单", httpMethod = "POST")
    @PostMapping("/priceStrategy")
    public R<T> synchPriceStrategy(@ApiParam(name = "请求表头", value = "传输id")
                                   @RequestHeader Map<String, String> headers,
                                   @ApiParam(name = "data", value = "价策单数据", required = true)
                                   @RequestBody KmisPriceStrategyVo data) {
        // 新建线程处理数据，改为mq处理
        data.setTransId(headers.get(MuleHeaderContants.TRANS_ID));
        psService.receiveData(data);
        int itemSize = data.getPricing().size();
        // 接收时间：{0};；接收数据信息：共{}条行项目数据。
        return R.ok(null,
                MessageUtil.getMessageParam(MessageConstant.MULE_KMIS_PS_RECEIVED_SUCCESS,
                        DateUtil.now(),
                        itemSize));

    }

    @ExiLog(title = "KMIS价差类活动单主数据", type = InterfaceType.KMIS_MDM)
    @ApiOperation(value = "同步价差类活动单", httpMethod = "POST")
    @PostMapping("/priceActivityOrder")
    public R<List<KmisPsactMessageDto>> synchPriceActivityOrder(@ApiParam(name = "transId", value = "传输id", required = true)
                                                                @RequestHeader Map<String, String> headers,
                                                                @ApiParam(name = "data", value = "价差类活动单数据", required = true)
                                                                @RequestBody ValidateList<KmisPriceActivityOrderVo> data) {
        return R.ok(psactService.saveAndUpdatePsactData(data, headers.get(MuleHeaderContants.TRANS_ID)));
    }

    @ApiOperation(value = "根据业务单号，查询可关联价策", httpMethod = "POST")
    @PostMapping("/spreadPs")
    public R<List<MdmKmisPs>> searchPriceStrategy(@ApiParam(name = "filter", value = "价策查询条件")
                                                  @RequestBody SpreadPsFilterVo filter) {
        if (KmisConstant.VKORG_YJSO.equals(filter.getVkorg())) {
            return R.ok(psactService.searchYjsoRppiData(filter));
        }
        return R.ok(psService.searchRppiData(filter));
    }
}