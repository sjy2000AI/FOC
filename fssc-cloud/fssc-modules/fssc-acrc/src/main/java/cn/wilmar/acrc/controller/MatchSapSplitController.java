package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.DiffFormSapdataSplit;
import cn.wilmar.acrc.service.IDiffFormSapdataSplitService;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @Description: 拆分我方对账数据接口
 * @Author: xinpu
 * @Date: 2024-01-18 16:44
 * @Version: v1.0
 **/
@Api(tags = "拆分我方对账数据接口")
@RestController
@RequestMapping("matchSapSplit")
public class MatchSapSplitController {
    private final IDiffFormSapdataSplitService splitService;

    @Autowired
    public MatchSapSplitController(IDiffFormSapdataSplitService splitService) {
        this.splitService = splitService;
    }


    @ApiOperation(value = "根据销售组织、事业部和客户编码查询拆分数据", httpMethod = "GET")
    @GetMapping
    public R<List<DiffFormSapdataSplit>> searchSplitData(@ApiParam(name = "vkorg", value = "销售组织", required = true)
                                                         @RequestParam("vkorg") @NotBlank(message = "{vkorg}{canNotEmpty}") String vkorg,
                                                         @ApiParam(name = "bu", value = "事业部", required = true)
                                                         @RequestParam("bu") @NotBlank(message = "{bu}{canNotEmpty}") String bu,
                                                         @ApiParam(name = "kunnr", value = "客户编码", required = true)
                                                         @RequestParam("kunnr") @NotBlank(message = "{kunnr}{canNotEmpty}") String kunnr) {
        return R.ok(splitService.searchSplitData(vkorg, bu, kunnr));
    }

    @ApiOperation(value = "根据销售组织、事业部和客户编码查询拆分数据", httpMethod = "GET")
    @GetMapping("/sapData")
    public R<List<AcrcFormSapData>> searchSplitSapData(@ApiParam(name = "vkorg", value = "销售组织", required = true)
                                                         @RequestParam("vkorg") @NotBlank(message = "{vkorg}{canNotEmpty}") String vkorg,
                                                         @ApiParam(name = "bu", value = "事业部", required = true)
                                                         @RequestParam("bu") @NotBlank(message = "{bu}{canNotEmpty}") String bu,
                                                         @ApiParam(name = "kunnr", value = "客户编码", required = true)
                                                         @RequestParam("kunnr") @NotBlank(message = "{kunnr}{canNotEmpty}") String kunnr) {
        return R.ok(splitService.searchSplitSapData(vkorg, bu, kunnr));
    }

    @ApiOperation(value = "根据系统发票和发票行项目号查询拆分数据", httpMethod = "GET")
    @GetMapping("/{sysInvoice}")
    public R<List<DiffFormSapdataSplit>> searchSplitDataByInvoice(@ApiParam(name = "sysInvoice", value = "系统发票号", required = true)
                                                         @PathVariable("sysInvoice") @NotBlank(message = "{sysInvoice}{canNotEmpty}") String sysInvoice,
                                                         @ApiParam(name = "invoiceItem", value = "发票行项目号", required = true)
                                                         @RequestParam("invoiceItem") @NotBlank(message = "{invoiceItem}{canNotEmpty}") String invoiceItem) {
        return R.ok(splitService.searchSplitDataBySysInvoice(sysInvoice, invoiceItem));
    }

    @ApiOperation(value = "根据系统发票和发票行项目号查询拆分数据", httpMethod = "GET")
    @GetMapping("/sapData/{sysInvoice}")
    public R<List<AcrcFormSapData>> searchSplitSapDataByInvoice(@ApiParam(name = "sysInvoice", value = "系统发票号", required = true)
                                                         @PathVariable("sysInvoice") @NotBlank(message = "{sysInvoice}{canNotEmpty}") String sysInvoice,
                                                                @ApiParam(name = "invoiceItem", value = "发票行项目号", required = true)
                                                         @RequestParam("invoiceItem") @NotBlank(message = "{invoiceItem}{canNotEmpty}") String invoiceItem) {
        return R.ok(splitService.searchSplitSapDataBySysInvoice(sysInvoice, invoiceItem));
    }

    @ApiOperation(value = "根据id删除拆分数据", httpMethod = "DELETE")
    @DeleteMapping("/{id}")
    public R deleteSplitData(@ApiParam(name = "id", value = "拆分数据主键", required = true)
                             @PathVariable("id") long id) {
        return R.ok(splitService.removeById(id));
    }
}
