package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherDimensionAttr;
import cn.wilmar.voucher.service.IVoucherDimensionAttrService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证维度属性
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherDimensionAttr")
public class VoucherDimensionAttrController extends BaseController {
    /**
     * 凭证维度属性Service
     */
    private final IVoucherDimensionAttrService voucherDimensionAttrService;

    @Autowired
    public VoucherDimensionAttrController(IVoucherDimensionAttrService voucherDimensionAttrService) {
        this.voucherDimensionAttrService = voucherDimensionAttrService;
    }

    /**
     * 保存凭证维度属性
     */
    @Log(title = "保存凭证维度属性", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody VoucherDimensionAttr voucherDimensionAttr) {
        return R.ok(voucherDimensionAttrService.saveOrUpdate(voucherDimensionAttr));
    }

    /**
     * 删除凭证维度属性
     */
    @Log(title = "删除凭证维度属性", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Boolean> list(@PathVariable List<Long> ids) {
        return R.ok(voucherDimensionAttrService.removeBatchByIds(ids));
    }

    /**
     * 查询凭证维度属性
     */
    @GetMapping("/list")
    public R<List<VoucherDimensionAttr>> list(VoucherDimensionAttr voucherDimensionAttr) {
        return R.ok(voucherDimensionAttrService.selectList(voucherDimensionAttr));
    }
}
