package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.StacReceiveRv;
import cn.wilmar.acrc.domain.rfc.StacResult;
import cn.wilmar.acrc.domain.rfc.StacRvEmStatus;
import cn.wilmar.acrc.rabbitmq.SyncPayData2OriginProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.StacUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.system.api.domain.CustomerDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.sql.SQLException;
import java.util.*;

/**
 * @author guof
 * @version 1.0
 * @description: 赊销客户应收清账申请
 * @date 2023年12月26日09:59:27
 */
@RestController
@RequestMapping("/stac")
@Slf4j
@Api(tags = "赊销客户应收清账申请")
public class StacController extends BaseController {
    private final IStacPayDataService payDataService;
    private final IStacFormPayDetailService payDetailService;
    private final IStacFormRvDetailService rvDetailService;
    private final IAcrcFormStacService stacService;
    private final SyncPayData2OriginProducer syncPayData2OriginProducer;
    private final IStacFormProcService stacFormProcService;
    private final IAcrcMdmService acrcMdmService;
    private final IStacFormReceiveRvService stacFormReceiveRvService;

    @Autowired
    public StacController(IStacPayDataService payDataService,
                          IStacFormPayDetailService payDetailService,
                          IStacFormRvDetailService rvDetailService,
                          IAcrcFormStacService stacService,
                          SyncPayData2OriginProducer syncPayData2OriginProducer,
                          IStacFormProcService stacFormProcService,
                          IAcrcMdmService acrcMdmService,
                          IStacFormReceiveRvService stacFormReceiveRvService) {
        this.payDataService = payDataService;
        this.payDetailService = payDetailService;
        this.rvDetailService = rvDetailService;
        this.stacService = stacService;
        this.syncPayData2OriginProducer = syncPayData2OriginProducer;
        this.stacFormProcService = stacFormProcService;
        this.acrcMdmService = acrcMdmService;
        this.stacFormReceiveRvService = stacFormReceiveRvService;
    }

    @ExiLog(title = "接收收款信息", type = InterfaceType.STAC_RV_DATA)
    @ApiOperation(value = "接收收款信息", notes = "接收收款信息", httpMethod = "POST")
    @PostMapping("/rvInfo")
    public EsbReturnMsg rvInfo(@ApiParam(name = "rvInfo", value = "接收收款信息", required = true)
                               @RequestBody @Validated ValidateList<StacReceiveRv> list) {
        if (CollUtil.isEmpty(list)) {
            EsbReturnMsg msg = new EsbReturnMsg();
            //收款信息为空，或申请人为空，不能发起流程，返回失败消息
            ResponseResult result = new ResponseResult();
            result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
            result.setResponseDesc("收款信息不能为空");
            msg.setRspRslt(result);
            return msg;
        }
        return stacService.rvInfoTriggerProc(list.getFirst());
    }

    @ApiOperation(value = "按业务单号查询赊销客户应收清账单据信息", notes = "按业务单号查询赊销客户应收清账单据信息", httpMethod = "GET")
    @GetMapping("/id/{businessId}")
    public R<AcrcStacForm> id(@ApiParam(name = "businessId", value = "业务单号", required = true)
                              @PathVariable(value = "businessId") String businessId) {
        return R.ok(stacService.queryStacFormById(businessId));
    }

    @ApiOperation(value = "按业务单号查询表单基础信息", notes = "按业务单号查询表单基础信息", httpMethod = "GET")
    @GetMapping("/formProc/{businessId}")
    public R<StacFormProc> formProc(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                    @PathVariable(value = "businessId") String businessId) {
        return R.ok(stacFormProcService.queryStacFormById(businessId));
    }

