package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.service.IAcrcVoucherService;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: VoucherController
 * @Description: 记账凭证处理Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-11-03 13:30
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-03 13:30
 * @Comments: 记账凭证处理Controller
 * @version: V1.0
 */
@Api(tags = "对账平台记账凭证处理接口")
@RestController
@RequestMapping("/voucher")
@Slf4j
public class VoucherController {

    private final IAcrcVoucherService acrcVoucherService;

    @Autowired
    public VoucherController(IAcrcVoucherService acrcVoucherService) {
        this.acrcVoucherService = acrcVoucherService;
    }

    /**
     * @MethodName: receiveVoucher
     * @Description: 接收并更新对账平台记账凭证数据
     * @Author: yangmingrui
     * @Date: 2025/11/3 14:32
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ExiLog(title = "记账引擎返回结果", type = InterfaceType.SAP_VOUCHER)
    @ApiOperation(value = "更新对账平台记账凭证数据", httpMethod = "POST")
    @PostMapping
    public R<Boolean> receiveVoucher(@ApiParam(name = "data", value = "记账凭证数据", required = true)
                                         @RequestBody PushBussSysDataDto data){
        if(acrcVoucherService.receiveVoucher( data)){
            return R.ok(true, "更新对账平台记账凭证成功！");
        }else{
            return R.fail(false, "更新对账平台记账凭证失败！");
        }
    }

}
