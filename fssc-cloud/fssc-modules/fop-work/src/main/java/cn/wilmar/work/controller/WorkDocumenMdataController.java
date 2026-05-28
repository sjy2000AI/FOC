package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.DocumenSpilit;
import cn.wilmar.work.service.IDocumenSpilitService;
import com.ruoyi.common.log.annotation.FopLog;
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
import cn.wilmar.work.domain.WorkDocumenMdata;
import cn.wilmar.work.service.IWorkDocumenMdataService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 单据类型主数据Controller
 * 
 * @author kongjie
 * @date 2024-01-25
 */
@Api("单据类型主数据")
@RestController
@RequestMapping("/WorkDocumenMdata")
public class WorkDocumenMdataController extends BaseController
{
    @Autowired
    private IWorkDocumenMdataService workDocumenMdataService;

    @Autowired
    private IDocumenSpilitService documenSpilitService;

    @ApiOperation("查询列表")
//    @RequiresPermissions("work:WorkDocumenMdata:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkDocumenMdata workDocumenMdata)
    {
        startPage();
        List<WorkDocumenMdata> list = workDocumenMdataService.selectWorkDocumenMdataList(workDocumenMdata);
        return getDataTable(list);
    }

    @ApiOperation("查询全量数据")
//    @RequiresPermissions("work:WorkDocumenMdata:list")
    @GetMapping("/listAll")
    public AjaxResult listAll()
    {
        return AjaxResult.success(workDocumenMdataService.list());
    }

    @ApiOperation("导出列表")
    @RequiresPermissions("work:WorkDocumenMdata:export")
    @FopLog(title = "单据类型主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkDocumenMdata workDocumenMdata)
    {
        List<WorkDocumenMdata> list = workDocumenMdataService.selectWorkDocumenMdataList(workDocumenMdata);
        ExcelUtil<WorkDocumenMdata> util = new ExcelUtil<WorkDocumenMdata>(WorkDocumenMdata.class);
        util.exportExcel(response, list, "单据类型主数据数据");
    }

    @ApiOperation("获取详细信息")
//    @RequiresPermissions("work:WorkDocumenMdata:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(workDocumenMdataService.selectWorkDocumenMdataById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:WorkDocumenMdata:add")
    @FopLog(title = "单据类型主数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkDocumenMdata workDocumenMdata)
    {
        return toAjax(workDocumenMdataService.saveOrUpdate(workDocumenMdata));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:WorkDocumenMdata:edit")
    @FopLog(title = "单据类型主数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkDocumenMdata workDocumenMdata)
    {
        boolean b = false;
        String msg = null;
        try{
            b = workDocumenMdataService.saveOrUpdate(workDocumenMdata);
            if (b) {
                String documentTypeCode = workDocumenMdata.getDocumentTypeCode();
                String documentTypeDesc = workDocumenMdata.getDocumentTypeDesc();
                documenSpilitService.updateDocumentTypeDesc(documentTypeCode, documentTypeDesc);
                msg = "修改成功";
            } else {
                msg = "修改失败, 原因：并发限制";
            }
            return toAjax(b, msg);
        } catch (Exception e) {
            b = false;
            msg = e.getMessage();
            return toAjax(b, msg);
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:WorkDocumenMdata:remove")
    @FopLog(title = "单据类型主数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(workDocumenMdataService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<WorkDocumenMdata> util = new ExcelUtil<>(WorkDocumenMdata.class);
        util.importTemplateExcel(response, "单据类型主数据数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "单据类型主数据", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:WorkDocumenMdata:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<WorkDocumenMdata> util = new ExcelUtil<>(WorkDocumenMdata.class);
        List<WorkDocumenMdata> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = workDocumenMdataService.importWorkDocumenMdata(dataList, updateSupport, operName);
        return success(message);
    }
}
