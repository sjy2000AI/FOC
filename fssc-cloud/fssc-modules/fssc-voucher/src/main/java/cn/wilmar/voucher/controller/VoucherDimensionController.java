package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherDimension;
import cn.wilmar.voucher.dto.CodeName;
import cn.wilmar.voucher.service.IVoucherDimensionService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证维度
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherDimension")
public class VoucherDimensionController extends BaseController {
    /**
     * 凭证维度Service
     */
    private final IVoucherDimensionService voucherDimensionService;

    @Autowired
    public VoucherDimensionController(IVoucherDimensionService voucherDimensionService) {
        this.voucherDimensionService = voucherDimensionService;
    }


    /**
     * 保存凭证维度
     */
    @Log(title = "保存凭证维度", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@Validated @RequestBody VoucherDimension voucherDimension) {
        return R.ok(voucherDimensionService.add(voucherDimension));
    }

    /**
     * 删除凭证维度
     */
    @Log(title = "删除凭证维度", businessType = BusinessType.INSERT)
    @DeleteMapping("/{id}")
    public R<Boolean> list(@PathVariable Long id) {
        return R.ok(voucherDimensionService.deleteById(id));
    }

    /**
     * 查询凭证维度
     */
    @GetMapping("/list")
    public R<List<VoucherDimension>> list(VoucherDimension voucherDimension) {
        return R.ok(voucherDimensionService.selectList(voucherDimension));
    }


    /**
     * 查询维度(编码、名称)的值
     */
    @GetMapping("/getValue")
    public R<List<CodeName>> getValue(String dimensionCode) {
        return R.ok(voucherDimensionService.getValue(dimensionCode));
    }

    /**
     * 查询维度(编码、名称)的值
     */
    @GetMapping("/getValueById")
    public R<List<CodeName>> getValueById(Long dimensionId) {
        return R.ok(voucherDimensionService.getValueById(dimensionId));
    }
}
