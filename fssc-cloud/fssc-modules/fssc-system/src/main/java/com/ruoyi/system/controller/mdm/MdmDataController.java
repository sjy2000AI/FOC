package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.domain.MasterData;
import com.ruoyi.system.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.controller.mdm
 * @className: MdmDataController
 * @description: 主数据
 * @author: guofeng5
 * @createAt: 2024-03-17 11:18
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-17 11:18
 * @comments: 主数据
 * @version: V1.0
 */
@Api(tags = "主数据")
@Slf4j
@RestController
@RequestMapping("/mdmData")
public class MdmDataController extends BaseController {
    private final IMdmSapSalesLineService salesLineService;
    private final IMdmSapYwxService ywxService;
    private final IMdmVendorBukrsService vendorBukrsService;
    private final IMdmControlAreasService controlAreasService;
    private final IMdmDataService mdmDataService;
    private final IMdmSapBelongSystemService sapBelongSystemService;
    private final IMdmBukrsVkorgOrgidService mdmBukrsVkorgOrgidService;

    private final IMdmMaterialMidClassService materialMidClassService;
    private final IMdmSapMaterialGroupService materialGroupService;
    private final IMdmSapProjectTeamService projectTeamService;

    @Autowired
    public MdmDataController(IMdmSapSalesLineService salesLineService,
                             IMdmSapYwxService ywxService,
                             IMdmVendorBukrsService vendorBukrsService,
                             IMdmControlAreasService controlAreasService,
                             IMdmDataService mdmDataService,
                             IMdmSapBelongSystemService sapBelongSystemService,
                             IMdmBukrsVkorgOrgidService mdmBukrsVkorgOrgidService,
                             IMdmMaterialMidClassService materialMidClassService,
                             IMdmSapMaterialGroupService materialGroupService,
                             IMdmSapProjectTeamService projectTeamService) {
        this.salesLineService = salesLineService;
        this.ywxService = ywxService;
        this.vendorBukrsService = vendorBukrsService;
        this.controlAreasService = controlAreasService;
        this.mdmDataService = mdmDataService;
        this.sapBelongSystemService = sapBelongSystemService;
        this.mdmBukrsVkorgOrgidService = mdmBukrsVkorgOrgidService;
        this.materialMidClassService = materialMidClassService;
        this.materialGroupService = materialGroupService;
        this.projectTeamService = projectTeamService;
    }

    /**
     * 按条件查询销售业务线主数据
     *
     * @return:
     */
    @ApiOperation(value = "获取所有销售业务线信贷范围产品组主数据")
    @PostMapping("/salesLineList")
    public R<List<MdmSapSalesLine>> salesLineList(@RequestBody MdmSapSalesLine filter) {
        return R.ok(salesLineService.listAll(filter));
    }

    @ApiOperation(value = "获取所有销售业务线主数据")
    @GetMapping("/allYline")
    public R<List<MdmSapSalesLine>> allYline() {
        return R.ok(salesLineService.queryAllBu());
    }

    @ApiOperation(value = "按信贷范围获取信贷范围与销售业务线的映射关系")
    @PostMapping("/ylineByKkber")
    public R<Map<String, List<MdmSapSalesLine>>> ylineByKkber(@RequestBody List<String> kkbers) {
        return R.ok(salesLineService.queryYlineByKkber(kkbers));
    }

    /**
     * 缓存获取业务线数据
     *
     * @return:
     */
    @ApiOperation(value = "缓存获取业务线数据")
    @GetMapping("/ywxList")
    public R<List<MdmSapYwx>> ywxList() {
        return R.ok(ywxService.listAll());
    }

    /**
     * 缓存获取关联方客户数据
     *
     * @return:
     */
    @ApiOperation(value = "缓存获取关联方客户数据")
    @GetMapping("/vendorBukrsList")
    public R<List<MdmVendorBukrs>> vendorBukrsList() {
        return R.ok(vendorBukrsService.listAll());
    }

    @ApiOperation(value = "查询SAP信贷控制范围主数据")
    @PostMapping("/controlAreasList")
    public R<List<MdmControlAreas>> controlAreasList(@RequestBody MdmControlAreas filter) {
        return R.ok(controlAreasService.list(filter));
    }

