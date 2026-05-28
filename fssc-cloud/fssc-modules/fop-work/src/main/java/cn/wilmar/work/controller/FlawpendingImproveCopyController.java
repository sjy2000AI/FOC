package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.FlawpendingImprove;
import cn.wilmar.work.mapper.FlawpendingImproveCopyMapper;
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
import cn.wilmar.work.domain.FlawpendingImproveCopy;
import cn.wilmar.work.service.IFlawpendingImproveCopyService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 改善措施实体Controller
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Api("改善措施实体")
@RestController
@RequestMapping("/flawpendingImproveCopy")
public class FlawpendingImproveCopyController extends BaseController
{
    @Autowired
    private IFlawpendingImproveCopyService flawpendingImproveCopyService;

    @Autowired
    private FlawpendingImproveCopyMapper flawpendingImproveCopyMapper;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawpendingImproveCopy flawpendingImproveCopy)
    {
        startPage();
        List<FlawpendingImproveCopy> list = flawpendingImproveCopyService.selectFlawpendingImproveCopyList(flawpendingImproveCopy);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingImproveCopyService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "改善措施实体", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawpendingImproveCopy flawpendingImproveCopy)
    {
        List<FlawpendingImproveCopy> list = flawpendingImproveCopyService.selectFlawpendingImproveCopyList(flawpendingImproveCopy);
        ExcelUtil<FlawpendingImproveCopy> util = new ExcelUtil<FlawpendingImproveCopy>(FlawpendingImproveCopy.class);
        util.exportExcel(response, list, "改善措施实体数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingImproveCopyService.selectFlawpendingImproveCopyById(id));
    }

    @ApiOperation("新增")
    @Log(title = "改善措施实体", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawpendingImproveCopy flawpendingImproveCopy)
    {
        return toAjax(flawpendingImproveCopyService.saveOrUpdate(flawpendingImproveCopy));
    }

    @ApiOperation("修改")
    @Log(title = "改善措施实体", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawpendingImproveCopy flawpendingImproveCopy)
    {
        try{
            boolean b = flawpendingImproveCopyService.updateById(flawpendingImproveCopy);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "改善措施实体", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawpendingImproveCopyService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlawpendingImproveCopy> util = new ExcelUtil<>(FlawpendingImproveCopy.class);
        util.importTemplateExcel(response, "改善措施实体数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "改善措施实体", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlawpendingImproveCopy> util = new ExcelUtil<>(FlawpendingImproveCopy.class);
        List<FlawpendingImproveCopy> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawpendingImproveCopyService.importFlawpendingImproveCopy(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("根据流程编号查询改善措施")
    @GetMapping("/processNumber/{processNumber}")
    public AjaxResult getByProcessNumber(@PathVariable String processNumber) {
        try {
            // 构造查询条件
            FlawpendingImproveCopy query = new FlawpendingImproveCopy();
            query.setProcessNumber(processNumber);

            // 调用 service 查询
            List<FlawpendingImproveCopy> result = flawpendingImproveCopyMapper.selectFlawpendingImproveCopyList(query);

            return success(result);
        } catch (Exception e) {
            return AjaxResult.error("查询失败: " + e.getMessage());
        }
    }
}
