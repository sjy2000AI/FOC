package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherFieldRule;
import cn.wilmar.voucher.service.IVoucherFieldRuleService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证字段规则
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherFieldRule")
public class VoucherFieldRuleController extends BaseController {
    /**
     * 凭证字段规则Service
     */
    private final IVoucherFieldRuleService voucherFieldRuleService;

    @Autowired
    public VoucherFieldRuleController(IVoucherFieldRuleService voucherFieldRuleService) {
        this.voucherFieldRuleService = voucherFieldRuleService;
    }

    /**
     * 查询凭证字段规则
     */
    @GetMapping("/getByTemplateId")
    public R<List<VoucherFieldRule>> getByTemplateId(@RequestParam("templateId") Long templateId, @RequestParam("fieldId") String fieldId) {
        return R.ok(voucherFieldRuleService.getByTemplateId(templateId, fieldId));
    }

    /**
     * 保存凭证字段规则
     */
    @Log(title = "保存凭证字段规则", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<List<VoucherFieldRule>> save(@RequestParam("templateId") Long templateId, @RequestParam("fieldId") String fieldId, @RequestBody List<VoucherFieldRule> voucherFieldRuleList) {
        voucherFieldRuleService.add(voucherFieldRuleList, templateId);
        return R.ok(voucherFieldRuleList);
    }

    /**
     * 删除凭证字段规则
     */
    @Log(title = "删除凭证字段规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(voucherFieldRuleService.deleteById(id));
    }
}
