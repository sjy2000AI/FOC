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
import cn.wilmar.work.domain.FlawpendingCopy;
import cn.wilmar.work.service.IFlawpendingCopyService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 瑕疵备份Controller
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Api("瑕疵备份")
@RestController
@RequestMapping("/flawpendingCopy")
public class FlawpendingCopyController extends BaseController
{
    @Autowired
    private IFlawpendingCopyService flawpendingCopyService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawpendingCopy flawpendingCopy)
    {
        startPage();
        List<FlawpendingCopy> list = flawpendingCopyService.selectFlawpendingCopyList(flawpendingCopy);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingCopyService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "瑕疵备份", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawpendingCopy flawpendingCopy)
    {
        List<FlawpendingCopy> list = flawpendingCopyService.selectFlawpendingCopyList(flawpendingCopy);
        ExcelUtil<FlawpendingCopy> util = new ExcelUtil<FlawpendingCopy>(FlawpendingCopy.class);
        util.exportExcel(response, list, "瑕疵备份数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingCopyService.selectFlawpendingCopyById(id));
    }

    @ApiOperation("根据流程编号获取详细信息")
    @GetMapping(value = "pro/{processNumber}")
    public AjaxResult getInfoPro(@PathVariable("processNumber") String processNumber)
    {
        return success(flawpendingCopyService.selectFlawpendingByPro(processNumber));
    }


    @ApiOperation("新增")
    @Log(title = "瑕疵备份", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawpendingCopy flawpendingCopy)
    {
        return toAjax(flawpendingCopyService.saveOrUpdate(flawpendingCopy));
    }

    @ApiOperation("修改")
    @Log(title = "瑕疵备份", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawpendingCopy flawpendingCopy)
    {
        try{
            // 截断 loop_reason 字段长度，防止数据截断异常
            if (flawpendingCopy.getLoopReason() != null && flawpendingCopy.getLoopReason().length() > 500) {
                flawpendingCopy.setLoopReason(flawpendingCopy.getLoopReason().substring(0, 500));
            }
            boolean b = flawpendingCopyService.updateById(flawpendingCopy);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "瑕疵备份", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawpendingCopyService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlawpendingCopy> util = new ExcelUtil<>(FlawpendingCopy.class);
        util.importTemplateExcel(response, "瑕疵备份数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "瑕疵备份", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlawpendingCopy> util = new ExcelUtil<>(FlawpendingCopy.class);
        List<FlawpendingCopy> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawpendingCopyService.importFlawpendingCopy(dataList, updateSupport, operName);
        return success(message);
    }
}
