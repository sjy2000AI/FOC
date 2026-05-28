package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherCommonRule;
import cn.wilmar.voucher.service.IVoucherCommonRuleService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证通用规则
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherCommonRule")
public class VoucherCommonRuleController extends BaseController {
    /**
     * 凭证通用规则Service
     */
    private final IVoucherCommonRuleService voucherCommonRuleService;

    @Autowired
    public VoucherCommonRuleController(IVoucherCommonRuleService voucherCommonRuleService) {
        this.voucherCommonRuleService = voucherCommonRuleService;
    }

    /**
     * 查询凭证通用规则分页
     */
    @GetMapping("/pages")
    public TableDataInfo pages(VoucherCommonRule voucherCommonRule) {
        startPage();
        List<VoucherCommonRule> list = voucherCommonRuleService.selectList(voucherCommonRule);
        return getDataTable(list);
    }

    /**
     * 查询凭证通用规则
     */
    @GetMapping("/list")
    public R<List<VoucherCommonRule>> list(VoucherCommonRule voucherCommonRule) {
        return R.ok(voucherCommonRuleService.selectList(voucherCommonRule));
    }

    /**
     * 查询凭证通用规则
     */
    @GetMapping("/getByTemplateId")
    public R<List<VoucherCommonRule>> getByTemplateId(@RequestParam("templateId") Long templateId) {
        return R.ok(voucherCommonRuleService.getByTemplateId(templateId));
    }

    /**
     * 保存凭证通用规则
     */
    @Log(title = "保存凭证通用规则", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<List<VoucherCommonRule>> save(@RequestBody List<VoucherCommonRule> voucherCommonRuleList) {
        if (CollectionUtils.isNotEmpty(voucherCommonRuleList)) {
            voucherCommonRuleService.add(voucherCommonRuleList, voucherCommonRuleList.getFirst().getTemplateId());
        }
        return R.ok(voucherCommonRuleList);
    }

    /**
     * 删除凭证通用规则
     */
    @Log(title = "删除凭证通用规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(voucherCommonRuleService.deleteById(id));
    }
}
