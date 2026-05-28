package cn.wilmar.system.controller;

import cn.wilmar.system.domain.ProDemandInfo;
import cn.wilmar.system.domain.ProInfo;
import cn.wilmar.system.domain.ProjectInfoFile;
import cn.wilmar.system.domain.proDemand;
import cn.wilmar.system.service.IproDemandService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.Logical;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 业务需求Controller
 *
 * @author lujunda
 * @date 2024-11-18
 */
@Api("业务需求")
@RestController
@RequestMapping("/proDemand")
public class proDemandController extends BaseController
{
    @Autowired
    private IproDemandService proDemandService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:proDemand:list")
    @GetMapping("/list")
    public TableDataInfo list(proDemand proDemand)
    {
        startPage();
        List<proDemand> list = proDemandService.selectproDemandList(proDemand);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:proDemand:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(proDemandService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:proDemand:export")
    @Log(title = "业务需求", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, proDemand proDemand)
    {
        List<proDemand> list = proDemandService.selectproDemandList(proDemand);
        ExcelUtil<proDemand> util = new ExcelUtil<proDemand>(proDemand.class);
        util.exportExcel(response, list, "业务需求数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:proDemand:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(proDemandService.selectproDemandById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:proDemand:add")
    @Log(title = "业务需求", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody proDemand proDemand)
    {
        return toAjax(proDemandService.insertproDemand(proDemand));
    }

    @ApiOperation("修改")
    @RequiresPermissions(value = {"system:proDemand:edit", "system:proDemand:Bussedit"}, logical = Logical.OR)
    @Log(title = "业务需求", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody proDemand proDemand)
    {
        try{
            boolean b = proDemandService.updateById(proDemand);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:proDemand:remove")
    @Log(title = "业务需求", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
//        return toAjax(proDemandService.removeBatchByIds(Arrays.asList(ids)));
        return toAjax(proDemandService.deleteproDemandByIds(ids));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<proDemand> util = new ExcelUtil<>(proDemand.class);
        util.importTemplateExcel(response, "业务需求数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "业务需求", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:proDemand:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<proDemand> util = new ExcelUtil<>(proDemand.class);
        List<proDemand> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = proDemandService.importproDemand(dataList, updateSupport, operName);
        return success(message);
    }

    // 文件上传接口
    @PostMapping("fileAdd")
    public R<?> fileSave (@RequestBody List<ProDemandInfo> ProDemandInfos) {
        proDemandService.addFile(ProDemandInfos);
        return R.ok();
    }

    /**
     * 文件删除
     */
    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
        proDemandService.delFile(id);
        return R.ok();
    }

    /**
     * 获取所有的项目名称和项目code
     */
    @GetMapping("getProjectListInfos")
    public List<ProInfo> getProjectListInfos() {
        List<ProInfo> ProInfos = proDemandService.getProjectListInfos();
        return ProInfos;
    }
}
