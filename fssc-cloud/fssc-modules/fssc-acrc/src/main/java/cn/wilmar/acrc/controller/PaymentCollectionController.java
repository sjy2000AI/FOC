package cn.wilmar.acrc.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.PaymentCollectionZkExcelDTO;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.PaymentCollectionInvoiceExcelDTO;
import cn.wilmar.acrc.domain.dto.PaymentCollectionInvoiceTemplateExcelDTO;
import cn.wilmar.acrc.domain.dto.PaymentCollectionZkTemplateExcelDTO;
import cn.wilmar.acrc.domain.vo.PaymentCollectionCustVO;
import cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionInvoiceService;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionZkService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IPaymentCollectionService;
import cn.wilmar.acrc.util.PaymentCollectionUtils;
import com.alibaba.excel.EasyExcel;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: PaymentCollectionController
 * @Description: 回款明细获取流程Controller
 * @Author: yangmingrui
 * @CreateAt: 2026-02-04 14:44
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-04 14:44
 * @Comments: 回款明细获取流程Controller
 * @version: V1.0
 */
@Api(tags = "回款明细获取流程")
@Slf4j
@RestController
@RequestMapping("/paymentCollection")
public class PaymentCollectionController {

    private final IPaymentCollectionService paymentCollectionService;
    private final IAcrcFormPaymentCollectionInvoiceService invoiceService;
    private final IAcrcFormPaymentCollectionZkService zkService;
    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public PaymentCollectionController(IPaymentCollectionService paymentCollectionService,
                                       IAcrcFormPaymentCollectionInvoiceService invoiceService,
                                       IAcrcFormPaymentCollectionZkService zkService,
                                       IAcrcMdmService acrcMdmService) {
        this.paymentCollectionService = paymentCollectionService;
        this.invoiceService = invoiceService;
        this.zkService = zkService;
        this.acrcMdmService = acrcMdmService;
    }

