package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherCfgGroupRef;
import cn.wilmar.voucher.service.IVoucherCfgGroupRefService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证映射配置
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherCfgGroupRef")
public class VoucherCfgGroupRefController extends BaseController {
    /**
     * 凭证映射配置Service
     */
    private final IVoucherCfgGroupRefService voucherCfgGroupRefService;

    @Autowired
    public VoucherCfgGroupRefController(IVoucherCfgGroupRefService voucherCfgGroupRefService) {
        this.voucherCfgGroupRefService = voucherCfgGroupRefService;
    }

    /**
     * 查询凭证映射配置
     */
    @GetMapping("/list")
    public R<List<VoucherCfgGroupRef>> list(VoucherCfgGroupRef voucherCfgGroupRef) {
        return R.ok(voucherCfgGroupRefService.selectList(voucherCfgGroupRef));
    }

    /**
     * 保存凭证映射配置
     */
    @Log(title = "保存凭证映射配置", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody VoucherCfgGroupRef voucherCfgGroupRef) {
        return R.ok(voucherCfgGroupRefService.add(voucherCfgGroupRef));
    }

    /**
     * 删除凭证映射配置
     */
    @Log(title = "删除凭证映射配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Boolean> delete(@PathVariable List<Long> ids) {
        return R.ok(voucherCfgGroupRefService.delete(ids));
    }
}
