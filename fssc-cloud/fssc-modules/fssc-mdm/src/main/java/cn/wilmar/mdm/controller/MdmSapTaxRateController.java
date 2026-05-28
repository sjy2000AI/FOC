package cn.wilmar.mdm.controller;

import cn.wilmar.mdm.service.IMdmSapTaxRateService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.system.api.domain.MdmSapTaxRate;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 税率税码关联关系接口
 * @date 2026/4/28
 */
@Api(tags = "税率税码关联关系接口")
@RestController
@RequestMapping("/taxRate")
public class MdmSapTaxRateController extends BaseController {

    private final IMdmSapTaxRateService taxRateService;

    @Autowired
    public MdmSapTaxRateController(IMdmSapTaxRateService taxRateService) {
        this.taxRateService = taxRateService;
    }

    /**
     * 根据税码查询税率信息
     */
    @ApiOperation(value = "根据税码查询税率信息")
    @GetMapping("/getByTaxCode/{taxCode}")
    public R<MdmSapTaxRate> getByTaxCode(@ApiParam("税码（SAP MWSKZ）") @PathVariable("taxCode") String taxCode) {
        return R.ok(taxRateService.getByTaxCode(taxCode));
    }

    /**
     * 根据税码查询税率信息（内部调用，不对外提供）
     *
     * @param taxCode 税码（SAP MWSKZ）
     * @return R
     */
    @InnerAuth
    @GetMapping("/inner/getByTaxCode/{taxCode}")
    public R<MdmSapTaxRate> getByTaxCodeInner(@PathVariable("taxCode") String taxCode) {
        return R.ok(taxRateService.getByTaxCode(taxCode));
    }
}