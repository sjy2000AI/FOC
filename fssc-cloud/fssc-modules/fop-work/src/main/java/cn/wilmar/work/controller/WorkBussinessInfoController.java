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
import cn.wilmar.work.domain.WorkBussinessInfo;
import cn.wilmar.work.service.IWorkBussinessInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 上线企业附件Controller
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
@Api("上线企业附件")
@RestController
@RequestMapping("/businessInfo")
public class WorkBussinessInfoController extends BaseController
{
    @Autowired
    private IWorkBussinessInfoService workBussinessInfoService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:businessInfo:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkBussinessInfo workBussinessInfo)
    {
        startPage();
        List<WorkBussinessInfo> list = workBussinessInfoService.selectWorkBussinessInfoList(workBussinessInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:businessInfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(workBussinessInfoService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:businessInfo:export")
    @Log(title = "上线企业附件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkBussinessInfo workBussinessInfo)
    {
        List<WorkBussinessInfo> list = workBussinessInfoService.selectWorkBussinessInfoList(workBussinessInfo);
        ExcelUtil<WorkBussinessInfo> util = new ExcelUtil<WorkBussinessInfo>(WorkBussinessInfo.class);
        util.exportExcel(response, list, "上线企业附件数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:businessInfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(workBussinessInfoService.selectWorkBussinessInfoById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:businessInfo:add")
    @Log(title = "上线企业附件", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkBussinessInfo workBussinessInfo)
    {
        return toAjax(workBussinessInfoService.saveOrUpdate(workBussinessInfo));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:businessInfo:edit")
    @Log(title = "上线企业附件", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkBussinessInfo workBussinessInfo)
    {
        try{
            boolean b = workBussinessInfoService.updateById(workBussinessInfo);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:businessInfo:remove")
    @Log(title = "上线企业附件", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(workBussinessInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<WorkBussinessInfo> util = new ExcelUtil<>(WorkBussinessInfo.class);
        util.importTemplateExcel(response, "上线企业附件数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "上线企业附件", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:businessInfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<WorkBussinessInfo> util = new ExcelUtil<>(WorkBussinessInfo.class);
        List<WorkBussinessInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = workBussinessInfoService.importWorkBussinessInfo(dataList, updateSupport, operName);
        return success(message);
    }
}
