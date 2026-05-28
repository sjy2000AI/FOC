package com.ruoyi.system.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.service.ISysCfgBarcodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 生成业务单号的controller
 * @date 2024/3/18 16:35
 */
@Api(tags = "生成业务单号")
@Slf4j
@RestController
@RequestMapping("/barcode")
public class SysBarcodeController {

    private final ISysCfgBarcodeService sysCfgBarcodeService;

    @Autowired
    public SysBarcodeController(ISysCfgBarcodeService sysCfgBarcodeService) {
        this.sysCfgBarcodeService = sysCfgBarcodeService;
    }

    @ApiOperation(value = "根据公司代码和流程类型生成业务单号")
    @GetMapping("/{companyCode}/{procType}")
    public R<String> generateBarcode(@ApiParam(value = "公司代码") @PathVariable("companyCode") String companyCode,
                                     @ApiParam(value = "流程类型") @PathVariable("procType") String procType) {
        try {
            String businessId = sysCfgBarcodeService.generateBusinessId(companyCode, procType);
            if (StringUtils.isEmpty(businessId)) {
                return R.fail("单号生成失败，请联系系统管理员！");
            }
            return R.ok(businessId);
        } catch (Exception e) {
            log.error("生产业务单号，获取锁失败！", e);
            return R.fail("单号生成失败，请联系系统管理员！");
        }
    }
}