    @ApiOperation(value = "按公司代码、销售组织、事业部，加载客户主数据，只加载未冻结的客户信息")
    @PostMapping("/customerList")
    public R<List<CustomerDTO>> customerList(
            @RequestParam("bukrs") String bukrs,
            @RequestParam("vkorg") @NotBlank(message = "销售组织不能为空") String vkorg,
            @RequestParam("bu") @NotBlank(message = "事业部不能为空") String bu) {
        return R.ok(mdmDataService.queryCustomerInfo(bukrs, vkorg, bu));
    }


    @ApiOperation(value = "按销售组织、事业部，加载客户主数据，只加载未冻结的客户信息")
    @PostMapping("/customerByVkorg")
    public R<List<CustomerDTO>> customerByVkorg(
            @RequestParam("vkorg") @NotBlank(message = "销售组织不能为空") String vkorg,
            @RequestParam("bu") String bu) {
        return R.ok(mdmDataService.queryCustomerList(vkorg, bu));
    }

    @ApiOperation(value = "按公司代码、销售组织、事业部，加载客户主数据，只加载非销售组织视图未冻结的客户信息")
    @PostMapping("/allSalesStatus/customerList")
    public R<List<CustomerDTO>> searchAllSalesStatuscustomerList(
            @RequestParam("bukrs") String bukrs,
            @RequestParam("vkorg") @NotBlank(message = "销售组织不能为空") String vkorg,
            @RequestParam("bu") @NotBlank(message = "事业部不能为空") String bu) {
        return R.ok(mdmDataService.queryAllSalesStatusCustomerInfo(bukrs, vkorg, bu));
    }

    @ApiOperation(value = "按公司代码、销售组织、事业部，加载客户销售主数据")
    @PostMapping("/customerSales")
    public R<List<MdmCustomerSales>> getCustSales(@RequestParam("bukrs") @NotBlank(message = "公司编码不能为空") String bukrs,
                                                  @RequestParam("vkorg") @NotBlank(message = "销售组织不能为空") String vkorg,
                                                  @RequestParam("bu") @NotBlank(message = "事业部不能为空") String bu,
                                                  @RequestParam("kunnr") @NotBlank(message = "客户编码不能为空") String kunnr) {
        return R.ok(mdmDataService.getCustSales(bukrs, vkorg, bu, kunnr));
    }

    @ApiOperation(value = "获取所有SAP系统主数据")
    @GetMapping("/belongSystemList")
    public R<List<MdmSapBelongSystem>> belongSystemList() {
        return R.ok(sapBelongSystemService.listAll());
    }

    @ApiOperation(value = "获取所有SAP系统主数据")
    @GetMapping("/allSys")
    public R<List<MasterData>> getAllSys() {
        List<MasterData> output = new ArrayList<>();
        sapBelongSystemService.listAll()
                .forEach(item -> output.add(new MasterData(item.getKdgrp(), item.getKtext())));
        return R.ok(output);
    }

    /**
     * 按事业部，信贷范围，获取事业部下可选的信贷范围
     *
     * @param: filter
     * @return:
     */
    @ApiOperation(value = "获取所有SAP系统主数据")
    @PostMapping("/validKkber")
    public R<List<String>> validKkber(@RequestBody MdmSapSalesLineFilter filter) {
        return R.ok(salesLineService.queryValidKkber(filter));
    }

    @ApiOperation(value = "公司代码，销售组织，获取hr组织编号")
    @GetMapping("/orgId")
    public R<String> orgId(@RequestParam("bukrs") @NotBlank(message = "公司代码不能为空") String bukrs,
                           @RequestParam("vkorg") String vkorg) {
        return R.ok(mdmBukrsVkorgOrgidService.getOrgIdByBukrsAndVkorg(bukrs, vkorg));
    }

    @ApiOperation(value = "获取物料中类主数据")
    @GetMapping("/mat-mid-class/list")
    public R<List<MdmMaterialMidClass>> listAll() {
        return R.ok(materialMidClassService.listAll());
    }


