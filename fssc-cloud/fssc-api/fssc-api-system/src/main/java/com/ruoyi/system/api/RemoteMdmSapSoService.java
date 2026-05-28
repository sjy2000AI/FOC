package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapSoHead;
import com.ruoyi.system.api.domain.MdmSapSoItem;
import com.ruoyi.system.api.domain.MdmSapSoItemCond;
import com.ruoyi.system.api.domain.vo.AcrcLoanSoDataDto;
import com.ruoyi.system.api.factory.RemoteMdmSapSoFallbackFactory;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api
 * @InterfaceName: RemoteMdmSapSoService
 * @Description: SAP销售订单服务
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 16:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 16:57
 * @Comments: SAP销售订单服务
 * @version: V1.0
 */
@FeignClient(contextId = "remoteMdmSapSoService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteMdmSapSoFallbackFactory.class)
public interface RemoteMdmSapSoService {

    /**
     * @MethodName: getSapSoHead
     * @Description: 查询SAP销售订单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 17:07
     * @param: vkorg
     * @param: vbeln
     * @param: kunnr
     * @param: spart
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoHead>>
     */
    @GetMapping("/mdmSapSo/salesOrderHead")
    R<List<MdmSapSoHead>> getSapSoHead(
            @RequestParam(value = "vkorg", required = false) String vkorg,
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestParam(value = "kunnr", required = false) String kunnr,
            @RequestParam(value = "spart", required = false) String spart,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapSoItem
     * @Description: 查询SAP销售订单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/3/7 14:10
     * @param: vbeln
     * @param: posnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoItem>>
     */
    @GetMapping("/mdmSapSo/salesOrderItem")
    R<List<MdmSapSoItem>> getSapSoItem(
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestParam(value = "posnr", required = false) String posnr,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);


    @PostMapping("/mdmSapSo/salesOrderItemByList")
    R<List<MdmSapSoItem>> getSapSoItemByList(
            @RequestBody List<String> vbelnList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapSoItemCond
     * @Description: 查询SAP销售订单定价信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 17:09
     * @param: vbeln
     * @param: kposn
     * @param: kschl
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoItemCond>>
     */
    @GetMapping("/mdmSapSo/salesOrderItemCond")
    R<List<MdmSapSoItemCond>> getSapSoItemCond(
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestParam(value = "kposn", required = false) String kposn,
            @RequestParam(value = "kschl", required = false) String kschl,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapSoItemCondByVbelnList
     * @Description: 查询SAP销售订单定价信息
     * @Author: yangmingrui
     * @Date: 2024/2/23 17:55
     * @param: vbelnList
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoItemCond>>
     */
    @PostMapping("/mdmSapSo/salesOrderItemCondByVbelnList")
    R<List<MdmSapSoItemCond>> getSapSoItemCondByVbelnList(
            @RequestBody List<String> vbelnList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据销售订单号查询借贷项销售数据", notes = "销售订单抬头数据，行项目数据和定价数据", httpMethod = "POST")
    @PostMapping("/mdmSapSo/acrcLoanSoData")
    R<List<AcrcLoanSoDataDto>> getAcrcLoanSoData(@ApiParam(value = "vbelnList", name = "销售订单号清单", required = true)
                                                 @RequestBody List<String> vbelnList,
                                                 @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoHeadByVbelnList
     * @Description: 根据销售订单list查询SAP销售订单抬头
     * @Author: yangmingrui
     * @Date: 2024/7/30 21:24
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoHead>>
     */
    @ApiOperation(value = "根据销售订单list查询SAP销售订单抬头", notes = "根据销售订单list查询SAP销售订单抬头", httpMethod = "POST")
    @PostMapping("/mdmSapSo/headByVbelnList")
    R<List<MdmSapSoHead>> getSapDelvoHeadByVbelnList(@RequestBody List<String> vbelnList,
                                                     @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
