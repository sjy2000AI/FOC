package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainEnrollCertDeptConfig;
import cn.wilmar.train.service.ITrainEnrollCertDeptConfigService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 报名管理-岗位资质配置（部门->资质，一对一）
 */
@Api("报名管理-岗位资质配置")
@RestController
@RequestMapping("/enroll/certDeptConfig")
public class TrainEnrollCertDeptConfigController extends BaseController {

    @Resource
    private ITrainEnrollCertDeptConfigService service;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:enroll:certDeptConfig:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainEnrollCertDeptConfig query) {
        startPage();
        List<TrainEnrollCertDeptConfig> list = service.selectList(query);
        return getDataTable(list);
    }

    @ApiOperation("获取详细")
    @RequiresPermissions("train:enroll:certDeptConfig:query")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(service.getById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:enroll:certDeptConfig:add")
    @FopLog(title = "岗位资质配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainEnrollCertDeptConfig config) {
        return toAjax(service.insertConfig(config));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:enroll:certDeptConfig:edit")
    @FopLog(title = "岗位资质配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainEnrollCertDeptConfig config) {
        return toAjax(service.updateConfig(config));
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:enroll:certDeptConfig:remove")
    @FopLog(title = "岗位资质配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(service.deleteByIds(ids));
    }

    @ApiOperation("同步字典到配置表")
    @RequiresPermissions("train:enroll:certName:sync")
    @PostMapping("/syncFromDict")
    public AjaxResult syncFromDict() {
        int n = service.syncFromDict();
        return success(n);
    }

    @ApiOperation("导出")
    @FopLog(title = "岗位资质配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainEnrollCertDeptConfig query) throws IOException {
        List<TrainEnrollCertDeptConfig> list = service.selectList(query);
        ExcelUtil<TrainEnrollCertDeptConfig> util = new ExcelUtil<>(TrainEnrollCertDeptConfig.class);
        util.exportExcel(response, list, "岗位资质配置");
    }
}

