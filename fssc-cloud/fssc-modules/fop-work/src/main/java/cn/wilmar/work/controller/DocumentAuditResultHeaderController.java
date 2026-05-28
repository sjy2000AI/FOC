package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import cn.wilmar.work.domain.DocumentAuditResultHeader;
import cn.wilmar.work.service.IDocumentAuditResultHeaderService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审核结果-单据头信息Controller
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Api("审核结果-单据头信息")
@RestController
@RequestMapping("/ResultHeader")
public class DocumentAuditResultHeaderController extends BaseController
{
    @Autowired
    private IDocumentAuditResultHeaderService documentAuditResultHeaderService;

    /**
     * 查询审核结果-单据头信息列表
     */
    @ApiOperation("查询审核结果-单据头信息列表")
//    @RequiresPermissions("work:ResultHeader:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultHeader documentAuditResultHeader)
    {
        startPage();
        List<DocumentAuditResultHeader> list = documentAuditResultHeaderService.selectDocumentAuditResultHeaderList(documentAuditResultHeader);
        return getDataTable(list);
    }

    @ApiOperation("根据documentId查找resultHeader")
//    @RequiresPermissions("work:ResultHeader:list")
    @GetMapping("/byDocumentId/{documentNumber}/{pushTimes}")
    public AjaxResult list(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes)
    {
        DocumentAuditResultHeader result = documentAuditResultHeaderService.selectByDocumentId(documentNumber, pushTimes);
        return AjaxResult.success(result);
    }

    /**
     * 导出审核结果-单据头信息列表
     */
//    @RequiresPermissions("work:ResultHeader:export")
    @FopLog(title = "审核结果-单据头信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultHeader documentAuditResultHeader)
    {
        long count = documentAuditResultHeaderService.selectDocumentAuditResultHeaderCount(documentAuditResultHeader);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultHeader> list = documentAuditResultHeaderService.selectDocumentAuditResultHeaderList(documentAuditResultHeader);
        ExcelUtil<DocumentAuditResultHeader> util = new ExcelUtil<DocumentAuditResultHeader>(DocumentAuditResultHeader.class);
        util.exportExcel(response, list, "审核结果-单据头信息数据");
    }

    /**
     * 获取审核结果-单据头信息详细信息
     */
//    @RequiresPermissions("work:ResultHeader:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentAuditResultHeaderService.selectDocumentAuditResultHeaderById(id));
    }

    /**
     * 新增审核结果-单据头信息
     */
//    @RequiresPermissions("work:ResultHeader:add")
    @FopLog(title = "审核结果-单据头信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultHeader documentAuditResultHeader)
    {
        return toAjax(documentAuditResultHeaderService.saveOrUpdate(documentAuditResultHeader));
    }

    /**
     * 修改审核结果-单据头信息
     */
//    @RequiresPermissions("work:ResultHeader:edit")
    @FopLog(title = "审核结果-单据头信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumentAuditResultHeader documentAuditResultHeader)
    {
        return toAjax(documentAuditResultHeaderService.saveOrUpdate(documentAuditResultHeader));
    }

    @FopLog(title = "审核结果-单据头信息", businessType = BusinessType.UPDATE)
    @PutMapping("/batch")
    public AjaxResult editBatch(@RequestBody List<DocumentAuditResultHeader> documentAuditResultHeaderList)
    {
        return toAjax(documentAuditResultHeaderService.saveOrUpdateBatch(documentAuditResultHeaderList));
    }

    /**
     * 删除审核结果-单据头信息
     */
//    @RequiresPermissions("work:ResultHeader:remove")
    @FopLog(title = "审核结果-单据头信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentAuditResultHeaderService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultHeader> util = new ExcelUtil<>(DocumentAuditResultHeader.class);
        util.importTemplateExcel(response, "审核结果-单据头信息数据模板");
    }

    /**
     * 导入审核结果-单据头信息
     */
    @FopLog(title = "审核结果-单据头信息", businessType = BusinessType.IMPORT)
//    @RequiresPermissions("work:ResultHeader:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultHeader> util = new ExcelUtil<>(DocumentAuditResultHeader.class);
        List<DocumentAuditResultHeader> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documentAuditResultHeaderService.importDocumentAuditResultHeader(dataList, updateSupport, operName);
        return success(message);
    }
}
