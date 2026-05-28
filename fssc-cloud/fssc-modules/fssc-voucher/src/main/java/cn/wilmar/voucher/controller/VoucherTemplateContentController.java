package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherTemplateContent;
import cn.wilmar.voucher.service.IVoucherTemplateContentService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 凭证模板内容
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherTemplateContent")
public class VoucherTemplateContentController extends BaseController {
    /**
     * 凭证模板内容Service
     */
    private final IVoucherTemplateContentService voucherTemplateContentService;

    @Autowired
    public VoucherTemplateContentController(IVoucherTemplateContentService voucherTemplateContentService) {
        this.voucherTemplateContentService = voucherTemplateContentService;
    }

    /**
     * 保存凭证模板内容
     */
    @Log(title = "保存凭证模板内容", businessType = BusinessType.INSERT)
    @PostMapping(value = "/save")
    public R<VoucherTemplateContent> save(@RequestBody VoucherTemplateContent voucherTemplateContent) {
        voucherTemplateContentService.add(voucherTemplateContent);
        return R.ok(voucherTemplateContent);
    }

    /**
     * 删除凭证模板内容
     */
    @Log(title = "删除凭证模板内容", businessType = BusinessType.DELETE)
    @DeleteMapping(value = "/{templateId}")
    public R<Boolean> delete(@PathVariable Long templateId) {
        return R.ok(voucherTemplateContentService.removeById(templateId));
    }

    /**
     * 根据id查询凭证模板内容
     */
    @GetMapping(value = "/{templateId}")
    public R<VoucherTemplateContent> getById(@PathVariable Long templateId) {
        return R.ok(voucherTemplateContentService.selectById(templateId));
    }
}
