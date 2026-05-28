package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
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
import cn.wilmar.work.domain.WorkBussinessInfoFoc;
import cn.wilmar.work.service.IWorkBussinessInfoFocService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * foc上线企业附件Controller
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
@Api("foc上线企业附件")
@RestController
@RequestMapping("/focBusinessInfo")
public class WorkBussinessInfoFocController extends BaseController
{
    @Autowired
    private IWorkBussinessInfoFocService workBussinessInfoFocService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:focBusinessInfo:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkBussinessInfoFoc workBussinessInfoFoc)
    {
        startPage();
        List<WorkBussinessInfoFoc> list = workBussinessInfoFocService.selectWorkBussinessInfoFocList(workBussinessInfoFoc);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:focBusinessInfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(workBussinessInfoFocService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:focBusinessInfo:export")
    @Log(title = "foc上线企业附件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkBussinessInfoFoc workBussinessInfoFoc)
    {
        List<WorkBussinessInfoFoc> list = workBussinessInfoFocService.selectWorkBussinessInfoFocList(workBussinessInfoFoc);
        ExcelUtil<WorkBussinessInfoFoc> util = new ExcelUtil<WorkBussinessInfoFoc>(WorkBussinessInfoFoc.class);
        util.exportExcel(response, list, "foc上线企业附件数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:focBusinessInfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(workBussinessInfoFocService.selectWorkBussinessInfoFocById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:focBusinessInfo:add")
    @Log(title = "foc上线企业附件", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkBussinessInfoFoc workBussinessInfoFoc)
    {
        return toAjax(workBussinessInfoFocService.saveOrUpdate(workBussinessInfoFoc));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:focBusinessInfo:edit")
    @Log(title = "foc上线企业附件", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkBussinessInfoFoc workBussinessInfoFoc)
    {
        try{
            boolean b = workBussinessInfoFocService.updateById(workBussinessInfoFoc);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:focBusinessInfo:remove")
    @Log(title = "foc上线企业附件", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(workBussinessInfoFocService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<WorkBussinessInfoFoc> util = new ExcelUtil<>(WorkBussinessInfoFoc.class);
        util.importTemplateExcel(response, "foc上线企业附件数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "foc上线企业附件", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:focBusinessInfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<WorkBussinessInfoFoc> util = new ExcelUtil<>(WorkBussinessInfoFoc.class);
        List<WorkBussinessInfoFoc> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = workBussinessInfoFocService.importWorkBussinessInfoFoc(dataList, updateSupport, operName);
        return success(message);
    }
}
