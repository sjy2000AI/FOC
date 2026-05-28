package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherCfgGroup;
import cn.wilmar.voucher.service.IVoucherCfgGroupService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证映射分组
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherCfgGroup")
public class VoucherCfgGroupController extends BaseController {
    /**
     * 凭证映射分组Service
     */
    private final IVoucherCfgGroupService voucherCfgGroupService;

    @Autowired
    public VoucherCfgGroupController(IVoucherCfgGroupService voucherCfgGroupService) {
        this.voucherCfgGroupService = voucherCfgGroupService;
    }

    /**
     * 保存凭证映射分组
     */
    @Log(title = "保存凭证映射分组", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody VoucherCfgGroup voucherCfgGroup) {
        voucherCfgGroupService.checkUnique(voucherCfgGroup);
        return R.ok(voucherCfgGroupService.saveOrUpdate(voucherCfgGroup));
    }

    /**
     * 删除凭证映射分组
     */
    @Log(title = "删除凭证映射分组", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> list(@PathVariable Long id) {
        return R.ok(voucherCfgGroupService.delete(id));
    }

    /**
     * 查询凭证映射分组
     */
    @GetMapping("/list")
    public R<List<VoucherCfgGroup>> list(VoucherCfgGroup voucherCfgGroup) {
        return R.ok(voucherCfgGroupService.selectList(voucherCfgGroup));
    }
}
