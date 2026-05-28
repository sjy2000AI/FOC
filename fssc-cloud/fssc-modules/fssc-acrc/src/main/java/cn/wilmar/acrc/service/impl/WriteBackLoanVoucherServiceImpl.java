package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.DiffFormSpreadBatch;
import cn.wilmar.acrc.domain.DiffFormSpreadProc;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceHead;
import cn.wilmar.acrc.domain.vo.BatchMatchParamVO;
import cn.wilmar.acrc.domain.vo.MaterialGrossProfitOccupationVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.DiffFormLoanMapper;
import cn.wilmar.acrc.rabbitmq.AcrcBatchProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.SpreadUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcBatchConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteMdmSapInvoiceService;
import com.ruoyi.system.api.RemoteMdmSapSoService;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.api.domain.vo.AcrcLoanInvoiceDataDto;
import com.ruoyi.system.api.domain.vo.AcrcLoanSoDataDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 回写借贷项数据实现类
 * @Author: xinpu
 * @Date: 2024-04-26 14:18
 * @Version: v1.0
 **/
@Service
@Slf4j
public class WriteBackLoanVoucherServiceImpl implements IWriteBackLoanVoucherService {
    private final ICommCcpHeadService commCcpHeadService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IDiffFormLoanService loanService;
    private final DiffFormLoanMapper loanMapper;
    private final IDiffFormSpreadProcService spreadProcService;
    private final IAcrcFormBatchHeadService batchHeadService;
    private final IAcrcFormSapDataService sapFormSapDataService;
    private final IAcrcFormMarketDataService marketDataService;
    private final RemoteMdmSapInvoiceService mdmSapInvoiceService;
    private final RemoteMdmSapSoService mdmSapSoService;
    private final IDiffFormSpreadBatchService spreadBatchService;
    private final IProcessService processService;
    private final IAcrcSapWsService acrcSapWsService;
    private final IAcrcFormOperationLogService operationLogService;
    private final AcrcBatchProducer acrcBatchProducer;
    private final IFssc2Service fssc2Service;
    private final IAcrcMarketGrossProfitService acrcMarketGrossProfitService;
    private final IStacFormCreditInvoiceHeadService ciHeadService;

    @Autowired
    public WriteBackLoanVoucherServiceImpl(ICommCcpHeadService commCcpHeadService,
                                           IDiffFormBatchHeadService diffFormBatchHeadService,
                                           IDiffFormLoanService loanService,
                                           DiffFormLoanMapper loanMapper,
                                           IDiffFormSpreadProcService spreadProcService,
                                           IAcrcFormBatchHeadService batchHeadService,
                                           IAcrcFormSapDataService sapFormSapDataService,
                                           IAcrcFormMarketDataService marketDataService,
                                           RemoteMdmSapInvoiceService mdmSapInvoiceService,
                                           RemoteMdmSapSoService mdmSapSoService,
                                           IDiffFormSpreadBatchService spreadBatchService,
                                           IProcessService processService,
                                           IAcrcSapWsService acrcSapWsService,
                                           IAcrcFormOperationLogService operationLogService,
                                           AcrcBatchProducer acrcBatchProducer,
                                           IFssc2Service fssc2Service,
                                           IAcrcMarketGrossProfitService acrcMarketGrossProfitService,
                                           IStacFormCreditInvoiceHeadService ciHeadService) {
        this.commCcpHeadService = commCcpHeadService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.loanService = loanService;
        this.loanMapper = loanMapper;
        this.spreadProcService = spreadProcService;
        this.batchHeadService = batchHeadService;
        this.sapFormSapDataService = sapFormSapDataService;
        this.marketDataService = marketDataService;
        this.mdmSapInvoiceService = mdmSapInvoiceService;
        this.mdmSapSoService = mdmSapSoService;
        this.spreadBatchService = spreadBatchService;
        this.processService = processService;
        this.acrcSapWsService = acrcSapWsService;
        this.operationLogService = operationLogService;
        this.acrcBatchProducer = acrcBatchProducer;
        this.fssc2Service = fssc2Service;
        this.acrcMarketGrossProfitService = acrcMarketGrossProfitService;
        this.ciHeadService = ciHeadService;
    }

    private static AcrcFormSapData convertBillLoanItemToSapData(String batchNo, DiffFormLoan loanData, String text, CommCcpHead head) {
        AcrcFormSapData sapData = new AcrcFormSapData();
        // 对账批次号
        sapData.setBatchNo(batchNo);
        // 分组号
        sapData.setGroupNo(loanData.getGroupNo());
        // 数据来源
        sapData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        // 匹配方式
        sapData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
        // 虚拟匹配号 = 分组号
        sapData.setVirtualNo("" + loanData.getGroupNo());
        // 系统发票-vf01发票
        sapData.setSysInvoice(loanData.getVf01Invoice());
        // 系统发票行项目号-借贷项凭证行项目号
        sapData.setInvoiceItem(loanData.getYhsoItmNumber());
        // 开票状态
        sapData.setInvoiceState(SpreadConstant.INVOICE_STATE_OK);
        // 提单-参考提单号-参考的订单号，票折借贷项没有参考提单
        sapData.setBolNo(null);
        // 销售订单 = 借贷项凭证号
        sapData.setSalesOrder(loanData.getYhsoVbeln());
        // 客户代码（售达方）
        sapData.setSaleTo(loanData.getCust());
        // 客户名称
        sapData.setSaleToTxt(loanData.getCustTxt());
        // 送达方，送达方名称：在调用方法里通过送达方MAP取值
        sapData.setSendTo(loanData.getSendTo());
        // 销售数量：常量0
        sapData.setSalesAmt(BigDecimal.ZERO);
        //含税单价-折前含税金额
        sapData.setUnitPrice(loanData.getPriceBefDisc());
        // 对账四金额：以折后含税金额转其他三个金额
        // 折后金额（含税）
        sapData.setPriceAftDisc(loanData.getPriceAftDisc());
        // 差异数量：0
        sapData.setDiffAmt(BigDecimal.ZERO);
        sapData.setDiffMinAmt(BigDecimal.ZERO);
        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
        sapData.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
        // 差异承担方
        sapData.setBearer(DiscountConstant.AR05_DIFF_BEARER_OUR.toString());
        // SAP销售订单抬头文本
        sapData.setHeadTxt(text);
        // 事业部编码
        sapData.setBu(loanData.getBu());
        // 事业部名称
        sapData.setBuTxt(head.getBuTxt());
        sapData.setSalesOrgTxt(head.getSalesOrgTxt());
        return sapData;
    }

