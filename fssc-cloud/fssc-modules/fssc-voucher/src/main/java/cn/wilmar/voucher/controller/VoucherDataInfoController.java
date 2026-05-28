package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.VoucherDataInfo;
import cn.wilmar.voucher.dto.CodeName;
import cn.wilmar.voucher.dto.VoucherTemplateContentInfo;
import cn.wilmar.voucher.service.IVoucherDataInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 凭证数据信息
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherDataInfo")
public class VoucherDataInfoController extends BaseController {
    /**
     * 凭证数据信息Service
     */
    private final IVoucherDataInfoService voucherDataInfoService;

    @Autowired
    public VoucherDataInfoController(IVoucherDataInfoService voucherDataInfoService) {
        this.voucherDataInfoService = voucherDataInfoService;
    }

    /**
     * 根据id查询
     */
    @GetMapping(value = "/{id}")
    public R<VoucherDataInfo> getById(@PathVariable Long id) {
        return R.ok(voucherDataInfoService.selectById(id));
    }

    /**
     * 查询凭证数据信息
     */
    @GetMapping("/list")
    public TableDataInfo list(VoucherDataInfo voucherDataInfo) {
        startPage();
        return getDataTable(voucherDataInfoService.selectList(voucherDataInfo));
    }

    /**
     * 查询凭证数据信息各状态数量
     */
    @GetMapping("/countByStatus")
    public R<List<CodeName>> countByStatus(@RequestParam(required = false) String voucherStatus) {
        return R.ok(voucherDataInfoService.countByStatus(voucherStatus));
    }

    /**
     * 修改凭证数据信息
     */
    @Log(title = "修改凭证数据信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<VoucherDataInfo> edit(@RequestBody VoucherDataInfo voucherDataInfo) {
        voucherDataInfo.setCreator(SecurityUtils.getUsername());
        voucherDataInfoService.validateRule(voucherDataInfo);
        voucherDataInfoService.edit(voucherDataInfo);
        return R.ok(voucherDataInfo);
    }

    /**
     * 删除凭证数据信息
     */
    @Log(title = "删除凭证数据信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/batchRemove")
    public R<Boolean> remove(@RequestParam("ids") List<Long> ids) {
        return R.ok(voucherDataInfoService.removeBatchByIds(ids));
    }

    /**
     * 导出
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, VoucherDataInfo voucherDataInfo) {
        long count = voucherDataInfoService.countList(voucherDataInfo);
        if (count > CommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", CommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        try {
            List<VoucherDataInfo> list = voucherDataInfoService.selectList(voucherDataInfo);
            ExcelUtil<VoucherDataInfo> util = new ExcelUtil<>(VoucherDataInfo.class);
            util.exportExcel(response, list, "凭证数据");
        } catch (Exception e) {
            throw new ServiceException("导出失败: " + e.getMessage());
        }
    }

    /**
     * 失败的重新生成
     */
    @PostMapping("/gen")
    public R<Boolean> gen(@RequestParam("ids") List<Long> ids) {
        return R.ok(voucherDataInfoService.gen(ids));
    }

    /**
     * 推送SAP
     */
    @PostMapping("/pushSap")
    public R<Boolean> pushSap(@RequestParam("ids") List<Long> ids) {
        return R.ok(voucherDataInfoService.pushSap(ids));
    }

    /**
     * 查询状态
     */
    @GetMapping("/queryStatus")
    public R queryStatus(@RequestParam("ids") List<Long> ids) {
        return R.ok();
    }

    /**
     * 重新获取凭证
     */
    @PostMapping("/reCalc")
    public R<Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo>> reCalc(Long id) {
        return R.ok(voucherDataInfoService.reCalc(id));
    }

    /**
     * 查询单据名称下拉
     */
    @GetMapping("/listBusinessName")
    public R<List<String>> listBusinessName() {
        List<String> list = voucherDataInfoService.listObjs(
                new LambdaQueryWrapper<VoucherDataInfo>().select(VoucherDataInfo::getBusinessName).groupBy(VoucherDataInfo::getBusinessName)
                , String::valueOf
        );
        return R.ok(list);
    }
}
