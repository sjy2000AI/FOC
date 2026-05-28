package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapOrderReason;
import com.ruoyi.system.api.factory.RemoteSapOrderReasonFallbakFactory;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api
 * @InterfaceName: RemoteSapOrderReasonService
 * @Description: SAP订单原因远程服务
 * @Author: yangmingrui
 * @CreateAt: 2024-02-22 15:18
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-22 15:18
 * @Comments: SAP订单原因远程服务
 * @version: V1.0
 */
@FeignClient(contextId = "remoteSapOrderReasonService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteSapOrderReasonFallbakFactory.class)
public interface RemoteSapOrderReasonService {

    /**
     * @MethodName: getSapOrderReason
     * @Description: 查询SAP订单原因信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 15:27
     * @param: augru
     * @param: yx
     * @param: yxjd
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapOrderReason>>
     */
    @ApiOperation(value = "查询SAP订单原因信息", notes = "根据filter查询SAP订单原因信息", httpMethod = "GET")
    @GetMapping("/mdmSapOrderReason/orderReason")
    R<List<MdmSapOrderReason>> getSapOrderReason(
            @ApiParam(value = "订单原因") @RequestParam(value = "augru", required = false) String augru,
            @ApiParam(value = "营销公司可选") @RequestParam(value = "yx", required = false) String yx,
            @ApiParam(value = "营销公司借贷可选") @RequestParam(value = "yxjd", required = false) String yxjd,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: listAll
     * @Description: 查询全部SAP订单原因信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 15:27
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapOrderReason>>
     */
    @ApiOperation(value = "查询全部SAP订单原因信息", notes = "查询全部SAP订单原因信息", httpMethod = "GET")
    @GetMapping("/mdmSapOrderReason/orderReasonAll")
    R<List<MdmSapOrderReason>> listAll(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
