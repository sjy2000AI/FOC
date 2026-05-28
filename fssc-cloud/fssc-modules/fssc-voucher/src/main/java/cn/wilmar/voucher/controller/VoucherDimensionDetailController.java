package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.VoucherDimensionAttr;
import cn.wilmar.voucher.domain.VoucherDimensionDetail;
import cn.wilmar.voucher.service.IVoucherDimensionAttrService;
import cn.wilmar.voucher.service.IVoucherDimensionDetailService;
import cn.wilmar.voucher.utils.AnnotatedDataConverter;
import cn.wilmar.voucher.utils.ByteBuddyDynamicClassGenerator;
import cn.wilmar.voucher.utils.DynamicClassCacheManager;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;

/**
 * 凭证维度明细
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherDimensionDetail")
public class VoucherDimensionDetailController extends BaseController {
    /**
     * 凭证维度明细Service
     */
    private final IVoucherDimensionDetailService voucherDimensionDetailService;
    /**
     * 凭证维度明细Service
     */
    private final IVoucherDimensionAttrService voucherDimensionAttrService;

    private final static String DYNAMIC_CLASS_NAME_PREFIX = "cn.wilmar.voucher.dto.VoucherDetailExportDto";

    @Autowired
    public VoucherDimensionDetailController(IVoucherDimensionDetailService voucherDimensionDetailService, IVoucherDimensionAttrService voucherDimensionAttrService) {
        this.voucherDimensionDetailService = voucherDimensionDetailService;
        this.voucherDimensionAttrService = voucherDimensionAttrService;
    }

    /**
     * 保存凭证维度明细
     */
    @Log(title = "保存凭证维度明细", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody VoucherDimensionDetail voucherDimensionDetail) {
        return R.ok(voucherDimensionDetailService.add(voucherDimensionDetail));
    }

    /**
     * 删除凭证维度明细
     */
    @Log(title = "删除凭证维度明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Boolean> list(@PathVariable List<Long> ids) {
        return R.ok(voucherDimensionDetailService.removeBatchByIds(ids));
    }

    /**
     * 查询凭证维度明细
     */
    @GetMapping("/list")
    public TableDataInfo list(VoucherDimensionDetail voucherDimensionDetail) {
        startPage();
        return getDataTable(voucherDimensionDetailService.selectListTree(voucherDimensionDetail));
    }

    /**
     * 导出
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, VoucherDimensionDetail voucherDimensionDetail) {
        if (Objects.isNull(voucherDimensionDetail.getDimensionId())) {
            throw new ServiceException("维度ID不能为空");
        }
        long count = voucherDimensionDetailService.countList(voucherDimensionDetail);
        if (count > CommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", CommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        try {
            List<VoucherDimensionAttr> attrList = voucherDimensionAttrService.lambdaQuery().eq(VoucherDimensionAttr::getDimensionId, voucherDimensionDetail.getDimensionId()).list();
            Class<?> exportClass = VoucherDimensionDetail.class;
            if (!CollectionUtils.isEmpty(attrList)) {
                exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                        DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(attrList),
                        attrList, true);
            }
            // 转换数据
            List<VoucherDimensionDetail> list = voucherDimensionDetailService.selectList(voucherDimensionDetail);
            List exportData = AnnotatedDataConverter.convertToAnnotatedObjects(list, exportClass);
            ExcelUtil<?> util = new ExcelUtil<>(exportClass);
            util.exportExcel(response, exportData, "凭证维度明细数据");

        } catch (Exception e) {
            throw new ServiceException("导出失败: " + e.getMessage());
        }
    }


    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(@RequestParam("dimensionId") Long dimensionId, HttpServletResponse response) {
        List<VoucherDimensionAttr> attrList = voucherDimensionAttrService.lambdaQuery().eq(VoucherDimensionAttr::getDimensionId, dimensionId).list();
        Class<?> exportClass = VoucherDimensionDetail.class;
        if (!CollectionUtils.isEmpty(attrList)) {
            exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                    DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(attrList),
                    attrList, true);
        }
        ExcelUtil<?> util = new ExcelUtil<>(exportClass);
        util.importTemplateExcel(response, "凭证维度明细数据模板");
    }

    /**
     * 导入
     */
    @Log(title = "导入凭证维度明细", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public R<List<String>> importData(@RequestParam("dimensionId") Long dimensionId, MultipartFile file) throws Exception {
        List<VoucherDimensionAttr> attrList = voucherDimensionAttrService.lambdaQuery().eq(VoucherDimensionAttr::getDimensionId, dimensionId).list();
        Class<?> exportClass = VoucherDimensionDetail.class;
        if (!CollectionUtils.isEmpty(attrList)) {
            exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                    DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(attrList),
                    attrList, true);
        }
        ExcelUtil<?> util = new ExcelUtil<>(exportClass);
        List dataList = util.importExcel(file.getInputStream());
        List<VoucherDimensionDetail> list = AnnotatedDataConverter.convertToVoucherDimensionDetail(dimensionId, dataList, attrList);
        return R.ok(voucherDimensionDetailService.batchAdd(list));
    }
}
