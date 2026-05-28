package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceHead;
import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceItem;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcOnetimeInvoiceHeadVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcOnetimeInvoiceHeadService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

@Api(tags = "一次性开票controller")
@RestController
@RequestMapping("/onetime-invoice")
public class AcrcOnetimeInvoiceController {
    /**
     * 勾选开票Service
     */
    private final IAcrcOnetimeInvoiceHeadService acrcOnetimeInvoiceHeadService;


    @Autowired
    public AcrcOnetimeInvoiceController(IAcrcOnetimeInvoiceHeadService acrcOnetimeInvoiceHeadService) {
        this.acrcOnetimeInvoiceHeadService = acrcOnetimeInvoiceHeadService;
    }

    @ApiOperation(value = "刷新开票平台待开票数据")
    @PostMapping("/refresh")
    public R<List<AcrcOnetimeInvoiceItem>> refresh(@RequestBody AcrcOnetimeInvoiceHead head) {
        return R.ok(acrcOnetimeInvoiceHeadService.refresh(head));
    }

    @ApiOperation(value = "一次性开票流程单据保存")
    @PostMapping("/saveForm/{nodeType}")
    @Log(title = "一次性开票流程单据保存", businessType = BusinessType.INSERT)
    public R<CommFormSaveRespDto> saveForm(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                           @PathVariable("nodeType") String nodeType,
                                           @RequestBody AcrcOnetimeInvoiceHeadVO vo) {
        if (StringUtils.isEmpty(vo.getHead().getBusinessType())) {
            vo.getHead().setBusinessType(AcrcProcTypeEnum.AR1601.getProcType());
        }
        return R.ok(acrcOnetimeInvoiceHeadService.saveForm(vo, nodeType));
    }

    @ApiOperation(value = "一次性开票流程手动提交")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "一次性开票流程手动提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @RequestBody AcrcOnetimeInvoiceHeadVO vo) {
        return R.ok(acrcOnetimeInvoiceHeadService.submitForm(vo, nodeType));
    }

    @ApiOperation(value = "根据单据号查询一次性开票表单数据")
    @GetMapping("/info/{businessId}")
    public R<AcrcOnetimeInvoiceHeadVO> getFormData(@PathVariable("businessId") String businessId) {
        return R.ok(acrcOnetimeInvoiceHeadService.getFormData(businessId));
    }

    @ApiOperation("导出列表")
    @PostMapping("/export/{businessId}")
    public void export(@ApiParam(name = "response", value = "响应对象")
                       HttpServletResponse response,
                       @ApiParam(name = "businessId", value = "业务单号", required = true)
                       @PathVariable String businessId,
                       @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                       @RequestBody List<TableColumn> columns) {
        AcrcOnetimeInvoiceHeadVO vo = acrcOnetimeInvoiceHeadService.getFormData(businessId);
        EasyExcelUtil<AcrcOnetimeInvoiceItem> excelUtil = new EasyExcelUtil<>(AcrcOnetimeInvoiceItem.class);
        List<AcrcOnetimeInvoiceItem> dataList = new ArrayList<>();
        vo.getAcrcOnetimeInvoiceHead().getInvoiceItemList().forEach(item -> {
            item.setSeqId(dataList.size() + 1);
            dataList.add(item);
        });
        excelUtil.exportEasyExcelWithHeaders(response, dataList, columns, "一次性开票数据");
    }

    @ApiOperation(value = "提交校验接口", httpMethod = "POST")
    @PostMapping("/validate-commit/{businessId}")
    public R<Boolean> validateCommit(@ApiParam(name = "businessId", value = "业务单号", required = true) @PathVariable("businessId") String businessId) {
        return R.ok(acrcOnetimeInvoiceHeadService.validateCommit(businessId));
    }

    @ApiOperation(value = "提交校验接口", httpMethod = "POST")
    @PostMapping("/test")
    public R<Boolean> test() {
        return R.ok(acrcOnetimeInvoiceHeadService.onetimeInvoice());
    }
}
