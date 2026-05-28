package cn.wilmar.work.controller;

import cn.wilmar.work.domain.DocumenFlowtype;
import cn.wilmar.work.service.IDocumenFlowtypeService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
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
 * 流程类型主数据维护Controller
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
@Api("流程类型主数据维护")
@RestController
@RequestMapping("/flowtype")
public class DocumenFlowtypeController extends BaseController
{
    @Autowired
    private IDocumenFlowtypeService documenFlowtypeService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:flowtype:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumenFlowtype documenFlowtype)
    {
        startPage();
        List<DocumenFlowtype> list = documenFlowtypeService.selectDocumenFlowtypeList(documenFlowtype);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:flowtype:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(documenFlowtypeService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:flowtype:export")
    @Log(title = "流程类型主数据维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumenFlowtype documenFlowtype)
    {
        List<DocumenFlowtype> list = documenFlowtypeService.selectDocumenFlowtypeList(documenFlowtype);
        ExcelUtil<DocumenFlowtype> util = new ExcelUtil<DocumenFlowtype>(DocumenFlowtype.class);
        util.exportExcel(response, list, "流程类型主数据维护数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:flowtype:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documenFlowtypeService.selectDocumenFlowtypeById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:flowtype:add")
    @Log(title = "流程类型主数据维护", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumenFlowtype documenFlowtype)
    {
        return toAjax(documenFlowtypeService.saveOrUpdate(documenFlowtype));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:flowtype:edit")
    @Log(title = "流程类型主数据维护", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumenFlowtype documenFlowtype)
    {
        try{
            boolean b = documenFlowtypeService.updateById(documenFlowtype);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:flowtype:remove")
    @Log(title = "流程类型主数据维护", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documenFlowtypeService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumenFlowtype> util = new ExcelUtil<>(DocumenFlowtype.class);
        util.importTemplateExcel(response, "流程类型主数据维护数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "流程类型主数据维护", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:flowtype:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumenFlowtype> util = new ExcelUtil<>(DocumenFlowtype.class);
        List<DocumenFlowtype> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documenFlowtypeService.importDocumenFlowtype(dataList, updateSupport, operName);
        return success(message);
    }
}
