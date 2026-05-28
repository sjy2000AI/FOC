package cn.wilmar.voucher.api;

import cn.wilmar.voucher.api.domain.BussDataBase;
import cn.wilmar.voucher.api.domain.BussOperatorDto;
import cn.wilmar.voucher.api.factory.RemoteVoucherFallbackFactory;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 主数据管理服务远程调用
 * @date 2025/8/29 13:42
 */
@FeignClient(contextId = "RemoteVoucherService", value = ServiceNameConstants.VOUCHER_SERVICE, fallbackFactory = RemoteVoucherFallbackFactory.class)
public interface RemoteVoucherService {
    @ApiOperation(value = "接收业务单据数据")
    @PostMapping("/buss/revBussData")
    R<Void> revBussData(@RequestBody BussDataBase bussDataBase);

    @ApiOperation(value = "接收业务单据操作指令")
    @PostMapping("/buss/revBussOpr")
    R<Void> revBussOpr(@RequestBody BussOperatorDto bussOperatorDto);

    @ApiOperation(value = "是否允许删除凭证数据")
    @PostMapping("/buss/isAllowedDelete")
    R<Boolean> isAllowedDelete(@RequestParam("uuid") String uuid);
}
