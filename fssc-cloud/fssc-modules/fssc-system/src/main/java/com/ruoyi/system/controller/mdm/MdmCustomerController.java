package com.ruoyi.system.controller.mdm;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.domain.MasterData;
import com.ruoyi.system.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.controller.mdm
 * @className: MdmCustomerController
 * @description: 客户主数据
 * @author: guofeng5
 * @createAt: 2024-02-05 10:37
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-05 10:37
 * @comments: 客户主数据
 * @version: V1.0
 */
@Api(tags = "客户主数据")
@Slf4j
@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
public class MdmCustomerController extends BaseController {
    private final IMdmCustomerAreaService areaService;
    private final IMdmCustomerPartnerService partnerService;
    private final IMdmCustomerBankService bankService;
    private final IMdmCustomerRelationshipService relationshipService;

    @Autowired
    IMdmCustomerBasicService basicService;
    @Autowired
    IMdmCustomerCompanyService companyService;
    @Autowired
    IMdmCustomerSalesService salesService;
    @Autowired
    IMdmCustomerAvCreditService avCreditService;
    @Autowired
    IMdmCustomerMgtAttrService mgtAttrService;

    @ApiOperation(value = "按客户号获取客户信息")
    @GetMapping("/basic/{kunnr}")
    public R<MdmCustomerBasic> getCustBasic(@ApiParam(name = "kunnr", value = "客户代码", required = true)
                                            @NotBlank(message = "客户代码不能为空") @PathVariable(value = "kunnr") String kunnr) {
        return R.ok(basicService.getCustBasic(kunnr));
    }

    @ApiOperation(value = "按增值税登记号获取客户信息")
    @PostMapping("/basic/getCustBasicByTaxNo")
    public R<List<MdmCustomerBasic>> getCustBasicByTaxNo(@ApiParam(name = "stcegList", value = "增值税登记号", required = true) @RequestBody List<String> stcegList) {
        return R.ok(basicService.getCustBasicByTaxNo(stcegList));
    }

    @ApiOperation(value = "按客户号获取客户公司信息")
    @GetMapping("/bukrs")
    public R<List<MdmCustomerCompany>> getCustBukrs(
            @ApiParam(name = "kunnr", value = "客户号")
            @RequestParam(value = "kunnr", required = false) String kunnr,
            @ApiParam(name = "bukrs", value = "公司代码")
            @RequestParam(value = "bukrs", required = false) String bukrs) {
        if (StringUtils.isEmpty(kunnr) && StringUtils.isEmpty(bukrs)) {
            return R.fail("获取客户信息，公司代码，客户号不能同时为空");
        }
        return R.ok(companyService.list(new LambdaQueryWrapper<MdmCustomerCompany>()
                .eq(StringUtils.isNotEmpty(kunnr), MdmCustomerCompany::getKunnr, kunnr)
                .eq(StringUtils.isNotEmpty(bukrs), MdmCustomerCompany::getBukrs, bukrs)
                .eq(MdmCustomerCompany::getNodel, 0)
                .eq(MdmCustomerCompany::getLoevm, 0)
                .eq(MdmCustomerCompany::getSperr, 0)
        ));
    }

    @ApiOperation(value = "根据公司编码和客户编码获取客户公司信息")
    @PostMapping("/bukrs/batch")
    public R<List<MdmCustomerCompany>> batchQueryCustBukrs(@RequestBody @Validated ValidateList<MdmCustomerCompany> input) {
        return R.ok(companyService.batchQueryCustBukrs(input));
    }

    @ApiOperation(value = "按客户号获取客户销售信息")
    @PostMapping("/sales")
    public R<List<MdmCustomerSales>> getCustSales(
            @ApiParam(name = "kunnr", value = "客户号")
            @RequestBody @NotNull(message = "查询条件不能为空") MdmCustomerSalesDTO sales) {
        String kunnr = sales.getKunnr();
        String vkorg = sales.getVkorg();
        List<String> spartList = sales.getSpartList();
        if (StringUtils.isEmpty(kunnr) && StringUtils.isEmpty(sales.getVkorg())) {
            return R.fail("获取客户信息，销售组织，客户号不能同时为空");
        }
        return R.ok(salesService.list(new LambdaQueryWrapper<MdmCustomerSales>()
                .eq(StringUtils.isNotEmpty(kunnr), MdmCustomerSales::getKunnr, kunnr)
                .eq(StringUtils.isNotEmpty(vkorg), MdmCustomerSales::getVkorg, vkorg)
                .in(CollUtil.isNotEmpty(spartList), MdmCustomerSales::getSpart, spartList)));
    }

    @ApiOperation(value = "按客户号公司代码加载客户账期控制类型")
    @GetMapping("/avCredit")
    public R<List<MdmCustomerAvCredit>> getCustAvCredit(@ApiParam(name = "kunnr", value = "客户代码", required = true)
                                                        @NotBlank(message = "客户代码不能为空") @RequestParam("kunnr") String kunnr,
                                                        @ApiParam(name = "bukrs", value = "公司代码", required = true)
                                                        @NotBlank(message = "公司代码不能为空") @RequestParam("bukrs") String bukrs,
                                                        @ApiParam(name = "currency", value = "币种", required = true)
                                                        @NotBlank(message = "币种不能为空") @RequestParam("currency") String currency) {
        return R.ok(avCreditService.queryCustomerAvCredit(kunnr, bukrs, currency));
    }