    @Log(title = "赊销客户应收清账单据发起流程", businessType = BusinessType.INSERT)
    @ApiOperation(value = "赊销客户应收清账单据发起流程", notes = "赊销客户应收清账单据发起流程", httpMethod = "POST")
    @PostMapping("/process/{oaNodeType}")
    public R<String> process(@ApiParam(name = "stacForm", value = "表单数据", required = true)
                             @RequestBody @Validated AcrcStacForm stacForm,
                             @ApiParam(name = "oaNodeType", value = "OA节点类型", required = true)
                             @PathVariable String oaNodeType) {
        //验证数据，如果验证不通过，返回错误消息
        List<String> checkList = stacService.check(stacForm);
        if (CollUtil.isNotEmpty(checkList)) {
            return R.fail(MessageUtil.getMessageParam(StacConstant.VALIDATION_FAILED, checkList));
        }
        //生成业务单号
        String businessId = stacService.genStacBusinessId(stacForm.getBusinessId(), stacForm.getRvDetailList().getFirst());
        try {
            StacResultMsg returnMsg = stacService.saveStacForm(stacForm, businessId, StacConstant.NEED_START_PROC_TRUE, oaNodeType);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                return R.ok(businessId);
            } else {
                return R.fail(returnMsg.getEmMsg());
            }
        } catch (SQLException e) {
            log.error(e.getMessage());
            return R.fail(MessageUtil.getMessage(StacConstant.SAVE_FAILED, e.getMessage()));
        }
    }

    @Log(title = "保存赊销客户应收清账单据信息", businessType = BusinessType.INSERT)
    @ApiOperation(value = "保存赊销客户应收清账单据信息，不验证数据", notes = "保存数据", httpMethod = "POST")
    @PostMapping
    public R<String> create(@ApiParam(name = "stacForm", value = "保存数据", required = true)
                            @RequestBody AcrcStacForm stacForm) {
        String businessId = stacService.genStacBusinessId(stacForm.getBusinessId(), stacForm.getRvDetailList().getFirst());
        try {
            StacResultMsg returnMsg = stacService.saveStacForm(stacForm, businessId, StacConstant.NEED_START_PROC_FALSE, null);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                return R.ok(businessId, returnMsg.getEmMsg());
            } else {
                return R.fail(returnMsg.getEmMsg());
            }
        } catch (SQLException e) {
            log.error(e.getMessage());
            return R.fail(MessageUtil.getMessage(StacConstant.SAVE_FAILED, e.getMessage()));
        }
    }

    @Log(title = "清账流程发起无明细", businessType = BusinessType.INSERT)
    @ApiOperation(value = "清账流程发起无明细", notes = "赊销客户应收清账单据发起流程", httpMethod = "POST")
    @PostMapping("/processNoDetail/{oaNodeType}")
    public R<StacResultDTO> processNoDetail(@ApiParam(name = "stacForm", value = "表单数据", required = true)
                                            @RequestBody @Validated AcrcStacFormNotDetail stacForm,
                                            @ApiParam(name = "oaNodeType", value = "OA节点类型", required = true)
                                            @PathVariable String oaNodeType) {
        log.info("processNoDetail start={}", JSONUtil.toJsonStr(stacForm));
        String businessId = AcrcConstant.EMPTY_STRING;
        //设置默认操作类型为清账
        List<AcrcStacForm> stacFormList = stacForm.getStacFormList();
        businessId = StacUtil.getBusinessId(stacFormList);
        if (stacFormList.stream().anyMatch(item -> StringUtils.isEmpty(item.getVoucherType()))) {
            stacFormList.stream()
                    .filter(item -> StringUtils.isEmpty(item.getVoucherType()))
                    .forEach(item -> item.setVoucherType(StacConstant.VOUCHER_OPERATE_C));
        }

        for (AcrcStacForm item : stacFormList) {
            if (CollUtil.isNotEmpty(item.getFailStacPayDetailList())) {
                item.setPayDetailList(item.getFailStacPayDetailList());
            }
            if (CollUtil.isNotEmpty(item.getSuccessStacPayDetailList())) {
                item.setPayDetailList(item.getSuccessStacPayDetailList());
            }
            if (CollUtil.isNotEmpty(item.getFailInvoiceList())) {
                item.setInvoiceList(item.getFailInvoiceList());
            }
            if (CollUtil.isNotEmpty(item.getSuccessInvoiceList())) {
                item.setInvoiceList(item.getSuccessInvoiceList());
            }
            if (CollUtil.isNotEmpty(item.getFailZkList())) {
                item.setZkList(item.getFailZkList());
            }
            if (CollUtil.isNotEmpty(item.getSuccessZkList())) {
                item.setZkList(item.getSuccessZkList());
            }
        }

        //AR10 校验回款明细相关
        String checkPcStr = stacService.checkPcData(stacForm);
        if (StringUtils.isNotEmpty(checkPcStr)) {
            return R.fail(checkPcStr);
        }

        //校验RV单和未清明细金额 2026-2-2 16:51:46 ymr
        String checkAmtStr = stacService.checkGroupAmt(stacForm);
        if (StringUtils.isNotEmpty(checkAmtStr)) {
            return R.fail(checkAmtStr);
        }

        //验证数据，如果验证不通过，返回错误消息
        List<String> checkList = stacService.checkNoDetail(stacForm);
        if (CollUtil.isNotEmpty(checkList)) {
            return R.fail(MessageUtil.getMessageParam(StacConstant.VALIDATION_FAILED, checkList));
        }
        List<StacResultDTO> checkAmountList = stacService.checkStacNoDetailAmount(stacForm);
        //验证各分组金额数据，处理结果码：0-成功，1-报错带确定，2-报错带是否
        if (checkAmountList.stream().anyMatch(item -> StacConstant.CHECK_STAC_AMOUNT_CODE_E_1 == item.getErrorCode())) {
            List<StacResultDTO> confirmList = checkAmountList.stream().filter(item -> StacConstant.CHECK_STAC_AMOUNT_CODE_E_1 == item.getErrorCode()).toList();
            //包含带确定的报错
            return R.ok(StacUtil.convertStacResult(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1,
                    confirmList.stream().map(StacResultDTO::getErrorMsg).distinct().toList().toString(),
                    confirmList.stream().map(StacResultDTO::getGroupNo).distinct().toList()));
        } else if (checkAmountList.stream().anyMatch(item -> StacConstant.CHECK_STAC_AMOUNT_CODE_E_2 == item.getErrorCode())) {
            List<StacResultDTO> confirmList = checkAmountList.stream().filter(item -> StacConstant.CHECK_STAC_AMOUNT_CODE_E_2 == item.getErrorCode()).toList();
            //包含带是否的报错
            return R.ok(StacUtil.convertStacResult(StacConstant.CHECK_STAC_AMOUNT_CODE_E_2,
                    confirmList.stream().map(StacResultDTO::getErrorMsg).distinct().toList().toString(),
                    confirmList.stream().map(StacResultDTO::getGroupNo).distinct().toList()));
        }

        String procState = acrcMdmService.getProcState(businessId);
        StacResultMsg resultMsg = new StacResultMsg();
        if (ProcessConstants.Status.IN_PROCESS.getState().equals(procState) && !OaNodeType.CREATE.getCode().equals(oaNodeType)) {
            //后台数据更新前台数据
            StacUtil.updateRvDetailByDB(businessId, stacForm);
            resultMsg.setEmType(StacConstant.COMM_RESULT_S);
        } else {
            //保存数据
            resultMsg = stacService.saveStacNoDetailForm(stacForm, StacConstant.NEED_START_PROC_TRUE, oaNodeType);
        }
        if (StacConstant.COMM_RESULT_S.equals(resultMsg.getEmType())) {
            //发起流程成功
            stacFormList.forEach(item -> {
                //接收到的RV单、应收明细数据，设置toEcc相关字段，并更新数据库
                boolean eccInfo = stacService.setToEccInfo(false, false, item);

                //bug-125909 改为在等待节点调用接口,以下代码注释
//                //判断RV单是否有备注，有备注的也不需要调用接口
//                List<StacFormRvDetail> rvList = item.getRvDetailList();
//                boolean isRvRemark = CollUtil.isEmpty(rvList)
//                        || (CollUtil.isNotEmpty(rvList)
//                        && rvList.stream().anyMatch(obj -> StringUtils.isNotEmpty(obj.getRemarks())));
//
//                if (!eccInfo || isRvRemark) {
//                    return;
//                }
//                //调用SAP记账、清账、冲销接口
//                StacResultDTO stacResult = stacService.accountVoucher(item);
//                //更新RV单的状态为清账中
//                if (StacConstant.CHECK_STAC_AMOUNT_CODE_S == stacResult.getErrorCode()) {
//                    rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
//                            .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DOING)
//                            .eq(StacFormRvDetail::getSubProcBusid, item.getRvDetailList().getFirst().getSubProcBusid()));
//                }

            });
            StacResultDTO returnMsg = new StacResultDTO();
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_S);
            returnMsg.setErrorMsg(resultMsg.getEmMsg());
            returnMsg.setBusinessId(resultMsg.getBusinessId());
            //数据已推送SAP
            return R.ok(returnMsg);
        } else {
            StacResultDTO returnMsg = new StacResultDTO();
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
            returnMsg.setErrorMsg(resultMsg.getEmMsg());
            return R.ok(returnMsg);
        }
    }

    @Log(title = "清账流程发起无明细重推", businessType = BusinessType.INSERT)
    @ApiOperation(value = "清账流程发起无明细", notes = "赊销客户应收清账单据发起流程", httpMethod = "POST")
    @PostMapping("/rePushNoDetail/{oaNodeType}")
    public R<StacResultDTO> rePushNoDetail(@ApiParam(name = "stacForm", value = "表单数据", required = true)
                                           @RequestBody @Validated AcrcStacFormNotDetail stacForm,
                                           @ApiParam(name = "oaNodeType", value = "OA节点类型", required = true)
                                           @PathVariable String oaNodeType) {
        //设置默认操作类型为清账
        List<AcrcStacForm> stacFormList = stacForm.getStacFormList();
        if (stacFormList.stream().anyMatch(item -> StringUtils.isEmpty(item.getVoucherType()))) {
            stacFormList.stream()
                    .filter(item -> StringUtils.isEmpty(item.getVoucherType()))
                    .forEach(item -> item.setVoucherType(StacConstant.VOUCHER_OPERATE_C));
        }
        stacFormList.forEach(item -> {
            if (CollUtil.isNotEmpty(item.getFailStacPayDetailList())) {
                item.setPayDetailList(item.getFailStacPayDetailList());
            }
            if (CollUtil.isNotEmpty(item.getSuccessStacPayDetailList())) {
                item.setPayDetailList(item.getSuccessStacPayDetailList());
            }
        });

        //校验RV单和未清明细金额 2026-2-2 16:51:46 ymr
        String checkAmtStr = stacService.checkGroupAmt(stacForm);
        if (StringUtils.isNotEmpty(checkAmtStr)) {
            return R.fail(checkAmtStr);
        }

        //验证数据，如果验证不通过，返回错误消息
        List<String> checkList = stacService.checkNoDetail(stacForm);
        if (CollUtil.isNotEmpty(checkList)) {
            return R.fail(MessageUtil.getMessageParam(StacConstant.VALIDATION_FAILED, checkList));
        }
        stacFormList.forEach(item -> {
            //接收到的RV单、应收明细数据，设置toEcc相关字段，并更新数据库
            boolean eccInfo = stacService.setToEccInfo(false, false, item);
            if (!eccInfo) {
                return;
            }
            //调用SAP记账、清账、冲销接口
            StacResultDTO stacResult = stacService.accountVoucher(item);
            //更新RV单的状态为清账中
            if (StacConstant.CHECK_STAC_AMOUNT_CODE_S == stacResult.getErrorCode()) {
                rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                        .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DOING)
                        .eq(StacFormRvDetail::getSubProcBusid, item.getRvDetailList().getFirst().getSubProcBusid()));
            }
        });
        StacResultDTO returnMsg = new StacResultDTO();
        returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_S);
        returnMsg.setErrorMsg("");
        returnMsg.setBusinessId("");
        //数据已推送SAP
        return R.ok(returnMsg);
    }

    @Log(title = "清账流程保存无明细", businessType = BusinessType.INSERT)
    @ApiOperation(value = "清账流程保存无明细数据，不验证数据", notes = "保存数据", httpMethod = "POST")
    @PostMapping("/createNoDetail")
    public R<String> createNoDetail(@ApiParam(name = "stacForm", value = "表单数据", required = true)
                                    @RequestBody AcrcStacFormNotDetailSaveDTO stacForm) {
        //设置默认操作类型为清账
        List<AcrcStacForm> stacFormList = stacForm.getStacFormList();
        if (stacFormList.stream().anyMatch(item -> StringUtils.isEmpty(item.getVoucherType()))) {
            stacFormList.stream()
                    .filter(item -> StringUtils.isEmpty(item.getVoucherType()))
                    .forEach(item -> {
                        item.setVoucherType(StacConstant.VOUCHER_OPERATE_C);
                        item.setPartStac(stacService.isPartStac(item));
                    });
        }
        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        if (CollUtil.isNotEmpty(rvDetailList)) {
            //如果包含未分组的RV单信息，创建单独的分组保存
            AcrcStacForm untreatedRv = new AcrcStacForm();
            untreatedRv.setRvDetailList(rvDetailList);
            //获取按组分的数据
            List<AcrcStacForm> stacFormList1 = stacForm.getStacFormList();
            //追加未处理rv单数据
            stacFormList1.add(untreatedRv);
            //未处理和已匹配数据放在一起处理
            stacForm.setStacFormList(stacFormList1);
        }
        AcrcStacFormNotDetail formNotDetail = new AcrcStacFormNotDetail();
        formNotDetail.setStacFormList(stacForm.getStacFormList());
        //设置businessId,subBusinessId,分组的stacProc信息等
        StacResultMsg resultMsg = stacService.saveStacNoDetailForm(formNotDetail, StacConstant.NEED_START_PROC_FALSE, null);
        if (StacConstant.COMM_RESULT_S.equals(resultMsg.getEmType())) {
            //发起流程成功
            if (stacFormList.stream().anyMatch(item -> CollUtil.isNotEmpty(item.getPayDetailList()) || CollUtil.isNotEmpty(item.getInvoiceList()))) {
                //接收到的RV单、应收明细数据，设置toEcc相关字段，并更新数据库
                stacFormList.stream()
                        .filter(item -> CollUtil.isNotEmpty(item.getPayDetailList()) || CollUtil.isNotEmpty(item.getInvoiceList()))
                        .forEach(item -> {
                            stacService.setToEccInfo(true, item.isPartStac(), item);
                        });
            }
            return R.ok(resultMsg.getBusinessId(), resultMsg.getEmMsg());
        } else {
            return R.fail(resultMsg.getEmMsg());
        }
    }

    @ApiOperation(value = "按业务单号查询无明细数据", notes = "按业务单号查询无明细数据", httpMethod = "GET")
    @GetMapping("/stacNoDetail/{businessId}")
    public R<AcrcStacFormNotDetailShowDTO> stacNoDetail(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                        @PathVariable(value = "businessId") String businessId) {
        return R.ok(stacService.queryStacNoDetailFormById(businessId));
    }

    /**
     * deleteRuleFormById
     *
     * @author: guofeng5
     * @date 2024/1/12 17:21
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @Log(title = "删除赊销客户应收清账单据信息", businessType = BusinessType.DELETE)
    @ApiOperation(value = "按业务单号删除赊销客户应收清账单据信息", notes = "按业务单号删除赊销客户应收清账单据信息", httpMethod = "DELETE")
    @DeleteMapping("/{businessId}")
    public R<Boolean> delete(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @PathVariable(value = "businessId") String businessId) {
        List<String> busIdList = new ArrayList<>();
        busIdList.add(businessId);
        stacService.deleteStacFormById(busIdList);
        return R.ok(true, MessageUtil.getMessage(StacConstant.DELETE_SUCCESS));
    }

    @Log(title = "按业务单号删除清账数据", businessType = BusinessType.DELETE)
    @ApiOperation(value = "按业务单号删除清账数据", notes = "按业务单号删除清账数据", httpMethod = "DELETE")
    @DeleteMapping("/delStacData/{businessId}/{subProcBusid}")
    public R<Boolean> deleteStacData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                     @PathVariable(value = "businessId") String businessId,
                                     @ApiParam(name = "subProcBusid", value = "业务单号", required = true)
                                     @PathVariable(value = "subProcBusid") String subProcBusid) {
        try {
            stacService.deleteStacData(businessId, subProcBusid);
            return R.ok(true, MessageUtil.getMessage(StacConstant.DELETE_SUCCESS));
        } catch (SQLException e) {
            return R.fail(MessageUtil.getMessage(StacConstant.DELETE_FAILED, e.getMessage()));
        }
    }

    @ApiOperation(value = "按销售组织，客户，信贷范围，集团查询SAP未清项", notes = "按销售组织，客户，信贷范围，集团查询SAP未清项", httpMethod = "POST")
    @PostMapping("/unpaid")
    public R<List<StacFormPayDetail>> unpaid(
            @ApiParam(name = "vkorg", value = "销售组织", required = true)
            @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam String vkorg,
            @ApiParam(name = "kunnr", value = "客户", required = true)
            @NotBlank(message = "{customer}{canNotEmpty}") @RequestParam(value = "kunnr") String kunnr,
            @ApiParam(name = "kkber", value = "信贷范围", required = true)
            @NotBlank(message = "{kkber}{canNotEmpty}") @RequestParam(value = "kkber") String kkber
            , @ApiParam(name = "businessId", value = "业务单号")
            @RequestParam(value = "businessId") String businessId) {
        StacResultMsg msg = stacService.unpaid(vkorg, kunnr, kkber, businessId);
        if (StacConstant.COMM_RESULT_S.equals(msg.getEmType())) {
            List<StacFormPayDetail> payList = msg.getPayDetailList();
            return R.ok(payList);
        } else {
            return R.fail(msg.getEmMsg());
        }
    }

    @ApiOperation(value = "按销售组织，客户，信贷范围，集团查询SAP未清项", notes = "按销售组织，客户，信贷范围，集团查询SAP未清项", httpMethod = "POST")
    @PostMapping("/unpaid/v1")
    public R<List<AcrcFormPaymentCollectionInvoice>> unpaidV1(
            @ApiParam(name = "vkorg", value = "销售组织", required = true)
            @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam String vkorg,
            @ApiParam(name = "kunnr", value = "客户", required = true)
            @NotBlank(message = "{customer}{canNotEmpty}") @RequestParam(value = "kunnr") String kunnr,
            @ApiParam(name = "kkber", value = "信贷范围", required = true)
            @NotBlank(message = "{kkber}{canNotEmpty}") @RequestParam(value = "kkber") String kkber
            , @ApiParam(name = "businessId", value = "业务单号")
            @RequestParam(value = "businessId") String businessId) {
        StacResultMsg msg = stacService.unpaid(vkorg, kunnr, kkber, businessId);
        if (StacConstant.COMM_RESULT_S.equals(msg.getEmType())) {
            List<StacFormPayDetail> payList = msg.getPayDetailList();
            return R.ok(StacUtil.convertPayDetailToZkInvoice(payList));
        } else {
            return R.fail(msg.getEmMsg());
        }
    }

    @ApiOperation(value = "查询SAP未清发票", notes = "按销售组织，客户，信贷范围，集团查询SAP未清项", httpMethod = "POST")
    @PostMapping("/unClearVatInfo")
    public R<List<StacFormPayDetail>> unClearVatInfo(
            @ApiParam(name = "vkorg", value = "销售组织", required = true)
            @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam String vkorg,
            @ApiParam(name = "kunnr", value = "客户", required = true)
            @NotBlank(message = "{customer}{canNotEmpty}") @RequestParam(value = "kunnr") String kunnr,
            @ApiParam(name = "kkber", value = "信贷范围", required = true)
            @NotBlank(message = "{kkber}{canNotEmpty}") @RequestParam(value = "kkber") String kkber) {
        StacResultMsg msg = stacService.unClearVatInfo(vkorg, kunnr, kkber);
        if (StacConstant.COMM_RESULT_S.equals(msg.getEmType())) {
            List<StacFormPayDetail> payList = msg.getPayDetailList();
            return R.ok(payList);
        } else {
            return R.fail(msg.getEmMsg());
        }
    }

    @ApiOperation(value = "按销售组织，客户，信贷范围，集团查询RV单信息", notes = "按销售组织，客户，信贷范围，集团查询RV单信息", httpMethod = "POST")
    @PostMapping("/unpaidRv")
    public R<List<StacFormRvDetail>> unpaidRv(
            @ApiParam(name = "vkorg", value = "销售组织", required = true)
            @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam String vkorg,
            @ApiParam(name = "kunnr", value = "客户", required = true)
            @NotBlank(message = "{customer}{canNotEmpty}") @RequestParam(value = "kunnr") String kunnr) {
        StacResultMsg returnMsg = stacService.unpaidRv(vkorg, kunnr, true, false);
        if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
            List<StacFormRvDetail> rvDetailList = returnMsg.getRvDetailList();
            return R.ok(rvDetailList);
        } else {
            return R.fail(returnMsg.getEmMsg());
        }
    }


    @ApiOperation(value = "按RV单查询回款未清项", notes = "按RV单查询回款明细获取流程未清项", httpMethod = "POST")
    @Log(title = "按RV单查询回款未清项", businessType = BusinessType.OTHER)
    @PostMapping("/unpaidPc")
    public R<AcrcStacNoDetailForm> unpaidPc(@ApiParam(name = "rvDetail", value = "RV单数据", required = true)
                                            @RequestBody @Validated StacFormRvDetail rvDetail) {
        return R.ok(stacService.unpaidPc(rvDetail));
    }

    @ExiLog(title = "记账清账冲销", type = InterfaceType.SAP_VOUCHER)
    @ApiOperation(value = "调用SAP接口，做记账，清账，冲销操作", notes = "调用SAP接口，做记账，清账，冲销操作", httpMethod = "POST")
    @PostMapping("/genVoucher")
    public R<StacResultDTO> genVoucher(@ApiParam(name = "stacForm", value = "表单数据", required = true)
                                       @RequestBody @Validated AcrcStacForm stacForm) {
        if (StacConstant.CLEAR_MODIFY_AMOUNT.equals(stacForm.getClearModifyAmount())) {
            //前台clearModifyAmount传输clear时，清空修正金额
            stacForm.getPayDetailList().forEach(item -> item.setShareAmount(null));
        }
        //从数据库查询凭证行项目号更新至RV单行项目中
        rvDetailService.setRvDetailBuzei(stacForm);
        String voucherType = stacForm.getVoucherType();
        if (StringUtils.isEmpty(voucherType)) {
            //标记为空时，默认为清账
            stacForm.setVoucherType(StacConstant.VOUCHER_OPERATE_C);
        }
        //记账、清账行项目检查，验证数据后，如果需要记账，设置标记为记账
        List<String> checkList = stacService.check(stacForm);
        if (CollUtil.isNotEmpty(checkList)) {
            //验话不通过，返回报错消息
            return R.fail(MessageUtil.getMessageParam(StacConstant.VALIDATION_FAILED, checkList));
        }
        StacResultDTO checStacAmountMsg = stacService.checkStacAmountByPc(stacForm);
        if (StacConstant.CHECK_STAC_AMOUNT_CODE_S != checStacAmountMsg.getErrorCode()) {
            return R.ok(checStacAmountMsg);
        }
        //接收到的RV单、应收明细数据，设置toEcc相关字段，并更新数据库
        boolean eccInfoFlag = stacService.setToEccInfo(false, false, stacForm);
        if (!eccInfoFlag) {
            return R.fail(MessageUtil.getMessage(StacConstant.VALIDATION_FAILED, MessageUtil.getMessage(StacConstant.UPDATE_FAILED)));
        }
        //调用SAP记账、清账、冲销接口
        StacResultDTO stacResult = stacService.accountVoucher(stacForm);
        if (StacConstant.CHECK_STAC_AMOUNT_CODE_S == stacResult.getErrorCode()) {
            rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                    .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DOING)
                    .eq(StacFormRvDetail::getBusinessId, stacForm.getRvDetailList().getFirst().getBusinessId()));
            return R.ok(stacResult);
        } else {
            return R.fail(stacResult);
        }
    }

    @ExiLog(title = "接收记账清账冲销凭证", type = InterfaceType.SAP_VOUCHER)
    @ApiOperation(value = "接收记账清账冲销凭证信息", notes = "接收记账清账冲销凭证信息", httpMethod = "POST")
    @PostMapping("/receiveVoucher")
    public R<EsbReturnMsg> receiveVoucher(
            @ApiParam(name = "list", value = "接收记账清账冲销凭证信息", required = true)
            @RequestBody @Validated ValidateList<StacResult> list) {
        return R.ok(stacService.receiveVoucher(list));
    }

    @Log(title = "手工更新记账、清账凭证", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "手工更新记账、清账凭证", notes = "手工更新记账、清账凭证", httpMethod = "POST")
    @PostMapping("/manualVoucher")
    public R<Boolean> manualVoucher(
            @ApiParam(name = "list", value = "手工更新记账、清账凭证", required = true)
            @RequestBody @Validated ValidateList<StacFormPayVoucherDTO> list) {
        boolean b = stacService.manualVoucher(list);
        if (!b) {
            return R.fail(MessageUtil.getMessageParam(StacConstant.SAVE_FAILED, ""));
        }
        return R.ok(true, MessageUtil.getMessage(StacConstant.SAVE_SUCCESS));
    }

    @ApiOperation(value = "查询需要合并的款项数据", notes = "通过销售组织，客户，信贷范围获取RV单信息", httpMethod = "POST")
    @PostMapping("/rvMergeData")
    public R<List<StacFormRvDetail>> rvMergeData(
            @ApiParam(name = "filter", value = "查询需要合并的款项数据的条件", required = true)
            @RequestBody @Validated StacRvMergeFilter filter) {
//        List<StacFormRvDetail> rvDetailList = rvDetailService.queryRvMergeData(filter, rvDetailService.queryMergeBankrefid(filter));
        List<StacFormRvDetail> rvDetailList = stacService.queryFundsMergeData(filter);
        return R.ok(rvDetailList);
    }

    @Log(title = "款项合并", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "用于款项合并", notes = "用于款项合并", httpMethod = "POST")
    @PostMapping("/rvMerge")
    public R<String> rvMerge(
            @ApiParam(name = "rvInfoDTO", value = "用于款项合并", required = true)
            @RequestBody @Validated MergeRvInfoDTO rvInfoDTO) {
        //1、通过ID查询需要款项合并的RV单信息
        //2、通过业务单号将需要合并的RV单添加到本地，并将RV单的业务单号更新至款项合并原业务单据号
        try {
            String checkStr = stacService.fundsMerge(rvInfoDTO);
            if (StringUtils.isEmpty(checkStr)) {
                return R.ok(rvInfoDTO.getBusinessId(), MessageUtil.getMessage(StacConstant.RV_MERGE_SUCCESS));
            } else {
                return R.fail(MessageUtil.getMessageParam(StacConstant.RV_MERGE_FAILED, checkStr));
            }
        } catch (Exception e) {
            log.error("款项合并异常：" + e.getMessage());
            return R.fail(MessageUtil.getMessageParam(StacConstant.RV_MERGE_FAILED, e.getMessage()));
        }
    }

    @Log(title = "更新RV单附件信息", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "用于更新RV单的附件信息", notes = "用于更新RV单的附件信息", httpMethod = "GET")
    @GetMapping("/attachInfo")
    public R<String> attachInfo(
            @ApiParam(name = "业务单号", value = "更新附件数据的业务单号", required = true)
            @RequestParam(name = "businessId") String businessId,
            @ApiParam(name = "业务单号", value = "附件数量", required = true)
            @RequestParam(name = "attachmentNum") int attachmentNum) {
        stacService.updateAttachInfo(businessId, attachmentNum);
        return R.ok(MessageUtil.getMessage(StacConstant.UPDATE_SUCCESS));
    }

    @Log(title = "更新RV单备注信息", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "用于更新RV单的备注信息", notes = "用于更新RV单的备注信息", httpMethod = "POST")
    @PostMapping("/rvDetailRemarks")
    public R<String> rvDetailRemarks(@ApiParam(name = "list", value = "用于更新RV单的备注信息", required = true)
                                     @RequestBody ValidateList<StacRvDetailDTO> list) {
        boolean updateFlag = stacService.updateRvDetailRemarks(list);
        if (!updateFlag) {
            return R.fail(MessageUtil.getMessage(StacConstant.UPDATE_FAILED));
        }
        return R.ok(MessageUtil.getMessage(StacConstant.UPDATE_SUCCESS));
    }

    @ApiOperation(value = "按业务单号查询赊销客户应收清账单据清账失败信息", notes = "按业务单号查询赊销客户应收清账单据清账失败信息", httpMethod = "GET")
    @GetMapping("/stacReslut/{businessId}")
    public R<StacAccountReslutDTO> stacReslut(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                              @PathVariable(value = "businessId") String businessId) {
        return R.ok(stacService.queryStacReslut(businessId));
    }

    /**
     * @MethodName: receiveAcrcCustData
     * @Description: 接收客户回款信息
     * @Author: guof
     * @Date: 2024年1月31日19:41:32
     * @param: payDataForm
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    @ExiLog(title = "接收客户回款信息", type = InterfaceType.MARKET_DATA)
    @ApiOperation(value = "接收客户回款信息", notes = "接收客户回款发票、回款账扣数据信息", httpMethod = "POST")
    @PostMapping("/payData")
    public EsbReturnMsg payData(@RequestHeader Map<String, String> headers,
                                @RequestBody StacPayDataForm payDataForm) {
        EsbReturnMsg esbReturnMsg = new EsbReturnMsg();
        boolean sendToFssc2 = false;
        try {
            payDataForm.setTransId(headers.get(MuleHeaderContants.TRANS_ID));
            payDataForm.setSourceSysId(headers.get(MuleHeaderContants.SOURCE_SYS_ID));
            esbReturnMsg = payDataService.receivePayCustData(payDataForm);
            //数据接收成功后，需要同步数据至2.0
            payDataService.sendCustDataToFssc2(payDataForm);
            sendToFssc2 = true;
        } catch (Exception e) {
            ResponseResult response = esbReturnMsg.getRspRslt();
            response = ObjectUtil.isEmpty(response) ? new ResponseResult() : response;
            String resMsg = response.getResponseDesc();
            response.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
            response.setResponseDesc(resMsg + e.getMessage());
            esbReturnMsg.setRspRslt(response);
            log.error(e.getMessage());
            if (!sendToFssc2) {
                //如果报错时还没有推送2.0，需要同步数据至2.0
                payDataService.sendCustDataToFssc2(payDataForm);
            }
        }
        return esbReturnMsg;
    }

    @ApiOperation(value = "获取销售组织", notes = "按当前用户获取本公司及兼岗的销售组织", httpMethod = "GET")
    @GetMapping("/initVkorg")
    public R<List<VkorgDTO>> initVkorg() {
        return R.ok(stacService.initVkorgInfo());
    }

    @ApiOperation(value = "按销售组织加载客户客户的集团系统", notes = "按销售组织加载客户客户的集团系统", httpMethod = "GET")
    @GetMapping("/initKunnr/{vkorg}")
    public R<List<CustomerDTO>> initKunnr(@ApiParam(name = "vkorg", value = "销售组织", required = true)
                                          @NotBlank(message = "{salesOrg}{canNotEmpty}")
                                          @PathVariable(value = "vkorg") String vkorg) {
        return R.ok(stacService.initKunnr(vkorg));
    }

    @ApiOperation(value = "按当前用户加载业务类型", notes = "按当前用户加载业务类型", httpMethod = "GET")
    @GetMapping("/initBusinessTypt")
    public R<List<MasterData>> initBusinessTypt() {
        return R.ok(stacService.initBusinessTypt());
    }

    @Log(title = "清账审批校验", businessType = BusinessType.OTHER)
    @ApiOperation(value = "按业务单号检查RV单数据是否符合审批规范", notes = "所有的RV单已清账或已维护备注，可审批完成", httpMethod = "GET")
    @GetMapping("/approveCheck/{businessId}")
    public R<AcrcStacForm> approveCheck(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                        @PathVariable(value = "businessId") String businessId) {
        String checkMsg = stacService.approveCheck(businessId);
        if (StringUtils.isNotEmpty(checkMsg)) {
            return R.fail(checkMsg);
        }
        return R.ok();
    }

    @ApiOperation(value = "单据审批完成将关闭的RV单回传SAP", notes = "单据审批完成将关闭的RV单回传SAP", httpMethod = "GET")
    @GetMapping("/closeRvCallback/{businessId}")
    public R<StacRvEmStatus> rvStatusCallback(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                              @PathVariable(value = "businessId") String businessId) {
        return R.ok(stacService.rvStatusCallback(businessId));
    }

    @ApiOperation(value = "导出收款信息", notes = "导出收款信息", httpMethod = "POST")
    @PostMapping("/exportRv")
    public void exportRv(HttpServletResponse response,
                         @ApiParam(name = "filter", value = "导出收款信息查询条件", required = true)
                         @RequestBody ExportFilterDto filter) {
        ExcelUtil<StacFormRvDetail> util = new ExcelUtil<>(StacFormRvDetail.class);
        if (ObjectUtil.isEmpty(filter.getIdList()) && StringUtils.isEmpty(filter.getBusinessId()) &&
                (StringUtils.isEmpty(filter.getVkorg()) || StringUtils.isEmpty(filter.getKunnr()))) {
            log.error("导出数据，业务单号与销售组织，客户，不能同时为空");
            return;
        }
        if (ObjectUtil.isNotEmpty(filter.getIdList())) {
            //优先按id查询
            util.exportExcel(response, rvDetailService.listByIds(filter.getIdList()), "收款信息");
        } else if (StringUtils.isNotEmpty(filter.getBusinessId())) {
            //id为空时，按业务单号查询
            util.exportExcel(response, rvDetailService.queryStacRvDataById(filter.getBusinessId()), "收款信杯");
        } else {
            //业务单号与id都为空时，按销售组织，客户，查询未清项接口
            StacResultMsg returnMsg = stacService.unpaidRv(filter.getVkorg(), filter.getKunnr(), true, false);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                List<StacFormRvDetail> list = returnMsg.getRvDetailList();
                util.exportExcel(response, list, "收款信息");
            } else {
                List<StacFormRvDetail> list = new ArrayList<>();
                StacFormRvDetail rvDetail = new StacFormRvDetail();
                rvDetail.setVkorg("未查询到数据");
                util.exportExcel(response, list, "收款信息");
            }
        }
    }

    @ApiOperation(value = "导出应收明细数据", notes = "导出应收明细数据", httpMethod = "POST")
    @PostMapping("/exportPay")
    public void exportPay(HttpServletResponse response,
                          @ApiParam(name = "filter", value = "导出应收明细数据查询条件", required = true)
                          @RequestBody ExportFilterDto filter) {
        ExcelUtil<StacFormPayDetail> util = new ExcelUtil<>(StacFormPayDetail.class);
        if (ObjectUtil.isEmpty(filter.getIdList()) && StringUtils.isEmpty(filter.getBusinessId()) &&
                (StringUtils.isEmpty(filter.getVkorg()) || StringUtils.isEmpty(filter.getKunnr()))) {
            List<StacFormPayDetail> payList = new ArrayList<>();
            StacFormPayDetail payDetail = new StacFormPayDetail();
            payDetail.setVkorg("导出数据，业务单号与销售组织，客户，不能同时为空");
            payList.add(payDetail);
            util.exportExcel(response, payList, StacConstant.PAY_DETAIL_SHEET_NAME);
        }
        if (ObjectUtil.isNotEmpty(filter.getIdList())) {
            //优先按id查询
            util.exportExcel(response, payDetailService.listByIds(filter.getIdList()), StacConstant.PAY_DETAIL_SHEET_NAME);
        } else if (StringUtils.isNotEmpty(filter.getBusinessId())) {
            List<StacFormPayDetail> payDetails = payDetailService.queryStacPayDataById(filter.getBusinessId());
            String toeccType = filter.getToeccType();
            if (StringUtils.isNotEmpty(toeccType)) {
                payDetails = payDetails.stream().filter(item -> StacConstant.COMM_RESULT_S.equals(item.getToeccType())).toList();
            }
            //id为空时，按业务单号查询
            util.exportExcel(response, payDetails, StacConstant.PAY_DETAIL_SHEET_NAME);
        } else {
            //业务单号与id都为空时，按销售组织，客户，查询未清项接口
            StacResultMsg msg = stacService.unpaid(filter.getVkorg(), filter.getKunnr(), filter.getKkber(), StacConstant.EMPTY_STR);
            if (StacConstant.COMM_RESULT_S.equals(msg.getEmType())) {
                List<StacFormPayDetail> payList = msg.getPayDetailList();
                util.exportExcel(response, payList, StacConstant.PAY_DETAIL_SHEET_NAME);
            } else {
                List<StacFormPayDetail> payList = new ArrayList<>();
                StacFormPayDetail payDetail = new StacFormPayDetail();
                payDetail.setVkorg(msg.getEmMsg());
                payList.add(payDetail);
                util.exportExcel(response, payList, StacConstant.PAY_DETAIL_SHEET_NAME);
            }
        }
    }


    /**
     * @MethodName: saveRvPayRelation
     * @Description: 保存RV单及付款明细关联关系
     * @Author: yangmingrui
     * @Date: 2024/6/25 15:11
     * @param: stacForm
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @Log(title = "保存RV单及付款明细关联关系", businessType = BusinessType.INSERT)
    @ApiOperation(value = "保存RV单及付款明细关联关系", notes = "保存数据", httpMethod = "POST")
    @PostMapping("/RvPayRelation")
    public R<String> saveRvPayRelation(@ApiParam(name = "stacForm", value = "保存数据", required = true)
                                       @RequestBody AcrcStacForm stacForm) {
        try {
            StacResultMsg returnMsg = stacService.saveRvPayRelation(stacForm);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                return R.ok(returnMsg.getEmMsg());
            } else {
                return R.fail(returnMsg.getEmMsg());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return R.fail(MessageUtil.getMessage(StacConstant.SAVE_FAILED, e.getMessage()));
        }
    }

    @Log(title = "清账操作", businessType = BusinessType.INSERT)
    @ApiOperation(value = "清账操作", notes = "调用接口进行清账", httpMethod = "POST")
    @PostMapping("/clearAccount/{businessId}")
    public R<String> clearAccount(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                  @PathVariable(value = "businessId") String businessId) {
        try {
            StacResultMsg returnMsg = stacService.clearAccount(businessId);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                return R.ok(returnMsg.getEmMsg());
            } else {
                return R.fail(returnMsg.getEmMsg());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return R.fail(MessageUtil.getMessage(StacConstant.CLEAR_ACCOUNT_FAILED, e.getMessage()));
        }
    }

    @Log(title = "自动关联RV", businessType = BusinessType.INSERT)
    @ApiOperation(value = "自动关联RV及付款明细", notes = "自动关联RV及付款明细", httpMethod = "POST")
    @PostMapping("/autoClear/{businessId}")
    public R<String> autoClearAccount(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                      @PathVariable(value = "businessId") String businessId) {
        try {
            StacRvEmStatus returnMsg = stacService.autoClearAccount(businessId);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmResult())) {
                return R.ok(null, returnMsg.getEmResultMsg());
            } else {
                return R.fail(null, returnMsg.getEmResultMsg());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return R.fail(null, MessageUtil.getMessage(StacConstant.CLEAR_ACCOUNT_FAILED, e.getMessage()));
        }
    }

    @Log(title = "清账流程删除分组", businessType = BusinessType.DELETE)
    @ApiOperation(value = "按业务单号删除清账分组", notes = "按业务单号删除清账分组", httpMethod = "DELETE")
    @DeleteMapping("/delStacGroup/{businessId}/{ids}")
    public R<Boolean> delStacGroup(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                   @PathVariable(value = "businessId") String businessId,
                                   @ApiParam(name = "id", value = "子流程单号", required = true)
                                   @PathVariable String[] ids) {
        try {
            stacService.deleteStacGroup(businessId, Arrays.asList(ids));
            return R.ok(true, MessageUtil.getMessage(StacConstant.DELETE_SUCCESS));
        } catch (SQLException e) {
            return R.fail(MessageUtil.getMessage(StacConstant.DELETE_FAILED, e.getMessage()));
        }
    }

    @PostMapping("/settlementVat")
    public R getSoItemCond() {
        Date startDate = DateUtil.offset(DateUtil.date(), DateField.MONTH, -10);
        stacService.updateTwsHkInvoiceInfo(startDate);
        return R.ok();

    }

    @Log(title = "校验部分清账", businessType = BusinessType.OTHER)
    @ApiOperation(value = "校验是否部分清账", httpMethod = "POST")
    @PostMapping("/checkPartStac")
    public R<Boolean> checkIsPartStac(@ApiParam(name = "stacForm", value = "表单数据", required = true)
                                      @RequestBody AcrcStacFormNotDetailSaveDTO stacForm) {
        if (CollUtil.isNotEmpty(stacForm.getStacFormList()) && stacService.isPartStac(stacForm.getStacFormList().getFirst())) {
            return R.ok(true);
        }
        return R.ok(false);
    }

    @Log(title = "RV单归档", businessType = BusinessType.INSERT)
    @ApiOperation(value = "RV单归档", notes = "RV单接收信息归档", httpMethod = "POST")
    @PostMapping("/receiveRvBack/{businessId}/{bankrefid}")
    public R receiveRvBack(@ApiParam(name = "businessId", value = "业务单号", required = true)
                           @PathVariable(value = "businessId") String businessId,
                           @ApiParam(name = "bankrefid", value = "银行流水号", required = true)
                           @PathVariable(value = "bankrefid") String bankrefid) {
        try {
            stacFormReceiveRvService.receiveRvBack(bankrefid, businessId);
            return R.ok(MessageUtil.getMessage(StacConstant.SAVE_SUCCESS));
        } catch (Exception e) {
            log.error(e.getMessage());
            return R.fail(MessageUtil.getMessage(StacConstant.SAVE_FAILED, e.getMessage()));
        }
    }

    @PostMapping("/autoMatchRvForJob/{businessId}")
    public R autoMatchRvForJob(@ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable(value = "businessId") String businessId) {
        stacService.autoMatchRvForJob(businessId);
        return R.ok();
    }

    @PostMapping("/autoMatchRv4Job")
    public R autoMatchRv4Job() {
        stacService.autoMatchRvForJob(null);
        return R.ok();
    }

    @ApiOperation(value = "结束清账等待节点", notes = "结束清账等待节点", httpMethod = "POST")
    @PostMapping("/endStacWaitNode/{businessId}/{isFocPool}")
    public R endStacWaitNode(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @PathVariable(value = "businessId") String businessId,
                             @ApiParam(name = "isFocPool", value = "是否回到等待节点", required = true)
                             @PathVariable(value = "isFocPool") String isFocPool) {
        try {
            stacService.endStacWaitNode(businessId, isFocPool);
            return R.ok(MessageUtil.getMessage(StacConstant.SAVE_SUCCESS));
        } catch (Exception e) {
            log.error(e.getMessage());
            return R.fail(MessageUtil.getMessage(StacConstant.SAVE_FAILED, e.getMessage()));
        }
    }

    @Log(title = "按id删除RV数据", businessType = BusinessType.DELETE)
    @ApiOperation(value = "按id删除RV数据", notes = "按id删除RV数据", httpMethod = "DELETE")
    @DeleteMapping("/rvInfo/{ids}")
    public R<Boolean> deleteRvInfo(@ApiParam(value = "ID数组") @PathVariable Long[] ids) {
        return R.ok(rvDetailService.removeBatchByIds(Arrays.asList(ids)));
    }


    @ApiOperation(value = "获取业务类型", notes = "根据RV单信息获取业务类型", httpMethod = "POST")
    @PostMapping("/businessType")
    public R<String> getBusinessType(@ApiParam(name = "rvDetails", value = "RV单信息", required = true)
                                     @RequestBody List<StacFormRvDetail> rvDetails) {
        return R.ok(stacService.getBusinessType(rvDetails));
    }
}
