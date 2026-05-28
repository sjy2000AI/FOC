package cn.wilmar.work.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileInfoVO;
import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.DocumentAuditResultOcr;
import cn.wilmar.work.domain.vo.ImageKeyVO;
import cn.wilmar.work.service.IDocumentAuditResultOcrService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核结果3.1-ocr主数据Controller
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Api("审核结果-ocr主数据")
@RestController
@RequestMapping("/ResultOcr")
public class DocumentAuditResultOcrController extends BaseController
{
    @Autowired
    private IDocumentAuditResultOcrService documentAuditResultOcrService;

    @Autowired
    private RemoteFileService remoteFileService;

    private static final String FILE_TYPE_OTHER = "其他";

    /**
     * 查询审核结果3.1-ocr主数据列表
     */
    @ApiOperation("查询校验点和附件的关联信息")
//    @RequiresPermissions("work:ResultOcr:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultOcr documentAuditResultOcr)
    {
//        startPage();
        List<DocumentAuditResultOcr> list = documentAuditResultOcrService.selectDocumentAuditResultOcrList(documentAuditResultOcr);
        return getDataTable(list);
    }

    @ApiOperation("查询附件ocr数据")
//    @RequiresPermissions("work:ResultOcr:list")
    @GetMapping("/list/{documentNumber}/{pushTimes}")
    public TableDataInfo listByDocumentNumber(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes)
    {
//        startPage();
        // 用documentNumber和pushTimes来匹配
        LambdaQueryWrapper<DocumentAuditResultOcr> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultOcr::getBusinessId, documentNumber)
                .eq(DocumentAuditResultOcr::getPushTimes, pushTimes);
        List<DocumentAuditResultOcr> list = documentAuditResultOcrService.list(wrapper);
        // 1.不含“其他”
        List<DocumentAuditResultOcr> withoutOtherList = new ArrayList<>();
        // 2.含“其他”
        List<DocumentAuditResultOcr> withOtherList = new ArrayList<>();
        for (DocumentAuditResultOcr item : list) {
            if (FILE_TYPE_OTHER.equals(item.getType())){
                withOtherList.add(item);
            }else{
                withoutOtherList.add(item);
            }
        }
        if (CollUtil.isNotEmpty(withoutOtherList)){
            withoutOtherList.addAll(withOtherList);
        }else{
            withoutOtherList = withOtherList;
        }
        return getDataTable(withoutOtherList);
    }

    /**
     * 导出审核结果3.1-ocr主数据列表
     */
//    @RequiresPermissions("work:ResultOcr:export")
    @FopLog(title = "审核结果OCR主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultOcr documentAuditResultOcr)
    {
        long count = documentAuditResultOcrService.selectDocumentAuditResultOcrCount(documentAuditResultOcr);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultOcr> list = documentAuditResultOcrService.selectDocumentAuditResultOcrList(documentAuditResultOcr);
        ExcelUtil<DocumentAuditResultOcr> util = new ExcelUtil<DocumentAuditResultOcr>(DocumentAuditResultOcr.class);
        util.exportExcel(response, list, "审核结果3.1-ocr主数据数据");
    }

    /**
     * 获取审核结果3.1-ocr主数据详细信息
     */
//    @RequiresPermissions("work:ResultOcr:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentAuditResultOcrService.selectDocumentAuditResultOcrById(id));
    }

    /**
     * 新增审核结果3.1-ocr主数据
     */
//    @RequiresPermissions("work:ResultOcr:add")
    @FopLog(title = "审核结果OCR主数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultOcr documentAuditResultOcr)
    {
        return toAjax(documentAuditResultOcrService.saveOrUpdate(documentAuditResultOcr));
    }

    /**
     * 修改审核结果3.1-ocr主数据
     */
//    @RequiresPermissions("work:ResultOcr:edit")
    @FopLog(title = "审核结果OCR主数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumentAuditResultOcr documentAuditResultOcr)
    {
        return toAjax(documentAuditResultOcrService.saveOrUpdate(documentAuditResultOcr));
    }

    /**
     * 删除审核结果3.1-ocr主数据
     */
//    @RequiresPermissions("work:ResultOcr:remove")
    @FopLog(title = "审核结果OCR主数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentAuditResultOcrService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultOcr> util = new ExcelUtil<>(DocumentAuditResultOcr.class);
        util.importTemplateExcel(response, "审核结果3.1-ocr主数据数据模板");
    }

    /**
     * 导入审核结果3.1-ocr主数据
     */
    @FopLog(title = "审核结果OCR主数据", businessType = BusinessType.IMPORT)
//    @RequiresPermissions("work:ResultOcr:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultOcr> util = new ExcelUtil<>(DocumentAuditResultOcr.class);
        List<DocumentAuditResultOcr> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documentAuditResultOcrService.importDocumentAuditResultOcr(dataList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/imagekey")
    public R getUrlByImageKey(@RequestBody ImageKeyVO imageKeyVO){
        LambdaQueryWrapper<DocumentAuditResultOcr> ocrLambdaQueryWrapper = new LambdaQueryWrapper<>();
        ocrLambdaQueryWrapper.eq(DocumentAuditResultOcr::getBusinessId, imageKeyVO.getDocumentNumber())
                .eq(DocumentAuditResultOcr::getPushTimes, imageKeyVO.getPushTimes())
                .like(DocumentAuditResultOcr::getInvoiceName, imageKeyVO.getImageKey())
                .last("order by id desc limit 1");
        DocumentAuditResultOcr ocr = documentAuditResultOcrService.getOne(ocrLambdaQueryWrapper);
        if (ocr != null) {
            R<FileInfoVO> cvmFileUrl = remoteFileService.getCvmFileUrl(ocr.getFileUrl(), SecurityConstants.INNER);
            FileInfoVO fileInfoVO = cvmFileUrl.getData();
            //没拿到filevo
            ocr.setFileUrl(fileInfoVO.getUrl());
            ocr.setFileType(fileInfoVO.getFileType());
            if (fileInfoVO != null){
                return R.ok(ocr);
            }
            else{
                return R.ok();
            }
        }
        else{
            return R.ok();
        }
    }
}
