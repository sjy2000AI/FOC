package cn.wilmar.work.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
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
import cn.wilmar.work.domain.DocumentAuditResultExpenselineOcrLink;
import cn.wilmar.work.service.IDocumentAuditResultExpenselineOcrLinkService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审核结果-交易行与ocr的关系维护Controller
 * 
 * @author kongjie
 * @date 2024-01-02
 */
@Api("审核结果-费用行与ocr关系")
@RestController
@RequestMapping("/link")
public class DocumentAuditResultExpenselineOcrLinkController extends BaseController
{
    @Autowired
    private IDocumentAuditResultExpenselineOcrLinkService documentAuditResultExpenselineOcrLinkService;

    /**
     * 查询审核结果-交易行与ocr的关系维护列表
     */
    @ApiOperation("查询审核结果-交易行与ocr的关系维护列表")
//    @RequiresPermissions("work:link:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink)
    {
        startPage();
        List<DocumentAuditResultExpenselineOcrLink> list = documentAuditResultExpenselineOcrLinkService.selectDocumentAuditResultExpenselineOcrLinkList(documentAuditResultExpenselineOcrLink);
        return getDataTable(list);
    }

    @ApiOperation("根据 documentNumber、pushTimes、checkpointId查找对应记录")
    @GetMapping("/ocrLink/{documentNumber}/{pushTimes}/{checkpointId}")
    public R getOcrLink(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes,
                        @PathVariable("checkpointId") String checkpointId){
        LambdaQueryWrapper<DocumentAuditResultExpenselineOcrLink> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultExpenselineOcrLink::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenselineOcrLink::getPushTimes, pushTimes)
                .eq(DocumentAuditResultExpenselineOcrLink::getCheckpointId, checkpointId);
        List<DocumentAuditResultExpenselineOcrLink> list = documentAuditResultExpenselineOcrLinkService.list(wrapper);
        return R.ok(list);
    }

    @ApiOperation("根据 documentNumber、pushTimes、checkpointId修改对应记录")
    @PostMapping("/ocrLink/{documentNumber}/{pushTimes}/{checkpointId}")
    @Transactional
    public R saveOcrLink(@RequestBody List<String> invoiceNameList, @PathVariable("documentNumber") String documentNumber,
                         @PathVariable("pushTimes") Integer pushTimes, @PathVariable("checkpointId") String checkpointId){
        try {
            // 1.删除该单据对应的link记录
            LambdaQueryWrapper<DocumentAuditResultExpenselineOcrLink> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(DocumentAuditResultExpenselineOcrLink::getDocumentId, documentNumber)
                    .eq(DocumentAuditResultExpenselineOcrLink::getPushTimes, pushTimes)
                    .eq(DocumentAuditResultExpenselineOcrLink::getCheckpointId, checkpointId);
            documentAuditResultExpenselineOcrLinkService.remove(deleteWrapper);
            List<DocumentAuditResultExpenselineOcrLink> linkList = new ArrayList<>();
            // 2.插入一组link记录
            for (String item : invoiceNameList) {
                DocumentAuditResultExpenselineOcrLink linkItem = new DocumentAuditResultExpenselineOcrLink();
                linkItem.setDocumentId(documentNumber);
                linkItem.setPushTimes(pushTimes);
                linkItem.setCheckpointId(checkpointId);
                linkItem.setInvoiceName(item);
                linkList.add(linkItem);
            }
            documentAuditResultExpenselineOcrLinkService.saveBatch(linkList);
            return R.ok("修改成功");
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return R.fail(e.toString());
        }
    }


    /**
     * 导出审核结果-交易行与ocr的关系维护列表
     */
//    @RequiresPermissions("work:link:export")
    @FopLog(title = "审核结果-费用行与ocr关系", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink)
    {
        long count = documentAuditResultExpenselineOcrLinkService.selectDocumentAuditResultExpenselineOcrLinkCount(documentAuditResultExpenselineOcrLink);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultExpenselineOcrLink> list = documentAuditResultExpenselineOcrLinkService.selectDocumentAuditResultExpenselineOcrLinkList(documentAuditResultExpenselineOcrLink);
        ExcelUtil<DocumentAuditResultExpenselineOcrLink> util = new ExcelUtil<DocumentAuditResultExpenselineOcrLink>(DocumentAuditResultExpenselineOcrLink.class);
        util.exportExcel(response, list, "审核结果-交易行与ocr的关系维护数据");
    }

    /**
     * 获取审核结果-交易行与ocr的关系维护详细信息
     */
//    @RequiresPermissions("work:link:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentAuditResultExpenselineOcrLinkService.selectDocumentAuditResultExpenselineOcrLinkById(id));
    }

    /**
     * 新增审核结果-交易行与ocr的关系维护
     */
//    @RequiresPermissions("work:link:add")
    @FopLog(title = "审核结果-费用行与ocr关系", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink)
    {
        return toAjax(documentAuditResultExpenselineOcrLinkService.saveOrUpdate(documentAuditResultExpenselineOcrLink));
    }

    /**
     * 修改审核结果-交易行与ocr的关系维护
     */
//    @RequiresPermissions("work:link:edit")
    @FopLog(title = "审核结果-费用行与ocr关系", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink)
    {
        return toAjax(documentAuditResultExpenselineOcrLinkService.saveOrUpdate(documentAuditResultExpenselineOcrLink));
    }

    /**
     * 删除审核结果-交易行与ocr的关系维护
     */
//    @RequiresPermissions("work:link:remove")
    @FopLog(title = "审核结果-费用行与ocr关系", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentAuditResultExpenselineOcrLinkService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultExpenselineOcrLink> util = new ExcelUtil<>(DocumentAuditResultExpenselineOcrLink.class);
        util.importTemplateExcel(response, "审核结果-交易行与ocr的关系维护数据模板");
    }

    /**
     * 导入审核结果-交易行与ocr的关系维护
     */
    @FopLog(title = "审核结果-费用行与ocr关系", businessType = BusinessType.IMPORT)
//    @RequiresPermissions("work:link:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultExpenselineOcrLink> util = new ExcelUtil<>(DocumentAuditResultExpenselineOcrLink.class);
        List<DocumentAuditResultExpenselineOcrLink> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documentAuditResultExpenselineOcrLinkService.importDocumentAuditResultExpenselineOcrLink(dataList, updateSupport, operName);
        return success(message);
    }
}
