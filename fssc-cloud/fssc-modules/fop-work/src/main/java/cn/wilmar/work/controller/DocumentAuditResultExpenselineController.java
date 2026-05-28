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
import cn.wilmar.work.domain.DocumentAuditResultExpenseline;
import cn.wilmar.work.service.IDocumentAuditResultExpenselineService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审核结果2-交易明细行Controller
 * 
 * @author kongjie
 * @date 2023-12-29
 */
@Api("审核结果费用行")
@RestController
@RequestMapping("/ResultExpenseline")
public class DocumentAuditResultExpenselineController extends BaseController
{
    @Autowired
    private IDocumentAuditResultExpenselineService documentAuditResultExpenselineService;

    /**
     * 查询审核结果2-交易明细行列表
     */
    @ApiOperation("查询审核结果2-交易明细行列表")
//    @RequiresPermissions("work:ResultExpenseline:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultExpenseline documentAuditResultExpenseline)
    {
        startPage();
        List<DocumentAuditResultExpenseline> list = documentAuditResultExpenselineService.selectDocumentAuditResultExpenselineList(documentAuditResultExpenseline);
        return getDataTable(list);
    }

    /**
     * 导出审核结果2-交易明细行列表
     */
//    @RequiresPermissions("work:ResultExpenseline:export")
    @FopLog(title = "审核结果费用行", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultExpenseline documentAuditResultExpenseline)
    {
        long count = documentAuditResultExpenselineService.selectDocumentAuditResultExpenselineCount(documentAuditResultExpenseline);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultExpenseline> list = documentAuditResultExpenselineService.selectDocumentAuditResultExpenselineList(documentAuditResultExpenseline);
        ExcelUtil<DocumentAuditResultExpenseline> util = new ExcelUtil<DocumentAuditResultExpenseline>(DocumentAuditResultExpenseline.class);
        util.exportExcel(response, list, "审核结果2-交易明细行数据");
    }

    /**
     * 获取审核结果2-交易明细行详细信息
     */
//    @RequiresPermissions("work:ResultExpenseline:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentAuditResultExpenselineService.selectDocumentAuditResultExpenselineById(id));
    }

    /**
     * 根据item_no(交易行号)获取交易行
     * @author kongjie
     */
    @GetMapping(value = "/itemNo/{documentNumber}/{itemNo}/{pushTimes}")
    public AjaxResult getInfoByItemNo(@PathVariable("documentNumber") String documentNumber, @PathVariable("itemNo") String itemNo, @PathVariable("pushTimes") Integer pushTimes)
    {
        return success(documentAuditResultExpenselineService.selectDocumentAuditResultExpenselineByItemNo(documentNumber, itemNo, pushTimes));
    }

    /**
     * 新增审核结果2-交易明细行
     */
//    @RequiresPermissions("work:ResultExpenseline:add")
    @FopLog(title = "审核结果费用行", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultExpenseline documentAuditResultExpenseline)
    {
        return toAjax(documentAuditResultExpenselineService.saveOrUpdate(documentAuditResultExpenseline));
    }

    /**
     * 修改审核结果2-交易明细行
     */
//    @RequiresPermissions("work:ResultExpenseline:edit")
    @FopLog(title = "审核结果费用行", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumentAuditResultExpenseline documentAuditResultExpenseline)
    {
        return toAjax(documentAuditResultExpenselineService.saveOrUpdate(documentAuditResultExpenseline));
    }

    /**
     * 删除审核结果2-交易明细行
     */
//    @RequiresPermissions("work:ResultExpenseline:remove")
    @FopLog(title = "审核结果费用行", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentAuditResultExpenselineService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultExpenseline> util = new ExcelUtil<>(DocumentAuditResultExpenseline.class);
        util.importTemplateExcel(response, "审核结果2-交易明细行数据模板");
    }

    /**
     * 导入审核结果2-交易明细行
     */
    @FopLog(title = "审核结果费用行", businessType = BusinessType.IMPORT)
//    @RequiresPermissions("work:ResultExpenseline:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultExpenseline> util = new ExcelUtil<>(DocumentAuditResultExpenseline.class);
        List<DocumentAuditResultExpenseline> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documentAuditResultExpenselineService.importDocumentAuditResultExpenseline(dataList, updateSupport, operName);
        return success(message);
    }
}
