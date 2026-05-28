package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
import com.ruoyi.system.api.domain.vo.AcrcLoanInvoiceDataDto;
import com.ruoyi.system.api.factory.RemoteMdmSapInvoiceFallbackFactory;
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
 * @InterfaceName: RemoteMdmSapInvoiceService
 * @Description: SAP系统发票服务
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 16:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 16:57
 * @Comments: SAP系统发票服务
 * @version: V1.0
 */
@FeignClient(contextId = "remoteMdmSapInvoiceService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteMdmSapInvoiceFallbackFactory.class)
public interface RemoteMdmSapInvoiceService {

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 查询SAP系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/2 11:12
     * @param: vkorg
     * @param: vbeln
     * @param: kunag
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @GetMapping("/mdmSapInvoice/invoiceHead")
    R<List<MdmSapInvoiceHead>> getSapInvoiceHead(
            @RequestParam(value = "vkorg", required = false) String vkorg,
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestParam(value = "kunag", required = false) String kunag,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapInvoiceItem
     * @Description: 查询SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/2 11:15
     * @param: vbeln
     * @param: posnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceItem>>
     */
    @GetMapping("/mdmSapInvoice/invoiceItem")
    R<List<MdmSapInvoiceItem>> getSapInvoiceItem(
            @RequestParam(value = "invoice", required = false) String invoice,
            @RequestParam(value = "posnr", required = false) String posnr,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);


    /**
     * @MethodName: getSapInvoiceItemListByVbelnList
     * @Description: 根据vbelnList查询SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/23 17:57
     * @param: vbelnList
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceItem>>
     */
    @PostMapping("/mdmSapInvoice/invoiceItemListByVbelnList")
    R<List<MdmSapInvoiceItem>> getSapInvoiceItemListByVbelnList(
            @RequestBody List<String> vbelnList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 查询SAP系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/4/16 11:51
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "查询SAP系统发票抬头信息", notes = "根据filter查询SAP系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/queryInvoiceHead")
    R<List<MdmSapInvoiceHead>> getSapInvoiceHead(
            @RequestBody MdmSapInvoiceHead filter,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据系统发票号查询SAP系统发票行项目对账数据", notes = "根据发票类型处理折后含税金额的正负", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/invoiceItemBatchData")
    R<List<MdmSapInvoiceItem>> getSapInvoiceItemBatchData(@RequestBody List<String> invoiceList, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @Description: 根据提单号查询SAP系统发票抬头信息
     * @param: bolNoList 提单号清单
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     * @Author: xinpu
     * @Date: 2024-04-16 9:51
     */
    @PostMapping("/mdmSapInvoice/invoiceStatus")
    R<List<MdmSapInvoiceHead>> getSapInvoiceStatusByBolNo(
            @RequestBody List<String> bolNoList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getInvoiceItemByDelvo
     * @Description: 根据提单号查询PGI状态和开票状态
     * @Author: yangmingrui
     * @Date: 2024/4/22 22:31
     * @param: delvoList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceItem>>
     */
    @PostMapping("/mdmSapInvoice/InvoiceItemByDelvo")
    R<List<MdmSapInvoiceItem>> getInvoiceItemByDelvo(
            @RequestBody List<MdmSapDelvoItem> delvoList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 根据系统发票号查询系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/6/14 9:56
     * @param: invoiceList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "根据系统发票号查询系统发票抬头信息", notes = "查询系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/invoiceHead")
    R<List<MdmSapInvoiceHead>> getSapInvoiceHead(
            @RequestBody List<String> invoiceList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source) ;

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 获取被冲销的系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/6/14 9:56
     * @param: invoiceList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "获取被冲销的系统发票信息", notes = "查询系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/writeOffIvHead")
    R<List<MdmSapInvoiceHead>> getWriteOffIvHead(
            @RequestBody List<String> invoiceList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据系统发票号查询借贷项系统发票数据", notes = "系统发票抬头和行项目数据（系统发票类型处理正负）", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/acrcLoanInvoiceData")
    R<List<AcrcLoanInvoiceDataDto>> getAcrcLoanInvoiceData(@RequestBody List<String> invoiceList,
                                                           @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: queryUnAcctInvoice
     * @Description: 获取待对账系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/12/3 15:40
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "获取待对账系统发票信息", notes = "查询待对账系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/unAcctInvoice")
    R<List<MdmSapInvoiceHead>> queryUnAcctInvoice(
            @ApiParam(value = "销售组织") @RequestParam(value = "salesOrg") String salesOrg,
            @ApiParam(value = "客户") @RequestParam(value = "cust") String cust,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);


    @ApiOperation(value = "根据系统发票行项目信息查询SAP系统发票行项目信息", notes = "根据系统发票行项目信息查询SAP系统发票行项目信息", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/invoiceItemByBatch")
    R<List<MdmSapInvoiceItem>> batchQueryInvoiceItem(@RequestBody List<MdmSapInvoiceItem> list,
                                                            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据系统发票号查询SAP系统发票定价信息", notes = "根据系统发票号查询SAP系统发票定价信息", httpMethod = "POST")
    @PostMapping("/mdmSapInvoice/invoiceCondDataByVbelnList")
    R<List<MdmSapInvoiceCond>> getSapInvoiceCondDataByVbelnList(@RequestBody List<String> vbelnList, 
                                                                @RequestHeader(SecurityConstants.FROM_SOURCE)String source);
}
