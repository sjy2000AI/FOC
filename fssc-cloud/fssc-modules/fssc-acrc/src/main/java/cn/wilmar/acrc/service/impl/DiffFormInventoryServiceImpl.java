package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.domain.InventoryWsBody;
import cn.wilmar.acrc.domain.InventoryWsDetail;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.InventoryFormVO;
import cn.wilmar.acrc.domain.vo.InventoryQueryVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.DiffFormInventoryItemMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.InventoryUtils;
import com.alibaba.fastjson2.util.DateUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.*;
import java.util.stream.Collectors;

import static cn.wilmar.acrc.constant.MessageConstant.SAVE_FAILED;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service.impl
 * @ClassName: DiffFormInventoryServiceImpl
 * @Description: 盘盈亏单据服务接口实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-19 20:40
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-19 20:40
 * @Comments: 盘盈亏单据服务接口具体实现
 * @version: V1.0
 */
@Service
@Slf4j
public class DiffFormInventoryServiceImpl implements IDiffFormInventoryService {

    private final RedisService redisService;
    private final DiffFormInventoryItemMapper inventoryItemMapper;
    private final ICommCcpHeadService commHeadService;
    private final IDiffFormInventoryItemService inventoryItemService;
    private final IProcessService processService;
    private final IAcrcFormItemProcessService itemProcessService;
    private final IAcrcFormSapDataService formSapDataService;
    private final IAcrcBatchBizLogicService bizLogicService;
    private final IAcrcFormBatchHeadService batchHeadService;
    private final HttpMuleService httpMuleService;
    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public DiffFormInventoryServiceImpl(RedisService redisService,
                                        DiffFormInventoryItemMapper inventoryItemMapper,
                                        ICommCcpHeadService commHeadService,
                                        IDiffFormInventoryItemService inventoryItemService,
                                        IProcessService processService,
                                        IAcrcFormItemProcessService itemProcessService,
                                        IAcrcFormSapDataService formSapDataService,
                                        IAcrcBatchBizLogicService bizLogicService,
                                        IAcrcFormBatchHeadService batchHeadService,
                                        HttpMuleService httpMuleService,
                                        IAcrcMdmService acrcMdmService) {
        this.redisService = redisService;
        this.inventoryItemMapper = inventoryItemMapper;
        this.commHeadService = commHeadService;
        this.inventoryItemService = inventoryItemService;
        this.processService = processService;
        this.itemProcessService = itemProcessService;
        this.formSapDataService = formSapDataService;
        this.bizLogicService = bizLogicService;
        this.batchHeadService = batchHeadService;
        this.httpMuleService = httpMuleService;
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    public R<Boolean> excuteSapInventory(CommCcpHead head, List<DiffFormInventoryItem> list) {
        try {
            //调用接口校验,当前提单是否在处理中,需要判断在当前单据之前提单的
            String businessId = head.getBusinessId();
            String flowInstanceId = head.getFlowInstanceId();
            log.info("盘盈亏单据：{}开始调用接口校验", businessId);
            //判断之前的盘盈亏单据是否有在处理中的
            List<String> validateList = hasInProcessInventory(head, list);
            if (CollUtil.isNotEmpty(validateList)) {
                String msg = MessageUtil.getMessageParam(MessageConstant.INVENTORY_INPROCESS, validateList.toString());
                return R.ok(false, msg);
            }
            //处理请求参数
            InventoryWsBody body = new InventoryWsBody();
            String transId = IdUtil.fastUUID();
            List<InventoryWsDetail> detailList = InventoryUtils.convertItemToWsDetail(head, list);
            body.setDetailsList(detailList);
            log.info("盘盈亏单据：{}开始调用接口处理请求参数{}", businessId, body);
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + InventoryConstant.MULE_URL_INVENTORY);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
            headers.put(MuleHeaderContants.TRANS_ID, transId);
            headers.put(MuleHeaderContants.SERVICE_NAME, InventoryConstant.SERVICE_NAME_INVENTORY);
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtils.format(new Date(), DatePattern.NORM_DATETIME_PATTERN));
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(body);
            String result = httpMuleService.doPost(uri, jsonStr, headers, "盘盈亏接口", InterfaceType.SAP_VOUCHER);

            if (StringUtils.isNotEmpty(result)) {
                log.info("盘盈亏单据：{}调用接口返回结果：{}", businessId, result);
                //返回结果格式{"EM_TYPE": "S","EM_MSG": "数据接收成功"} S 成功,E 错误,W 警告,I 信息,A 中断
                ReturnMsg rsMsg = JSONUtil.toBean(result, JSONConfig.create().setIgnoreCase(true), ReturnMsg.class);
                if (null != rsMsg) {
                    String type = rsMsg.getEmType();
                    String msg = rsMsg.getEmMsg();
                    if (StringUtils.equalsIgnoreCase(CommonConstants.SUCCESS, type)) {
                        //调用接口成功需要将sap状态改为处理中
                        list.forEach(item -> {
                            item.setSapStatus(InventoryConstant.SAP_WS_STATUS_PROCESSING);
                            item.setSapMsg(InventoryConstant.SAP_WS_STATUS_DESC_PROCESSING);
                        });
                        if (CollUtil.isNotEmpty(list)) {
                            inventoryItemMapper.saveOrUpdate(list);
                        }
                        return R.ok(true, "调用盘盈亏接口成功！");
                    } else {
                        //调用接口失败需要结束等待节点
                        InventoryUtils.completeWaitNode(flowInstanceId, 0, head);
                        return R.fail(false, msg);
                    }
                } else {
                    //调用接口失败需要结束等待节点
                    InventoryUtils.completeWaitNode(flowInstanceId, 0, head);
                }
            } else {
                log.info("盘盈亏单据：{}调用接口返回结果为空", head.getBusinessId());
                //调用接口失败需要结束等待节点
                InventoryUtils.completeWaitNode(flowInstanceId, 0, head);
                return R.fail(false, "SAP返回结果为空");
            }
            return R.ok(true, "调用盘盈亏接口成功！");
        } catch (Exception e) {
            log.error("盘盈亏单据：{}调用盘盈亏接口异常", head.getBusinessId(), e);
            return R.fail(false, "调用盘盈亏接口失败！");
        }
    }

    @Override
    public String checkInventory(String scenario, CommCcpHead head, List<DiffFormInventoryItem> list) {
        StringBuilder builder = new StringBuilder();
        switch (scenario) {
            case InventoryConstant.VERIFICATION_SCENARIO_SUBMIT:
                //提单校验
                List<String> validateList = hasInProcessInventory(head, list);
                if (CollUtil.isNotEmpty(validateList)) {
                    String msg = MessageUtil.getMessageParam(MessageConstant.INVENTORY_INPROCESS, validateList.toString());
                    builder.append(msg);
                }
                break;
            case InventoryConstant.VERIFICATION_SCENARIO_INVOKE_WS:
                //调用接口校验
                List<DiffFormInventoryItem> inProcList = list.stream().filter(
                        item -> InventoryConstant.SAP_WS_STATUS_PROCESSING.equalsIgnoreCase(item.getSapStatus())).toList();
                if (CollUtil.isNotEmpty(inProcList)) {
                    String msg = MessageUtil.getMessage(MessageConstant.INVENTORY_INPROCESS);
                    builder.append(msg);
                }
                break;
            case InventoryConstant.VERIFICATION_SCENARIO_DELETE:
                //删除校验
                List<DiffFormInventoryItem> sapList = list.stream().filter(
                        item -> StringUtils.isNotEmpty(item.getSapStatus())).toList();
                if (CollUtil.isNotEmpty(sapList)) {
                    String msg = MessageUtil.getMessage(MessageConstant.INVENTORY_COMPELETED);
                    builder.append(msg);
                }
                break;
            default:
                break;
        }
        return builder.toString();
    }

    @Override
    public Map<String, List<DicDataDto>> getPageInitData(String bukrs) {
        Map<String, List<DicDataDto>> output = new HashMap<>();
        //加载差异类型
        Map<String, List<DicDataDto>> inventoryTypeMap = DictUtil.getDicData(InventoryConstant.DICT_INVENTORY_TYPE);
        if (CollUtil.isNotEmpty(inventoryTypeMap)) {
            output.putAll(inventoryTypeMap);
        }
        //加载订单原因
        Map<String, List<DicDataDto>> orMap = InventoryUtils.getOrderReasonMap(bukrs);
        if (CollUtil.isNotEmpty(orMap)) {
            output.putAll(orMap);
        }
        return output;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> handleInventoryWsResponse(List<SapIdocStatusData> sapIdocStatusList) {
        try {
            /*
             * 处理盘盈亏接口返回结果
             */
            Long itemId = null;
            if (CollUtil.isNotEmpty(sapIdocStatusList)) {
                log.info("盘盈亏接口返回结果：{}", sapIdocStatusList);
                List<DiffFormInventoryItem> list = new ArrayList<>();
                for (SapIdocStatusData item : sapIdocStatusList) {
                    String intid = item.getIntId();
                    if (StringUtils.isNotEmpty(intid)) {
                        DiffFormInventoryItem inventoryItem = new DiffFormInventoryItem();
                        itemId = NumberUtil.parseLong(intid.trim());
                        inventoryItem.setId(itemId);
                        inventoryItem.setSapStatus(item.getStatus());
                        inventoryItem.setSapMsg(item.getMessage());
                        inventoryItem.setSapSalesOrder(item.getNoteExt());
                        inventoryItem.setSapDelvNo(item.getNoteExt1());
                        inventoryItem.setSapSysInvoice(item.getNoteExt2());
                        list.add(inventoryItem);
                    }
                }
                if (CollUtil.isNotEmpty(list)) {
                    //根据主键更新返回结果
                    int rs = inventoryItemMapper.updateSapResult(list);
                    log.info("盘盈亏结束，更新盘盈亏结果：{}条", rs);
                    //盘盈亏结束后续处理
                    List<DiffFormInventoryItem> itemList = inventoryItemService.list(
                            new LambdaQueryWrapper<DiffFormInventoryItem>()
                                    .eq(DiffFormInventoryItem::getId, itemId));
                    if (CollUtil.isNotEmpty(itemList)) {
                        //获取单据号
                        String businessId = itemList.getFirst().getBusinessId();
                        CommCcpHead commHead = commHeadService.searchHeadByBusinessId(businessId);
                        if (ObjectUtil.isNotEmpty(commHead)) {
                            //结束等待节点，如果失败则需要流转至申请人节点
                            Integer completed = list.stream().allMatch(item -> CommonConstants.SUCCESS.equals(item.getSapStatus())) ? 1 : 0;
                            InventoryUtils.completeWaitNode(commHead.getFlowInstanceId(), completed, commHead);
                            //如果创建成功，则需要立即加入对账批次,只有系统触发的盘盈亏数据才直接加入对账批次
                            if (MatchConstant.INVENTORY_TYPE_SYS.equals(commHead.getAttr1())) {
                                inventoryResultJoinBatch(list);
                            }
                        }
                    }
                }
                return R.ok(true);
            }
            return R.ok(false, MessageUtil.getMessage(MessageConstant.CAN_NOT_EMPTY));
        } catch (Exception e) {
            log.error("盘盈亏结束异常", e);
            throw new ServiceException("盘盈亏结束异常:" + e.getMessage());
        }
    }

    @Override
    public R<Boolean> startProcess(String businessId) throws Exception {
        try {
            String msg;
            CommCcpHead head = commHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isEmpty(head)) {
                msg = MessageUtil.getMessage(
                        StacConstant.DELIMITER, MessageConstant.INVENTORY_HEADER, AcrcRuleConstant.CAN_NOT_EMPTY);
                return R.fail(false, msg);
            }

            List<DiffFormInventoryItem> itemList = inventoryItemService.searchByBusinessId(businessId);
            if (CollUtil.isEmpty(itemList)) {
                msg = MessageUtil.getMessage(
                        StacConstant.DELIMITER, MessageConstant.INVENTORY_ITEM, AcrcRuleConstant.CAN_NOT_EMPTY);
                return R.fail(false, msg);
            }
            //触发流程
            boolean success = false;
            String procStatus = acrcMdmService.queryProcStatus(businessId);
            if (ProcessConstants.Status.APPL.getState().equals(procStatus)) {
                success = processService.startProc(head);
            } else if (ProcessConstants.Status.IN_PROCESS.getState().equals(procStatus)) {
                //驳回后重新提交
                success = processService.resubmit(businessId);
            }
            if (success) {
                return R.ok(true, MessageUtil.getMessageParam(StacConstant.START_PROC_SUCCESS, businessId));
            } else {
                return R.fail(false, MessageUtil.getMessageParam(StacConstant.START_PROC_FAILED, businessId, ""));
            }
        } catch (Exception e) {
            log.error("触发盘盈亏流程时出现异常", e);
            return R.fail(false, MessageUtil.getMessageParam(StacConstant.START_PROC_FAILED, businessId, ""));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> createForm(InventoryFormVO formVo) {
        try {
            CommCcpHead head = formVo.getHead();
            List<DiffFormInventoryItem> itemList = formVo.getItems();
            List<AcrcFormItemProcess> itemProcList = formVo.getItemProcList();
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            final String businessId = processService.generateBusinessId(head);
            //保存抬头信息
            if (ObjectUtils.isNotEmpty(head) && CollUtil.isNotEmpty(itemList) && CollUtil.isNotEmpty(itemProcList)) {
                head.setBusinessId(businessId);
                head.setProcType(AcrcProcTypeEnum.AR03.getProcType());
                head.setProcTypeTxt(AcrcProcTypeEnum.AR03.getProcTypeDesc());
                head.setBusinessType(AcrcConstant.BUSINESS_TYPE_INVENTORY);
                head.setBusinessTypeTxt(AcrcConstant.BUSINESS_TYPE_INVENTORY_TXT);
                head.setFormId(BatchFormUtils.getFormId(AcrcProcTypeEnum.AR03.getProcType(), AcrcConstant.BUSINESS_TYPE_INVENTORY));
                commHeadService.save(head);

                //盘盈亏行项目信息
                itemList.forEach(item -> item.setBusinessId(businessId));
                inventoryItemService.saveOrUpdateBatch(itemList);
                //行项目子流程信息
                itemProcList.forEach(item -> {
                    item.setBusinessId(businessId);
                    item.setProcType(AcrcProcTypeEnum.AR03.getProcType());
                    item.setBusinessType(AcrcConstant.BUSINESS_TYPE_INVENTORY);
                });
                itemProcessService.coverItemProcData(itemProcList);

                //保存公共草稿信息
                //保存草稿、CCP公共表字段

                boolean rs = processService.saveDraft(head, ProcessConstants.Status.APPL.getState());
                if (!rs) {
                    // 如果发生错误，标记事务为回滚
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    return R.fail(false, MessageUtil.getMessageParam(SAVE_FAILED, ""));
                }
            }
            return R.ok(true, businessId);
        } catch (Exception e) {
            log.error("创建盘盈亏单据失败！", e);
            // 如果发生错误，标记事务为回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return R.fail(false, MessageUtil.getMessageParam(SAVE_FAILED, e.getMessage()));
        }
    }

    @Override
    public void autoInvnetoryWs(Date startDate) {
        /*
         * 针对审批完成，但盘盈亏操作未完成的自动盘盈亏操作
         */
        if (ObjectUtil.isNull(startDate)) {
            //如果入参为空，则默认更新最新一个月的数据
            startDate = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
        }
        List<CommCcpHead> headList = commHeadService.list(
                new LambdaQueryWrapper<CommCcpHead>()
                        .eq(CommCcpHead::getBusinessType, AcrcConstant.BUSINESS_TYPE_INVENTORY)
                        .gt(CommCcpHead::getCreateTime, startDate).orderByAsc(CommCcpHead::getCreateTime));

        if (CollUtil.isNotEmpty(headList)) {
            Map<String, List<CommCcpHead>> headMap = headList.stream().collect(Collectors.groupingBy(CommCcpHead::getBusinessId));
            List<String> busIdList = headList.stream().map(CommCcpHead::getBusinessId).toList();
            List<DiffFormInventoryItem> itemList = inventoryItemService.searchByBusIdList(busIdList);
            if (CollUtil.isNotEmpty(itemList)) {
                Map<String, List<DiffFormInventoryItem>> itemMap = itemList.stream().collect(
                        Collectors.groupingBy(DiffFormInventoryItem::getBusinessId));
                List<DiffFormInventoryItem> uncompleteList = itemList.stream().filter(
                        obj -> ObjectUtil.isEmpty(obj.getSapStatus())
                                || InventoryConstant.SAP_WS_STATUS_PROCESSING.equals(obj.getSapStatus())).toList();
                if (CollUtil.isNotEmpty(uncompleteList)) {
                    List<String> uncompleteBusIdList = uncompleteList.stream().map(
                            DiffFormInventoryItem::getBusinessId).distinct().toList();
                    //获取流程状态
                    Map<String, String> statusMap = BatchFormUtils.getProcStatus(uncompleteBusIdList);
                    for (String businessId : uncompleteBusIdList) {
                        String procStatus = statusMap.get(businessId);
                        CommCcpHead head = headMap.get(businessId).getFirst();
                        List<DiffFormInventoryItem> item = itemMap.get(businessId);
                        if (ObjectUtil.isNotEmpty(head) && CollUtil.isNotEmpty(item)
                                && ProcessConstants.Status.COMPLETED.getState().equals(procStatus)) {
                            excuteSapInventory(head, item);
                        }
                    }
                }
            }
        }
    }

    @Override
    public List<AcrcFormSapData> getDataForInventory(CommCcpHead commHead, InventoryQueryVO queryVO) {
        List<AcrcFormSapData> list = new ArrayList<>();
        //根据销售组织、客户、事业部获取对账批次中的可盘盈亏的数据
        String saleOrg = commHead.getSalesOrg();
        String cust = commHead.getCustomer();
        String bu = commHead.getBu();
        AcrcFormBatchHead head = new AcrcFormBatchHead();
        head.setSalesOrg(saleOrg);
        head.setCust(cust);
        head.setBu(bu);
        List<AcrcFormSapData> inBatchList = formSapDataService.querySapDataByHead(head);
        //需要排除盘盈亏的单据
        List<DiffFormInventoryItem> itemList = inventoryItemService.queryItemByHead(commHead);
        //需要排除的提单+提单行项目set
        Set<String> excludeSet = itemList.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getSapDelvNo()) && StringUtils.isNotEmpty(item.getDelvNoItem()))
                .map(item -> item.getSapDelvNo() + AcrcConstant.STR_CONNECTOR + item.getDelvNoItem())
                .collect(Collectors.toSet());

        if (CollUtil.isNotEmpty(inBatchList)) {
            // 使用Stream API从inBatchList中排除匹配的项
            List<AcrcFormSapData> filteredList = inBatchList.stream()
                    .filter(data -> {
                        // 使用Set快速检查bolNo和bolItem的组合是否存在于排除列表中
                        String key = data.getBolNo() + AcrcConstant.STR_CONNECTOR + data.getBolItemNo();
                        //排除调整单的
                        return !excludeSet.contains(key);
                    }).toList();

            if (CollUtil.isNotEmpty(filteredList)) {
                // 如果inBatchList有数据，先加入
                list.addAll(filteredList);
            }
        }

        // 查询待对账数据中可用来盘盈亏的数据
        BaseBatchVO filter = new BaseBatchVO();
        filter.setSalesOrg(saleOrg);
        filter.setCust(cust);
        filter.setBu(bu);
        filter.setJudgePgiDate(0);
        //排除拆分剩余的数据
        filter.setExcludeSplit(true);
        filter.setBukrs(commHead.getBukrs());

        // 查询待对账数据并添加到outBatchList
        list.addAll(formSapDataService.querySapBasisData(filter));

        if (CollUtil.isNotEmpty(list)) {
            // 过滤查询条件
            String matnr = queryVO.getMatnr();
            String maktx = queryVO.getMaktx();
            String bolNo = queryVO.getBolNo();

            // 按最新的系统发票日期往前查询500条数据
            return list.stream()
                    .filter(item ->
                                    (StringUtils.isEmpty(matnr) || matnr.equals(item.getMrtl())) &&
                                            (StringUtils.isEmpty(maktx) ||
                                                    (StringUtils.isNotEmpty(item.getMrtlTxt()) && item.getMrtlTxt().contains(maktx))) &&
                                            (StringUtils.isEmpty(bolNo) || bolNo.equals(item.getBolNo())) &&
                                            //开票日期不为空
                                            ObjectUtil.isNotEmpty(item.getInvoiceDate()) &&
                                            //排除借贷项的:开票类型20和21结尾
                                            (StringUtils.isNotEmpty(item.getInvoiceType()) && !item.getInvoiceType().endsWith(AcrcConstant.INVOICE_TYPE_SUFFIX_CREDIT)
                                                    && !item.getInvoiceType().endsWith(AcrcConstant.INVOICE_TYPE_SUFFIX_DEBIT)) &&
                                            //获取正常订单类型的10或11结尾
                                            (StringUtils.isNotEmpty(item.getOrderType()) && (item.getOrderType().endsWith("10")
                                                    || item.getOrderType().endsWith("11") || item.getOrderType().endsWith("13")
                                                    || item.getOrderType().endsWith("14")))
//                                    //136609 排除调整单的 2024-10-22 15:22:33-ymr
//                                    && !AcrcConstant.DATA_TYPE_FLAG_TZ.equals(item.getDataTypeFlag())
                    )
                    .sorted(Comparator.comparing(AcrcFormSapData::getInvoiceDate, Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(500).toList();
        }
        return Collections.emptyList();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public R<Boolean> submitForm(String businessId, List<DiffFormInventoryItem> data) throws Exception {
        //删除之前数据，保存前端传来的最新的
        inventoryItemService.deleteByBusinessId(businessId);
        if (inventoryItemService.saveOrUpdateBatch(data)) {
            IDiffFormInventoryService inventoryService = (IDiffFormInventoryService) AopContext.currentProxy();
            return inventoryService.startProcess(businessId);
        } else {
            return R.ok(false, MessageUtil.getMessage(SAVE_FAILED));
        }
    }

    @Override
    public String checkFlowEvent(String businessId, String action) {
        log.error("checkForCancelOrDele参数 {}-{}", businessId, action);
        //盘盈亏删除草稿和作废校验
        CommCcpHead head = commHeadService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isNotEmpty(head)) {
            String batchNo = head.getBatchNo();
            //1、判断对应的批次是否在执行后台job
            boolean isJobLocked = BatchFormUtils.isJobLocked(batchNo);
            if (isJobLocked) {
                log.error("checkForCancelOrDele {} isJobLocked true", businessId);
                return "单据" + businessId + "对应的批次正在后台运行中，无法处理，请5分钟之后再尝试!";
            }
            if (ProcessConstants.Action.CANCEL.getState().equals(action)) {
                //2、作废流程校验
                List<DiffFormInventoryItem> itemList = inventoryItemService.searchByBusinessId(businessId);
                if (CollUtil.isNotEmpty(itemList)) {
                    boolean existVoucher = itemList.stream()
                            .anyMatch(item -> StringUtils.isNotEmpty(item.getSapDelvNo()) ||
                                    StringUtils.isNotEmpty(item.getSapSalesOrder()) ||
                                    StringUtils.isNotEmpty(item.getSapSysInvoice()));
                    if (existVoucher) {
                        return "单据" + businessId + "SAP已产生凭证，不允许作废！";
                    }
                }
            }
        }

        return AcrcConstant.EMPTY_STRING;
    }

    /**
     * @MethodName: inventoryResultJoinBatch
     * @Description: 盘盈亏结果批量关联对账批次
     * @Author: yangmingrui
     * @Date: 2024/5/20 13:50
     * @param: list
     */
    private void inventoryResultJoinBatch(List<DiffFormInventoryItem> list) {
        //盘盈亏返回提单、订单、系统发票后(即返回结果为S)，直接加入指定批次
        log.info("盘盈亏结果批量关联对账批次,{}", list.toString());
        try {
            List<DiffFormInventoryItem> sucessList = list.stream().filter(
                    obj -> StacConstant.COMM_RESULT_S.equals(obj.getSapStatus())).toList();
            if (CollUtil.isNotEmpty(sucessList)) {
                //SAP返回的list中没有单据号
                Long itemId = sucessList.getFirst().getId();
                List<DiffFormInventoryItem> itemList = inventoryItemService.list(
                        new LambdaQueryWrapper<DiffFormInventoryItem>()
                                .eq(DiffFormInventoryItem::getId, itemId));
                if (CollUtil.isEmpty(itemList)) {
                    return;
                }
                Map<Long, String> vnMap = itemList.stream()
                        .collect(Collectors.toMap(
                                DiffFormInventoryItem::getId,
                                DiffFormInventoryItem::getVirtualNo,
                                (oldValue, newValue) -> newValue
                        ));
                String businessId = itemList.getFirst().getBusinessId();
                CommCcpHead head = commHeadService.searchHeadByBusinessId(businessId);
                if (ObjectUtil.isEmpty(head)) {
                    return;
                }
                BaseBatchVO filter = new BaseBatchVO();
                String batchNo = head.getBatchNo();
                String saleOrg = head.getSalesOrg();
                String cust = head.getCustomer();
                String bu = head.getBu();
                String bukrs = head.getBukrs();
                filter.setSalesOrg(saleOrg);
                filter.setCust(cust);
                filter.setBu(bu);
                filter.setJudgePgiDate(1);
                filter.setBukrs(bukrs);
                List<AcrcFormSapData> sapBasisList = formSapDataService.querySapDataByIdoc(filter);
                //处理物料转换
                if (CollUtil.isNotEmpty(sapBasisList)) {
                    BatchFormUtils.convertMatUnit(filter, sapBasisList, false);
                    AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
                    batchHead.setBatchNo(batchNo);
                    batchHead.setSalesOrg(saleOrg);
                    batchHead.setCust(cust);
                    batchHead.setBu(bu);
                    //处理数据盘盈亏数据加入对账批次
                    List<AcrcFormSapData> saveList = new ArrayList<>();
                    for (DiffFormInventoryItem item : sucessList) {
                        Long id = item.getId();
                        String bolNo = item.getSapDelvNo();
                        AcrcFormSapData sapData = sapBasisList.stream().filter(
                                obj -> StringUtils.equals(bolNo, obj.getBolNo())).findFirst().orElse(null);
                        if (ObjectUtil.isNotEmpty(sapData)) {
                            String virtualNo = vnMap.get(id);
                            log.info("盘盈亏处理提单{}，虚拟单号{}", bolNo, virtualNo);
                            sapData.setBatchNo(batchNo);
                            sapData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                            sapData.setVirtualNo(virtualNo);
                            sapData.setMtchKey(virtualNo);
                            sapData.setGroupNo(NumberUtil.parseInt(virtualNo));
                            saveList.add(sapData);
                        }
                    }
                    //保存数据
                    if (CollUtil.isNotEmpty(saveList)) {
                        List<AcrcFormSapData> splitList = saveList.stream().filter(
                                obj -> null == obj.getId() && 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                        formSapDataService.coverSapData(saveList);
                        //同步处理对账记录
                        BatchFormUtils batchFormUtils = new BatchFormUtils();
                        batchFormUtils.disposeAcctAndSplitRecord(true, batchHead, saveList, splitList);
                        //重新匹配数据
                        List<String> msgList = new ArrayList<>();
                        bizLogicService.matchDataByBatchNo(batchNo, msgList, false, null, null, false);
                    }
                }
            }
        } catch (Exception e) {
            log.error("盘盈亏结果批量关联对账批次失败,失败原因{}！", e.toString());
        }
    }

    /**
     * @MethodName: hasInProcessInventory
     * @Description: 判断是否有处理中的盘盈亏单据
     * @Author: yangmingrui
     * @Date: 2024/5/22 19:59
     * @param: head
     * @param: list
     * @return: java.util.List<java.lang.String>
     */
    private List<String> hasInProcessInventory(CommCcpHead head, List<DiffFormInventoryItem> list) {
        List<String> validateList = new ArrayList<>();
        //获取当前单据提单号
        List<String> delvNoList = list.stream().map(DiffFormInventoryItem::getDelvNo).toList();
        //获取相同提单号的盘盈亏行项目信息
        List<DiffFormInventoryItem> sameDelvoList = inventoryItemService.searchByDelvo(delvNoList);
        //获取比当前单据更早的盘盈亏单据抬头
        List<CommCcpHead> earlyHead = commHeadService.queryinventoryHead(head.getCreateTime());
        if (CollUtil.isNotEmpty(sameDelvoList) && CollUtil.isNotEmpty(earlyHead)) {
            List<String> earlyHeadMap = earlyHead.stream().map(CommCcpHead::getBusinessId).toList();
            //获取流程状态
            Map<String, String> statusMap = BatchFormUtils.getProcStatus(earlyHeadMap);
            //过滤掉作废的和审批完成的
            earlyHeadMap = earlyHeadMap.stream().filter(
                    obj -> !ProcessConstants.Status.CANCELED.getState().equals(statusMap.get(obj))
                            && !ProcessConstants.Status.COMPLETED.getState().equals(statusMap.get(obj))
            ).toList();
            if (CollUtil.isNotEmpty(earlyHeadMap)) {
                Map<String, List<DiffFormInventoryItem>> sameDelvoMap = sameDelvoList.stream()
                        .collect(Collectors.groupingBy(obj -> obj.getDelvNo() + AcrcConstant.STR_CONNECTOR + obj.getDelvNoItem()));
                if (ObjectUtil.isNotEmpty(sameDelvoMap)) {
                    for (DiffFormInventoryItem item : list) {
                        String bolNo = item.getDelvNo();
                        String bolItem = item.getDelvNoItem();
                        String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItem;
                        if (sameDelvoMap.containsKey(key)) {
                            List<DiffFormInventoryItem> tmpList = sameDelvoMap.get(key);
                            if (CollUtil.isNotEmpty(tmpList)) {
                                for (DiffFormInventoryItem tmp : tmpList) {
                                    String sapStatus = tmp.getSapStatus();
                                    String businessId = tmp.getBusinessId();
                                    //判断是否是之前的单据并且是处理中的
                                    if ((StringUtils.isEmpty(sapStatus) || InventoryConstant.SAP_WS_STATUS_PROCESSING.equals(sapStatus))
                                            && earlyHeadMap.contains(businessId)) {
                                        validateList.add(key + "-" + businessId);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return validateList;
    }
}
