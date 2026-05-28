package cn.wilmar.work.controller;

import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointTurnover;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointTurnoverService;
import cn.wilmar.work.service.impl.DocumentAuditResultCheckpointTurnoverServiceImpl;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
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
 * 审核结果2.2-校验点记录Controller
 * 
 * @author kongjie
 * @date 2024-02-27
 */
@Api("审核结果2.2-校验点记录")
@RestController
@RequestMapping("/turnover")
public class DocumentAuditResultCheckpointTurnoverController extends BaseController
{
    @Autowired
    private IDocumentAuditResultCheckpointTurnoverService documentAuditResultCheckpointTurnoverService;

    @Autowired
    private DocumentAuditResultCheckpointTurnoverServiceImpl auditResultCheckpointTurnoverService;

    @ApiOperation("查询列表")
//    @RequiresPermissions("work:turnover:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover)
    {
        startPage();
        List<DocumentAuditResultCheckpointTurnover> list = documentAuditResultCheckpointTurnoverService.selectDocumentAuditResultCheckpointTurnoverList(documentAuditResultCheckpointTurnover);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:turnover:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(documentAuditResultCheckpointTurnoverService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:turnover:export")
    @FopLog(title = "审核结果2.2-校验点记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover)
    {
        long count = documentAuditResultCheckpointTurnoverService.selectDocumentAuditResultCheckpointTurnoverCount(documentAuditResultCheckpointTurnover);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultCheckpointTurnover> list = documentAuditResultCheckpointTurnoverService.selectDocumentAuditResultCheckpointTurnoverList(documentAuditResultCheckpointTurnover);
        ExcelUtil<DocumentAuditResultCheckpointTurnover> util = new ExcelUtil<DocumentAuditResultCheckpointTurnover>(DocumentAuditResultCheckpointTurnover.class);
        util.exportExcel(response, list, "审核结果2.2-校验点记录数据");
    }

    @ApiOperation("获取详细信息")
//    @RequiresPermissions("work:turnover:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentAuditResultCheckpointTurnoverService.selectDocumentAuditResultCheckpointTurnoverById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:turnover:add")
    @FopLog(title = "审核结果2.2-校验点记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover)
    {
        return toAjax(documentAuditResultCheckpointTurnoverService.saveOrUpdate(documentAuditResultCheckpointTurnover));
    }

    @ApiOperation("保存（新增或修改）")
    @RequiresPermissions("work:turnover:edit")
    @FopLog(title = "审核结果2.2-校验点记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody List<DocumentAuditResultCheckpointTurnover> documentAuditResultCheckpointTurnoverList)
    {
        try{
            boolean b = documentAuditResultCheckpointTurnoverService.saveOrUpdateBatch(documentAuditResultCheckpointTurnoverList);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:turnover:remove")
    @FopLog(title = "审核结果2.2-校验点记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentAuditResultCheckpointTurnoverService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultCheckpointTurnover> util = new ExcelUtil<>(DocumentAuditResultCheckpointTurnover.class);
        util.importTemplateExcel(response, "审核结果2.2-校验点记录数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "审核结果2.2-校验点记录", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:turnover:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultCheckpointTurnover> util = new ExcelUtil<>(DocumentAuditResultCheckpointTurnover.class);
        List<DocumentAuditResultCheckpointTurnover> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documentAuditResultCheckpointTurnoverService.importDocumentAuditResultCheckpointTurnover(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("根据单据号和推送伦次获取单据")
    @GetMapping("/{documentNumber}/{pushTimes}")
    public R getBack(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes)
    {
        return R.ok(auditResultCheckpointTurnoverService.getBack(documentNumber, pushTimes));
    }
}
