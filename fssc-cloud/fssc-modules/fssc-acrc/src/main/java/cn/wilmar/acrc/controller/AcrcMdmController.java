package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.service.IAcrcMdmService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapYwx;
import com.ruoyi.system.api.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: AcrcMdmController
 * @Description: 智能对账主数据相关服务
 * @Author: guofeng5
 * @CreateAt: 2024-01-03 14:31
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-03 14:31
 * @Comments: 智能对账主数据相关服务
 * @version: V1.0
 */
@RestController
@RequestMapping("/acrc_mdm")
@Slf4j
@Api(tags = "智能对账系统主数据管理")
public class AcrcMdmController {

    @Autowired
    IAcrcMdmService mdmService;

    @ApiOperation(value = "查询所有事业部", notes = "加载所有事业部信息", httpMethod = "GET")
    @GetMapping("/allBu")
    public R<List<MasterData>> queryAllBu(){
        return R.ok(mdmService.queryAllBu());
    }


    @ApiOperation(value = "加载所有记账用业务线", notes = "加载所有记账用业务线", httpMethod = "GET")
    @GetMapping("/allYwx")
    public R<List<MdmSapYwx>> queryAllywx(){
        return R.ok(mdmService.queryAllywx());
    }
    @ApiOperation(value = "查询所有销售组织", notes = "查询所有销售组织", httpMethod = "GET")
    @GetMapping("/allVkorg")
    public R<List<MasterData>> queryAllVkorg(){
        return R.ok(mdmService.queryVkorg());
    }

    @ApiOperation(value = "加载当前用户", notes = "通过令牌获取当前系统的HR员工令牌", httpMethod = "GET")
    @GetMapping("/currentUser")
    public R<SysUser> queryCurrentUser(){
        return R.ok(mdmService.queryCurrentUser());
    }

    @ApiOperation(value = "按员工号加载员工信息", notes = "按员工号(域账号/HR账号8位数据)加载员工信息", httpMethod = "GET")
    @GetMapping("/sysUser/{userIdInfo}")
    public R<SysUser> querySysUser(@ApiParam(name = "userIdInfo", value = "员工账号信息", required = true)
                         @PathVariable(value = "userIdInfo") String userIdInfo){
        return R.ok(mdmService.querySysUser(userIdInfo));
    }

    @ApiOperation(value = "获取关联方客户信息", notes = "获取关联方客户信息", httpMethod = "GET")
    @GetMapping("/vendorBukrs")
    public R<List<String>> queryVendorBukrs(){
        return R.ok(mdmService.queryVendorBukrs());
    }
    @ApiOperation(value = "按公司代码，员工号，员工域账号，员工姓名获取用户信息", notes = "按公司代码，员工号，员工域账号，员工姓名获取用户信息", httpMethod = "POST")
    @PostMapping("/sysUserByBukrs")
    public List<SysUser> querySysUserByBukrs(@RequestBody SysUser sysUser){
        return mdmService.querySysUserByBukrs(sysUser);
    }

    @ApiOperation(value = "按公司代码或销售组织查询orgId", notes = "按公司代码或销售组织查询orgId", httpMethod = "GET")
    @GetMapping("/orgId")
    public R<String> queryOrgId(@ApiParam(name = "bukrs", value = "公司代码", required = true) String bukrs,
                                @ApiParam(name = "vkorg", value = "销售组织") String vkorg){
        return R.ok(mdmService.queryOrgId(bukrs, vkorg));
    }
}