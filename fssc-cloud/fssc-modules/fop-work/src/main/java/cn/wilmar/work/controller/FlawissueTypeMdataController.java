package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.FlawissueTypeMdata;
import cn.wilmar.work.service.IFlawissueTypeMdataService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 瑕疵问题类别主数据Controller
 * 
 * @author lujunda
 * @date 2025-05-29
 */
@Api("瑕疵问题类别主数据")
@RestController
@RequestMapping("/FlawIssueMdata")
public class FlawissueTypeMdataController extends BaseController
{
    @Autowired
    private IFlawissueTypeMdataService flawissueTypeMdataService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawissueTypeMdata flawissueTypeMdata)
    {
        startPage();
        List<FlawissueTypeMdata> list = flawissueTypeMdataService.selectFlawissueTypeMdataList(flawissueTypeMdata);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据（树形结构）")
    @GetMapping("/listAll")
    public AjaxResult getTreeData(@RequestParam String processTypeCode) {
        List<FlawissueTypeMdata.FlawTypeTree> tree = flawissueTypeMdataService.getFlawTypeTree(processTypeCode);
        return success(tree);
    }

    @ApiOperation("导出列表")
    @Log(title = "瑕疵问题类别主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawissueTypeMdata flawissueTypeMdata)
    {
        List<FlawissueTypeMdata> list = flawissueTypeMdataService.selectFlawissueTypeMdataList(flawissueTypeMdata);
        ExcelUtil<FlawissueTypeMdata> util = new ExcelUtil<FlawissueTypeMdata>(FlawissueTypeMdata.class);
        util.exportExcel(response, list, "瑕疵问题类别主数据数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawissueTypeMdataService.selectFlawissueTypeMdataById(id));
    }

    @ApiOperation("新增")
    @Log(title = "瑕疵问题类别主数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawissueTypeMdata flawissueTypeMdata)
    {
        return toAjax(flawissueTypeMdataService.saveOrUpdate(flawissueTypeMdata));
    }

    @ApiOperation("修改")
    @Log(title = "瑕疵问题类别主数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawissueTypeMdata flawissueTypeMdata)
    {
        try{
            boolean b = flawissueTypeMdataService.updateById(flawissueTypeMdata);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "瑕疵问题类别主数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawissueTypeMdataService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlawissueTypeMdata> util = new ExcelUtil<>(FlawissueTypeMdata.class);
        util.importTemplateExcel(response, "瑕疵问题类别主数据数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "瑕疵问题类别主数据", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlawissueTypeMdata> util = new ExcelUtil<>(FlawissueTypeMdata.class);
        List<FlawissueTypeMdata> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawissueTypeMdataService.importFlawissueTypeMdata(dataList, updateSupport, operName);
        logger.info( "message"+message);
        return success(message);
    }
}
