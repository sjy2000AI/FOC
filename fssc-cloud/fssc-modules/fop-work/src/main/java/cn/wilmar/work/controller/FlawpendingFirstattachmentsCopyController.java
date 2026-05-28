package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.FlawpendingFirstattachments;
import cn.wilmar.work.mapper.FlawpendingFirstattachmentsCopyMapper;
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
import cn.wilmar.work.domain.FlawpendingFirstattachmentsCopy;
import cn.wilmar.work.service.IFlawpendingFirstattachmentsCopyService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审核岗第一次实体Controller
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Api("审核岗第一次实体")
@RestController
@RequestMapping("/flawpendingFirstCopy")
public class FlawpendingFirstattachmentsCopyController extends BaseController
{
    @Autowired
    private IFlawpendingFirstattachmentsCopyService flawpendingFirstattachmentsCopyService;

    @Autowired
    private FlawpendingFirstattachmentsCopyMapper flawpendingFirstattachmentsCopyMapper;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy)
    {
        startPage();
        List<FlawpendingFirstattachmentsCopy> list = flawpendingFirstattachmentsCopyService.selectFlawpendingFirstattachmentsCopyList(flawpendingFirstattachmentsCopy);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingFirstattachmentsCopyService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "审核岗第一次实体", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy)
    {
        List<FlawpendingFirstattachmentsCopy> list = flawpendingFirstattachmentsCopyService.selectFlawpendingFirstattachmentsCopyList(flawpendingFirstattachmentsCopy);
        ExcelUtil<FlawpendingFirstattachmentsCopy> util = new ExcelUtil<FlawpendingFirstattachmentsCopy>(FlawpendingFirstattachmentsCopy.class);
        util.exportExcel(response, list, "审核岗第一次实体数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingFirstattachmentsCopyService.selectFlawpendingFirstattachmentsCopyById(id));
    }

    @ApiOperation("新增")
    @Log(title = "审核岗第一次实体", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy)
    {
        return toAjax(flawpendingFirstattachmentsCopyService.saveOrUpdate(flawpendingFirstattachmentsCopy));
    }

    @ApiOperation("修改")
    @Log(title = "审核岗第一次实体", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy)
    {
        try{
            boolean b = flawpendingFirstattachmentsCopyService.updateById(flawpendingFirstattachmentsCopy);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "审核岗第一次实体", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawpendingFirstattachmentsCopyService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlawpendingFirstattachmentsCopy> util = new ExcelUtil<>(FlawpendingFirstattachmentsCopy.class);
        util.importTemplateExcel(response, "审核岗第一次实体数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "审核岗第一次实体", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlawpendingFirstattachmentsCopy> util = new ExcelUtil<>(FlawpendingFirstattachmentsCopy.class);
        List<FlawpendingFirstattachmentsCopy> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawpendingFirstattachmentsCopyService.importFlawpendingFirstattachmentsCopy(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("批量保存附件信息（实体）")
    @Log(title = "审核岗第一次申诉附件（实体）", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public AjaxResult batchSave(@RequestBody List<FlawpendingFirstattachmentsCopy> attachmentsList) {
        try {
            flawpendingFirstattachmentsCopyService.saveBatch(attachmentsList);
            logger.info("批量保存成功");
            return AjaxResult.success("批量保存成功");
        } catch (Exception e) {
            return AjaxResult.error("批量保存失败: " + e.getMessage());
        }
    }

    @ApiOperation("根据流程编号查询附件信息")
    @GetMapping("/getAttachments")
    public AjaxResult getAttachments(String processNumber) {
        FlawpendingFirstattachmentsCopy flawpendingFirstattachments = new FlawpendingFirstattachmentsCopy();
        flawpendingFirstattachments.setProcessNumber(processNumber);
        List<FlawpendingFirstattachmentsCopy> list = flawpendingFirstattachmentsCopyMapper.selectFlawpendingFirstattachmentsCopyList(flawpendingFirstattachments);
        logger.info("查询附件信息: {}", list);
        return AjaxResult.success(list);
    }


}
