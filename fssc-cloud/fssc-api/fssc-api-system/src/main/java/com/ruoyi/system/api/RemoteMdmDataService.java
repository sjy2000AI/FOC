package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.api.factory.RemoteMdmDataFallbackFactory;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.api
 * @InterfaceName: RemoteMdmDataService
 * @description: 主数据远程调用服务
 * @author: guofeng5
 * @createAt: 2024-03-15 14:52
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-15 14:52
 * @comments: 主数据远程调用服务
 * @version: V1.0
 */
@FeignClient(contextId = "remoteMdmDataService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteMdmDataFallbackFactory.class)
public interface RemoteMdmDataService {
    @ApiOperation(value = "缓存中获取所有销售组织主数据")
    @GetMapping("/mdmVkorg/list/all")
    R<List<MdmSalesOrgnization>> vkorgAll();

    @ApiOperation(value = "缓存中获取所有销售组织主数据")
    @GetMapping("/mdmVkorg/list/{bukrs}")
    R<List<MdmSalesOrgnization>> vkorgByBukrs(@PathVariable(value = "bukrs") String bukrs);

    /**
     * 获取所有公司代码主数据
     *
     * @return:
     */
    @GetMapping("/bukrs/list/all")
    R<List<MdmSapBukrs>> getAllCompanies();

    /**
     * 获取所有上线SAP的公司代码
     *
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapBukrs>>
     * @author: zhanliangliang
     * @createAt: 2024/2/6 15:02
     */
    @GetMapping("/bukrs/list/sap-online")
    R<List<MdmSapBukrs>> getSapCompanies();

    /**
     * 根据单个公司代码查询数据
     *
     * @param bukrs 公司代码
     * @return: com.ruoyi.common.core.domain.R<com.ruoyi.system.api.domain.MdmSapBukrs>
     * @author: zhanliangliang
     * @createAt: 2024/2/6 15:07
     */
    @GetMapping("/bukrs/info/{bukrs}")
    R<MdmSapBukrs> getByBukrs(@PathVariable("bukrs") String bukrs);

    @ApiOperation(value = "按客户号获取客户信息")
    @GetMapping("/customer/basic/{kunnr}")
    R<MdmCustomerBasic> getCustBasic(@PathVariable(value = "kunnr") String kunnr);

    @ApiOperation(value = "按客户号获取客户公司信息")
    @GetMapping("/customer/bukrs")
    R<List<MdmCustomerCompany>> getCustBukrs(
            @RequestParam("kunnr") String kunnr,
            @RequestParam("bukrs") String bukrs);

    @ApiOperation(value = "按客户号获取客户销售信息")
    @PostMapping("/customer/sales")
    R<List<MdmCustomerSales>> getCustSales(@RequestBody MdmCustomerSalesDTO sales);

    /**
     * 按条件查询销售业务线主数据
     *
     * @return:
     */
    @ApiOperation(value = "按条件查询销售业务线信贷范围产品组主数据")
    @PostMapping("/mdmData/salesLineList")
    R<List<MdmSapSalesLine>> salesLineList(@RequestBody MdmSapSalesLine filter);

    @ApiOperation(value = "获取所有销售业务线主数据")
    @GetMapping("/mdmData/allYline")
    R<List<MdmSapSalesLine>> allYline();

    @ApiOperation(value = "按信贷范围获取信贷范围与销售业务线的映射关系")
    @PostMapping("/mdmData/ylineByKkber")
    R<Map<String, List<MdmSapSalesLine>>> ylineByKkber(@RequestBody List<String> kkbers);

    /**
     * 缓存获取业务线数据
     *
     * @return:
     */
    @ApiOperation(value = "缓存获取记账用业务线数据")
    @GetMapping("/mdmData/ywxList")
    R<List<MdmSapYwx>> ywxList();

    /**
     * 从缓存获取业务线数据
     *
     * @return:
     */
    @ApiOperation(value = "缓存获取关联方客户数据")
    @GetMapping("/mdmData/vendorBukrsList")
    R<List<MdmVendorBukrs>> vendorBukrsList();

    /**
     * 按条件查询销售业务线主数据
     *
     * @return:
     */
    @ApiOperation(value = "查询SAP信贷控制范围主数据")
    @PostMapping("/mdmData/controlAreasList")
    R<List<MdmControlAreas>> controlAreasList(@RequestBody MdmControlAreas filter);

    @ApiOperation(value = "按公司代码、销售组织、事业部，加载客户主数据，只加载非销售组织视图未冻结的客户信息")
    @PostMapping("/mdmData/allSalesStatus/customerList")
    R<List<CustomerDTO>> customerList(
            @RequestParam("bukrs") String bukrs,
            @RequestParam("vkorg") String vkorg,
            @RequestParam("bu") String bu);

    @ApiOperation(value = "按公司代码、销售组织、事业部，加载客户销售主数据")
    @PostMapping("/mdmData/customerSales")
    R<List<MdmCustomerSales>> getCustSales(@RequestParam("bukrs") String bukrs,
                                           @RequestParam("vkorg") String vkorg,
                                           @RequestParam("bu") String bu,
                                           @RequestParam("kunnr") String kunnr);

    @ApiOperation(value = "获取所有SAP系统主数据")
    @GetMapping("/mdmData/belongSystemList")
    R<List<MdmSapBelongSystem>> belongSystemList();

    @ApiOperation(value = "获取所有SAP系统主数据")
    @PostMapping("/mdmData/validKkber")
    R<List<String>> validKkber(@RequestBody MdmSapSalesLineFilter filter);

    @ApiOperation(value = "公司代码，销售组织，获取hr组织编号")
    @GetMapping("/mdmData/orgId")
    R<String> orgId(@RequestParam("bukrs") String bukrs,
                    @RequestParam("vkorg") String vkorg);

    /**
     * 查询所有的物料中类
     *
     * @param source
     * @return: com.ruoyi.common.core.domain.R<com.ruoyi.system.api.domain.MdmMaterialMidClass>
     * @author: zhanliangliang
     * @time: 2024/5/13 19:16
     */
    @GetMapping("/mdmData/mat-mid-class/list")
    R<List<MdmMaterialMidClass>> listMatMidClass(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
       * @MethodName: queryByBukrsAndBu
       * @Description: 根据公司代码及事业部查询销售业务线-信贷范围-产品组主数据
       * @Author: yangmingrui
       * @Date: 2024/6/24 16:55
       *
     * @param: bukrs
     * @param: bu
       *
     * @return: com.ruoyi.common.core.domain.R<java.util.List<com.ruoyi.system.api.domain.MdmSapSalesLine>>
       *
       */
    @ApiOperation(value = "根据公司代码及事业部查询销售业务线-信贷范围-产品组主数据")
    @PostMapping("/mdmData/salesLineByBukrs")
    R<List<MdmSapSalesLine>> queryByBukrsAndBu(
            @RequestParam("bukrs") String bukrs,
            @RequestParam("bu") String bu, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: listAll
     * @Description: 查询全部SAP订单渠道信息
     * @Author: yangmingrui
     * @Date: 2025/2/21 8:44
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapOrderChannel>>
     */
    @ApiOperation(value = "查询全部SAP订单渠道信息", notes = "查询全部SAP订单渠道信息", httpMethod = "GET")
    @GetMapping("/mdmSapOrderChannel/list")
    R<List<MdmSapOrderChannel>> SapOrderChannelList(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: queryMaterialGroup
     * @Description: 查询全部SAP物料组信息
     * @Author: yangmingrui
     * @Date: 2025/2/26 14:19
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialGroup>>
     */
    @ApiOperation(value = "查询全部SAP物料组信息", notes = "查询全部SAP物料组信息", httpMethod = "GET")
    @GetMapping("/mdmData/materialGroup/list")
    R<List<MdmSapMaterialGroup>> queryMaterialGroup(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: queryProjectTeam
     * @Description: 查询全部SAP归属项目组信息
     * @Author: yangmingrui
     * @Date: 2025/2/26 15:03
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapProjectTeam>>
     */
    @ApiOperation(value = "查询全部SAP归属项目组信息", notes = "查询全部SAP归属项目组信息", httpMethod = "GET")
    @GetMapping("/mdmData/projectTeam/list")
    R<List<MdmSapProjectTeam>> queryProjectTeam(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);
    
    @ApiOperation(value = "根据公司代码、销售组织、事业部，客户编码，查询客户冻结信息", httpMethod = "GET")
    @GetMapping("/mdmData/freezeStatus")
    R<List<CustomerDTO>> getCustomerFreezeStatusInfo(@RequestParam("bukrs") String bukrs,
                                                     @RequestParam("vkorg") String vkorg,
                                                     @RequestParam("bu") String bu,
                                                     @RequestParam("kunnr") String kunnr);
}
