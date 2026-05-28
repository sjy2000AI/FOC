package com.ruoyi.system.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.SysExportTemplate;
import com.ruoyi.system.service.ISysExportTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: excel导出模板管理
 * @date 2025/6/18 11:02
 */
@Api(tags = "excel导出模板管理")
@RestController
@RequestMapping("/excel/template")
public class SysExportTemplateController {
    private final ISysExportTemplateService sysExportTemplateService;

    public SysExportTemplateController(ISysExportTemplateService sysExportTemplateService) {
        this.sysExportTemplateService = sysExportTemplateService;
    }

    @ApiOperation("根据模块ID查询导出模板列表")
    @GetMapping("/list/{moduleId}")
    public R<List<SysExportTemplate>> listByModuleId(@PathVariable("moduleId") String moduleId) {
        return R.ok(sysExportTemplateService.listByModuleId(moduleId));
    }

    @ApiOperation("新增导出模板")
    @PostMapping("/add")
    public R<SysExportTemplate> add(@RequestBody SysExportTemplate sysExportTemplate) {
        return R.ok(sysExportTemplateService.add(sysExportTemplate));
    }

    @ApiOperation(value = "更新导出模板", notes = "只会更新模板名称")
    @PutMapping("/update")
    public R<Void> update(@RequestBody SysExportTemplate sysExportTemplate) {
        return sysExportTemplateService.updateById(sysExportTemplate) ? R.ok() : R.fail();
    }

    @ApiOperation("根据模板ID删除导出模板")
    @DeleteMapping("/delete/{id}")
    public R<Void> deleteByTemplateId(@PathVariable("id") Long id) {
        return sysExportTemplateService.deleteById(id) ? R.ok() : R.fail();
    }
}
