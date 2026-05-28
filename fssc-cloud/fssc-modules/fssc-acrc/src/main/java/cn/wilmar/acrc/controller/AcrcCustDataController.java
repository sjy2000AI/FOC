package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.AcrcCustDataFormDTO;
import cn.wilmar.acrc.domain.dto.AcrcFormDiscountFeeDTO;
import cn.wilmar.acrc.domain.dto.CustDataTemplate;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.SettlementDataVO;
import cn.wilmar.acrc.rabbitmq.SyncCustData2OriginProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: AcrcCustDataController
 * @Description: 对账平台客户数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2023-12-26 10:08
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2023-12-26 10:08
 * @Comments: 对账平台客户数据处理
 * @version: V1.0
 */
@RestController
@RequestMapping("/acrcCustData")
@Api(tags = "对账平台客户对账信息")
@Slf4j
public class AcrcCustDataController extends BaseController {

    @Autowired
    IAcrcFormSettlementDataService settleDataService;

    @Autowired
    IAcrcFormDiscountFeeService discountFeeService;

    @Autowired
    IAcrcCustDataService acrcCustDataService;

    @Autowired
    IAcrcFormRuleService ruleService;

    @Autowired
    SyncCustData2OriginProducer syncCustData2OriginProducer;

    @Autowired
    IAcrcBatchBizLogicService batchBizLogicService;

    @Autowired
    IAcrcFormBatchHeadService batchHeadService;


    /**
     * @MethodName: getSettlementData
     * @Description: 查询客户收退货结算单信息
     * @Author: yangmingrui
     * @Date: 2023/12/27 9:03
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.AcrcFormSettlementData>>
     */
    @ApiOperation(value = "查询收退货结算单信息", notes = "根据filter查询收退货结算单信息", httpMethod = "GET")
    @GetMapping("/settlement")
    public R<List<AcrcFormSettlementData>> getSettlementData(@RequestBody AcrcFormSettlementData filter) {
        if (ObjectUtil.isNotEmpty(filter)) {
            return R.ok(settleDataService.getSettlementData(filter), "Success");
        } else {
            return R.fail("查询收退货结算单信息,查询条件为空！");
        }
    }