    @ApiOperation(value = "单据提交接口")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "回款明细获取流程提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @ApiParam(name = "formVO", value = "表单信息", required = true)
                                         @RequestBody PaymentCollectionFormVO formVO) {
        CommCcpHead commHead = formVO.getCommHead();
        if (OaNodeType.CREATE.getCode().equals(nodeType) && (ObjectUtil.isEmpty(commHead)
                || StringUtils.isEmpty(commHead.getFlowInstanceId()))) {
            //首次提交
            return R.ok(paymentCollectionService.batchTriggerProc(nodeType, formVO));
        }
        return R.ok(paymentCollectionService.submitForm(nodeType, formVO));
    }

    @ApiOperation(value = "根据单据号查询单据信息", httpMethod = "GET")
    @GetMapping("/form/{businessId}")
    public R<PaymentCollectionFormVO> getForm(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                  @PathVariable("businessId") String businessId){
        PaymentCollectionFormVO formVO = paymentCollectionService.getForm(businessId);
        PaymentCollectionUtils.convertDesc(false, formVO);
        return R.ok(formVO);
    }

    @Log(title = "更新回款明细获取流程单据", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "更新单据", httpMethod = "PUT")
    @PutMapping("/form/{nodeType}")
    public R<CommFormSaveRespDto> updateForm(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                             @PathVariable("nodeType") String nodeType,
                                             @ApiParam(name = "data", value = "表单数据，包含表头和行项目", required = true)
                                             @RequestBody PaymentCollectionFormVO formVO){
        try {
            return R.ok(paymentCollectionService.updateForm(nodeType, formVO));
        } catch (Exception e) {
            log.error("更新回款明细获取流程单据失败", e);
            return R.fail("更新回款明细获取流程单据失败!");
        }
    }

    @Log(title = "删除发票行项目", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除单据发票行项目", httpMethod = "DELETE")
    @DeleteMapping("/invoiceItem")
    public R<Boolean> deleteInvoiceItem(@ApiParam(name = "data", value = "发票行项目", required = true)
                                            @RequestBody List<AcrcFormPaymentCollectionInvoice> invoiceList){
        return R.ok(invoiceService.removeBatchByIds(invoiceList));
    }

    @Log(title = "删除账扣行项目", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除单据账扣行项目", httpMethod = "DELETE")
    @DeleteMapping("/zkItem")
    public R<Boolean> deleteZkItem(@ApiParam(name = "data", value = "账扣行项目", required = true)
                                        @RequestBody List<AcrcFormPaymentCollectionZk> zkList){
        return R.ok(zkService.removeBatchByIds(zkList));
    }

    @Log(title = "导入回款发票数据", businessType = BusinessType.INSERT)
    @ApiOperation(value = "导入回款发票数据", notes = "导入回款发票数据", httpMethod = "POST")
    @PostMapping("/import/invoice/{businessId}")
    public R importInvoiceData(@ApiParam(name = "businessId", value = "业务单号", required = true) @PathVariable("businessId") String businessId,
                               @ApiParam(name = "file", value = "上传的excel文件", required = true) @RequestParam("file") MultipartFile file) {
        try {
            EasyExcelUtil<PaymentCollectionInvoiceExcelDTO> util = new EasyExcelUtil<>(PaymentCollectionInvoiceExcelDTO.class);
            List<PaymentCollectionInvoiceExcelDTO> list = util.importEasyExcel(file.getInputStream());
            if(CollUtil.isNotEmpty(list)){
                Set<String> kkberSet = list.stream()
                        .map(PaymentCollectionInvoiceExcelDTO::getKkber)
                        .filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
                Map<String, String> kkberBuMap = acrcMdmService.queryYline(new ArrayList<>(kkberSet));
                List<AcrcFormPaymentCollectionInvoice> invoiceList = new ArrayList<>();
                list.forEach(dto -> {
                    AcrcFormPaymentCollectionInvoice invoice = new AcrcFormPaymentCollectionInvoice();
                    BeanUtil.copyProperties(dto, invoice, true);
                    invoice.setBusinessId(businessId);
                    invoice.setBu(kkberBuMap.get(invoice.getKkber()));
                    invoiceList.add(invoice);
                });
                return R.ok(invoiceService.saveOrUpdateBatch(invoiceList));
            }else{
                return R.fail(false, MessageUtil.getMessageParam("导入回款发票数据失败，具体原因：{0}", "Excel文件为空"));
            }
        } catch (Exception e) {
            log.error("导入回款发票数据失败", e);
            return R.fail(false, MessageUtil.getMessageParam("导入回款发票数据失败，具体原因：{0}", e.getMessage()));
        }
    }

    @Log(title = "导入回款账扣数据", businessType = BusinessType.INSERT)
    @ApiOperation(value = "导入回款账扣数据", notes = "导入回款账扣数据", httpMethod = "POST")
    @PostMapping("/import/zk/{businessId}")
    public R importZkData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                            @PathVariable("businessId") String businessId,
                            @ApiParam(name = "file", value = "上传的excel文件", required = true)
                            @RequestParam("file") MultipartFile file) {
        try {
            EasyExcelUtil<PaymentCollectionZkExcelDTO> util = new EasyExcelUtil<>(PaymentCollectionZkExcelDTO.class);
            List<PaymentCollectionZkExcelDTO> list = util.importEasyExcel(file.getInputStream());
            if(CollUtil.isNotEmpty(list)){
                Set<String> kkberSet = list.stream()
                        .map(PaymentCollectionZkExcelDTO::getKkber)
                        .filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
                Map<String, String> kkberBuMap = acrcMdmService.queryYline(new ArrayList<>(kkberSet));
                List<AcrcFormPaymentCollectionZk> zkList = new ArrayList<>();
                list.forEach(dto -> {
                    AcrcFormPaymentCollectionZk zk = new AcrcFormPaymentCollectionZk();
                    BeanUtil.copyProperties(dto, zk, true);
                    zk.setBusinessId(businessId);
                    zk.setBu(kkberBuMap.get(zk.getKkber()));
                    zkList.add(zk);
                });
                return R.ok(zkService.saveOrUpdateBatch(zkList));
            }else{
                return R.fail(false, MessageUtil.getMessageParam("导入回款账扣数据失败，具体原因：{0}", "Excel文件为空"));
            }
        } catch (Exception e) {
            log.error("导入回款账扣数据失败", e);
            return R.fail(false, MessageUtil.getMessageParam("导入回款账扣数据失败，具体原因：{0}", e.getMessage()));
        }
    }

    @Log(title = "上传回款发票数据", businessType = BusinessType.INSERT)
    @ApiOperation(value = "上传回款发票数据", notes = "上传回款发票数据", httpMethod = "POST")
    @PostMapping("/upload/invoice")
    public R<List<AcrcFormPaymentCollectionInvoice>> uploadInvoiceData(@ApiParam(name = "file", value = "上传的excel文件", required = true)
                                                                           @RequestParam("file") MultipartFile file) {
        try {
            List<PaymentCollectionInvoiceTemplateExcelDTO> list = EasyExcel.read(file.getInputStream())
                    .head(PaymentCollectionInvoiceTemplateExcelDTO.class)
                    .headRowNumber(2)
                    .sheet()
                    .doReadSync();
            if(CollUtil.isNotEmpty(list)){
                Set<String> kkberSet = list.stream()
                        .map(PaymentCollectionInvoiceTemplateExcelDTO::getKkber)
                        .filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
                Map<String, String> kkberBuMap = acrcMdmService.queryYline(new ArrayList<>(kkberSet));
                List<AcrcFormPaymentCollectionInvoice> invoiceList = new ArrayList<>();
                list.forEach(dto -> {
                    AcrcFormPaymentCollectionInvoice invoice = new AcrcFormPaymentCollectionInvoice();
                    BeanUtil.copyProperties(dto, invoice, true);
                    invoice.setBu(kkberBuMap.get(invoice.getKkber()));
                    invoiceList.add(invoice);
                });
                PaymentCollectionUtils.convertDesc(false, invoiceList, null);
                return R.ok(invoiceList);
            }else{
                return R.fail(null, MessageUtil.getMessageParam("上传回款发票数据失败，具体原因：{0}", "Excel文件为空"));
            }
        } catch (Exception e) {
            log.error("上传回款发票数据失败", e);
            return R.fail(null, MessageUtil.getMessageParam("上传回款发票数据失败，具体原因：{0}", e.getMessage()));
        }
    }

    @Log(title = "上传回款账扣数据", businessType = BusinessType.INSERT)
    @ApiOperation(value = "上传回款账扣数据", notes = "上传回款账扣数据", httpMethod = "POST")
    @PostMapping("/upload/zk")
    public R<List<AcrcFormPaymentCollectionZk>> uploadZkData(@ApiParam(name = "file", value = "上传的excel文件", required = true)
                          @RequestParam("file") MultipartFile file) {
        try {
            List<PaymentCollectionZkTemplateExcelDTO> list = EasyExcel.read(file.getInputStream())
                    .head(PaymentCollectionZkTemplateExcelDTO.class)
                    .headRowNumber(2)
                    .sheet()
                    .doReadSync();
            if(CollUtil.isNotEmpty(list)){
                Set<String> kkberSet = list.stream()
                        .map(PaymentCollectionZkTemplateExcelDTO::getKkber)
                        .filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
                Map<String, String> kkberBuMap = acrcMdmService.queryYline(new ArrayList<>(kkberSet));
                List<AcrcFormPaymentCollectionZk> zkList = new ArrayList<>();
                list.forEach(dto -> {
                    AcrcFormPaymentCollectionZk zk = new AcrcFormPaymentCollectionZk();
                    BeanUtil.copyProperties(dto, zk, true);
                    zk.setBu(kkberBuMap.get(zk.getKkber()));
                    zkList.add(zk);
                });
                PaymentCollectionUtils.convertDesc(false, null, zkList);
                return R.ok(zkList);
            }else{
                return R.fail(null, MessageUtil.getMessageParam("上传回款账扣数据失败，具体原因：{0}", "Excel文件为空"));
            }
        } catch (Exception e) {
            log.error("上传回款账扣数据失败", e);
            return R.fail(null, MessageUtil.getMessageParam("上传回款账扣数据据失败，具体原因：{0}", e.getMessage()));
        }
    }

    @ApiOperation(value = "导出回款发票数据", httpMethod = "POST")
    @PostMapping("/export/invoice/{businessId}")
    public void exportInvoiceData(@ApiParam(name = "response", value = "响应对象")
                                      HttpServletResponse response,
                                  @ApiParam(name = "businessId", value = "业务单号", required = true)
                                      @PathVariable String businessId,
                                  @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                                      @RequestBody List<TableColumn> data) {
        paymentCollectionService.exportInvoiceData(response, businessId, data);
    }

    @ApiOperation(value = "导出回款发票明细上传模板", httpMethod = "POST")
    @PostMapping("/exportTemplate/invoice")
    public void exportInvoiceTemplate(@ApiParam(name = "response", value = "响应对象")
                                          HttpServletResponse response) {
        EasyExcelUtil<PaymentCollectionInvoiceTemplateExcelDTO> util =
                new EasyExcelUtil<>(PaymentCollectionInvoiceTemplateExcelDTO.class);
        util.importTemplateEasyExcel(response, "回款发票明细上传模板");
    }

    @ApiOperation(value = "导出回款账扣明细上传模板", httpMethod = "POST")
    @PostMapping("/exportTemplate/zk")
    public void exportZkTemplate(@ApiParam(name = "response", value = "响应对象")
                                     HttpServletResponse response) {
        EasyExcelUtil<PaymentCollectionZkTemplateExcelDTO> util =
                new EasyExcelUtil<>(PaymentCollectionZkTemplateExcelDTO.class);
        util.importTemplateEasyExcel(response, "回款账扣明细上传模板");
    }

    @ApiOperation(value = "导出回款账扣数据", httpMethod = "POST")
    @PostMapping("/export/zk/{businessId}")
    public void exportZkData(@ApiParam(name = "response", value = "响应对象")
                                     HttpServletResponse response,
                                 @ApiParam(name = "businessId", value = "业务单号", required = true)
                                     @PathVariable String businessId,
                                 @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                                     @RequestBody List<TableColumn> data) {
        paymentCollectionService.exportZkData(response, businessId, data);
    }

    @ApiOperation(value = "共享复核校验", httpMethod = "POST")
    @Log(title = "共享复核校验", businessType = BusinessType.OTHER)
    @PostMapping("/dataCheck/fsscReview/{businessId}")
    public R<Boolean> checkFsscReview(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                       @PathVariable String businessId) {
        paymentCollectionService.checkForReview(businessId);
        return R.ok();
    }

    @Log(title = "上传附件处理", businessType = BusinessType.INSERT)
    @ApiOperation(value = "上传附件处理", notes = "上传附件处理，operateType: ADD-添加附件，DELE-删除附件", httpMethod = "POST")
    @PostMapping("/handleAttachment/{businessId}/{operateType}")
    public R<Boolean> handleAttachment(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                       @PathVariable("businessId") String businessId,
                                       @ApiParam(name = "operateType", value = "操作类型", required = true)
                                       @PathVariable("operateType") String operateType,
                                       @ApiParam(name = "file", value = "上传的文件", required = true)
                                       @RequestParam("file") MultipartFile file){
        return R.ok(paymentCollectionService.handleAttachment(businessId, operateType, file));
    }

    @ApiOperation(value = "校验记账客户是否和清账客户一致", httpMethod = "POST")
    @Log(title = "校验清账客户", businessType = BusinessType.OTHER)
    @PostMapping("/dataCheck/stacCust")
    public R<PaymentCollectionCustVO> checkStacCust(@ApiParam(name = "formVO", value = "表单信息", required = true)
                                        @RequestBody PaymentCollectionFormVO formVO) {
        return R.ok(paymentCollectionService.checkStacCust(formVO));
    }

}
