package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.CfgCreditInvoiceMrtlAllocation;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.service.ICfgCreditInvoiceMrtlAllocationService;
import cn.wilmar.acrc.service.ICfgCreditInvoiceService;
import cn.wilmar.acrc.util.CreditInvoiceUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: CreditInvoiceConfigController
 * @Description: 红字发票确认特殊流程配置controller
 * @Author: yangmingrui
 * @CreateAt: 2025-11-07 10:06
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-07 10:06
 * @Comments: 红字发票确认特殊流程配置controller
 * @version: V1.0
 */
@Api(tags = "红字发票确认特殊流程配置接口")
@Slf4j
@RestController
@RequestMapping("/creditInvoiceCfg")
public class CreditInvoiceConfigController {

    private final ICfgCreditInvoiceService cfgCreditInvoiceService;
    private final ICfgCreditInvoiceMrtlAllocationService cfgCreditInvoiceMrtlAllocationService;

    @Autowired
    public CreditInvoiceConfigController(ICfgCreditInvoiceService cfgCreditInvoiceService,
                                         ICfgCreditInvoiceMrtlAllocationService cfgCreditInvoiceMrtlAllocationService) {
        this.cfgCreditInvoiceService = cfgCreditInvoiceService;
        this.cfgCreditInvoiceMrtlAllocationService = cfgCreditInvoiceMrtlAllocationService;
    }

    @ApiOperation(value = "获取下拉框选项", notes = "加载下拉框选项", httpMethod = "GET")
    @GetMapping("/initData")
    public R<Map<String, List<DicDataDto>>> pageInitData() {
        return R.ok(cfgCreditInvoiceService.pageInitData());
    }

    @ApiOperation(value = "获取分摊配置列表", notes = "获取分摊配置列表", httpMethod = "GET")
    @GetMapping("/list")
    public R<List<CfgCreditInvoiceMrtlAllocation>> getcreditInvoiceMrtlAllocationList() {
        List<CfgCreditInvoiceMrtlAllocation> data = cfgCreditInvoiceMrtlAllocationService.getAll();
        CreditInvoiceUtils.convertCfgDesc(true, data);
        return R.ok(data);
    }

    @ApiOperation(value = "获取分摊配置详细信息", notes = "根据Id获取分摊配置详细信息", httpMethod = "GET")
    @GetMapping("/detail/{id}")
    public R<CfgCreditInvoiceMrtlAllocation> getById(@ApiParam(name = "id", value = "序号", required = true)
                                                               @PathVariable("id") Long id) {
        return R.ok(cfgCreditInvoiceMrtlAllocationService.getById(id));
    }

    @ApiOperation(value = "保存分摊配置", notes = "保存分摊配置", httpMethod = "POST")
    @PostMapping()
    public R<Boolean> saveOrUpdateConfig(@ApiParam(name = "input", value = "配置信息", required = true)
                                             @RequestBody List<CfgCreditInvoiceMrtlAllocation> input){
        return R.ok(cfgCreditInvoiceMrtlAllocationService.saveOrUpdate(input));
    }

    @ApiOperation(value = "删除分摊配置", notes = "删除分摊配置", httpMethod = "POST")
    @DeleteMapping()
    public R<Boolean> deleteConfig(@ApiParam(name = "idList", value = "配置id清单", required = true)
                                       @RequestBody List<Long> idList){
        if(cfgCreditInvoiceMrtlAllocationService.removeBatchByIds(idList)){
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_FAILED));
    }

}