    /**
     * @MethodName: getDiscountFeeData
     * @Description: 查询客户折让费用信息
     * @Author: yangmingrui
     * @Date: 2023/12/27 9:37
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.AcrcFormDiscountFee>>
     */
    @ApiOperation(value = "查询折让费用信息", notes = "根据filter查询折让费用信息", httpMethod = "GET")
    @GetMapping("/discountFee")
    public R<List<AcrcFormDiscountFee>> getDiscountFeeData(@RequestBody AcrcFormDiscountFee filter) {
        if (ObjectUtil.isNotEmpty(filter)) {
            return R.ok(discountFeeService.getDiscountFeeData(filter), "Success");
        } else {
            return R.fail("查询折让费用信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: receiveAcrcCustData
     * @Description: 接收客户对账数据
     * @Author: yangmingrui
     * @Date: 2023/12/28 21:16
     * @param: acrcCustDataForm
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    @ExiLog(title = "客户对账结算数据", type = InterfaceType.MARKET_DATA)
    @ApiOperation(value = "接收客户对账数据", notes = "接收客户收退货结算单及折让费用数据", httpMethod = "POST")
    @PostMapping("/custData")
    public EsbReturnMsg receiveAcrcCustData(HttpServletRequest request, @RequestBody AcrcCustDataForm acrcCustDataForm) {
        EsbReturnMsg esbReturnMsg = new EsbReturnMsg();
        boolean sendToFssc2 = false;
        try {
            String transId = request.getHeader(MuleHeaderContants.TRANS_ID);
            String sourceSysId = request.getHeader(MuleHeaderContants.SOURCE_SYS_ID);
            acrcCustDataForm.setTransId(transId);
            acrcCustDataForm.setSourceSysId(sourceSysId);
            BatchFormUtils.dealCustData(acrcCustDataForm);

            esbReturnMsg = acrcCustDataService.receiveAcrcCustData(acrcCustDataForm);

            //数据接收后，需要同步数据至2.0
            acrcCustDataService.sendCustDataToFssc2(acrcCustDataForm);
            sendToFssc2 = true;

        } catch (Exception e) {
            ResponseResult response = esbReturnMsg.getRspRslt();
            response = ObjectUtil.isEmpty(response) ? new ResponseResult() : response;
            String resMsg = response.getResponseDesc();
            String message = e.getMessage();
            response.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
            response.setResponseDesc(resMsg + message);
            esbReturnMsg.setRspRslt(response);
            if (!sendToFssc2) {
                //如果报错时还没有推送2.0，需要同步数据至2.0
                acrcCustDataService.sendCustDataToFssc2(acrcCustDataForm);
            }
            log.error("接收客户对账数据报错，异常信息：{}", e.toString());
        }
        return esbReturnMsg;
    }

    @ApiOperation(value = "下载客户数据上传模板", notes = "下载客户数据上传模板", httpMethod = "POST")
    @PostMapping("/custDataTemplate")
    public void custDataTemplate(HttpServletResponse response,
                                 @ApiParam(name = "filter", value = "下载客户数据上传模板查询条件", required = true)
                                 @RequestBody @Validated SettlementDataVO filter) {
        String salesOrg = filter.getSalesOrg();
        String bu = filter.getBu();
        String customer = filter.getCustomer();
        //生成excel列
        EasyExcelUtil<CustDataTemplate> util = new EasyExcelUtil<>(CustDataTemplate.class);
        //按销售组织，事业部，客户获取智能对账系统配置
        boolean ruleExists = true;
        int haveBillDiscount = 0;
        AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(salesOrg, bu, customer);
        if (ObjectUtil.isEmpty(acrcRuleForm)) {
            ruleExists = false;
            acrcRuleForm = new AcrcRuleForm();
            acrcRuleForm.setSalesOrgTxt(salesOrg);
            acrcRuleForm.setBu(bu);
            acrcRuleForm.setCustomer(customer);
        } else {
            haveBillDiscount = NumberUtil.nullToZero(acrcRuleForm.getHaveBillDiscount());
        }
        //获取示例数据
        Map<String, List<CustDataTemplate>> dataMap = acrcCustDataService.convertTemplateData(haveBillDiscount, ruleExists, acrcRuleForm);
        Map<String, Class> classMap = new LinkedHashMap<>();
        classMap.put(AcrcConstant.CUST_DATA_TEMPLATE_SHEET_NAME_ST, CustDataTemplate.class);
        if (1 == haveBillDiscount) {
            classMap.put(AcrcConstant.CUST_DATA_TEMPLATE_SHEET_NAME_DF, AcrcFormDiscountFeeDTO.class);
        }
        util.exportEasyExcelMultiSheet(response, dataMap, classMap, AcrcConstant.CUST_DATA_TEMPLATE_EXCEL_NAME);
    }

    @ApiOperation(value = "导入客户数据上传模板数据", notes = "导入客户数据上传模板数据", httpMethod = "POST")
    @PostMapping("/importData")
    public R importData(@ApiParam(name = "file", value = "上传的excel文件", required = true)
                        @RequestParam("file") MultipartFile file) {
        // 检查模板是否正确
        acrcCustDataService.checkTemplateVersion(file, null, null, null, false);
        try {
            //读取收退货数据
            EasyExcelUtil<CustDataTemplate> util = new EasyExcelUtil<>(CustDataTemplate.class);
            //从第二行开始读取数据
            List<CustDataTemplate> stList = util.importEasyExcel(file.getInputStream(), 0, AcrcRuleConstant.CUST_DATA_EXCEL_START_ROW);
            //数据检查
            stList.forEach(item -> {
                item.setSudf(AcrcRuleUtil.addPreZero(item.getSudf(), AcrcRuleConstant.CUSTOMER_LENGTH));
                item.setSodf(AcrcRuleUtil.addPreZero(item.getSodf(), AcrcRuleConstant.CUSTOMER_LENGTH));
            });


            //读取票折费用数据
            EasyExcelUtil<AcrcFormDiscountFeeDTO> util2 = new EasyExcelUtil<>(AcrcFormDiscountFeeDTO.class);
            List<AcrcFormDiscountFeeDTO> dfList = util2.importEasyExcel(file.getInputStream(), 1, AcrcRuleConstant.CUST_DATA_EXCEL_START_ROW);
            dfList.forEach(item -> {
                item.setSudf(AcrcRuleUtil.addPreZero(item.getSudf(), AcrcRuleConstant.CUSTOMER_LENGTH));
                item.setSodf(AcrcRuleUtil.addPreZero(item.getSodf(), AcrcRuleConstant.CUSTOMER_LENGTH));
            });

            if (CollUtil.isEmpty(stList) && CollUtil.isEmpty(dfList)) {
                return R.fail("上传数据为空，请检查！");
            }

            AcrcCustDataFormDTO acrcCustDataForm = new AcrcCustDataFormDTO();
            acrcCustDataForm.setStExcelList(stList);
            acrcCustDataForm.setDfExcelList(dfList);

            //查询对账规则是否包含票折数据
            AcrcRuleForm acrcRuleForm = TicketDiscountUtils.queryAcrcRuleForm(acrcCustDataForm);
            //未获取到智能对账系统配置时，返回异常消息
            if (ObjectUtil.isEmpty(acrcRuleForm)) {
                return R.fail("获取客户结算规则失败，请检查！");
            }
            String checkStr = acrcCustDataService.checkUploadCustData(acrcRuleForm, acrcCustDataForm);
            if (StringUtils.isNotEmpty(checkStr)) {
                //检查不通过，返回报错消息
                return R.fail(checkStr);
            }

            BaseBatchVO filter = TicketDiscountUtils.genFiter(acrcCustDataForm);
            String batchNo = filter.getBatchNo();

            if (StringUtils.isNotEmpty(batchNo)) {
                //按对账批次号查询对账批次
                AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
                if (ObjectUtil.isEmpty(batchHead)) {
                    //未查询到对账批次号，直接返回
                    return R.fail(MessageUtil.getMessage(StacConstant.DELIMITER,
                            AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON,
                            AcrcRuleConstant.NOT_FOUND,
                            AcrcRuleConstant.BATCH_NO));
                }
                if (AcrcConstant.IS_SUBMIT_Y == batchHead.getIsSubmit()) {
                    //对账批次号已提交金税开票，不能加入对账批次
                    return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.CAN_NOT_JOIN_BATCH, batchNo));
                }
            }

            //上传数据转换为卖场数据
            List<AcrcFormSettlementData> settlementDataList = settleDataService.convertUploadData(acrcRuleForm, stList);
            List<AcrcFormDiscountFee> discountFeeList = discountFeeService.convertUploadData(acrcRuleForm, dfList);

            //先保存客户数据
            acrcCustDataService.saveUploadCustData(batchNo, settlementDataList, discountFeeList);

            List<AcrcFormMarketData> list = BatchFormUtils.changeSettleToMktData(settlementDataList);
            CollUtil.addAll(list, BatchFormUtils.changeDisctFeeToMktData(discountFeeList));
            ReturnMsg returnMsg = batchBizLogicService.joinSpecifiedBatch(acrcRuleForm, filter, settlementDataList, discountFeeList, list);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                return R.ok(null, MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_SUCCESS, returnMsg.getEmMessage()));
            } else {
                //如果失败则删除上传的客户数据，待用户重新上传
                acrcCustDataService.delteCustDataByUuid(settlementDataList, discountFeeList);
                return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, returnMsg.getEmMessage()));
            }
        } catch (Exception e) {
            log.error("导入期初数据异常：" + e);
            return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, e.getMessage()));
        }
    }

}