    /**
     * @param sapData        回写数据
     * @param sendToMap      送达方数据Map
     * @param loanInvoiceMap 系统发票数据Map
     * @param loanSoMap      借贷项订单数据Map
     * @param kkberMap       kkber数据Map
     * @Description 补充完善回写sap借贷项数据
     * @Author xinpu
     * @Date 2024-11-19 12:27
     */
    private static void complementSapData(AcrcFormSapData sapData,
                                          Map<String, String> sendToMap,
                                          Map<String, AcrcLoanInvoiceDataDto> loanInvoiceMap,
                                          Map<String, AcrcLoanSoDataDto> loanSoMap,
                                          Map<String, String> kkberMap) {
        // 送达方名称
        sapData.setSendToTxt(sendToMap.get(sapData.getSendTo()));
        // 设置我方数据系统发票和销售订单相关字段
        String invoiceItem = sapData.getInvoiceItem();
        AcrcLoanInvoiceDataDto acrcLoanInvoiceDataDto = loanInvoiceMap.get(sapData.getSysInvoice());
        AcrcLoanSoDataDto acrcLoanSoDataDto = loanSoMap.get(sapData.getSalesOrder());
        // 系统发票数据-抬头：币种，开票日期，发票类型，ZDF日期，销售组织代码，销售组织名称，物料，物料名称
        MdmSapInvoiceHead invoiceHead = acrcLoanInvoiceDataDto.getInvoiceHead();
        sapData.setCrcy(invoiceHead.getWaerk());
        sapData.setCrcyTxt(invoiceHead.getWaerk());
        sapData.setInvoiceDate(invoiceHead.getFkdat());
        sapData.setInvoiceType(invoiceHead.getFkart());
        sapData.setZdfDate(invoiceHead.getFkdat());
        sapData.setSalesOrg(invoiceHead.getVkorg());

        // 系统发票主数据行项目：物料，物料名称
        MdmSapInvoiceItem invoiceItemData = acrcLoanInvoiceDataDto.getInvoiceItems().stream()
                .filter(item -> invoiceItem.equals(item.getPosnr()))
                .findFirst()
                .orElse(new MdmSapInvoiceItem());
        sapData.setMrtl(invoiceItemData.getMatnr());
        sapData.setMrtlTxt(invoiceItemData.getArktx());
        // 销售单位
        sapData.setSalesUnit(invoiceItemData.getVrkme());
        // 销售订单数据-抬头：厂编，厂编描述，贸易类型，生产线，生产线描述，订单渠道代码，订单渠道描述
        // 装运类型，装运条件，国际贸易条款1，价格组(客户)，订单类型
        MdmSapSoHead soHead = acrcLoanSoDataDto.getSoHead();
        sapData.setCscode(soHead.getCscode());
        sapData.setCstext(soHead.getCstext());
        sapData.setMydd(soHead.getMydd());
        sapData.setProdLine(soHead.getSpart());
        sapData.setProdLineTxt(soHead.getSpartTxt());
        sapData.setOrderChannel(soHead.getVtweg());
        sapData.setOrderChannelTxt(soHead.getVtwegTxt());
        sapData.setShipType(soHead.getVsart());
        sapData.setShipCond(soHead.getVsbed());
        sapData.setIncoterms1(soHead.getInco1());
        sapData.setPriceGrp(soHead.getKonda());
        sapData.setOrderType(soHead.getAuart());
        // 信贷控制范围，信贷控制范围名称，客户采购订单号，分销渠道，分销渠道名称，系统标识/来源
        sapData.setCreditArea(soHead.getKkber());
        // 信贷控制范围名称
        sapData.setCreditAreaTxt(kkberMap.get(sapData.getCreditArea()));
        sapData.setPoNo(soHead.getBstkd());
        sapData.setSaleChannel(soHead.getVtweg());
        sapData.setSaleChannelTxt(soHead.getVtwegTxt());
        sapData.setZzsys(soHead.getZzsys());
        // 销售订单数据-行项目：工厂，商品编码，物料中类,物料中类代码
        MdmSapSoItem soItem = acrcLoanSoDataDto.getSoItemLst().stream()
                .filter(item -> invoiceItem.equals(item.getPosnr()))
                .findFirst()
                .orElse(new MdmSapSoItem());
        sapData.setPlant(soItem.getWerks());
        sapData.setGoods(soItem.getEmpst());
        sapData.setMrtlClass(soItem.getXilei());
        sapData.setMrtlClassCode(soItem.getXilei());

        // getKposn-销售订单行项目号
        List<MdmSapSoItemCond> itemCondList = acrcLoanSoDataDto.getSoItemCondLst().stream()
                .filter(item -> invoiceItem.equals(item.getKposn()))
                .toList();
        //价格取ZSGSD013~KBETR 条件是KSCHL="PRYX"
        BigDecimal zpryx = itemCondList.stream()
                .filter(bean -> AcrcConstant.ZPRYX_FILTER.equals(bean.getKschl()))
                .findFirst().map(MdmSapSoItemCond::getKbetr).orElse(BigDecimal.ZERO);
        sapData.setZpryx(zpryx);
        //税率根据订单取每行的 ZSGSD013-KSCHL='MWSI' 取 KBETR/10
        BigDecimal tmp = itemCondList.stream()
                .filter(bean -> AcrcConstant.TAX_FILTER.equals(bean.getKschl())
                ).findFirst().map(MdmSapSoItemCond::getKbetr).orElse(BigDecimal.ZERO);
        BigDecimal tax = NumberUtil.div(tmp, new BigDecimal(10), 4, RoundingMode.HALF_UP);
        sapData.setTax(tax);
        // 折扣率
        BigDecimal tmpAmt = itemCondList.stream()
                .filter(obj -> (org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_Y602)
                        || org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_K602)
                        || org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_Y603)
                        || org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_K603)))
                .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sapDeductPoint = NumberUtil.div(tmpAmt, new BigDecimal(10), 4, RoundingMode.HALF_UP);
        sapData.setSapDeductPoint(NumberUtil.nullToZero(sapDeductPoint).abs());
        //折扣金额*数量：订单行项目条件类型是 K605 和 Y605 的金额（kbetr*销售数量）合计的绝对值
        BigDecimal tmpAmt2 = itemCondList.stream().filter(
                        obj -> (org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                                || org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saleAmt = NumberUtil.nullToZero(sapData.getSalesAmt());
        BigDecimal discountAmt = NumberUtil.round(NumberUtil.mul(NumberUtil.nullToZero(tmpAmt2), saleAmt), 4);
        sapData.setDiscountAmount(discountAmt.abs());
        // 折扣金额：订单行项目条件类型是 K605 和 Y605 的金额（kbetr）合计的
        BigDecimal kbetr = itemCondList.stream().filter(
                        obj -> (org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                                || org.apache.commons.lang3.StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
        sapData.setKbetr(kbetr);

        // 计算折前含税，折前未税，折后未税
        // 折前金额（含税）-折后含税转折前含税
        sapData.setPriceBefDisc(SpreadUtil.convertBefAmount(sapData));
        // 折前金额（未税）
        sapData.setPriceBefDiscExtax(convertTaxAmount(sapData.getPriceBefDisc(), sapData.getTax()));
        // 折后金额（未税）
        sapData.setPriceAftDiscExtax(convertTaxAmount(sapData.getPriceAftDisc(), sapData.getTax()));
    }

    /**
     * @param batchNo  对账批次号
     * @param loanData 借贷项数据
     * @param procData 差异数据
     * @param text     抬头文本
     * @param head     表头数据
     * @return cn.wilmar.acrc.api.domain.AcrcFormSapData
     * @Description 转换价差数据为对账平台数据
     * @Author xinpu
     * @Date 2024-04-28 1:22
     */
    private static AcrcFormSapData convertToSapData(String batchNo, DiffFormLoan loanData, DiffFormSpreadProc procData, String text, CommCcpHead head) {
        AcrcFormSapData sapData = new AcrcFormSapData();
        // 对账批次号
        sapData.setBatchNo(batchNo);
        // 分组号
        sapData.setGroupNo(procData.getGroupNo());
        // 数据来源
        sapData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        // 匹配方式
        sapData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
        // 虚拟匹配号 = 分组号
        sapData.setVirtualNo("" + procData.getGroupNo());
        // 系统发票-vf01发票
        sapData.setSysInvoice(loanData.getVf01Invoice());
        // 系统发票行项目号-借贷项凭证行项目号
        sapData.setInvoiceItem(loanData.getYhsoItmNumber());
        // 开票状态
        sapData.setInvoiceState(SpreadConstant.INVOICE_STATE_OK);
        // 提单-参考提单号-参考的订单号
        sapData.setBolNo(procData.getBolNo());
        // 销售订单 = 借贷项凭证号
        sapData.setSalesOrder(loanData.getYhsoVbeln());
        // 客户代码（售达方）
        sapData.setSaleTo(loanData.getCust());
        // 客户名称
        sapData.setSaleToTxt(loanData.getCustTxt());
        // 送达方，送达方名称：在调用方法里通过送达方MAP取值
        sapData.setSendTo(loanData.getSendTo());
        // 销售数量：常量0
        sapData.setSalesAmt(BigDecimal.ZERO);
        // 销售单位
        sapData.setSalesUnit(procData.getSalesUnit());
        //含税单价-折前含税金额
        sapData.setUnitPrice(loanData.getPriceBefDisc());
        // 对账四金额：以折后含税金额转其他三个金额
        // 折后金额（含税）
        sapData.setPriceAftDisc(loanData.getPriceAftDisc());
        // 差异数量：0
        sapData.setDiffAmt(BigDecimal.ZERO);
        sapData.setDiffMinAmt(BigDecimal.ZERO);
        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
        sapData.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
        // 差异承担方
        sapData.setBearer(procData.getBearer());
        // SAP销售订单抬头文本
        sapData.setHeadTxt(text);
        // 事业部编码
        sapData.setBu(loanData.getBu());
        // 事业部名称
        sapData.setBuTxt(head.getBuTxt());
        sapData.setSalesOrgTxt(head.getSalesOrgTxt());
        return sapData;
    }

    // 转未税金额
    private static BigDecimal convertTaxAmount(BigDecimal amount, BigDecimal tax) {
        // 税率：除以100
        tax = SpreadUtil.convertTaxAndDiscount(NumberUtil.nullToZero(tax).abs());
        // *（1+税率）
        return NumberUtil.nullToZero(amount)
                .divide(BigDecimal.ONE.add(tax), BatchConstant.AMOUNT_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public R<Boolean> writeBackLoanData(List<SapIdocStatusData> data) {
        if (CollUtil.isNotEmpty(data)) {
            IWriteBackLoanVoucherService currentProxy = (IWriteBackLoanVoucherService) AopContext.currentProxy();
            String businessId = currentProxy.handleWriteBackLoanData(data);
            if (StringUtils.isNotEmpty(businessId)) {
                // 判断借贷项是否都收到了反馈，注意：查询结果必须包含一个必有值，否则查询结果list里的实例为null
                List<DiffFormLoan> yhsoMsgList = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                        .select(DiffFormLoan::getBusinessId, DiffFormLoan::getVf01Invoice, DiffFormLoan::getVf01InvoiceMsg)
                        .eq(DiffFormLoan::getBusinessId, businessId));
                // 判断所有借贷项的vf01是否都收到了反馈
                if (CollUtil.isNotEmpty(yhsoMsgList)
                        && yhsoMsgList.stream().anyMatch(loan -> StringUtils.isNotEmpty(loan.getVf01InvoiceMsg()))) {
                    boolean isVf01Error = yhsoMsgList.stream().anyMatch(loan -> StringUtils.isEmpty(loan.getVf01Invoice()));
                    // 结束等待节点，进入共享处理节点
                    completeWaitTask(businessId,
                            isVf01Error ? AcrcConstant.OA_TRANSFER_NO : AcrcConstant.OA_TRANSFER_YES,
                            isVf01Error ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG);
                }
            }
            return R.ok(true);
        }
        return R.ok(false, MessageUtil.getMessage(MessageConstant.CAN_NOT_EMPTY));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleWriteBackLoanData(List<SapIdocStatusData> data) {
        boolean isSuccess = true;
        String businessId = null;
        // 根据intId更新借贷项创建结果和创建消息
        // 返回接口的intId=业务单号-ItemNum，需要转换
        List<DiffFormLoan> handleData = new ArrayList<>();
        // 返回借贷项订单凭证空时，说明创建订单失败
        List<Integer> errorItemIdList = new ArrayList<>();
        for (SapIdocStatusData idocItem : data) {
            DiffFormLoan loanItem = new DiffFormLoan();
            String intId = idocItem.getIntId();
            if (StringUtils.isNotEmpty(intId) && intId.contains(SapSoInvoiceConstant.LOANORDER_INTID_SPLIT)) {
                String[] intIdArr = intId.split(SapSoInvoiceConstant.LOANORDER_INTID_SPLIT);
                loanItem.setBusinessId(intIdArr[0]);
                loanItem.setItemNum(Integer.valueOf(intIdArr[1]));
                loanItem.setYhsoVbeln(idocItem.getDocNumber());
                loanItem.setYhsoMessage(idocItem.getMessage());
                handleData.add(loanItem);
                if (StringUtils.isEmpty(idocItem.getDocNumber())) {
                    // 凭证号为空时，赋值：vf01发票消息：借贷项订单生成失败
                    errorItemIdList.add(loanItem.getItemNum());
                }
            }
        }
        if (CollUtil.isNotEmpty(handleData)) {
            businessId = handleData.getFirst().getBusinessId();
            loanMapper.updateSoData(handleData);

            if (CollUtil.isNotEmpty(errorItemIdList)) {
                isSuccess = false;
                String msgTxt = "借贷项订单生成失败";
                loanService.update(new LambdaUpdateWrapper<DiffFormLoan>()
                        .set(DiffFormLoan::getVf01InvoiceMsg, msgTxt)
                        .eq(DiffFormLoan::getBusinessId, businessId)
                        .in(DiffFormLoan::getItemNum, errorItemIdList));
            }
            if (isSuccess && StringUtils.isNotEmpty(businessId)) {
                // 推送vf01发票
                loanService.createYhInvoice(businessId);
                //更新对账批次物料毛利占用信息 2025-9-5 14:39:22-ymr
                acrcMarketGrossProfitService.saveGrossProfitsLog(businessId);
            }
        }
        return businessId;
    }

    @Override
    public R writeBackInvoiceData(List<SapIdocStatusData> data) {
        if (CollUtil.isNotEmpty(data)) {
            IWriteBackLoanVoucherService currentProxy = (IWriteBackLoanVoucherService) AopContext.currentProxy();
            String businessId = currentProxy.handleWriteBackInvoiceData(data);
            if (StringUtils.isNotEmpty(businessId)) {
                // 查询没有vf01系统发票
                handleIsToWriteBackBatch(businessId, currentProxy);
            }
            return R.ok();
        }
        return R.ok(MessageUtil.getMessage(MessageConstant.CAN_NOT_EMPTY));
    }

    /**
     * @param businessId   业务单号
     * @param currentProxy 服务
     * @Description 判断是否符合回写批次条件
     * @Author xinpu
     * @Date 2024-11-06 9:54
     */
    private void handleIsToWriteBackBatch(String businessId, IWriteBackLoanVoucherService currentProxy) {
        // 判断借贷项是否都收到了反馈，注意：查询结果必须包含一个必有值，否则查询结果list里的实例为null
        List<DiffFormLoan> vf01InvoiceList = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .select(DiffFormLoan::getBusinessId, DiffFormLoan::getVf01Invoice, DiffFormLoan::getVf01InvoiceMsg)
                .eq(DiffFormLoan::getBusinessId, businessId));
        boolean allVf01InvoiceMsgNotEmpty = vf01InvoiceList.stream().allMatch(loan -> StringUtils.isNotEmpty(loan.getVf01InvoiceMsg()));
        if (CollUtil.isNotEmpty(vf01InvoiceList) && allVf01InvoiceMsgNotEmpty) {
            boolean isVf01Error = vf01InvoiceList.stream().anyMatch(loan -> StringUtils.isEmpty(loan.getVf01Invoice()));
            // 借贷项数据vf01发票是否有空
            if (!isVf01Error) {
                /* vf01发票都有值时，标记表头准备回写对账批次，
                  此处不需要结束流程，借贷项、系统发票创建成功，借贷项信息还没有真正回写批次，需要在job中处理，job回写成功再结束节点
                  updateBackBatchFlag中，设置回写对账批次标识：1-准备回写没有问题
                 */
                currentProxy.updateBackBatchFlag(businessId);
            } else {
                // 只要有一行系统发票为空，就结束等待节点，进入共享处理节点
                completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
            }
//            // 结束等待节点，进入共享处理节点
//            completeWaitTask(businessId,
//                    isVf01Error ? AcrcConstant.OA_TRANSFER_NO : AcrcConstant.OA_TRANSFER_YES,
//                    isVf01Error ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleWriteBackInvoiceData(List<SapIdocStatusData> data) {
        if (CollUtil.isNotEmpty(data)) {
            // 根据intId-业务单号和znoteExt1-凭证号更新系统发票信息
            loanMapper.updateInvoiceData(data);
            return data.getFirst().getIntId();
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBackBatchFlag(String businessId) {
        // 同步到流程公共表单
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (org.apache.commons.lang3.StringUtils.equalsAny(head.getProcType(),
                AcrcProcTypeEnum.AR04.getProcType(),
                AcrcProcTypeEnum.AR05.getProcType(),
                AcrcProcTypeEnum.AR06.getProcType())) {
            // 价差，票折和实销实补
            // 更改业务表头：回写对账批次标识：0-不回写,1-准备回写，2-已回写；借贷项是否创建完成：0-false,1-true
            diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                    .set(DiffFormBatchHead::getBackBatchFlag, SpreadConstant.BACK_BATCH_FLAG_PREPARE)
                    .set(DiffFormBatchHead::getLoanStatus, AcrcConstant.OA_TRANSFER_YES)
                    .eq(DiffFormBatchHead::getBusinessId, businessId));

            processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        }
        if (org.apache.commons.lang3.StringUtils.equals(head.getProcType(), AcrcProcTypeEnum.AR12.getProcType())) {
            // 红字发票特殊流程
            ciHeadService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceHead.class)
                    .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceHead::getCompleteLoanFlag, AcrcConstant.OA_TRANSFER_YES));
            // #7685提交流程事务管理逻辑优化 xinpu 20250113
            // processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
            // 结束等待节点
            completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_YES, CommonConstants.NO_FLAG);
        }
    }

    /**
     * @param businessId 业务单号
     * @param loanStatus 借贷项是否创建完成：0-false,1-true
     * @Description 审批等待节点
     * @Author xinpu
     * @Date 2024-07-08 11:13
     */
    private void completeWaitTask(String businessId, int loanStatus, String isFocPool) {
        // 调用流程引擎结束等待节点
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (head != null) {
            // #7685提交流程事务管理逻辑优化 xinpu 20250113
            //更新oa字段标记
            // processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(head.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(isFocPool);
            // 赋值流程相关参数参数：借贷项是否创建完成，0-false, 1-true
            taskVo.setLoanStatus(loanStatus);
            if (processService.autoCompleteWaitTask(taskVo)) {
                log.info("单据号：{}自动完成流程", businessId);
            } else {
                log.error("单据号：{}自动完成流程失败", businessId);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R handleWriteBackBatch(String businessId) {
        // 公共表头
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (head == null) {
            throw new ServiceException(MessageFormat.format("回写对账平台,未找到业务单号{0}的公共表头数据：", businessId));
        }
        // 收到系统发票后，推送对账批次
        // 根据业务单号，系统发票清单获取未回写对账平台的：差异数据
        List<DiffFormLoan> loanList = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .eq(DiffFormLoan::getBusinessId, businessId));
        // 查询没有vf01系统发票
        List<DiffFormLoan> noVf01loanList = loanList.stream()
                .filter(loan -> StringUtils.isEmpty(loan.getVf01Invoice()))
                .toList();
        if (CollUtil.isNotEmpty(noVf01loanList)) {
            return R.fail(MessageFormat.format("单据号：{0}的分组号：{1}还没收到vf01发票，不能回写对账数据",
                    businessId,
                    noVf01loanList.stream().map(DiffFormLoan::getGroupNo).distinct().toList()));
        }
        // 判断是否符合回写
        DiffFormBatchHead diffFormBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        // 业务表头数据：借贷项是否创建完成：0-false,1-true；回写对账批次标识：0-不回写,1-准备回写，2-已回写
        if (diffFormBatchHead.getBackBatchFlag() == SpreadConstant.BACK_BATCH_FLAG_NO) {
            return R.fail(MessageFormat.format("单据号：{0}还未准备回写对账数据，不能回写对账平台", businessId));
        }
        if (diffFormBatchHead.getBackBatchFlag() == SpreadConstant.BACK_BATCH_FLAG_YES) {
            return R.fail(MessageFormat.format("单据号：{0}已标记回写了对账数据，不能再次回写", businessId));
        }

        // 推送对账平台，然后调用对账匹配任务
        List<String> msgList = new ArrayList<>();
        if (AcrcProcTypeEnum.AR04.getProcType().equals(head.getProcType())) {
            // 回写价差借贷项
            if (writeBackSpreadBatch(head, msgList)) {
                return R.ok(null, "回写价差借贷项成功");
            } else {
                return R.fail(MessageFormat.format("回写价差失败，错误信息：{0}", msgList));
            }
        } else if (AcrcProcTypeEnum.AR05.getProcType().equals(head.getProcType())) {
            // 回写票折数据
            if (writeBackBillBatch(head, msgList)) {
                return R.ok(null, "回写票折借贷项到对账批次成功");
            } else {
                return R.fail(MessageFormat.format("回写票折借贷项到对账批次失败，错误信息：{0}", msgList));
            }
        }
        return R.fail("未知流程类型，不做处理！");
    }

    private boolean writeBackBillBatch(CommCcpHead head, List<String> msgList) {
        String businessId = head.getBusinessId();
        String batchNo = head.getBatchNo();
        String sapCompany = head.getBukrs();
        Integer writeOffFlag = 0;
        DiffFormBatchHead diffHead = diffFormBatchHeadService.searchBatchHead(businessId);
        if (ObjectUtil.isNotEmpty(diffHead)) {
            writeOffFlag = NumberUtil.nullToZero(diffHead.getWriteoffFlag());
        }
        // 转换：对账平台数据
        // 根据业务单号，系统发票清单获取未回写对账平台的：差异数据
        List<DiffFormLoan> loanList = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .eq(DiffFormLoan::getBusinessId, businessId));
        // 1、处理vf01转我司对账数据
        Set<Integer> groupNoSet = new HashSet<>();
        if (CollUtil.isNotEmpty(loanList)) {
            // 票折借贷项数据转对账平台数据
            writeBackBillBathSapData(msgList, loanList, head, groupNoSet);
        }
        if (CollUtil.isEmpty(groupNoSet)) {
            // 更新业务表头数据：借贷项是否创建完成：0-false,1-true；回写对账批次标识：0-不回写,1-准备回写，2-已回写
            diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                    .set(DiffFormBatchHead::getBackBatchFlag, SpreadConstant.BACK_BATCH_FLAG_NO)
                    .eq(DiffFormBatchHead::getBusinessId, businessId));
            return true;
        }

        // 更新卖场和我方的虚拟单号=分组号
        List<List<Integer>> handleGroupNos = ListUtil.partition(groupNoSet.stream().toList(), 1000);
        sapFormSapDataService.update(new UpdateWrapper<AcrcFormSapData>()
                .setSql("virtual_no=group_no")
                .setSql("mtch_key=group_no")
                .lambda()
                .set(AcrcFormSapData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .and(wrapper -> handleGroupNos
                        .forEach(list -> wrapper.or().in(AcrcFormSapData::getGroupNo, list))));
        marketDataService.update(new UpdateWrapper<AcrcFormMarketData>()
                .setSql("virtual_no=group_no")
                .setSql("mtch_key=group_no")
                .lambda()
                .set(AcrcFormMarketData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .and(wrapper -> handleGroupNos
                        .forEach(list -> wrapper.or().in(AcrcFormMarketData::getGroupNo, list))));

        // 更新业务表头数据：借贷项是否创建完成：0-false,1-true；回写对账批次标识：0-不回写,1-准备回写，2-已回写
        Integer approveFlag = 1 == writeOffFlag ? 0 : 1;
        log.info("更新票折业务表头数据：{}是否业务差异处理节点标记approveFlag={}", businessId, approveFlag);
        diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                .set(DiffFormBatchHead::isCompleteLoanFlag, true)
                .set(DiffFormBatchHead::getBackBatchFlag, SpreadConstant.BACK_BATCH_FLAG_YES)
                .set(DiffFormBatchHead::getApproveFlag, approveFlag)
                .eq(DiffFormBatchHead::getBusinessId, businessId));
        //结束当前节点结束流程
        completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_YES, CommonConstants.NO_FLAG);
        // 回写2.0毛利占用
        List<MaterialGrossProfitOccupationVO> grossProfitList = new ArrayList<>();
        // 按物料编码维度汇总金额，差异金额的相反数
        loanList.stream()
                .collect(Collectors.toMap(DiffFormLoan::getMrtl,
                        item -> NumberUtil.nullToZero(item.getDiffAmount()).negate(),
                        BigDecimal::add))
                .forEach((mrtl, amount) -> {
                    MaterialGrossProfitOccupationVO vo = new MaterialGrossProfitOccupationVO();
                    // 对账批次号
                    vo.setSumname(batchNo);
                    // 公司代码
                    vo.setNote(sapCompany);
                    // 物料编码
                    vo.setSumid(mrtl);
                    // 占用金额
                    vo.setSumAmount(amount);
                    grossProfitList.add(vo);
                });
        fssc2Service.updateMaterialGrossProfit(grossProfitList);
        // 调用对账匹配任务
        try {
            //改用Mq处理
            BatchMatchParamVO params = new BatchMatchParamVO();
            params.setBatchNo(batchNo);
            params.setFromMaster(true);
            params.setMsgList(new ArrayList<>());
            params.setFetchSapData(false);
            RabbitmqMessageEntity<BatchMatchParamVO> messageEntity = new RabbitmqMessageEntity<>();
            messageEntity.setMessageId(IdUtil.fastUUID());
            messageEntity.setTimestamp(DateUtil.now());
            messageEntity.setData(params);
            messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_BATCH_MATCH);
            acrcBatchProducer.sendMessage(messageEntity);
        } catch (Exception e) {
            log.error(MessageFormat.format("vf01都收到后，业务单号：{0}执行对账平台匹的对特定对账批次匹配数据失败！错误消息：{1}", businessId, e.getMessage()));
        }
        return true;
    }

    /**
     * @param msgList    错误消息
     * @param loanList   借贷项数据
     * @param head       表头数据
     * @param groupNoSet 分组号集合
     * @Description 回写票折贷项的sap数据
     * @Author xinpu
     * @Date 2024-11-06 9:26
     */
    private void writeBackBillBathSapData(List<String> msgList,
                                          List<DiffFormLoan> loanList,
                                          CommCcpHead head,
                                          Set<Integer> groupNoSet) {
        String businessId = head.getBusinessId();
        String batchNo = head.getBatchNo();
        // 声明借贷项行文本描述：业务单号/流程类型描述/对账批次号
        String text = String.join("/", businessId, head.getBusinessTypeTxt(), batchNo);
        // 系统发票主数据表中查下vf01发票信息和借贷项销售订单信息
        List<String> vf01InvoiceList = loanList.stream().map(DiffFormLoan::getVf01Invoice).distinct().toList();
        List<String> yhsoVbelnList = loanList.stream().map(DiffFormLoan::getYhsoVbeln).distinct().toList();
        R<List<AcrcLoanInvoiceDataDto>> acrcLoanInvoiceDataR = mdmSapInvoiceService.getAcrcLoanInvoiceData(vf01InvoiceList, SecurityConstants.INNER);
        R<List<AcrcLoanSoDataDto>> acrcLoanSoDataR = mdmSapSoService.getAcrcLoanSoData(yhsoVbelnList, SecurityConstants.INNER);
        if (acrcLoanInvoiceDataR.getCode() == Constants.FAIL || acrcLoanSoDataR.getCode() == Constants.FAIL) {
            log.error(MessageFormat.format("业务单号：{0}获取借贷项发票和销售订单信息失败", businessId));
            msgList.add(MessageFormat.format("业务单号：{0}获取借贷项发票和销售订单信息失败", businessId));
        }

        List<AcrcLoanInvoiceDataDto> acrcLoanInvoiceData = acrcLoanInvoiceDataR.getData();
        List<AcrcLoanSoDataDto> acrcLoanSoData = acrcLoanSoDataR.getData();
        if (CollUtil.isEmpty(acrcLoanInvoiceData)) {
            log.error(MessageFormat.format("业务单号：{0}获取SAP发票主数据为空", businessId));
            msgList.add(MessageFormat.format("业务单号：{0}获取SAP发票主数据为空", businessId));
        }
        if (CollUtil.isEmpty(acrcLoanSoData)) {
            log.error(MessageFormat.format("业务单号：{0}获取借贷项销售订单主数据为空", businessId));
            msgList.add(MessageFormat.format("业务单号：{0}获取借贷项销售订单主数据为空", businessId));
        }
        if (CollUtil.isNotEmpty(msgList)) {
            throw new ServiceException(MessageFormat.format("业务单号：{0}获取数据失败，具体消息：{1}", businessId, msgList));
        }
        // 判断是否所有系统发票都获取到了主数据和所有借贷项销售订单都获取到了主数据
        // 取差集
        List<String> sapInvoiceVbelnList = acrcLoanInvoiceData.stream().map(AcrcLoanInvoiceDataDto::getVbeln).distinct().toList();
        List<String> sapSoVbelnList = acrcLoanSoData.stream().map(AcrcLoanSoDataDto::getVbeln).distinct().toList();
        List<String> diffInvoiceList = vf01InvoiceList.stream().filter(item -> !sapInvoiceVbelnList.contains(item)).toList();
        List<String> diffSoList = yhsoVbelnList.stream().filter(item -> !sapSoVbelnList.contains(item)).toList();
        if (CollUtil.isNotEmpty(diffInvoiceList)) {
            log.error(MessageFormat.format("业务单号：{0}未获取到vf01发票：{1}的主数据", businessId, diffInvoiceList));
        }
        if (CollUtil.isNotEmpty(diffSoList)) {
            log.error(MessageFormat.format("业务单号：{0}未获取到销售订单：{1}的主数据", businessId, diffSoList));
        }
        if (CollUtil.isNotEmpty(msgList)) {
            throw new ServiceException(MessageFormat.format("业务单号：{0}获取数据失败，具体消息：{1}", businessId, msgList));
        }

        // 查询送达方-送达方名称
        Map<String, String> sendToMap = new HashMap<>();
        Map<String, String> kkberMap = new HashMap<>();
        sapFormSapDataService.list(
                        new QueryWrapper<AcrcFormSapData>()
                                .select("distinct send_to, send_to_txt, credit_area, credit_area_txt")
                                .lambda()
                                .eq(AcrcFormSapData::getBatchNo, batchNo))
                .forEach(item -> {
                    sendToMap.put(item.getSendTo(), item.getSendToTxt());
                    kkberMap.put(item.getCreditArea(), item.getCreditAreaTxt());
                });

        // 根据系统发票号和借贷项销售订单号分组
        Map<String, AcrcLoanInvoiceDataDto> loanInvoiceMap = acrcLoanInvoiceData.stream()
                .collect(Collectors.toMap(AcrcLoanInvoiceDataDto::getVbeln, item -> item, (k1, k2) -> k1));
        Map<String, AcrcLoanSoDataDto> loanSoMap = acrcLoanSoData.stream()
                .collect(Collectors.toMap(AcrcLoanSoDataDto::getVbeln, item -> item, (k1, k2) -> k1));
        // 根据系统发票行项目数据更新借贷项数据
        // 查询主数据时已处理是否退货，不需要再次处理：系统发票类型后两位 '31'  '22' '84' '86' '20' ，表示退货或者贷项，金额要*-1
        List<MdmSapInvoiceItem> sapInvoiceItemList = new ArrayList<>();
        acrcLoanInvoiceData.forEach(item -> sapInvoiceItemList.addAll(item.getInvoiceItems()));
        Map<String, MdmSapInvoiceItem> sapInvoiceMap = sapInvoiceItemList.stream()
                .collect(Collectors.toMap(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getInvoice(), item.getPosnr()),
                        item -> item, (key1, key2) -> key1));
        loanList.forEach(item -> {
            MdmSapInvoiceItem mdmSapInvoiceItem = sapInvoiceMap.get(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getVf01Invoice(), item.getYhsoItmNumber()));
            // 赋值SAP发票主数据中的折后含税金额
            item.setPriceAftDisc(mdmSapInvoiceItem.getKzwi1());
            // 回写借贷项数据的推送标记
            item.setWriteBackFlag(SpreadConstant.WRITE_BACK_BATCH_FLAG);
        });
        // 根据差异id查询对账平台SAP对账数据
        // 以借贷项数据id为key转map
        Map<Integer, List<DiffFormLoan>> loanMap = loanList.stream().collect(Collectors.groupingBy(DiffFormLoan::getGroupNo));
        List<AcrcFormSapData> sapDataInput = new ArrayList<>();
        // 以借贷项数据逻辑生成我司借贷项数据
        loanMap.forEach((groupNo, list) ->
                list.forEach(loanData -> {
                    AcrcFormSapData sapData = convertBillLoanItemToSapData(batchNo, loanData, text, head);
                    complementSapData(sapData, sendToMap, loanInvoiceMap, loanSoMap, kkberMap);
                    sapDataInput.add(sapData);
                    groupNoSet.add(groupNo);
                })
        );
        // 回写对账平台
        sapFormSapDataService.saveBatch(sapDataInput);
        // 记录日志
        AcrcFormOperationLog opLog = new AcrcFormOperationLog();
        opLog.setBusinessId(businessId);
        opLog.setBatchNo(batchNo);
        opLog.setProcType(SpreadConstant.PROC_TYPE);
        opLog.setProcTypeTxt(SpreadConstant.PROC_TYPE_TXT);
        opLog.setOperateType("回写借贷项SAP对账数据");
        opLog.setMsgType(AcrcConstant.MSG_TYPE_INFO);
        opLog.setMessage(MessageFormat.format("回写{0}条数据", sapDataInput.size()));
        operationLogService.saveAcctLog(opLog);
        // 更新借贷项数据
        loanService.updateBatchById(loanList);
    }

    private boolean writeBackSpreadBatch(CommCcpHead head, List<String> msgList) {
        // 等待10秒 通过job处理，不需要再等待10秒了
        /*try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceException("回写对账平台等待30秒失败，错误消息：" + e.getMessage());
        }*/
        String businessId = head.getBusinessId();
        // 查询对账批次表头
        DiffFormBatchHead diffFormBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        if (diffFormBatchHead.getAttemptNum() > 5) {
            log.info("单据:{},回写借贷项尝试次数超过5次！", businessId);
            msgList.add("回写借贷项尝试次数超过5次！");
            // 更新业务表头数据：借贷项是否创建完成：0-false,1-true；回写对账批次标识：0-不回写,1-准备回写，2-已回写，3-回写失败
            diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                    .set(DiffFormBatchHead::getBackBatchFlag, SpreadConstant.BACK_BATCH_FLAG_FAILED)
                    .set(DiffFormBatchHead::getAttemptNum, 0)
                    .eq(DiffFormBatchHead::getBusinessId, businessId));

            //结束当前节点结束流程
            completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
            return false;
        }
        // 对账批次号
        String batchNo = head.getBatchNo();
        String sapCompany = head.getBukrs();
        // 转换：对账平台数据
        // 根据业务单号，系统发票清单获取未回写对账平台的：差异数据
        List<DiffFormLoan> loanList = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .eq(DiffFormLoan::getBusinessId, businessId));
        // 1、处理vf01转我司对账数据
        // 声明借贷项行文本描述：业务单号/流程类型描述/对账批次号
        String text = String.join("/", businessId, head.getBusinessTypeTxt(), batchNo);
        Set<Integer> groupNoSet = new HashSet<>();
        if (CollUtil.isNotEmpty(loanList)) {
            // 回写借贷项的sap数据
            writeBackSpreadBathSapData(msgList, loanList, head, groupNoSet);
        }

        // 2、差异承担方=客户承担-不改结算的，生成卖场对账数据 USER STORY 137099 TASK 138450
        // 查询客户承担-不改结算的差异数据
        List<DiffFormSpreadProc> handleCustomProcData = spreadProcService.list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .select(DiffFormSpreadProc::getGroupNo)
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .eq(DiffFormSpreadProc::getBearer, SpreadConstant.BEARER_CUSTOM_NOT_MODIFY));
        if (CollUtil.isNotEmpty(handleCustomProcData)) {
            // 对账比较金额
            String balanceAmountType = diffFormBatchHead.getBalanceAmountType();
            // 获取分组清单
            List<Integer> customProcGroupNoList = handleCustomProcData.stream().map(DiffFormSpreadProc::getGroupNo).distinct().toList();
            groupNoSet.addAll(customProcGroupNoList);
            // 转换卖场虚拟数据：根据分组内第一条客户对账数据，生成回写对账数据：数量为0，客户结算金额为“金额差（对账）”*-1，其余信息同客户信息。
            List<AcrcFormMarketData> marketDataInput = new ArrayList<>();
            // 获取价差原始卖场数据
            marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                            .eq(AcrcFormMarketData::getBatchNo, batchNo)
                            .and(o -> ListUtil.partition(customProcGroupNoList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormMarketData::getGroupNo, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo))
                    .forEach((groupNo, batchList) -> {
                        AcrcFormMarketData firstMarketBaseData = batchList.getFirst();
                        // 客户结算金额为“金额差（对账）”*-1
                        BigDecimal batchAmount = firstMarketBaseData.getDiffMoney().negate();
                        AcrcFormMarketData marketData = new AcrcFormMarketData();
                        BeanUtils.copyProperties(firstMarketBaseData, marketData);
                        marketData.setId(null);
                        marketData.setAmtInbox(BigDecimal.ZERO);
                        marketData.setMinUnitNum(BigDecimal.ZERO);
                        marketData.setAcctNum(BigDecimal.ZERO);
                        marketData.setDiffMoney(firstMarketBaseData.getDiffMoney().negate());
                        marketData.setMtchReasonRemark(text);
                        // 清空4个对账金额
                        marketData.setPriceBefDiscExtax(null);
                        marketData.setPriceBefDisc(null);
                        marketData.setPriceAftDiscExtax(null);
                        marketData.setPriceAftDisc(null);
                        switch (balanceAmountType) {
                            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET:
                                //对账金额比较-折前未税金额
                                marketData.setPriceBefDiscExtax(batchAmount);
                                break;
                            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD:
                                //对账金额比较-折前含税金额
                                marketData.setPriceBefDisc(batchAmount);
                                break;
                            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET:
                                //对账金额比较-折后未税金额
                                marketData.setPriceAftDiscExtax(batchAmount);
                                break;
                            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD:
                                //对账金额比较-折后含税金额
                                marketData.setPriceAftDisc(batchAmount);
                                break;
                            default:
                                break;
                        }
                        marketDataInput.add(marketData);
                    });
            marketDataService.saveBatch(marketDataInput);
            // 记录日志
            AcrcFormOperationLog opLog = new AcrcFormOperationLog();
            opLog.setBusinessId(businessId);
            opLog.setBatchNo(batchNo);
            opLog.setProcType(SpreadConstant.PROC_TYPE);
            opLog.setProcTypeTxt(SpreadConstant.PROC_TYPE_TXT);
            opLog.setOperateType("回写借贷项卖场对账数据");
            opLog.setMsgType(AcrcConstant.MSG_TYPE_INFO);
            opLog.setMessage(MessageFormat.format("回写{0}条数据", marketDataInput.size()));
            operationLogService.saveAcctLog(opLog);
        }
        if (CollUtil.isEmpty(groupNoSet)) {
            // 更新业务表头数据：借贷项是否创建完成：0-false,1-true；回写对账批次标识：0-不回写,1-准备回写，2-已回写
            diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                    .set(DiffFormBatchHead::getBackBatchFlag, SpreadConstant.BACK_BATCH_FLAG_NO)
                    .eq(DiffFormBatchHead::getBusinessId, businessId));
            //结束等待节点
            completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.NO_FLAG);
            return true;
        }

        // 回写表头数据：existsPriceLoan-是否存在价差类借贷项:1-是;0-否
        batchHeadService.update(new LambdaUpdateWrapper<AcrcFormBatchHead>()
                .set(AcrcFormBatchHead::getExistsPriceLoan, 1)
                .eq(AcrcFormBatchHead::getBatchNo, batchNo));
        // 更新卖场和我方的虚拟单号=分组号
        List<List<Integer>> handleGroupNos = ListUtil.partition(groupNoSet.stream().toList(), 1000);
        sapFormSapDataService.update(new UpdateWrapper<AcrcFormSapData>()
                .setSql("virtual_no=group_no")
                .setSql("mtch_key=group_no")
                .lambda()
                .set(AcrcFormSapData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .and(wrapper -> handleGroupNos
                        .forEach(list -> wrapper.or().in(AcrcFormSapData::getGroupNo, list))));
        marketDataService.update(new UpdateWrapper<AcrcFormMarketData>()
                .setSql("virtual_no=group_no")
                .setSql("mtch_key=group_no")
                .lambda()
                .set(AcrcFormMarketData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .and(wrapper -> handleGroupNos
                        .forEach(list -> wrapper.or().in(AcrcFormMarketData::getGroupNo, list))));

        // 更新业务表头数据：借贷项是否创建完成：0-false,1-true；回写对账批次标识：0-不回写,1-准备回写，2-已回写
        diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                .set(DiffFormBatchHead::getLoanStatus, AcrcConstant.OA_TRANSFER_YES)
                .set(DiffFormBatchHead::getBackBatchFlag, SpreadConstant.BACK_BATCH_FLAG_YES)
                .eq(DiffFormBatchHead::getBusinessId, businessId));

        //结束当前节点结束流程
        completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_YES, CommonConstants.NO_FLAG);

        // 回写2.0毛利占用
        List<MaterialGrossProfitOccupationVO> grossProfitList = new ArrayList<>();
        // 按物料编码维度汇总金额，差异金额的相反数
        loanList.stream()
                .collect(Collectors.toMap(DiffFormLoan::getMrtl,
                        item -> NumberUtil.nullToZero(item.getDiffAmount()).negate(),
                        BigDecimal::add))
                .forEach((mrtl, amount) -> {
                    MaterialGrossProfitOccupationVO vo = new MaterialGrossProfitOccupationVO();
                    // 对账批次号
                    vo.setSumname(batchNo);
                    // 公司代码
                    vo.setNote(sapCompany);
                    // 物料编码
                    vo.setSumid(mrtl);
                    // 占用金额
                    vo.setSumAmount(amount);
                    grossProfitList.add(vo);
                });
        fssc2Service.updateMaterialGrossProfit(grossProfitList);
        // 调用对账匹配任务
        try {
//            IAcrcBatchBizLogicService acrcBatchBizLogicService = SpringUtils.getBean(IAcrcBatchBizLogicService.class);
//            acrcBatchBizLogicService.matchDataByBatchNo(batchNo, true, new ArrayList<>(), false, null);
//            //触发子流程
//            BatchFormUtils.triggerSubProcess(batchNo, true, msgList);
//            //匹配完成直接提交金税开票，方法内部会自动判断满足条件的会自动提交金税开票
//            acrcSapWsService.submitToInvoice(batchNo, true, msgList);
//            //触发通知开票流程
//            BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, true);
            //改用Mq处理
            BatchMatchParamVO params = new BatchMatchParamVO();
            params.setBatchNo(batchNo);
            params.setFromMaster(true);
            params.setMsgList(new ArrayList<>());
            params.setFetchSapData(false);
            RabbitmqMessageEntity<BatchMatchParamVO> messageEntity = new RabbitmqMessageEntity<>();
            messageEntity.setMessageId(IdUtil.fastUUID());
            messageEntity.setTimestamp(DateUtil.now());
            messageEntity.setData(params);
            messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_BATCH_MATCH);
            acrcBatchProducer.sendMessage(messageEntity);
        } catch (Exception e) {
            log.error(MessageFormat.format("vf01都收到后，业务单号：{0}执行对账平台匹的对特定对账批次匹配数据失败！错误消息：{1}", businessId, e.getMessage()));
        }
        return true;
    }

    /**
     * @param msgList    错误消息
     * @param loanList   借贷项数据
     * @param head       表头数据
     * @param groupNoSet 分组号集合
     * @Description 回写价差借贷项的sap数据
     * @Author xinpu
     * @Date 2024-11-06 9:26
     */
    private void writeBackSpreadBathSapData(List<String> msgList,
                                            List<DiffFormLoan> loanList,
                                            CommCcpHead head,
                                            Set<Integer> groupNoSet) {
        String businessId = head.getBusinessId();
        String batchNo = head.getBatchNo();
        // 声明借贷项行文本描述：业务单号/流程类型描述/对账批次号
        String text = String.join("/", businessId, head.getBusinessTypeTxt(), batchNo);
        List<DiffFormSpreadProc> bearOurProcDate = spreadProcService.list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .eq(DiffFormSpreadProc::getBearer, SpreadConstant.BEARER_OUR));
        // 系统发票主数据表中查下vf01发票信息和借贷项销售订单信息
        List<String> vf01InvoiceList = loanList.stream().map(DiffFormLoan::getVf01Invoice).distinct().toList();
        List<String> yhsoVbelnList = loanList.stream().map(DiffFormLoan::getYhsoVbeln).distinct().toList();
        R<List<AcrcLoanInvoiceDataDto>> acrcLoanInvoiceDataR = mdmSapInvoiceService.getAcrcLoanInvoiceData(vf01InvoiceList, SecurityConstants.INNER);
        R<List<AcrcLoanSoDataDto>> acrcLoanSoDataR = mdmSapSoService.getAcrcLoanSoData(yhsoVbelnList, SecurityConstants.INNER);
        if (acrcLoanInvoiceDataR.getCode() == Constants.FAIL || acrcLoanSoDataR.getCode() == Constants.FAIL) {
            log.error(MessageFormat.format("业务单号：{0}获取借贷项发票和销售订单信息失败", businessId));
            msgList.add(MessageFormat.format("业务单号：{0}获取借贷项发票和销售订单信息失败", businessId));
        }

        List<AcrcLoanInvoiceDataDto> acrcLoanInvoiceData = acrcLoanInvoiceDataR.getData();
        List<AcrcLoanSoDataDto> acrcLoanSoData = acrcLoanSoDataR.getData();
        if (CollUtil.isEmpty(acrcLoanInvoiceData)) {
            log.error(MessageFormat.format("业务单号：{0}获取SAP发票主数据为空", businessId));
            msgList.add(MessageFormat.format("业务单号：{0}获取SAP发票主数据为空", businessId));
        }
        if (CollUtil.isEmpty(acrcLoanSoData)) {
            log.error(MessageFormat.format("业务单号：{0}获取借贷项销售订单主数据为空", businessId));
            msgList.add(MessageFormat.format("业务单号：{0}获取借贷项销售订单主数据为空", businessId));
        }
        if (CollUtil.isNotEmpty(msgList)) {
            throw new ServiceException(MessageFormat.format("业务单号：{0}获取数据失败，具体消息：{1}", businessId, msgList));
        }
        // 判断是否所有系统发票都获取到了主数据和所有借贷项销售订单都获取到了主数据
        // 取差集
        List<String> sapInvoiceVbelnList = acrcLoanInvoiceData.stream().map(AcrcLoanInvoiceDataDto::getVbeln).distinct().toList();
        List<String> sapSoVbelnList = acrcLoanSoData.stream().map(AcrcLoanSoDataDto::getVbeln).distinct().toList();
        List<String> diffInvoiceList = vf01InvoiceList.stream().filter(item -> !sapInvoiceVbelnList.contains(item)).toList();
        List<String> diffSoList = yhsoVbelnList.stream().filter(item -> !sapSoVbelnList.contains(item)).toList();
        if (CollUtil.isNotEmpty(diffInvoiceList)) {
            log.error(MessageFormat.format("业务单号：{0}未获取到vf01发票：{1}的主数据", businessId, diffInvoiceList));
        }
        if (CollUtil.isNotEmpty(diffSoList)) {
            log.error(MessageFormat.format("业务单号：{0}未获取到销售订单：{1}的主数据", businessId, diffSoList));
        }
        if (CollUtil.isNotEmpty(msgList)) {
            throw new ServiceException(MessageFormat.format("业务单号：{0}获取数据失败，具体消息：{1}", businessId, msgList));
        }

        // 查询送达方-送达方名称
        Map<String, String> sendToMap = new HashMap<>();
        Map<String, String> kkberMap = new HashMap<>();
        spreadBatchService.list(
                        new QueryWrapper<DiffFormSpreadBatch>().select("distinct send_to, send_to_txt, kkber, kkber_txt")
                                .lambda()
                                .eq(DiffFormSpreadBatch::getBusinessId, businessId))
                .forEach(item -> {
                    sendToMap.put(item.getSendTo(), item.getSendToTxt());
                    kkberMap.put(item.getKkber(), item.getKkberTxt());
                });

        // 根据系统发票号和借贷项销售订单号分组
        Map<String, AcrcLoanInvoiceDataDto> loanInvoiceMap = acrcLoanInvoiceData.stream()
                .collect(Collectors.toMap(AcrcLoanInvoiceDataDto::getVbeln, item -> item, (k1, k2) -> k1));
        Map<String, AcrcLoanSoDataDto> loanSoMap = acrcLoanSoData.stream()
                .collect(Collectors.toMap(AcrcLoanSoDataDto::getVbeln, item -> item, (k1, k2) -> k1));
        // 根据系统发票行项目数据更新借贷项数据
        // 查询主数据时已处理是否退货，不需要再次处理：系统发票类型后两位 '31'  '22' '84' '86' '20' ，表示退货或者贷项，金额要*-1
        List<MdmSapInvoiceItem> sapInvoiceItemList = new ArrayList<>();
        acrcLoanInvoiceData.forEach(item -> sapInvoiceItemList.addAll(item.getInvoiceItems()));
        Map<String, MdmSapInvoiceItem> sapInvoiceMap = sapInvoiceItemList.stream()
                .collect(Collectors.toMap(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getInvoice(), item.getPosnr()),
                        item -> item, (key1, key2) -> key1));
        loanList.forEach(item -> {
            MdmSapInvoiceItem mdmSapInvoiceItem = sapInvoiceMap.get(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getVf01Invoice(), item.getYhsoItmNumber()));
            // 赋值SAP发票主数据中的折后含税金额
            item.setPriceAftDisc(mdmSapInvoiceItem.getKzwi1());
            // 回写借贷项数据的推送标记
            item.setWriteBackFlag(SpreadConstant.WRITE_BACK_BATCH_FLAG);
        });
        // 根据差异id查询对账平台SAP对账数据
        // 以借贷项数据id为key转map
        Map<Long, List<DiffFormLoan>> loanMap = loanList.stream().collect(Collectors.groupingBy(DiffFormLoan::getProcId));
        Map<Long, List<DiffFormSpreadProc>> bearOurProcMap = bearOurProcDate.stream().collect(Collectors.groupingBy(DiffFormSpreadProc::getId));
        List<AcrcFormSapData> sapDataInput = new ArrayList<>();
        // 以借贷项数据逻辑生成我司借贷项数据
        loanMap.forEach((id, list) -> {
            // 每个id只有一行对应的差异数据数据
            DiffFormSpreadProc procData = bearOurProcMap.get(id).getFirst();
            list.forEach(loanData -> {
                // 有一行差异数据，生成多个借贷项数据的场景（分摊不够时），所以需要循环list
                AcrcFormSapData sapData = convertToSapData(batchNo, loanData, procData, text, head);
                complementSapData(sapData, sendToMap, loanInvoiceMap, loanSoMap, kkberMap);
                sapDataInput.add(sapData);
                groupNoSet.add(procData.getGroupNo());
            });
        });
        // 回写对账平台
        sapFormSapDataService.saveBatch(sapDataInput);
        // 记录日志
        AcrcFormOperationLog opLog = new AcrcFormOperationLog();
        opLog.setBusinessId(businessId);
        opLog.setBatchNo(batchNo);
        opLog.setProcType(SpreadConstant.PROC_TYPE);
        opLog.setProcTypeTxt(SpreadConstant.PROC_TYPE_TXT);
        opLog.setOperateType("回写借贷项SAP对账数据");
        opLog.setMsgType(AcrcConstant.MSG_TYPE_INFO);
        opLog.setMessage(MessageFormat.format("回写{0}条数据", sapDataInput.size()));
        operationLogService.saveAcctLog(opLog);
        // 更新借贷项数据
        loanService.updateBatchById(loanList);
    }
}
