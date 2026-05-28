package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherDataInfoModifyLog;
import cn.wilmar.voucher.service.IVoucherDataInfoModifyLogService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 凭证数据信息修改日志
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherDataInfoModifyLog")
public class VoucherDataInfoModifyLogController extends BaseController {
    /**
     * 凭证数据信息修改日志Service
     */
    private final IVoucherDataInfoModifyLogService voucherDataInfoModifyLogService;

    @Autowired
    public VoucherDataInfoModifyLogController(IVoucherDataInfoModifyLogService voucherDataInfoModifyLogService) {
        this.voucherDataInfoModifyLogService = voucherDataInfoModifyLogService;
    }

    /**
     * 根据凭证ID查询凭证数据信息修改日志
     */
    @GetMapping("/getByVoucherId")
    public R<List<VoucherDataInfoModifyLog>> getByVoucherId(Long voucherId) {
        return R.ok(voucherDataInfoModifyLogService.getByVoucherId(voucherId));
    }

    /**
     * 根据业务ID查询凭证数据信息修改日志
     */
    @GetMapping("/getByBusinessId")
    public R<List<VoucherDataInfoModifyLog>> getByBusinessId(String businessId) {
        return R.ok(voucherDataInfoModifyLogService.getByBusinessId(businessId));
    }
}
