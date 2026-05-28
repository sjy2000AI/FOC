package cn.wilmar.work.controller;

import cn.wilmar.work.domain.DocumenBusinesstype;
import cn.wilmar.work.service.IDocumenBusinesstypeService;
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
 * 业务类型主数据维护Controller
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
@Api("业务类型主数据维护")
@RestController
@RequestMapping("/businesstype")
public class DocumenBusinesstypeController extends BaseController
{
    @Autowired
    private IDocumenBusinesstypeService documenBusinesstypeService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:businesstype:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumenBusinesstype documenBusinesstype)
    {
        startPage();
        List<DocumenBusinesstype> list = documenBusinesstypeService.selectDocumenBusinesstypeList(documenBusinesstype);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:businesstype:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(documenBusinesstypeService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:businesstype:export")
    @Log(title = "业务类型主数据维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumenBusinesstype documenBusinesstype)
    {
        List<DocumenBusinesstype> list = documenBusinesstypeService.selectDocumenBusinesstypeList(documenBusinesstype);
        ExcelUtil<DocumenBusinesstype> util = new ExcelUtil<DocumenBusinesstype>(DocumenBusinesstype.class);
        util.exportExcel(response, list, "业务类型主数据维护数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:businesstype:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documenBusinesstypeService.selectDocumenBusinesstypeById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:businesstype:add")
    @Log(title = "业务类型主数据维护", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumenBusinesstype documenBusinesstype)
    {
        return toAjax(documenBusinesstypeService.saveOrUpdate(documenBusinesstype));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:businesstype:edit")
    @Log(title = "业务类型主数据维护", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumenBusinesstype documenBusinesstype)
    {
        try{
            boolean b = documenBusinesstypeService.updateById(documenBusinesstype);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:businesstype:remove")
    @Log(title = "业务类型主数据维护", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documenBusinesstypeService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumenBusinesstype> util = new ExcelUtil<>(DocumenBusinesstype.class);
        util.importTemplateExcel(response, "业务类型主数据维护数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "业务类型主数据维护", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:businesstype:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumenBusinesstype> util = new ExcelUtil<>(DocumenBusinesstype.class);
        List<DocumenBusinesstype> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documenBusinesstypeService.importDocumenBusinesstype(dataList, updateSupport, operName);
        return success(message);
    }
}