    @ApiOperation(value = "根据公司编码和客户编码清单获取客户账期控制类型信息")
    @PostMapping("/avCredit/batch")
    public R<List<MdmCustomerAvCredit>> batchQueryCustAvCredit(@RequestBody @Validated ValidateList<MdmCustomerAvCredit> input) {
        return R.ok(avCreditService.batchQueryCustAvCredit(input));
    }

    @ApiOperation(value = "根据销售组织，事业部和客户编码查询客户客户管理属性")
    @GetMapping("/mgtAttr/bu")
    public R<MdmCustomerMgtAttr> getCustMgtAttrByBu(@ApiParam(name = "vkorg", value = "销售组织", required = true)
                                                    @NotBlank(message = "销售组织不能为空") @RequestParam("vkorg") String vkorg,
                                                    @ApiParam(name = "bu", value = "事业部", required = true)
                                                    @NotBlank(message = "事业部不能为空") @RequestParam("bu") String bu,
                                                    @ApiParam(name = "kunnr", value = "客户代码", required = true)
                                                    @NotBlank(message = "客户代码不能为空") @RequestParam("kunnr") String kunnr) {
        return R.ok(mgtAttrService.getCustomerMgtAttrByBu(vkorg, bu, kunnr));
    }

    @ApiOperation(value = "查询所有客户所属集团", httpMethod = "GET")
    @GetMapping("/allGroup")
    public R<List<String>> getAllGroup() {
        return R.ok(basicService.getAllGroup());
    }

    @ApiOperation(value = "查询非关联方客户编码和客户名称", httpMethod = "GET")
    @GetMapping("/nonRelatedPartyCustomer")
    public R<List<MasterData>> getNonRelatedPartyCustomers(@ApiParam(name = "filter", value = "模糊查询条件", required = true)
                                                           @RequestParam @NotBlank(message = "请输入查询条件") String filter) {
        return R.ok(basicService.searchNonRelatedPartiesCustomer(filter));
    }

    @ApiOperation(value = "根据客户编码和名称模糊查询客户")
    @GetMapping("/list/fuzzy")
    public R<List<MdmCustomerBasic>> getCustomer(@ApiParam(name = "filter", value = "模糊查询条件", required = true)
                                                 @RequestParam("filter") String filter) {
        return R.ok(basicService.getCustomer(filter));
    }

    @ApiOperation("查询客户主数据基本信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getByKunnr")
    public R<List<MdmCustomerBasic>> getByKunnr(
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        List<MdmCustomerBasic> customers = basicService.selectByKunnr(kunnr);
        return R.ok(customers);
    }

    @ApiOperation("查询客户信贷范围信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getAreaByKunnr")
    public R<List<MdmCustomerArea>> getAreaByKunnr(
            @ApiParam(value = "客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        return R.ok(areaService.selectAreaByKunnr(kunnr));
    }

    @ApiOperation("查询客户账期控制类型信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getAvCreditByKunnr")
    public R<List<MdmCustomerAvCredit>> getAvCreditByKunnr(
            @ApiParam(value = "客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        return R.ok(avCreditService.selectAvCreditByKunnr(kunnr));
    }

    @ApiOperation("查询客户银行信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getBankByKunnr")
    public R<List<MdmCustomerBank>> getBankByKunnr(
            @ApiParam(value = "客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        return R.ok(bankService.selectBankByKunnr(kunnr));
    }

    @ApiOperation("查询客户公司信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getCompanyByKunnr")
    public R<List<MdmCustomerCompany>> getCompanyByKunnr(
            @ApiParam(value = "客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        return R.ok(companyService.selectCompanyByKunnr(kunnr));
    }

    @ApiOperation("查询客户管理属性信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getMgtAttrByKunnr")
    public R<List<MdmCustomerMgtAttr>> getMgtAttrByKunnr(
            @ApiParam(value = "客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        return R.ok(mgtAttrService.selectMgtAttrByKunnr(kunnr));
    }

    @ApiOperation("查询客户合作伙伴信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getPartnerByKunnr")
    public R<List<MdmCustomerPartner>> getPartnerByKunnr(
            @ApiParam(value = "客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        return R.ok(partnerService.selectPartnerByKunnr(kunnr));
    }

    @ApiOperation("查询客户主子关系信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getRelationshipByZykunnr")
    public R<List<MdmCustomerRelationship>> getRelationshipByZykunnr(
            @ApiParam(value = "一级客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String zykunnr) {
        return R.ok(relationshipService.selectRelationshipByZykunnr(zykunnr));
    }

    @ApiOperation("查询客户销售信息")
    @RequiresPermissions("system:customer:query")
    @GetMapping("/getSalesByKunnr")
    public R<List<MdmCustomerSales>> getSalesByKunnr(
            @ApiParam(value = "客户编码", required = true)
            @NotBlank(message = "客户编码不能为空")
            @RequestParam String kunnr) {
        return R.ok(salesService.selectSalesByKunnr(kunnr));
    }

    @ApiOperation("批量查询客户销售试图信息")
    @PostMapping("/sales/batch")
    public R<List<MdmCustomerSales>> getSalesBatch(@RequestBody List<MdmCustomerSales> salesList) {
        return R.ok(salesService.getSalesBatch(salesList));
    }
}
