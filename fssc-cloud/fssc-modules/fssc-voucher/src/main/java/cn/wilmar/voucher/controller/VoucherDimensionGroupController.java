package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherDimensionGroup;
import cn.wilmar.voucher.service.IVoucherDimensionGroupService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证维度分组
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherDimensionGroup")
public class VoucherDimensionGroupController extends BaseController {
    /**
     * 凭证维度分组Service
     */
    private final IVoucherDimensionGroupService voucherDimensionGroupService;

    @Autowired
    public VoucherDimensionGroupController(IVoucherDimensionGroupService voucherDimensionGroupService) {
        this.voucherDimensionGroupService = voucherDimensionGroupService;
    }

    /**
     * 保存凭证维度分组
     */
    @Log(title = "保存凭证维度分组", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody VoucherDimensionGroup voucherDimensionGroup) {
        voucherDimensionGroupService.checkUnique(voucherDimensionGroup);
        return R.ok(voucherDimensionGroupService.saveOrUpdate(voucherDimensionGroup));
    }

    /**
     * 删除凭证维度分组
     */
    @Log(title = "删除凭证维度分组", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> deleteById(@PathVariable Long id) {
        return R.ok(voucherDimensionGroupService.deleteById(id));
    }

    /**
     * 查询凭证维度分组
     */
    @GetMapping("/list")
    public R<List<VoucherDimensionGroup>> list(VoucherDimensionGroup voucherDimensionGroup) {
        return R.ok(voucherDimensionGroupService.selectList(voucherDimensionGroup));
    }
}
