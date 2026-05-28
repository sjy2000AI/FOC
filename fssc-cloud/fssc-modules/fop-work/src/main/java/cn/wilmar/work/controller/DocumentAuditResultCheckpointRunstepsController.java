package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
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
import cn.wilmar.work.domain.DocumentAuditResultCheckpointRunsteps;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointRunstepsService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 校验点运行步骤Controller
 * 
 * @author kongjie
 * @date 2024-02-23
 */
@Api("校验点运行步骤")
@RestController
@RequestMapping("/CheckpointRunsteps")
public class DocumentAuditResultCheckpointRunstepsController extends BaseController
{
    @Autowired
    private IDocumentAuditResultCheckpointRunstepsService documentAuditResultCheckpointRunstepsService;

    @ApiOperation("查询列表")
//    @RequiresPermissions("work:CheckpointRunsteps:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps)
    {
        startPage();
        List<DocumentAuditResultCheckpointRunsteps> list = documentAuditResultCheckpointRunstepsService.selectDocumentAuditResultCheckpointRunstepsList(documentAuditResultCheckpointRunsteps);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:CheckpointRunsteps:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(documentAuditResultCheckpointRunstepsService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:CheckpointRunsteps:export")
    @FopLog(title = "校验点运行步骤", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps)
    {
        long count = documentAuditResultCheckpointRunstepsService.selectDocumentAuditResultCheckpointRunstepsCount(documentAuditResultCheckpointRunsteps);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultCheckpointRunsteps> list = documentAuditResultCheckpointRunstepsService.selectDocumentAuditResultCheckpointRunstepsList(documentAuditResultCheckpointRunsteps);
        ExcelUtil<DocumentAuditResultCheckpointRunsteps> util = new ExcelUtil<DocumentAuditResultCheckpointRunsteps>(DocumentAuditResultCheckpointRunsteps.class);
        util.exportExcel(response, list, "校验点运行步骤数据");
    }

    @ApiOperation("获取详细信息")
//    @RequiresPermissions("work:CheckpointRunsteps:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentAuditResultCheckpointRunstepsService.selectDocumentAuditResultCheckpointRunstepsById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:CheckpointRunsteps:add")
    @FopLog(title = "校验点运行步骤", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps)
    {
        return toAjax(documentAuditResultCheckpointRunstepsService.saveOrUpdate(documentAuditResultCheckpointRunsteps));
    }

    @ApiOperation("保存（新增或修改）")
    @RequiresPermissions("work:CheckpointRunsteps:edit")
    @FopLog(title = "校验点运行步骤", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody List<DocumentAuditResultCheckpointRunsteps> documentAuditResultCheckpointRunstepsList)
    {
        try{
            boolean b = documentAuditResultCheckpointRunstepsService.saveOrUpdateBatch(documentAuditResultCheckpointRunstepsList);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:CheckpointRunsteps:remove")
    @FopLog(title = "校验点运行步骤", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentAuditResultCheckpointRunstepsService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultCheckpointRunsteps> util = new ExcelUtil<>(DocumentAuditResultCheckpointRunsteps.class);
        util.importTemplateExcel(response, "校验点运行步骤数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "校验点运行步骤", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:CheckpointRunsteps:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultCheckpointRunsteps> util = new ExcelUtil<>(DocumentAuditResultCheckpointRunsteps.class);
        List<DocumentAuditResultCheckpointRunsteps> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documentAuditResultCheckpointRunstepsService.importDocumentAuditResultCheckpointRunsteps(dataList, updateSupport, operName);
        return success(message);
    }
}