    @ApiOperation(value = "根据公司代码及事业部查询销售业务线-信贷范围-产品组主数据")
    @PostMapping("/salesLineByBukrs")
    public R<List<MdmSapSalesLine>> queryByBukrsAndBu(
            @RequestParam("bukrs") String bukrs,
            @RequestParam("bu") String bu) {
        return R.ok(salesLineService.queryByBukrsAndBu(bukrs, bu));
    }

    /**
     * @MethodName: queryMaterialGroup
     * @Description: 查询全部SAP物料组信息
     * @Author: yangmingrui
     * @Date: 2025/2/26 14:19
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialGroup>>
     */
    @ApiOperation(value = "查询全部SAP物料组信息", notes = "查询全部SAP物料组信息", httpMethod = "GET")
    @GetMapping("/materialGroup/list")
    public R<List<MdmSapMaterialGroup>> queryMaterialGroup() {
        return R.ok(materialGroupService.listAll());
    }

    /**
     * @MethodName: queryProjectTeam
     * @Description: 查询全部SAP归属项目组信息
     * @Author: yangmingrui
     * @Date: 2025/2/26 15:03
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapProjectTeam>>
     */
    @ApiOperation(value = "查询全部SAP归属项目组信息", notes = "查询全部SAP归属项目组信息", httpMethod = "GET")
    @GetMapping("/projectTeam/list")
    public R<List<MdmSapProjectTeam>> queryProjectTeam() {
        return R.ok(projectTeamService.listAll());
    }

    /**
     * 分页查询信贷控制范围列表（支持公司代码和信贷控制范围筛选）
     * @param bukrs 公司代码
     * @param kkber 信贷控制范围
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询信贷控制范围", notes = "支持公司代码和信贷控制范围筛选", httpMethod = "GET")
    @RequiresPermissions("system:controlareas:query")
    @GetMapping("/controlAreas/page")
    public TableDataInfo<MdmControlAreas> selectPageList(
            @ApiParam(value = "公司代码") @RequestParam(required = false) String bukrs,
            @ApiParam(value = "信贷控制范围") @RequestParam(required = false) String kkber) {
        startPage();
        return getDataTable(controlAreasService.selectPageList(bukrs, kkber));
    }

    /**
     * 分页查询业务线列表（支持业务线编码、信贷范围和产品组筛选）
     * @param yline 业务线编码
     * @param kkber 信贷范围
     * @param spart 产品组
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询业务线列表", notes = "支持业务线编码、信贷范围和产品组筛选", httpMethod = "GET")
    @RequiresPermissions("system:salesline:query")
    @GetMapping("/salesLine/page")
    public TableDataInfo<MdmSapSalesLine> selectPageList(
            @ApiParam(value = "业务线编码") @RequestParam(required = false) String yline,
            @ApiParam(value = "信贷范围") @RequestParam(required = false) String kkber,
            @ApiParam(value = "产品组") @RequestParam(required = false) String spart) {
        startPage();
        return getDataTable(salesLineService.selectPageList(yline, kkber, spart));
    }

    @ApiOperation(value = "查询客户信贷范围试图")
    @PostMapping("/custAreaList")
    public R<List<MdmCustomerArea>> custAreaList(
            @RequestParam("vkorg") String vkorg, @RequestParam("bukrs") String bukrs,
            @RequestParam("kunnr") String kunnr) {
        return R.ok(mdmDataService.custAreaList(bukrs, vkorg, kunnr));
    }

    @ApiOperation(value = "根据公司代码、销售组织、事业部，客户编码，查询客户冻结信息", httpMethod = "GET")
    @GetMapping("/freezeStatus")
    public R<List<CustomerDTO>> getCustomerFreezeStatusInfo(
            @RequestParam("bukrs") @NotBlank(message = "公司代码不能为空") String bukrs,
            @RequestParam("vkorg") @NotBlank(message = "销售组织不能为空") String vkorg,
            @RequestParam("bu") @NotBlank(message = "事业部不能为空") String bu,
            @RequestParam("kunnr") @NotBlank(message = "客户编码不能为空")  String kunnr) {
        return R.ok(mdmDataService.getCustomerFreezeStatusInfo(bukrs, vkorg, bu, kunnr));
    }
}
