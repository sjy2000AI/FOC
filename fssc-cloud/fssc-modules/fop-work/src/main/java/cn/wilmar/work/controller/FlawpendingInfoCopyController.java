package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.FlawpendingInfo;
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
import cn.wilmar.work.domain.FlawpendingInfoCopy;
import cn.wilmar.work.service.IFlawpendingInfoCopyService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 瑕疵分析实际Controller
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Api("瑕疵分析实际")
@RestController
@RequestMapping("/flawpendingInfoCopy")
public class FlawpendingInfoCopyController extends BaseController
{
    @Autowired
    private IFlawpendingInfoCopyService flawpendingInfoCopyService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawpendingInfoCopy flawpendingInfoCopy)
    {
        startPage();
        List<FlawpendingInfoCopy> list = flawpendingInfoCopyService.selectFlawpendingInfoCopyList(flawpendingInfoCopy);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingInfoCopyService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "瑕疵分析实际", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawpendingInfoCopy flawpendingInfoCopy)
    {
        List<FlawpendingInfoCopy> list = flawpendingInfoCopyService.selectFlawpendingInfoCopyList(flawpendingInfoCopy);
        ExcelUtil<FlawpendingInfoCopy> util = new ExcelUtil<FlawpendingInfoCopy>(FlawpendingInfoCopy.class);
        util.exportExcel(response, list, "瑕疵分析实际数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingInfoCopyService.selectFlawpendingInfoCopyById(id));
    }

    @ApiOperation("新增")
    @Log(title = "瑕疵分析实际", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawpendingInfoCopy flawpendingInfoCopy)
    {
        return toAjax(flawpendingInfoCopyService.saveOrUpdate(flawpendingInfoCopy));
    }

    @ApiOperation("修改")
    @Log(title = "瑕疵分析实际", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawpendingInfoCopy flawpendingInfoCopy)
    {
        try{
            boolean b = flawpendingInfoCopyService.updateById(flawpendingInfoCopy);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "瑕疵分析实际", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawpendingInfoCopyService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlawpendingInfoCopy> util = new ExcelUtil<>(FlawpendingInfoCopy.class);
        util.importTemplateExcel(response, "瑕疵分析实际数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "瑕疵分析实际", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlawpendingInfoCopy> util = new ExcelUtil<>(FlawpendingInfoCopy.class);
        List<FlawpendingInfoCopy> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawpendingInfoCopyService.importFlawpendingInfoCopy(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("根据流程编号查询瑕疵分析信息")
    @GetMapping("/processNumber/{processNumber}")
    public AjaxResult getInfoByProcessNumber(@PathVariable("processNumber") String processNumber)
    {
        List<FlawpendingInfoCopy> infoList = flawpendingInfoCopyService.getFlawpendingInfoByProcessNumber(processNumber);
        if (infoList != null && !infoList.isEmpty()) {
            return success(infoList);
        } else {
            return success();
        }
    }
}
