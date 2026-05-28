package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.api.factory.RemoteMdmCustomerFallbackFactory;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.api
 * @description: 客户基础主数据
 * @author: guofeng5
 * @createAt: 2024-02-04 16:04
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-04 16:04
 * @comments: 客户基础主数据
 * @version: V1.0
 */
@FeignClient(contextId = "remoteMdmCustomerService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteMdmCustomerFallbackFactory.class)
public interface RemoteMdmCustomerService {
    @ApiOperation(value = "按客户号获取客户信息")
    @GetMapping("/customer/basic/{kunnr}")
    R<MdmCustomerBasic> getCustBasic(@ApiParam(name = "kunnr", value = "客户代码", required = true)
                                     @NotBlank(message = "客户代码不能为空") @PathVariable(value = "kunnr") String kunnr);

    @ApiOperation(value = "按增值税登记号获取客户信息")
    @PostMapping("/customer/basic/getCustBasicByTaxNo")
    R<List<MdmCustomerBasic>> getCustBasicByTaxNo(@ApiParam(name = "stcegList", value = "增值税登记号", required = true) @RequestBody List<String> stcegList);

    @ApiOperation(value = "按客户号获取客户公司信息")
    @GetMapping("/customer/bukrs")
    R<List<MdmCustomerCompany>> getCustBukrs(
            @ApiParam(name = "kunnr", value = "客户号")
            @RequestParam("kunnr") String kunnr,
            @ApiParam(name = "bukrs", value = "公司代码")
            @RequestParam("bukrs") String bukrs);

    @ApiOperation(value = "根据公司编码和客户编码获取客户公司信息")
    @GetMapping("/customer/bukrs/batch")
    R<List<MdmCustomerCompany>> batchQueryCustBukrs(@ApiParam(name = "input", value = "查询条件")
                                                    @RequestBody @Validated ValidateList<MdmCustomerCompany> input);

    @ApiOperation(value = "按客户号获取客户销售信息")
    @PostMapping("/customer/sales")
    R<List<MdmCustomerSales>> getCustSales(
            @ApiParam(name = "kunnr", value = "客户号")
            @RequestBody @NotNull(message = "查询条件不能为空") MdmCustomerSalesDTO sales);

    @ApiOperation(value = "按客户号公司代码加载客户账期控制类型")
    @GetMapping("/customer/avCredit")
    R<List<MdmCustomerAvCredit>> getCustAvCredit(@ApiParam(name = "kunnr", value = "客户代码", required = true)
                                                 @NotBlank(message = "客户代码不能为空") @RequestParam("kunnr") String kunnr,
                                                 @ApiParam(name = "bukrs", value = "公司代码", required = true)
                                                 @NotBlank(message = "公司代码不能为空") @RequestParam("bukrs") String bukrs,
                                                 @ApiParam(name = "currency", value = "币种", required = true)
                                                 @NotBlank(message = "币种不能为空") @RequestParam("currency") String currency,
                                                 @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据公司编码和客户编码获取客户账期控制类型信息")
    @GetMapping("/customer/avCredit/batch")
    R<List<MdmCustomerAvCredit>> batchQueryCustAvCredit(@ApiParam(name = "input", value = "查询条件")
                                                        @RequestBody @Validated ValidateList<MdmCustomerAvCredit> input,
                                                        @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据销售组织，事业部和客户编码查询客户客户管理属性")
    @GetMapping("/customer/mgtAttr/bu")
    public R<MdmCustomerMgtAttr> getCustMgtAttrByBu(@ApiParam(name = "vkorg", value = "销售组织", required = true)
                                                    @NotBlank(message = "销售组织不能为空") @RequestParam("vkorg") String vkorg,
                                                    @ApiParam(name = "bu", value = "事业部", required = true)
                                                    @NotBlank(message = "事业部不能为空") @RequestParam("bu") String bu,
                                                    @ApiParam(name = "kunnr", value = "客户代码", required = true)
                                                    @NotBlank(message = "客户代码不能为空") @RequestParam("kunnr") String kunnr,
                                                    @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/customer/list/fuzzy")
    public R<List<MdmCustomerBasic>> getCustomer(@ApiParam(name = "filter", value = "模糊查询条件", required = true)
                                                 @RequestParam("filter") String filter,
                                                 @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/customer/sales/batch")
    public R<List<MdmCustomerSales>> getSalesBatch(@RequestBody List<MdmCustomerSales> salesList,
                                                   @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
