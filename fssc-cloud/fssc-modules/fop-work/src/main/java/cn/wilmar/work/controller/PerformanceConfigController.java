package cn.wilmar.work.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import java.util.Map;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.PerformanceConfig;
import cn.wilmar.work.service.IPerformanceConfigService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 绩效指模块主数据配置Controller
 * 
 * @author shijunyi
 * @date 2025-08-20
 */
@Api("绩效指模块主数据配置")
@RestController
@RequestMapping("/performanceConfig")
public class PerformanceConfigController extends BaseController
{
    @Autowired
    private IPerformanceConfigService performanceConfigService;

    @Resource
    private RemoteFopSystemService remoteFopUserService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:performanceConfig:list")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceConfig performanceConfig)
    {
        startPage();
        List<PerformanceConfig> list = performanceConfigService.selectPerformanceConfigList(performanceConfig);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:performanceConfig:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceConfigService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:performanceConfig:export")
    @Log(title = "绩效指模块主数据配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceConfig performanceConfig)
    {
        List<PerformanceConfig> list = performanceConfigService.selectPerformanceConfigList(performanceConfig);
        ExcelUtil<PerformanceConfig> util = new ExcelUtil<PerformanceConfig>(PerformanceConfig.class);
        util.exportExcel(response, list, "绩效指模块主数据配置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:performanceConfig:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceConfigService.selectPerformanceConfigById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:performanceConfig:add")
    @Log(title = "绩效指模块主数据配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceConfig performanceConfig)
    {
        return toAjax(performanceConfigService.saveOrUpdate(performanceConfig));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:performanceConfig:edit")
    @Log(title = "绩效指模块主数据配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceConfig performanceConfig)
    {
        try{
            boolean b = performanceConfigService.updateById(performanceConfig);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:performanceConfig:remove")
    @Log(title = "绩效指模块主数据配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceConfigService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PerformanceConfig> util = new ExcelUtil<>(PerformanceConfig.class);
        util.importTemplateExcel(response, "绩效指模块主数据配置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "绩效指模块主数据配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:performanceConfig:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PerformanceConfig> util = new ExcelUtil<>(PerformanceConfig.class);
        List<PerformanceConfig> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = performanceConfigService.importPerformanceConfig(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 根据人员信息获取标签
     */
    @GetMapping(value = "/type")
    public AjaxResult dictType(@RequestParam(name = "deptId", required = false)  Long deptId)
    {
        if (deptId == null) {
            return success(new ArrayList<PerformanceConfig>());
        }
        Map<String, String> map = remoteFopUserService.getAlldept(
                deptId,
                SecurityConstants.INNER
        ).getData();
        String myDept = map.get("myDept");
        List<PerformanceConfig> data = performanceConfigService.selectDictDataByPost(myDept);
        if (StringUtils.isNull(data))
        {
            data = new ArrayList<PerformanceConfig>();
        }
        return success(data);
    }

    @GetMapping(value = "/title")
    public AjaxResult title()
    {
        List<PerformanceConfig> data = performanceConfigService.selectTitle();
        if (StringUtils.isNull(data))
        {
            data = new ArrayList<PerformanceConfig>();
        }
        return success(data);
    }


}
