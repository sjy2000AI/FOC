package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherCfgRefHeader;
import cn.wilmar.voucher.service.IVoucherCfgRefHeaderService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证映射配置表头字段
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherCfgRefHeader")
public class VoucherCfgRefHeaderController extends BaseController {
    /**
     * 凭证映射配置表头字段Service
     */
    private final IVoucherCfgRefHeaderService voucherCfgRefHeaderService;

    @Autowired
    public VoucherCfgRefHeaderController(IVoucherCfgRefHeaderService voucherCfgRefHeaderService) {
        this.voucherCfgRefHeaderService = voucherCfgRefHeaderService;
    }

    /**
     * 保存凭证映射配置表头字段
     */
    @Log(title = "保存凭证映射配置表头字段", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody VoucherCfgRefHeader voucherCfgRefHeader) {
        return R.ok(voucherCfgRefHeaderService.add(voucherCfgRefHeader));
    }

    /**
     * 删除凭证映射配置表头字段
     */
    @Log(title = "删除凭证映射配置表头字段", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> list(@PathVariable Long id) {
        return R.ok(voucherCfgRefHeaderService.removeById(id));
    }

    /**
     * 查询凭证映射配置表头字段
     */
    @GetMapping("/list")
    public R<List<VoucherCfgRefHeader>> list(VoucherCfgRefHeader voucherCfgRefHeader) {
        return R.ok(voucherCfgRefHeaderService.selectList(voucherCfgRefHeader));
    }
}
