package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacEmailPayDetail;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.rfc.StacItemForceEnd;
import cn.wilmar.acrc.domain.rfc.StacItemOperateC;
import cn.wilmar.acrc.domain.rfc.StacItemOperateP;
import cn.wilmar.acrc.domain.rfc.StacItemOperateR;
import cn.wilmar.acrc.mapper.StacFormPayDetailMapper;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IStacFormPayDetailService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.StacUtil;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author guofeng5
 * @description 针对表【stac_form_pay_detail(单据的付款明细信息)】的数据库操作Service实现
 * @createDate 2024-02-01 16:47:58
 */
@Service
public class StacFormPayDetailServiceImpl extends ServiceImpl<StacFormPayDetailMapper, StacFormPayDetail>
        implements IStacFormPayDetailService {
    private final StacFormPayDetailMapper payMapper;
    private final IAcrcMdmService acrcMdmService;
    private final IStacFormRvDetailService rvDetailService;

    @Autowired
    public StacFormPayDetailServiceImpl(StacFormPayDetailMapper payMapper,
                                        IAcrcMdmService acrcMdmService,
                                        IStacFormRvDetailService rvDetailService) {
        this.payMapper = payMapper;
        this.acrcMdmService = acrcMdmService;
        this.rvDetailService = rvDetailService;
    }

    @Slave
    @Override
    public List<StacFormPayDetail> queryStacPayDataById(String businessId) {
        List<StacFormPayDetail> payList = payMapper.selectList(new LambdaQueryWrapper<StacFormPayDetail>().eq(StacFormPayDetail::getBusinessId, businessId));
        if (CollUtil.isEmpty(payList)) {
            payList = new ArrayList<>();
            return payList;
        }
        Map<String, String> docTypMap = acrcMdmService.loadDictDataMap(DictConstant.DOC_TYP);
        payList.forEach(item -> {
            item.setPayItemKey(queryPayItemKey(item));
            String docType = item.getDoctyp();
            if (docTypMap.containsKey(docType)) {
                item.setDoctypTxt(docTypMap.get(docType));
            }
            item.setChack(StacConstant.ENABLE);
            if (StringUtils.isNotEmpty(item.getBelnrQz())) {
                item.setChack(StacConstant.DISABLED);
            }
            item.setHasLimitAmountTxt(StacUtil.getHasLimitAmountTxt(item.getHasLimitAmount()));
        });
        return payList;
    }

    @Override
    public int updateBatchVoucher(List<StacFormPayDetail> payDetailList) {
        return payMapper.updateBatchVoucher(payDetailList);
    }

    @Override
    public BigDecimal getPayTotalAmount(List<StacFormPayDetail> payDetailList) {
        return payDetailList.stream().map(item -> {
            BigDecimal amount = BigDecimal.ZERO;
            String doctyp = item.getDoctyp();
            if (StacConstant.DOC_TYPE_1.equals(doctyp)) {
                //如已维护修正金额，则取修改金额
                amount = NumberUtil.nullToZero(item.getWrbtrVat());
                if (ObjectUtil.isNotEmpty(item.getShareAmount())) {
                    amount = NumberUtil.nullToZero(item.getShareAmount());
                }
                item.setUsedAmount(amount);
            } else if (StacConstant.DOC_TYPE_6.equals(doctyp)) {
                //不参与计算
                return amount;
            }
            return amount;
        }).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public List<StacFormPayDetail> setInProcInfo(String vkorg, String kunnr, String kkber, List<String> stacRefBusIdList, List<StacFormPayDetail> payDetails) {
        //查询按业务单据查询表头表
        List<StacFormPayDetail> inProcList = queryInProcInfo(vkorg, kunnr, kkber, stacRefBusIdList, payDetails);
        if (CollUtil.isEmpty(inProcList)) {
            return payDetails;
        }
        //按金税发票号+年份去除重复
        Map<String, String> vatNumMap = new HashMap<>();
        if (inProcList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()))) {
            vatNumMap.putAll(inProcList.stream().collect(Collectors.toMap(this::queryPayItemKey, StacFormPayDetail::getBusinessId, (key1, key2) -> key1)));
        }
        //按商联id去除重复
        Map<Long, String> slMap = new HashMap<>();
        if (inProcList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getSlId()))) {
            slMap.putAll(inProcList.stream().filter(item -> ObjectUtil.isNotEmpty(item.getSlId())).collect(Collectors.toMap(StacFormPayDetail::getSlId, StacFormPayDetail::getBusinessId, (key1, key2) -> key1)));
        }
        //过滤掉在途单据后，返回
        return payDetails.stream().filter(item ->
                (StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && !vatNumMap.containsKey(queryPayItemKey(item))) &&
                        !slMap.containsKey(item.getSlId())
        ).toList();
    }

    @Slave
    @Override
    public List<StacFormPayDetail> queryInProcInfo(String vkorg, String kunnr, String kkber, List<String> stacRefIdList, List<StacFormPayDetail> payDetails) {
        LambdaQueryWrapper<StacFormPayDetail> queryWrapper = new LambdaQueryWrapper<>();
        List<Long> handleSlIdList = payDetails.stream().map(StacFormPayDetail::getSlId).filter(ObjectUtil::isNotEmpty).toList();
        List<String> handleInvoiceNumList = payDetails.stream().map(StacFormPayDetail::getInvoicenum).filter(StringUtils::isNotEmpty).toList();
        boolean hasInvoiceNum = CollUtil.isNotEmpty(handleInvoiceNumList);
        boolean hasSlId = CollUtil.isNotEmpty(handleSlIdList);
        queryWrapper.eq(StacFormPayDetail::getVkorg, vkorg)
                .eq(StacFormPayDetail::getKunnr, kunnr)
                .eq(StacFormPayDetail::getKkber, kkber)
                .notIn(CollUtil.isNotEmpty(stacRefIdList), StacFormPayDetail::getBusinessId, stacRefIdList)
                .and(hasInvoiceNum || hasSlId, o -> {
                    o.or(hasInvoiceNum, i -> ListUtil.partition(handleInvoiceNumList, 1000).forEach(sublist -> i.or().in(StacFormPayDetail::getInvoicenum, sublist)));
                    o.or(hasSlId, i -> ListUtil.partition(handleSlIdList, 1000).forEach(sublist -> i.or().in(StacFormPayDetail::getSlId, sublist)));
                });

        queryWrapper.select(StacFormPayDetail::getBusinessId, StacFormPayDetail::getDoctyp, StacFormPayDetail::getInvoicenum, StacFormPayDetail::getZivdate, StacFormPayDetail::getSlId, StacFormPayDetail::getBelnrQz);

        List<StacFormPayDetail> handleList = new ArrayList<>();
        //按单据号，查询在途的付款明细数据
        List<StacFormPayDetail> list = payMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            return handleList;
        }
        //按关联单号查询RV单数据信息
        List<String> busIdList = list.stream().map(StacFormPayDetail::getBusinessId).distinct().toList();
        LambdaQueryWrapper<StacFormRvDetail> queryRvWrapper = new LambdaQueryWrapper<>();
        if (CollUtil.size(busIdList) < 1000) {
            queryRvWrapper.in(StacFormRvDetail::getSubProcBusid, busIdList);
        } else {
            List<List<String>> partition = ListUtil.partition(busIdList, 1000);
            partition.forEach(item -> queryRvWrapper.or().in(StacFormRvDetail::getSubProcBusid, item));
        }
        queryRvWrapper.select(StacFormRvDetail::getSubProcBusid, StacFormRvDetail::getBusinessId);
        List<StacFormRvDetail> rvDetails = rvDetailService.list(queryRvWrapper);
        //将RV单数据转换为map<关联单号，业务单号>
        Map<String, String> busIdMap = rvDetails.stream().collect(Collectors.toMap(StacFormRvDetail::getSubProcBusid, StacFormRvDetail::getBusinessId, (key1, key2) -> key1));
        //原应收明细的业务单号为关联单号，按RV单数据中的关联单号转换为业务单号
        list.forEach(item -> {
            if (busIdMap.containsKey(item.getBusinessId())) {
                item.setBusinessId(busIdMap.get(item.getBusinessId()));
            }
        });
        //按业务单号的单据状态过滤
        List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(rvDetails.stream().map(StacFormRvDetail::getBusinessId).distinct().toList());
        //在途单据的单据号
        List<String> handleBusIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(flowInstances)) {
            handleBusIdList.addAll(flowInstances.stream().filter(item -> AcrcRuleUtil.isHandle(item.getStatus())).map(FlowInstance::getBusinessId).toList());
        }
        //返回在途单据的单据信息
        return list.stream().filter(item -> handleBusIdList.contains(item.getBusinessId())).toList();
    }

    @Override
    public List<StacItemOperateP> convertPayItemDataP(String processId, String waers, Date budat, List<StacFormPayDetail> payDetails) {
        List<StacItemOperateP> list = new ArrayList<>();
        if (CollUtil.isEmpty(payDetails)) {
            return list;
        }
        String date = DateUtils.getDate();
        Map<String, String> docTypMap = acrcMdmService.loadDictDataMap(DictConstant.DOC_TYP);
        payDetails.forEach(item -> {
            StacItemOperateP bean = new StacItemOperateP();
            bean.setVkorg(item.getVkorg());//销售组织
            bean.setBukrs(item.getBukrs());//公司代码
            bean.setNum(processId);//申请单号
            bean.setSid(item.getToeccLinenum());//行号
            bean.setDatum(date);//提交日期
            bean.setBudat(budat);
            bean.setKunnr(item.getKunnr());
            bean.setZtype(item.getDoctyp());
            bean.setZttxt(docTypMap.get(item.getDoctyp()));
            bean.setKkber(item.getKkber());
            bean.setVatnum(item.getInvoicenum());//金税票号
            //修改金税票号
            bean.setWrbtrVat(item.getWrbtrVat());
            bean.setWrbtrUpt(item.getWrbtrVat());
            if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && ObjectUtil.isNotEmpty(item.getShareAmount())) {
                bean.setWrbtrUpt(item.getShareAmount());
            }
            if (ObjectUtil.isNotEmpty(item.getDocAmount())) {
                bean.setWrbtr(item.getDocAmount());
            }
            /**
             *
             * zsar0026.setKOSTL(tBpmSxkhskqzDetailPayEle.getCostCenter());//成本中心
             *         zsar0026.setDALEI(tBpmSxkhskqzDetailPayEle.getBigclass());//大类
             *         zsar0026.setXILEI(tBpmSxkhskqzDetailPayEle.getMidclass());//中类
             *         zsar0026.setCNAME(tBpmSxkhskqzDetailPayEle.getFeename());//费用名称
             *             //bean.setBname("");//业务确认事项
             *         if(!SxkhskqzConstant.DOCTYPE_2.equals(tBpmSxkhskqzDetailPayEle.getDoctyp())){
             *             zsar0026.setSNAME(tBpmSxkhskqzDetailPayEle.getContfeeDetail());//合同费用明细内容
             *         }
             * */
            bean.setKkber(item.getKkber());
            if (ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount()) {
                bean.setWcbs(StacConstant.SAP_LIMIT_FLAG);
            }
            bean.setWaers(waers);
            list.add(bean);
        });
        return list;
    }

    @Override
    public List<StacItemOperateC> convertPayItemDataC(String processId, Date budat, List<StacFormPayDetail> payDetails) {
        List<StacItemOperateC> list = new ArrayList<>();
        if (CollUtil.isEmpty(payDetails)) {
            return list;
        }
        Map<String, String> docTypMap = acrcMdmService.loadDictDataMap(DictConstant.DOC_TYP);
        payDetails.forEach(item -> {
            StacItemOperateC bean = new StacItemOperateC();
            bean.setVkorg(item.getVkorg());
            bean.setBukrs(item.getBukrs());
            bean.setNum(processId);
            bean.setSid(item.getToeccLinenum());
            bean.setBudat(budat);
            bean.setKunnr(item.getKunnr());
            bean.setZtype(StrUtil.toString(item.getDoctyp()));
            bean.setZttxt(docTypMap.get(item.getDoctyp()));//单据类型描述
            bean.setVatnum(item.getInvoicenum());
            bean.setWrbtrVat(item.getWrbtrVat());
            bean.setWrbtrUpt(item.getWrbtrVat());
            if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && ObjectUtil.isNotEmpty(item.getShareAmount())) {
                bean.setWrbtrUpt(item.getShareAmount());
            }
            if (ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount()) {
                bean.setWcbs(StacConstant.SAP_LIMIT_FLAG);
            }
            list.add(bean);
        });
        return list;
    }

    @Override
    public List<StacItemOperateR> convertPayItemDataR(String processId, List<StacFormPayDetail> payDetails) {
        List<StacItemOperateR> list = new ArrayList<>();
        if (CollUtil.isEmpty(payDetails)) {
            return list;
        }
        //冲销日期
        Date offsetDate = DateUtils.getNowDate();
        //冲销原因
        String offsetReason = "";
        Map<String, StacFormPayDetail> cxMap = new HashMap<>();
        //如包含拆分行时，需要去掉拆分原始行
        payDetails.forEach(item ->
                //第二个为预提凭证
                cxMap.put(queryCxKey(item.getBelnrZq(), ""), item)
        );
        cxMap.forEach((cxKey, payItem) -> {
            StacItemOperateR bean = new StacItemOperateR();
            bean.setBukrs(payItem.getBukrs());
            bean.setNum(processId);
            bean.setSid(payItem.getSid());
            bean.setStgrd(offsetReason);
            bean.setBudat(offsetDate);
            bean.setBelnr1(payItem.getBelnrZq());
            bean.setGjahr1(payItem.getGjahrZq());
            //预提凭证，财年
            list.add(bean);
        });
        return list;
    }

    @Override
    public List<StacItemForceEnd> convertPayItemDataForceEnd(String processId, List<StacFormPayDetail> payDetails) {
        List<StacItemForceEnd> list = new ArrayList<>();
        if (CollUtil.isEmpty(payDetails)) {
            return list;
        }
        payDetails.forEach(item -> {
            StacItemForceEnd bean = new StacItemForceEnd();
            bean.setBukrs(item.getBukrs());
            bean.setVkorg(item.getVkorg());
            bean.setNum(processId);
            bean.setSid(item.getSid());
            bean.setBelnrZq(item.getBelnrZq());
            bean.setGjahrZq(item.getGjahrZq());
            bean.setBelnrQz(item.getBelnrQz());
            bean.setGjahrQz(item.getGjahrQz());
            list.add(bean);
        });
        return list;
    }

    /**
     * 行项目的key
     * @param: payDetail
     * @return:
     */
    @Override
    public String queryPayItemKey(StacFormPayDetail payDetail) {
        if (StringUtils.isNotEmpty(payDetail.getDataSource())) {
            //数据类型不为空时，说明是回款账扣、回款发票，直接返回slId
            return payDetail.getSlId() + "";
        }
        //非回款账扣、回款发票时，返回金税号+开具增值税发票日期
        String invoiceNum = payDetail.getInvoicenum();
        Date zivdate = payDetail.getZivdate();
        if (ObjectUtil.isEmpty(zivdate)) {
            zivdate = DateUtils.getNowDate();
        }
        invoiceNum = StringUtils.trimToEmpty(invoiceNum);
        String year = DateUtils.parseDateToStr(DateUtils.YYYY, zivdate);
        return String.join("&&", invoiceNum, year);
    }

    @Override
    public List<String> checkPayDetail(String vkorg, String kunnr, String kkber, String businessId, List<StacFormPayDetail> payDetailList) {
        List<String> checkList = new ArrayList<>();
        //金税票号的行项目，SAP金税票号字段不能为空
        if (payDetailList.stream()
                .anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) &&
                        StringUtils.isEmpty(item.getInvoicenum()))) {
            checkList.add(MessageUtil.getMessage(StacConstant.DELIMITER, StacConstant.INVOICE_NUM, AcrcRuleConstant.CAN_NOT_EMPTY));
        }
        String systemParam = acrcMdmService.getSystemParam(DictConstant.STAC_MAX_ITEMS);
        if (StringUtils.isNotEmpty(systemParam)) {
            int maxItems = Integer.parseInt(systemParam);
            //付款明细行项目大于990行，不能记账、清账
            if (payDetailList.size() > maxItems) {
                checkList.add(MessageUtil.getMessageParam(StacConstant.PAY_DETAIL_ITEM, systemParam));
            }
        }
        List<String> busIdList = new ArrayList<>();
        busIdList.add(businessId);
        List<StacFormPayDetail> handlePayDetailList = queryInProcInfo(vkorg, kunnr, kkber, rvDetailService.queryStacRefId(busIdList), payDetailList);
        if (CollUtil.isNotEmpty(handlePayDetailList)) {
            //在途单据
            //商联数据按uuid判断是否
            Map<String, String> slUuidMap = new HashMap<>();
            if (handlePayDetailList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getSlId()))) {
                slUuidMap.putAll(handlePayDetailList.stream()
                        .filter(item -> ObjectUtil.isNotEmpty(item.getSlId()))
                        .collect(Collectors.toMap(item -> item.getSlId() + "", StacFormPayDetail::getBusinessId, (key1, key2) -> key1)));
            }
            //金税票号行项目，按金税票号+开具增值税发票日期的年份作为key
            Map<String, String> vatNumMap = new HashMap<>();
            if (handlePayDetailList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()))) {
                handlePayDetailList.forEach(item -> {
                    if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
                        vatNumMap.put(queryPayItemKey(item), item.getBusinessId());
                    }
                });
            }
            payDetailList.forEach(item -> {
                String itemKey = queryPayItemKey(item);
                if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
                    if (vatNumMap.containsKey(itemKey)) {
                        checkList.add(MessageUtil.getMessageParam(StacConstant.STAC_HANDLE_PAY, item.getPayId(), vatNumMap.get(itemKey)));
                    }
                } else if (slUuidMap.containsKey(itemKey)) {
                    checkList.add(MessageUtil.getMessageParam(StacConstant.STAC_HANDLE_PAY, item.getPayId(), slUuidMap.get(item.getSlId() + "")));
                }
            });
        }
        return checkList;
    }

    @Slave
    @Override
    public List<StacFormPayDetail> queryPayDetailByStacRefId(List<String> stacRefIdList) {
        return list(new LambdaQueryWrapper<StacFormPayDetail>().in(StacFormPayDetail::getBusinessId, stacRefIdList));
    }

    @Override
    public List<StacEmailPayDetail> queryEmailPayDetail(String vkorg, String bu, String kunnr) {
        return payMapper.queryEmailPayDetail(vkorg, bu, kunnr);
    }

    @Override
    public List<StacFormPayDetail> queryPayDetailFromMaster(List<String> stacRefIdList) {
        return list(new LambdaQueryWrapper<StacFormPayDetail>().in(StacFormPayDetail::getBusinessId, stacRefIdList));
    }

    /**
     * 按记账凭证，清账凭证，生成冲销key
     * @param belnrZq:
     * @param belnrYt:
     * @return:
     */
    public String queryCxKey(String belnrZq, String belnrYt) {
        String format = "%s-%s";
        return String.format(format, StringUtils.trimToEmpty(belnrZq), StringUtils.trimToEmpty(belnrYt));
    }
}