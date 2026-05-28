package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
import cn.wilmar.work.domain.DocumentAuditResultOcrdetail;
import cn.wilmar.work.service.IDocumentAuditResultOcrdetailService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审核结果-ocr详细数据Controller
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Api("审核结果-ocr详细数据")
@RestController
@RequestMapping("/ResultOcrdetail")
public class DocumentAuditResultOcrdetailController extends BaseController
{
    @Autowired
    private IDocumentAuditResultOcrdetailService documentAuditResultOcrdetailService;

    /**
     * 查询审核结果-ocr详细数据列表
     */
    @ApiOperation("查询审核结果-ocr详细数据列表")
//    @RequiresPermissions("work:ResultOcrdetail:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultOcrdetail documentAuditResultOcrdetail)
    {
        startPage();
        List<DocumentAuditResultOcrdetail> list = documentAuditResultOcrdetailService.selectDocumentAuditResultOcrdetailList(documentAuditResultOcrdetail);
        return getDataTable(list);
    }

    /**
     * 导出审核结果-ocr详细数据列表
     */
//    @RequiresPermissions("work:ResultOcrdetail:export")
    @FopLog(title = "审核结果-ocr详细数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultOcrdetail documentAuditResultOcrdetail)
    {
        long count = documentAuditResultOcrdetailService.selectDocumentAuditResultOcrdetailCount(documentAuditResultOcrdetail);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultOcrdetail> list = documentAuditResultOcrdetailService.selectDocumentAuditResultOcrdetailList(documentAuditResultOcrdetail);
        ExcelUtil<DocumentAuditResultOcrdetail> util = new ExcelUtil<DocumentAuditResultOcrdetail>(DocumentAuditResultOcrdetail.class);
        util.exportExcel(response, list, "审核结果-ocr详细数据数据");
    }

    /**
     * 获取审核结果-ocr详细数据详细信息
     */
//    @RequiresPermissions("work:ResultOcrdetail:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentAuditResultOcrdetailService.selectDocumentAuditResultOcrdetailById(id));
    }

    /**
     * 新增审核结果-ocr详细数据
     */
//    @RequiresPermissions("work:ResultOcrdetail:add")
    @FopLog(title = "审核结果-ocr详细数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultOcrdetail documentAuditResultOcrdetail)
    {
        return toAjax(documentAuditResultOcrdetailService.saveOrUpdate(documentAuditResultOcrdetail));
    }

    /**
     * 修改审核结果-ocr详细数据
     */
//    @RequiresPermissions("work:ResultOcrdetail:edit")
    @FopLog(title = "审核结果-ocr详细数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumentAuditResultOcrdetail documentAuditResultOcrdetail)
    {
        return toAjax(documentAuditResultOcrdetailService.saveOrUpdate(documentAuditResultOcrdetail));
    }

    /**
     * 删除审核结果-ocr详细数据
     */
//    @RequiresPermissions("work:ResultOcrdetail:remove")
    @FopLog(title = "审核结果-ocr详细数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentAuditResultOcrdetailService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultOcrdetail> util = new ExcelUtil<>(DocumentAuditResultOcrdetail.class);
        util.importTemplateExcel(response, "审核结果-ocr详细数据数据模板");
    }

    /**
     * 导入审核结果-ocr详细数据
     */
    @FopLog(title = "审核结果-ocr详细数据", businessType = BusinessType.IMPORT)
//    @RequiresPermissions("work:ResultOcrdetail:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultOcrdetail> util = new ExcelUtil<>(DocumentAuditResultOcrdetail.class);
        List<DocumentAuditResultOcrdetail> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documentAuditResultOcrdetailService.importDocumentAuditResultOcrdetail(dataList, updateSupport, operName);
        return success(message);
    }
}
