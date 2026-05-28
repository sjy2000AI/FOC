package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherTemplate;
import cn.wilmar.voucher.enums.EnabledStatusEnum;
import cn.wilmar.voucher.service.IVoucherTemplateService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 凭证模板
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherTemplate")
public class VoucherTemplateController extends BaseController {
    /**
     * 凭证模板Service
     */
    private final IVoucherTemplateService voucherTemplateService;

    @Autowired
    public VoucherTemplateController(IVoucherTemplateService voucherTemplateService) {
        this.voucherTemplateService = voucherTemplateService;
    }

    /**
     * 保存凭证模板
     */
    @Log(title = "保存凭证模板", businessType = BusinessType.INSERT)
    @PostMapping(value = "/save")
    public R<VoucherTemplate> save(@RequestBody VoucherTemplate voucherTemplate) {
        VoucherTemplate voucherTemplateInDb = voucherTemplateService.checkUnique(voucherTemplate);
        if (Objects.nonNull(voucherTemplateInDb) && !voucherTemplateInDb.getId().equals(voucherTemplate.getId())) {
            return R.fail("凭证模板已存在");
        }
        return R.ok(voucherTemplateService.add(voucherTemplate));
    }

    /**
     * 启用/禁用凭证模板
     */
    @Log(title = "启用/禁用凭证模板", businessType = BusinessType.UPDATE)
    @PutMapping(value = "/changeEnabled")
    public R<Void> changeEnabled(@RequestParam("id") Long id, @RequestParam("enabled") Integer enabled) {
        // 启用需要校验唯一
        if (Objects.equals(enabled, EnabledStatusEnum.ENABLED.getCode())) {
            VoucherTemplate voucherTemplate = voucherTemplateService.selectById(id);
            VoucherTemplate voucherTemplateInDb = voucherTemplateService.checkUnique(voucherTemplate);
            if (Objects.nonNull(voucherTemplateInDb) && !voucherTemplateInDb.getId().equals(voucherTemplate.getId())) {
                return R.fail("凭证模板已存在");
            }
        }
        voucherTemplateService.changeEnabled(id, enabled);
        return R.ok();
    }

    /**
     * 发布凭证模板
     */
    @Log(title = "发布凭证模板", businessType = BusinessType.UPDATE)
    @PutMapping(value = "/changeTemplateStatus")
    public R<Void> changeTemplateStatus(@RequestParam("id") Long id, @RequestParam("templateStatus") Integer templateStatus) {
        voucherTemplateService.changeTemplateStatus(id, templateStatus);
        return R.ok();
    }

    /**
     * 删除凭证模板
     */
    @Log(title = "删除凭证模板", businessType = BusinessType.DELETE)
    @DeleteMapping(value = "/{id}")
    public R<Void> delete(@PathVariable Long id) {
        voucherTemplateService.deleteById(id);
        return R.ok();
    }

    /**
     * 根据id查询凭证模板
     */
    @GetMapping(value = "/{id}")
    public R<VoucherTemplate> getById(@PathVariable Long id) {
        return R.ok(voucherTemplateService.selectById(id));
    }

    /**
     * 分页查询凭证模板
     */
    @GetMapping(value = "/pages")
    public TableDataInfo pages(VoucherTemplate voucherTemplate) {
        startPage();
        List<VoucherTemplate> list = voucherTemplateService.selectList(voucherTemplate);
        return getDataTable(list);
    }

    /**
     * 查询凭证模板
     */
    @GetMapping(value = "/list")
    public R<List<VoucherTemplate>> list(VoucherTemplate voucherTemplate) {
        List<VoucherTemplate> list = voucherTemplateService.selectList(voucherTemplate);
        return R.ok(list);
    }

    /**
     * 复制凭证模板
     */
    @Log(title = "复制凭证模板", businessType = BusinessType.INSERT)
    @PostMapping(value = "/copy")
    public R<VoucherTemplate> copy(@RequestParam("templateId") Long templateId, @RequestBody VoucherTemplate voucherTemplate) {
        VoucherTemplate voucherTemplateInDb = voucherTemplateService.checkUnique(voucherTemplate);
        if (Objects.nonNull(voucherTemplateInDb) && !voucherTemplateInDb.getId().equals(voucherTemplate.getId())) {
            return R.fail("凭证模板已存在");
        }
        return R.ok(voucherTemplateService.copy(templateId, voucherTemplate));
    }
}
