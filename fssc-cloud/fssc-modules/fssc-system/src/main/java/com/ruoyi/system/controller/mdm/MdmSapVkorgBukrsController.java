package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;
import com.ruoyi.system.service.IMdmSapVkorgBukrsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 销售组织与公司代码关系Controller
 */
@Api(tags = "销售组织与公司代码关系管理")
@RestController
@RequestMapping("/vkorg-bukrs")
public class MdmSapVkorgBukrsController extends BaseController {

    private final IMdmSapVkorgBukrsService mdmSapVkorgBukrsService;

    @Autowired
    public MdmSapVkorgBukrsController(IMdmSapVkorgBukrsService mdmSapVkorgBukrsService) {
        this.mdmSapVkorgBukrsService = mdmSapVkorgBukrsService;
    }

    /**
     * 查询销售组织与公司代码关系列表
     */
    @ApiOperation(value = "查询销售组织与公司代码关系列表", notes = "支持按销售组织和公司代码筛选")
    @RequiresPermissions("system:vkorgBukrs:list")
    @GetMapping("/list")
    public TableDataInfo<MdmSapVkorgBukrs> list(
            @ApiParam(value = "销售组织") @RequestParam(required = false) String vkorg,
            @ApiParam(value = "公司代码") @RequestParam(required = false) String bukrs) {
        startPage();
        List<MdmSapVkorgBukrs> list = mdmSapVkorgBukrsService.selectMdmSapVkorgBukrsList(vkorg, bukrs);
        return getDataTable(list);
    }

    /**
     * 新增销售组织与公司代码关系
     */
    @ApiOperation(value = "新增销售组织与公司代码关系", notes = "新增一条关联记录")
    @RequiresPermissions("system:vkorgBukrs:create")
    @Log(title = "销售组织与公司代码关系", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Boolean> add(@RequestBody MdmSapVkorgBukrs mdmSapVkorgBukrs) {
        return R.ok(mdmSapVkorgBukrsService.insertMdmSapVkorgBukrs(mdmSapVkorgBukrs));
    }

    /**
     * 修改销售组织与公司代码关系
     */
    @ApiOperation(value = "修改销售组织与公司代码关系", notes = "更新一条关联记录")
    @RequiresPermissions("system:vkorgBukrs:update")
    @Log(title = "销售组织与公司代码关系", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Boolean> edit(@RequestBody MdmSapVkorgBukrs mdmSapVkorgBukrs) {
        return R.ok(mdmSapVkorgBukrsService.updateMdmSapVkorgBukrs(mdmSapVkorgBukrs));
    }

    /**
     * 删除销售组织与公司代码关系
     */
    @ApiOperation(value = "删除销售组织与公司代码关系", notes = "根据ID删除关联记录")
    @RequiresPermissions("system:vkorgBukrs:delete")
    @Log(title = "销售组织与公司代码关系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(mdmSapVkorgBukrsService.deleteMdmSapVkorgBukrsById(id));
    }
}
