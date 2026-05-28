package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.system.domain.RpaMarketInfos;
import cn.wilmar.system.service.IRpaMarketInfosService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 卖场信息Controller
 * 
 * @author lujunda
 * @date 2025-02-07
 */
@Api("卖场信息")
@RestController
@RequestMapping("/rpaMarketInfo")
public class RpaMarketInfosController extends BaseController
{
    @Autowired
    private IRpaMarketInfosService rpaMarketInfosService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:rpaMarketInfo:list")
    @GetMapping("/list")
    public TableDataInfo list(RpaMarketInfos rpaMarketInfos)
    {
        startPage();
        List<RpaMarketInfos> list = rpaMarketInfosService.selectRpaMarketInfosList(rpaMarketInfos);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:rpaMarketInfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(rpaMarketInfosService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:rpaMarketInfo:export")
    @Log(title = "卖场信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RpaMarketInfos rpaMarketInfos)
    {
        List<RpaMarketInfos> list = rpaMarketInfosService.selectRpaMarketInfosList(rpaMarketInfos);
        ExcelUtil<RpaMarketInfos> util = new ExcelUtil<RpaMarketInfos>(RpaMarketInfos.class);
        util.exportExcel(response, list, "卖场信息数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:rpaMarketInfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(rpaMarketInfosService.selectRpaMarketInfosById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:rpaMarketInfo:add")
    @Log(title = "卖场信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RpaMarketInfos rpaMarketInfos)
    {
        return toAjax(rpaMarketInfosService.saveOrUpdate(rpaMarketInfos));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:rpaMarketInfo:edit")
    @Log(title = "卖场信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RpaMarketInfos rpaMarketInfos)
    {
        try{
            boolean b = rpaMarketInfosService.updateById(rpaMarketInfos);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:rpaMarketInfo:remove")
    @Log(title = "卖场信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(rpaMarketInfosService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<RpaMarketInfos> util = new ExcelUtil<>(RpaMarketInfos.class);
        util.importTemplateExcel(response, "卖场信息数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "卖场信息", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:rpaMarketInfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<RpaMarketInfos> util = new ExcelUtil<>(RpaMarketInfos.class);
        List<RpaMarketInfos> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = rpaMarketInfosService.importRpaMarketInfos(dataList, updateSupport, operName);
        return success(message);
    }
}
