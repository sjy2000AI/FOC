package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollectionUtil;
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
import cn.wilmar.work.domain.DocumenSpilitTurnover;
import cn.wilmar.work.service.IDocumenSpilitTurnoverService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 分单日志Controller
 * 
 * @author shijunyi
 * @date 2025-05-13
 */
@Api("分单日志")
@RestController
@RequestMapping("/spilitturnover")
public class DocumenSpilitTurnoverController extends BaseController
{
    @Autowired
    private IDocumenSpilitTurnoverService documenSpilitTurnoverService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:spilitturnover:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumenSpilitTurnover documenSpilitTurnover)
    {
        startPage();
        if (CollectionUtil.isNotEmpty(documenSpilitTurnover.getCreateTimeRange())) {
            documenSpilitTurnover.setCreateTimeStart(documenSpilitTurnover.getCreateTimeRange().getFirst());
            documenSpilitTurnover.setCreateTimeEnd(documenSpilitTurnover.getCreateTimeRange().getLast());
        }
        List<DocumenSpilitTurnover> list = documenSpilitTurnoverService.selectDocumenSpilitTurnoverList(documenSpilitTurnover);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:spilitturnover:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(documenSpilitTurnoverService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:spilitturnover:export")
    @Log(title = "分单日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumenSpilitTurnover documenSpilitTurnover)
    {
        List<DocumenSpilitTurnover> list = documenSpilitTurnoverService.selectDocumenSpilitTurnoverList(documenSpilitTurnover);
        ExcelUtil<DocumenSpilitTurnover> util = new ExcelUtil<DocumenSpilitTurnover>(DocumenSpilitTurnover.class);
        util.exportExcel(response, list, "分单日志数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:spilitturnover:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(documenSpilitTurnoverService.selectDocumenSpilitTurnoverById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:spilitturnover:add")
    @Log(title = "分单日志", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumenSpilitTurnover documenSpilitTurnover)
    {
        return toAjax(documenSpilitTurnoverService.saveOrUpdate(documenSpilitTurnover));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:spilitturnover:edit")
    @Log(title = "分单日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumenSpilitTurnover documenSpilitTurnover)
    {
        try{
            boolean b = documenSpilitTurnoverService.updateById(documenSpilitTurnover);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:spilitturnover:remove")
    @Log(title = "分单日志", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(documenSpilitTurnoverService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumenSpilitTurnover> util = new ExcelUtil<>(DocumenSpilitTurnover.class);
        util.importTemplateExcel(response, "分单日志数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "分单日志", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:spilitturnover:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumenSpilitTurnover> util = new ExcelUtil<>(DocumenSpilitTurnover.class);
        List<DocumenSpilitTurnover> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documenSpilitTurnoverService.importDocumenSpilitTurnover(dataList, updateSupport, operName);
        return success(message);
    }
}
