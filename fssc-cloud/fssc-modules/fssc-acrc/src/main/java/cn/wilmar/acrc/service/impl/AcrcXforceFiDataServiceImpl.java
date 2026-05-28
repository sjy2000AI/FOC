package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.domain.AcrcFormExpense;
import cn.wilmar.acrc.domain.AcrcFormGoodsReceipt;
import cn.wilmar.acrc.domain.AcrcFormGoodsReceiptItem;
import cn.wilmar.acrc.domain.AcrcFormPayment;
import cn.wilmar.acrc.domain.AcrcFormPaymentExpenseItem;
import cn.wilmar.acrc.domain.AcrcFormPaymentItem;
import cn.wilmar.acrc.domain.AcrcFormReturnOrder;
import cn.wilmar.acrc.domain.AcrcFormReturnOrderItem;
import cn.wilmar.acrc.domain.AcrcFormSettlement;
import cn.wilmar.acrc.domain.AcrcFormSettlementBilling;
import cn.wilmar.acrc.domain.AcrcFormSettlementExpense;
import cn.wilmar.acrc.domain.AcrcFormSettlementInvoice;
import cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturn;
import cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturnItem;
import cn.wilmar.acrc.domain.EsbReturnMsg;
import cn.wilmar.acrc.domain.vo.XforceExpenseVO;
import cn.wilmar.acrc.domain.vo.XforceFinancialDataVO;
import cn.wilmar.acrc.domain.vo.XforceGoodsReceiptItemVO;
import cn.wilmar.acrc.domain.vo.XforceGoodsReceiptVO;
import cn.wilmar.acrc.domain.vo.XforcePaymentExpenseItemVO;
import cn.wilmar.acrc.domain.vo.XforcePaymentItemVO;
import cn.wilmar.acrc.domain.vo.XforcePaymentVO;
import cn.wilmar.acrc.domain.vo.XforceReportBackRequest;
import cn.wilmar.acrc.domain.vo.XforceReturnOrderItemVO;
import cn.wilmar.acrc.domain.vo.XforceReturnOrderVO;
import cn.wilmar.acrc.domain.vo.XforceSettlementBillingVO;
import cn.wilmar.acrc.domain.vo.XforceSettlementDetailVO;
import cn.wilmar.acrc.domain.vo.XforceSettlementExpenseVO;
import cn.wilmar.acrc.domain.vo.XforceSettlementInvoiceVO;
import cn.wilmar.acrc.domain.vo.XforceSettlementReceiptReturnVO;
import cn.wilmar.acrc.domain.vo.XforceSettlementVO;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.service.IAcrcFormExpenseService;
import cn.wilmar.acrc.service.IAcrcFormGoodsReceiptItemService;
import cn.wilmar.acrc.service.IAcrcFormGoodsReceiptService;
import cn.wilmar.acrc.service.IAcrcFormPaymentExpenseItemService;
import cn.wilmar.acrc.service.IAcrcFormPaymentItemService;
import cn.wilmar.acrc.service.IAcrcFormPaymentService;
import cn.wilmar.acrc.service.IAcrcFormReturnOrderItemService;
import cn.wilmar.acrc.service.IAcrcFormReturnOrderService;
import cn.wilmar.acrc.service.IAcrcFormSettlementBillingService;
import cn.wilmar.acrc.service.IAcrcFormSettlementExpenseService;
import cn.wilmar.acrc.service.IAcrcFormSettlementInvoiceService;
import cn.wilmar.acrc.service.IAcrcFormSettlementReceiptReturnItemService;
import cn.wilmar.acrc.service.IAcrcFormSettlementReceiptReturnService;
import cn.wilmar.acrc.service.IAcrcFormSettlementService;
import cn.wilmar.acrc.service.IAcrcXforceFiDataService;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcXforceFiDataServiceImpl
 * @Description: 对账平台客户数据服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 16:13
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 16:13
 * @Comments: 云砺财务数据相关服务具体实现
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcXforceFiDataServiceImpl implements IAcrcXforceFiDataService {

    private final IAcrcFormGoodsReceiptService goodsReceiptService;
    private final IAcrcFormGoodsReceiptItemService goodsReceiptItemService;
    private final IAcrcFormReturnOrderService returnOrderService;
    private final IAcrcFormReturnOrderItemService returnOrderItemService;
    private final IAcrcFormExpenseService expenseService;
    private final IAcrcFormPaymentService paymentService;
    private final IAcrcFormPaymentItemService paymentItemService;
    private final IAcrcFormPaymentExpenseItemService paymentExpenseItemService;
    private final IAcrcFormSettlementService settlementService;
    private final IAcrcFormSettlementExpenseService settlementExpenseService;
    private final IAcrcFormSettlementBillingService settlementBillingService;
    private final IAcrcFormSettlementInvoiceService settlementInvoiceService;
    private final IAcrcFormSettlementReceiptReturnService settlementReceiptReturnService;
    private final IAcrcFormSettlementReceiptReturnItemService settlementReceiptReturnItemService;
    private final HttpMuleService httpMuleService;
    private final RedisService redisService;

    @Autowired
    public AcrcXforceFiDataServiceImpl(
            IAcrcFormGoodsReceiptService goodsReceiptService,
            IAcrcFormGoodsReceiptItemService goodsReceiptItemService,
            IAcrcFormReturnOrderService returnOrderService,
            IAcrcFormReturnOrderItemService returnOrderItemService,
            IAcrcFormExpenseService expenseService,
            IAcrcFormPaymentService paymentService,
            IAcrcFormPaymentItemService paymentItemService,
            IAcrcFormPaymentExpenseItemService paymentExpenseItemService,
            IAcrcFormSettlementService settlementService,
            IAcrcFormSettlementExpenseService settlementExpenseService,
            IAcrcFormSettlementBillingService settlementBillingService,
            IAcrcFormSettlementInvoiceService settlementInvoiceService,
            IAcrcFormSettlementReceiptReturnService settlementReceiptReturnService,
            IAcrcFormSettlementReceiptReturnItemService settlementReceiptReturnItemService,
            HttpMuleService httpMuleService,
            RedisService redisService
            ){
        this.goodsReceiptService = goodsReceiptService;
        this.goodsReceiptItemService = goodsReceiptItemService;
        this.returnOrderService = returnOrderService;
        this.returnOrderItemService = returnOrderItemService;
        this.expenseService = expenseService;
        this.paymentService = paymentService;
        this.paymentItemService = paymentItemService;
        this.paymentExpenseItemService = paymentExpenseItemService;
        this.settlementService = settlementService;
        this.settlementExpenseService = settlementExpenseService;
        this.settlementBillingService = settlementBillingService;
        this.settlementInvoiceService = settlementInvoiceService;
        this.settlementReceiptReturnService = settlementReceiptReturnService;
        this.settlementReceiptReturnItemService = settlementReceiptReturnItemService;
        this.httpMuleService = httpMuleService;
        this.redisService = redisService;
    }

    @Override
    public List<String> checkXforceFiData(String transId, String sourceSysId, XforceFinancialDataVO xforceFinancialDataVO) throws Exception {
        List<String> errorList = new ArrayList<>();
        if(StringUtils.isEmpty(transId)){
            errorList.add("transId不能为空！");
        }
        if(StringUtils.isEmpty(sourceSysId)){
            errorList.add("源系统标识不能为空！");
        }
        if(ObjectUtils.isEmpty(xforceFinancialDataVO)){
            errorList.add("数据不能为空！");
        }
        return errorList;
    }

    @Override
    public boolean receiveXforceFiData(XforceFinancialDataVO xforceFinancialDataVO, List<XforceReportBackRequest> reportBackList) {
        boolean rs = true;
        reportBackList = new ArrayList<>();
        try {
//            log.info("开始处理接收云砺财务数据");
            //收货单数据处理
            handleXforceGoodsReceiptData(xforceFinancialDataVO, reportBackList);
            //退货单数据处理
            handleXforceReturnOrderData(xforceFinancialDataVO, reportBackList);
            //费用单数据处理
            handleXforceExpenseData(xforceFinancialDataVO, reportBackList);
            //结算单数据处理
            handleXforceSettlementData(xforceFinancialDataVO, reportBackList);
            //付款单数据处理
            handleXforcePaymentData(xforceFinancialDataVO, reportBackList);

            //调用回告接口，通知云砺财务数据处理结果
            if (CollUtil.isNotEmpty(reportBackList)) {
                String transId = xforceFinancialDataVO.getTransId();
                SpringUtil.getBean(AcrcXforceFiDataServiceImpl.class).callXforceFiReportBackWs(transId, reportBackList);
            }else{
                rs = false;
            }
        } catch (Exception e) {
            rs = false;
            log.error("接收云砺财务数据异常,异常原因{}", e.toString());
        }
        return rs;
    }

    @Override
    public boolean callXforceFiReportBackWs(String transId, List<XforceReportBackRequest> reportBackList) {
        boolean rs = false;
        //调用回告接口，通知云砺财务数据处理结果
        if (CollUtil.isNotEmpty(reportBackList)) {
//            log.info("回告数据：{}", JSONUtil.toJsonStr(reportBackList));
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(
                    CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_XFORCE_FI_RESPONSE);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, "E2E");
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.XFORCE_FI_RESPONSE.getServiceName());
            headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());

            //调用接口
            String jsonStr = JSONUtil.toJsonStr(reportBackList);
            String rsMsg = httpMuleService.doPost(
                    uri, jsonStr, headers, MuleServiceNameAcrcEnum.XFORCE_FI_RESPONSE.getServiceDescription(), InterfaceType.MARKET_DATA);

            if (StringUtils.isNotEmpty(rsMsg)) {
                log.info("回告数据返回：{}", rsMsg);
                EsbReturnMsg returnMsg = JSONUtil.toBean(
                        rsMsg, JSONConfig.create().setIgnoreCase(true), EsbReturnMsg.class);
                rs = ObjectUtil.isNotEmpty(returnMsg)
                        && AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS.equals(returnMsg.getResult().getResponseCode());
            }
        }else{
            log.error("云砺财务数据回告接口请求参数为空，transId {}", transId);
        }
        return rs;
    }

    /**
     * @MethodName: handleXforceGoodsReceiptData
     * @Description: 处理接收的收货单数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 9:47
     * @param: xforceFinancialDataVO 云砺财务基础数据
     * @param: reportBackList 回告信息列表
     */
    private void handleXforceGoodsReceiptData(XforceFinancialDataVO xforceFinancialDataVO,
                                              List<XforceReportBackRequest> reportBackList) {
        //收货单数据处理
        try {
            List<XforceGoodsReceiptVO> headVoList = xforceFinancialDataVO.getGoodsReceiptData();
            if(CollUtil.isNotEmpty(headVoList)){
                String pBusinessId = "";
//                log.info("开始处理收货单数据{}", headVoList);
                List<AcrcFormGoodsReceipt> headList = new ArrayList<>();
                List<AcrcFormGoodsReceiptItem> itemList = new ArrayList<>();
                //抬头数据
                for(XforceGoodsReceiptVO headVo : headVoList){
                    pBusinessId = headVo.getPBusinessId();
                    AcrcFormGoodsReceipt head = new AcrcFormGoodsReceipt();
                    BeanUtil.copyProperties(headVo, head, true);
                    headList.add(head);
                    //行项目数据
                    List<XforceGoodsReceiptItemVO> itemVoList = headVo.getItemList();
                    if(CollUtil.isNotEmpty(itemVoList)){
                        for (XforceGoodsReceiptItemVO itemVo : itemVoList){
                            AcrcFormGoodsReceiptItem item = new AcrcFormGoodsReceiptItem();
                            BeanUtil.copyProperties(itemVo, item, true);
                            //设置抬头表主键
                            item.setPBusinessId(headVo.getPBusinessId());
                            item.setYlId(itemVo.getYlId());
                            item.setId(null);
                            itemList.add(item);
                        }
                    }
                }

                //保存数据
                if(CollUtil.isNotEmpty(headList)){
                    goodsReceiptService.remove(
                            new LambdaQueryWrapper<AcrcFormGoodsReceipt>().eq(AcrcFormGoodsReceipt::getPBusinessId, pBusinessId));
                    goodsReceiptService.coverData(headList);
                }
                if(CollUtil.isNotEmpty(itemList)){
                    goodsReceiptItemService.remove(
                            new LambdaQueryWrapper<AcrcFormGoodsReceiptItem>().eq(AcrcFormGoodsReceiptItem::getPBusinessId, pBusinessId));
                    goodsReceiptItemService.coverData(itemList);
                }
                //生成回告信息
                BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_GR, reportBackList,
                        xforceFinancialDataVO, true, null);
            }
        } catch (Exception e){
            String errorMsg = MessageFormat.format("{0},异常原因：{1}", "收货单数据处理异常", e.toString());
            //生成回告信息
            BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_GR, reportBackList,
                    xforceFinancialDataVO, false, errorMsg);
            log.error(errorMsg);
            throw e;
        }
    }

    /**
     * @MethodName: handleXforceReturnOrderData
     * @Description: 处理接收的退货单数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 9:48
     * @param: xforceFinancialDataVO 云砺财务基础数据
     * @param: reportBackList 回告信息列表
     */
    private void handleXforceReturnOrderData(XforceFinancialDataVO xforceFinancialDataVO,
                                             List<XforceReportBackRequest> reportBackList) {
        //退货单数据处理
        try {
            List<XforceReturnOrderVO> headVoList = xforceFinancialDataVO.getReturnOrderData();
            if(CollUtil.isNotEmpty(headVoList)){
                String pBusinessId = "";
//                log.info("开始处理退货单数据{}", headVoList);
                //抬头数据
                List<AcrcFormReturnOrder> headList = new ArrayList<>();
                List<AcrcFormReturnOrderItem> itemList = new ArrayList<>();
                for(XforceReturnOrderVO headVo : headVoList){
                    pBusinessId = headVo.getPBusinessId();
                    AcrcFormReturnOrder head = new AcrcFormReturnOrder();
                    BeanUtil.copyProperties(headVo, head, true);
                    headList.add(head);
                    //行项目数据
                    List<XforceReturnOrderItemVO> itemVoList = headVo.getItemList();
                    if(CollUtil.isNotEmpty(itemVoList)){
                        for (XforceReturnOrderItemVO itemVo : itemVoList){
                            AcrcFormReturnOrderItem item = new AcrcFormReturnOrderItem();
                            BeanUtil.copyProperties(itemVo, item, true);
                            //设置抬头表主键
                            item.setPBusinessId(headVo.getPBusinessId());
                            itemList.add(item);
                        }
                    }
                }

                //保存数据
                if(CollUtil.isNotEmpty(headList)){
                    returnOrderService.remove(
                            new LambdaQueryWrapper<AcrcFormReturnOrder>().eq(AcrcFormReturnOrder::getPBusinessId, pBusinessId));
                    returnOrderService.coverData(headList);
                }
                if(CollUtil.isNotEmpty(itemList)){
                    returnOrderItemService.remove(
                            new LambdaQueryWrapper<AcrcFormReturnOrderItem>().eq(AcrcFormReturnOrderItem::getPBusinessId, pBusinessId));
                    returnOrderItemService.coverData(itemList);
                }
                //生成回告信息
                BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_RO, reportBackList,
                        xforceFinancialDataVO, true, null);
            }
        } catch (Exception e){
            String errorMsg = MessageFormat.format("{0},异常原因：{1}", "退货单数据处理异常", e.toString());
            //生成回告信息
            BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_RO, reportBackList,
                    xforceFinancialDataVO, false, errorMsg);
            log.error(errorMsg);
            throw e;
        }
    }

    /**
     * @MethodName: handleXforceExpenseData
     * @Description: 处理接收的费用单数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 9:48
     * @param: xforceFinancialDataVO 云砺财务基础数据
     * @param: reportBackList 回告信息列表
     */
    private void handleXforceExpenseData(XforceFinancialDataVO xforceFinancialDataVO,
                                         List<XforceReportBackRequest> reportBackList) {
        //费用单数据处理
        try {
            List<XforceExpenseVO> headVoList = xforceFinancialDataVO.getExpenseData();
            if(CollUtil.isNotEmpty(headVoList)){
                String pBusinessLineId = "";
//                log.info("开始处理费用单数据{}", headVoList);
                //抬头数据
                List<AcrcFormExpense> headList = new ArrayList<>();
                for(XforceExpenseVO expenseVo : headVoList){
                    pBusinessLineId = expenseVo.getPBusinessLineId();
                    AcrcFormExpense expense = new AcrcFormExpense();
                    BeanUtil.copyProperties(expenseVo, expense, true);
                    headList.add(expense);
                }

                //保存数据
                if(CollUtil.isNotEmpty(headList)){
                    expenseService.remove(
                            new LambdaQueryWrapper<AcrcFormExpense>().eq(AcrcFormExpense::getPBusinessLineId, pBusinessLineId));
                    expenseService.coverData(headList);
                }
                //生成回告信息
                BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_EP, reportBackList,
                        xforceFinancialDataVO, true, null);
            }
        } catch (Exception e){
            String errorMsg = MessageFormat.format("{0},异常原因：{1}", "费用单数据处理异常", e.toString());
            //生成回告信息
            BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_EP, reportBackList,
                    xforceFinancialDataVO, false, errorMsg);
            log.error(errorMsg);
            throw e;
        }
    }

    /**
     * @MethodName: handleXforceSettlementData
     * @Description: 处理接收的结算单数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 9:48
     * @param: xforceFinancialDataVO 云砺财务基础数据
     * @param: reportBackList 回告信息列表
     */
    private void handleXforceSettlementData(XforceFinancialDataVO xforceFinancialDataVO,
                                            List<XforceReportBackRequest> reportBackList) {
        //结算单数据处理
        try {
            List<XforceSettlementVO> headVoList = xforceFinancialDataVO.getSettlementData();
            if(CollUtil.isNotEmpty(headVoList)){
                String pBusinessId = "";
//                log.info("开始处理结算单数据{}", headVoList);
                List<AcrcFormSettlement> headList = new ArrayList<>();
                List<AcrcFormSettlementExpense> expenseList = new ArrayList<>();
                List<AcrcFormSettlementBilling> billingList = new ArrayList<>();
                List<AcrcFormSettlementInvoice> invoiceList = new ArrayList<>();
                List<AcrcFormSettlementReceiptReturn> receiptReturnList = new ArrayList<>();
                List<AcrcFormSettlementReceiptReturnItem> receiptReturnItemList = new ArrayList<>();
                //抬头信息
                for(XforceSettlementVO headVo : headVoList){
                    pBusinessId = headVo.getPBusinessId();
                    AcrcFormSettlement head = new AcrcFormSettlement();
                    BeanUtil.copyProperties(headVo, head, true);
                    headList.add(head);
                    //费用行项目数据
                    List<XforceSettlementExpenseVO> expenseVoList = headVo.getExpenseList();
                    if(CollUtil.isNotEmpty(expenseVoList)){
                        for (XforceSettlementExpenseVO expenseVo : expenseVoList){
                            AcrcFormSettlementExpense expense = new AcrcFormSettlementExpense();
                            BeanUtil.copyProperties(expenseVo, expense, true);
                            //设置抬头表主键
                            expense.setPBusinessId(headVo.getPBusinessId());
                            expenseList.add(expense);
                        }
                    }
                    //开票行项目数据
                    List<XforceSettlementBillingVO> billingVoList = headVo.getBillingList();
                    if(CollUtil.isNotEmpty(billingVoList)){
                        for (XforceSettlementBillingVO billingVo : billingVoList){
                            AcrcFormSettlementBilling billing = new AcrcFormSettlementBilling();
                            BeanUtil.copyProperties(billingVo, billing, true);
                            //设置抬头表主键
                            billing.setPBusinessId(headVo.getPBusinessId());
                            billingList.add(billing);
                       }
                    }
                    //发票清单行项目数据
                    List<XforceSettlementInvoiceVO> invoiceVoList = headVo.getInvoiceList();
                    if(CollUtil.isNotEmpty(invoiceVoList)){
                        for (XforceSettlementInvoiceVO invoiceVo : invoiceVoList){
                            AcrcFormSettlementInvoice invoice = new AcrcFormSettlementInvoice();
                            BeanUtil.copyProperties(invoiceVo, invoice, true);
                            //设置抬头表主键
                            invoice.setPBusinessId(headVo.getPBusinessId());
                            invoiceList.add(invoice);
                        }
                    }
                    //收退货数据
                    List<XforceSettlementReceiptReturnVO> receiptReturnVoList = headVo.getRrList();
                    if(CollUtil.isNotEmpty(receiptReturnVoList)){
                        for (XforceSettlementReceiptReturnVO receiptReturnVo : receiptReturnVoList){
                            AcrcFormSettlementReceiptReturn receiptReturn = new AcrcFormSettlementReceiptReturn();
                            BeanUtil.copyProperties(receiptReturnVo, receiptReturn, true);
                            receiptReturn.setPBusinessId(headVo.getPBusinessId());
                            //设置抬头表主键
                            receiptReturnList.add(receiptReturn);
                            //收退货明细数据
                            List<XforceSettlementDetailVO> rrDetailVoList = receiptReturnVo.getDetailList();
                            if(CollUtil.isNotEmpty(rrDetailVoList)){
                                for (XforceSettlementDetailVO receiptReturnItemVo : rrDetailVoList){
                                    AcrcFormSettlementReceiptReturnItem receiptReturnItem = new AcrcFormSettlementReceiptReturnItem();
                                    BeanUtil.copyProperties(receiptReturnItemVo, receiptReturnItem, true);
                                    //设置抬头表主键
                                    receiptReturnItem.setPBusinessId(headVo.getPBusinessId());
                                    receiptReturnItem.setRrBusinessLineId(receiptReturnVo.getPBusinessLineId());
                                    receiptReturnItemList.add(receiptReturnItem);
                                }
                            }
                        }
                    }
                }

                //保存数据
                if(CollUtil.isNotEmpty(headList)){
                    settlementService.remove(
                            new LambdaQueryWrapper<AcrcFormSettlement>()
                                    .eq(AcrcFormSettlement::getPBusinessId, pBusinessId));
                    settlementService.coverData(headList);
                }
                if(CollUtil.isNotEmpty(expenseList)){
                    settlementExpenseService.remove(
                            new LambdaQueryWrapper<AcrcFormSettlementExpense>()
                                    .eq(AcrcFormSettlementExpense::getPBusinessId, pBusinessId));
                    settlementExpenseService.coverData(expenseList);
                }
                if(CollUtil.isNotEmpty(billingList)){
                    settlementBillingService.remove(
                            new LambdaQueryWrapper<AcrcFormSettlementBilling>()
                                    .eq(AcrcFormSettlementBilling::getPBusinessId, pBusinessId));
                    settlementBillingService.coverData(billingList);
                }
                if(CollUtil.isNotEmpty(invoiceList)){
                    settlementInvoiceService.remove(
                            new LambdaQueryWrapper<AcrcFormSettlementInvoice>()
                                    .eq(AcrcFormSettlementInvoice::getPBusinessId, pBusinessId));
                    settlementInvoiceService.coverData(invoiceList);
                }
                if(CollUtil.isNotEmpty(receiptReturnList)){
                    settlementReceiptReturnService.remove(
                            new LambdaQueryWrapper<AcrcFormSettlementReceiptReturn>()
                                    .eq(AcrcFormSettlementReceiptReturn::getPBusinessId, pBusinessId));
                    settlementReceiptReturnService.coverData(receiptReturnList);
                }
                if(CollUtil.isNotEmpty(receiptReturnItemList)){
                    settlementReceiptReturnItemService.remove(
                            new LambdaQueryWrapper<AcrcFormSettlementReceiptReturnItem>()
                                    .eq(AcrcFormSettlementReceiptReturnItem::getPBusinessId, pBusinessId));
                    settlementReceiptReturnItemService.coverData(receiptReturnItemList);
                }
                //生成回告信息
                BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_ST, reportBackList,
                        xforceFinancialDataVO, true, null);
            }
        } catch (Exception e){
            String errorMsg = MessageFormat.format("{0},异常原因：{1}", "结算单数据处理异常", e.toString());
            //生成回告信息
            BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_ST, reportBackList,
                    xforceFinancialDataVO, false, errorMsg);
            log.error(errorMsg);
            throw e;
        }
    }

    /**
     * @MethodName: handleXforcePaymentData
     * @Description: 处理接收的付款单数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 9:48
     * @param: xforceFinancialDataVO 云砺财务基础数据
     * @param: reportBackList 回告信息列表
     */
    private void handleXforcePaymentData(XforceFinancialDataVO xforceFinancialDataVO,
                                         List<XforceReportBackRequest> reportBackList) {
        //付款单数据处理
        try {
            List<XforcePaymentVO> headVoList = xforceFinancialDataVO.getPaymentData();
            if(CollUtil.isNotEmpty(headVoList)){
                String pBusinessId = "";
//                log.info("开始处理付款单数据{}", headVoList);
                List<AcrcFormPayment> headList = new ArrayList<>();
                List< AcrcFormPaymentItem> itemList = new ArrayList<>();
                List<AcrcFormPaymentExpenseItem> epItemList = new ArrayList<>();
                //抬头数据
                for(XforcePaymentVO headVo : headVoList){
                    pBusinessId = headVo.getPBusinessId();
                    AcrcFormPayment head = new AcrcFormPayment();
                    BeanUtil.copyProperties(headVo, head, true);
                    headList.add(head);
                    //行项目数据
                    List<XforcePaymentItemVO> itemVoList = headVo.getItemList();
                    if(CollUtil.isNotEmpty(itemVoList)){
                        for (XforcePaymentItemVO itemVo : itemVoList){
                            AcrcFormPaymentItem item = new AcrcFormPaymentItem();
                            BeanUtil.copyProperties(itemVo, item, true);
                            //设置抬头表主键
                            item.setPBusinessId(headVo.getPBusinessId());
                            itemList.add(item);
                        }
                    }
                    //费用行项目数据
                    List<XforcePaymentExpenseItemVO> epItemVoList = headVo.getExpenseItemList();
                    if(CollUtil.isNotEmpty(epItemVoList)){
                        for (XforcePaymentExpenseItemVO epItemVo : epItemVoList){
                            AcrcFormPaymentExpenseItem epItem = new AcrcFormPaymentExpenseItem();
                            BeanUtil.copyProperties(epItemVo, epItem, true);
                            //设置抬头表主键
                            epItem.setPBusinessId(headVo.getPBusinessId());
                            epItemList.add(epItem);
                        }
                    }
                }

                //保存数据
                if(CollUtil.isNotEmpty(headList)){
                    paymentService.remove(
                            new LambdaQueryWrapper<AcrcFormPayment>().eq(AcrcFormPayment::getPBusinessId, pBusinessId));
                    paymentService.coverData(headList);
                }
                if(CollUtil.isNotEmpty(itemList)){
                    paymentItemService.remove(
                            new LambdaQueryWrapper<AcrcFormPaymentItem>().eq(AcrcFormPaymentItem::getPBusinessId, pBusinessId));
                    paymentItemService.coverData(itemList);
                }
                if(CollUtil.isNotEmpty(epItemList)){
                    paymentExpenseItemService.remove(
                            new LambdaQueryWrapper<AcrcFormPaymentExpenseItem>().eq(AcrcFormPaymentExpenseItem::getPBusinessId, pBusinessId)) ;
                    paymentExpenseItemService.coverData(epItemList);
                }
                //生成回告信息
                BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_PO, reportBackList,
                        xforceFinancialDataVO, true, null);
            }
        } catch (Exception e){
            String errorMsg = MessageFormat.format("{0},异常原因：{1}", "付款单数据处理异常", e.toString());
            //生成回告信息
            BatchFormUtils.fillXforceReportBackList(AcrcConstant.XFORCE_FI_DOC_TYPE_PO, reportBackList,
                    xforceFinancialDataVO, false, errorMsg);
            log.error(errorMsg);
            throw e;
        }
    }

}
