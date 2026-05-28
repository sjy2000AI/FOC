package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormAttachment;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionHead;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.StacBillFeeDto;
import cn.wilmar.acrc.domain.dto.StacResultMsg;
import cn.wilmar.acrc.domain.vo.PaymentCollectionCustVO;
import cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.rabbitmq.StartPaymentCollectionProducer;
import cn.wilmar.acrc.service.IAcrcFormAttachmentService;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionHeadService;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionInvoiceService;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionZkService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IHandleStacBillFeeService;
import cn.wilmar.acrc.service.IPaymentCollectionService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.service.IStacFormPayDetailService;
import cn.wilmar.acrc.service.IStacFormProcService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import cn.wilmar.acrc.util.PaymentCollectionUtils;
import cn.wilmar.acrc.util.StacUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqPaymentCollectionConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.alibaba.excel.util.BooleanUtils;
import com.alibaba.nacos.common.utils.MD5Utils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: PaymentCollectionServiceImpl
 * @Description: 回款明细获取流程服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 10:06
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 10:06
 * @Comments: 回款明细获取流程服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class PaymentCollectionServiceImpl implements IPaymentCollectionService {

    private final ICommCcpHeadService commCcpHeadService;
    private final IAcrcFormPaymentCollectionHeadService headService;
    private final IAcrcFormPaymentCollectionInvoiceService invoiceService;
    private final IAcrcFormPaymentCollectionZkService zkService;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormAttachmentService attachmentService;
    private final IProcessService processService;
    private final StartPaymentCollectionProducer startPaymentCollectionProducer;
    private final IHandleStacBillFeeService handleStacBillFeeService;
    private final IAcrcFormRuleService ruleService;

    @Autowired
    public PaymentCollectionServiceImpl(ICommCcpHeadService commCcpHeadService,
                                        IAcrcFormPaymentCollectionHeadService headService,
                                        IAcrcFormPaymentCollectionInvoiceService invoiceService,
                                        IAcrcFormPaymentCollectionZkService zkService,
                                        IAcrcMdmService acrcMdmService,
                                        IAcrcFormAttachmentService attachmentService,
                                        IProcessService processService,
                                        StartPaymentCollectionProducer startPaymentCollectionProducer,
                                        IHandleStacBillFeeService handleStacBillFeeService,
                                        IAcrcFormRuleService ruleService) {
        this.commCcpHeadService = commCcpHeadService;
        this.headService = headService;
        this.invoiceService = invoiceService;
        this.zkService = zkService;
        this.acrcMdmService = acrcMdmService;
        this.attachmentService = attachmentService;
        this.processService = processService;
        this.startPaymentCollectionProducer = startPaymentCollectionProducer;
        this.handleStacBillFeeService = handleStacBillFeeService;
        this.ruleService = ruleService;
    }

    @Slave
    @Override
    public PaymentCollectionFormVO getForm(String businessId) {
        if(StringUtils.isEmpty(businessId)){
            return null;
        }

        PaymentCollectionFormVO formVO = new PaymentCollectionFormVO();
        AcrcFormPaymentCollectionHead bizHead = headService.getOne(new LambdaQueryWrapper<AcrcFormPaymentCollectionHead>()
                .eq(AcrcFormPaymentCollectionHead::getBusinessId, businessId));
        formVO.setBizHead(bizHead);

        CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        int isFssc = NumberUtil.nullToZero(PaymentCollectionUtils.isToFssc(businessId, bizHead.getInforSources()));
        if(1 == isFssc){
            commHead.setBusinessType(AcrcProcTypeEnum.AR1001.getProcType());
            commHead.setBusinessTypeTxt(AcrcProcTypeEnum.AR1001.getProcTypeDesc());
        }else{
            commHead.setBusinessType(AcrcProcTypeEnum.AR1002.getProcType());
            commHead.setBusinessTypeTxt(AcrcProcTypeEnum.AR1002.getProcTypeDesc());
        }
        formVO.setCommHead(commHead);

        List<AcrcFormPaymentCollectionInvoice> invoiceList = invoiceService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                .eq(AcrcFormPaymentCollectionInvoice::getBusinessId, businessId));
        formVO.setInvoiceList(invoiceList);
        List<AcrcFormPaymentCollectionZk> zkList = zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getBusinessId, businessId));
        formVO.setZkList(zkList);
        return formVO;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean deleteFormById(String businessId) {
        return commCcpHeadService.remove(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getBusinessId, businessId))
                && headService.remove(new LambdaQueryWrapper<AcrcFormPaymentCollectionHead>()
                .eq(AcrcFormPaymentCollectionHead::getBusinessId, businessId))
                && invoiceService.remove(new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                .eq(AcrcFormPaymentCollectionInvoice::getBusinessId, businessId))
                && zkService.remove(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getBusinessId, businessId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean deleteDraft(List<String> busIdList) {
        return commCcpHeadService.remove(new LambdaQueryWrapper<CommCcpHead>()
                .in(CommCcpHead::getBusinessId, busIdList))
                && headService.remove(new LambdaQueryWrapper<AcrcFormPaymentCollectionHead>()
                .in(AcrcFormPaymentCollectionHead::getBusinessId, busIdList))
                && invoiceService.remove(new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                .in(AcrcFormPaymentCollectionInvoice::getBusinessId, busIdList))
                && zkService.remove(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .in(AcrcFormPaymentCollectionZk::getBusinessId, busIdList));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto updateForm(String nodeType, PaymentCollectionFormVO formVO) {
        if (ObjectUtil.isEmpty(formVO)) {
            throw new ServiceException("表单数据为空!");
        }

        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead commHead = formVO.getCommHead();

        // 判断是否需要分组处理（首次保存，没有businessId）
        boolean needGroup = ObjectUtil.isEmpty(commHead) || StringUtils.isEmpty(commHead.getBusinessId());

        if (needGroup) {
            // 字段填充
            fillFields(formVO);
            //校验
            String checkStr = checkForUpdate(formVO);
            if(StringUtils.isNotEmpty(checkStr)){
                throw new ServiceException(checkStr);
            }
            List<PaymentCollectionFormVO> formList = groupByBizKey(formVO);

            if (CollUtil.isNotEmpty(formList)) {
                int count = 0;
                for (PaymentCollectionFormVO form : formList) {
                    form.setIsFromStac(formVO.getIsFromStac());
                    form.setStacBusinessId(formVO.getStacBusinessId());
                    if (processSingleForm(nodeType, form, count == 0, commFormSaveRespDto)) {
                        count++;
                    } else {
                        handleSaveFailure();
                    }
                }
            }
        } else {
            // 字段填充
            fillFields(formVO);
            if (processSingleForm(nodeType, formVO, true, commFormSaveRespDto)) {
                return commFormSaveRespDto;
            } else {
                handleSaveFailure();
            }
        }

        return commFormSaveRespDto;
    }

    /**
     * 处理单个表单的保存和草稿创建
     * @param nodeType 节点类型
     * @param form     表单数据
     * @param isFirst  是否是第一个表单（用于设置businessId）
     * @param respDto  响应DTO
     * @return 是否处理成功
     */
    private boolean processSingleForm(String nodeType, PaymentCollectionFormVO form,
                                      boolean isFirst, CommFormSaveRespDto respDto) {
        // 保存表单
        if (!saveSingleForm(false, form)) {
            log.error("回款明细获取流程表单更新失败!");
            return false;
        }

        // 保存草稿
        if (saveDraft(nodeType, form)) {
            if (isFirst) {
                respDto.setBusinessId(form.getCommHead().getBusinessId());
            }
            return true;
        } else {
            log.error("回款明细获取流程表单更新失败!");
            return false;
        }
    }

    /**
     * 保存草稿
     *
     * @param nodeType 节点类型
     * @param form     表单数据
     * @return 是否保存成功
     */
    private boolean saveDraft(String nodeType, PaymentCollectionFormVO form) {
        // 首次提交流程才需要保存草稿
        CommCcpHead commHead = form.getCommHead();
        if (ObjectUtil.isNotEmpty(commHead)) {
            commHead.setBusinessType(null);
            commHead.setBusinessTypeTxt(null);
        }
        if (OaNodeType.CREATE.getCode().equals(nodeType) &&
                StringUtils.isEmpty(commHead.getFlowInstanceId())) {
            return processService.saveDraft(commHead, ProcessConstants.Status.APPL.getState());
        } else {
            return processService.saveDraft(commHead, ProcessConstants.Status.IN_PROCESS.getState());
        }
    }

    /**
     * 处理保存失败的情况
     */
    private void handleSaveFailure() {
        // 设置事务回滚
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        throw new ServiceException("回款明细获取流程表单更新失败!");
    }

    private boolean saveSingleForm(boolean isSubmit, PaymentCollectionFormVO formVO) {
        CommCcpHead commHead = formVO.getCommHead();
        AcrcFormPaymentCollectionHead bizHead = formVO.getBizHead();
        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVO.getInvoiceList();
        List<AcrcFormPaymentCollectionZk> zkList = formVO.getZkList();
        String stacBusinessId = formVO.getStacBusinessId();

        //判断是否是第一次保存
        boolean firstTime = false;

        if (ObjectUtil.isEmpty(commHead) || StringUtils.isEmpty(commHead.getBusinessId())) {
            firstTime = true;
        }
        boolean headRs = true;
        boolean bizHeadRs = true;
        boolean rs1 = true, rs2 = true;
        if (firstTime) {
            List<AcrcFormPaymentCollectionInvoice> convertList = new ArrayList<>();
            List<StacFormRvDetail> updateRvList = new ArrayList<>();
            Map<String, StacFormRvDetail> mtchRvMap = new HashMap<>();
            commHead = PaymentCollectionUtils.genCommHead(formVO);
            formVO.setCommHead(commHead);
            String businessId = commHead.getBusinessId();
            bizHead = PaymentCollectionUtils.genBizHead(businessId, invoiceList, zkList);
            bizHead.setFromStacFlag(BooleanUtils.isTrue(formVO.getIsFromStac()) ? 1 : 0);
            bizHead.setStacBusinessId(stacBusinessId);
            formVO.setBizHead(bizHead);

            if (ObjectUtil.isNotEmpty(commHead)) {
                commHead.setBusinessType(null);
                commHead.setBusinessTypeTxt(null);
                headRs = commCcpHeadService.saveOrUpdate(commHead);
            }

            if (ObjectUtil.isNotEmpty(bizHead)) {
                bizHeadRs = headService.saveOrUpdate(bizHead);
            }

            if (CollUtil.isNotEmpty(invoiceList)) {
                for (AcrcFormPaymentCollectionInvoice item : invoiceList) {
                    item.setBusinessId(businessId);
                    item.setStacBusinessId(stacBusinessId);
                    String strKey = String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getKkber());

                    StacFormRvDetail mtchRv = null;
                    if (mtchRvMap.containsKey(strKey)) {
                        mtchRv = mtchRvMap.get(strKey);
                        item.setSubProcBusid(mtchRv.getSubProcBusid());
                        convertList.add(item);
                    } else {
                        //汇总发票总金额
                        BigDecimal invoiceTotalAmount = invoiceList.stream().filter(obj -> strKey.equals(
                                String.join(AcrcConstant.STR_CONNECTOR, obj.getSalesOrg(), obj.getCust(), obj.getKkber()))).map(
                                obj -> 0 == NumberUtil.nullToZero(obj.getClearAmount()).compareTo(BigDecimal.ZERO) ?
                                        NumberUtil.nullToZero(obj.getVatAmount()) :
                                        NumberUtil.nullToZero(obj.getClearAmount())
                        ).reduce(BigDecimal.ZERO, BigDecimal::add);
                        //汇总账扣总金额
                        BigDecimal zkTotalAmount = BigDecimal.ZERO;
                        if (CollUtil.isNotEmpty(zkList)) {
                            zkTotalAmount = zkList.stream().filter(obj -> strKey.equals(
                                    String.join(AcrcConstant.STR_CONNECTOR, obj.getSalesOrg(), obj.getCust(), obj.getKkber()))).map(
                                    obj -> NumberUtil.nullToZero(obj.getDeductionAmount())
                            ).reduce(BigDecimal.ZERO, BigDecimal::add);
                        }
                        //回款金额汇总
                        BigDecimal totalAmount = invoiceTotalAmount.add(zkTotalAmount);
                        mtchRv = getMtchedRv(stacBusinessId, totalAmount, item);
                        if (ObjectUtil.isNotEmpty(mtchRv)) {
                            String subProcBizId = StacUtil.genStacRefBusId(mtchRv, StacConstant.SEARCH_HIS_FLAG_TRUE, StacConstant.INDEX);
                            mtchRv.setSubProcBusid(subProcBizId);
                            item.setSubProcBusid(subProcBizId);
                            mtchRvMap.put(strKey, mtchRv);
                            updateRvList.add(mtchRv);
                            convertList.add(item);
                        }
                    }
                }
            }
            if (CollUtil.isNotEmpty(zkList)) {
                for (AcrcFormPaymentCollectionZk item : zkList) {
                    item.setBusinessId(businessId);
                    item.setStacBusinessId(stacBusinessId);
                    String strKey = String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getKkber());
                    if (mtchRvMap.containsKey(strKey)) {
                        StacFormRvDetail mtchRv = mtchRvMap.get(strKey);
                        item.setSubProcBusid(mtchRv.getSubProcBusid());
                    }
                }
            }

            if (CollUtil.isNotEmpty(updateRvList)) {
                IStacFormRvDetailService rvDetailService = SpringUtils.getBean(IStacFormRvDetailService.class);
                rs1 = rvDetailService.saveOrUpdateBatch(updateRvList);
            }
            if (CollUtil.isNotEmpty(convertList)) {
                IStacFormPayDetailService payDetailService = SpringUtils.getBean(IStacFormPayDetailService.class);
                rs2 = payDetailService.saveOrUpdateBatch(StacUtil.convertZkInvoiceToPayDetail(convertList));
            }
        }

        boolean invoiceRs = true;
        if (CollUtil.isNotEmpty(invoiceList)) {
            invoiceRs = invoiceService.saveOrUpdateBatch(invoiceList);
        }

        boolean zkRs = true;
        if (CollUtil.isNotEmpty(zkList)) {
            zkRs = zkService.saveOrUpdateBatch(zkList);
        }

        if (rs1 && rs2 && headRs && bizHeadRs && invoiceRs && zkRs) {
            return true;
        } else {
            log.error("回款明细获取流程表单更新失败!");
            //设置事务回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return false;
        }
    }

    @Override
    public void exportInvoiceData(HttpServletResponse response, String businessId, List<TableColumn> cols) {
        List<AcrcFormPaymentCollectionInvoice> invoiceList = invoiceService.list(
                new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                        .eq(AcrcFormPaymentCollectionInvoice::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(invoiceList)) {
            //处理描述字段
            PaymentCollectionUtils.convertDesc(true, invoiceList, null);
        }
        EasyExcelUtil<AcrcFormPaymentCollectionInvoice> excelUtil = new EasyExcelUtil<>(AcrcFormPaymentCollectionInvoice.class);
        excelUtil.exportEasyExcelWithHeaders(response, invoiceList, cols, "回款发票明细");
    }

    @Override
    public void exportZkData(HttpServletResponse response, String businessId, List<TableColumn> cols) {
        List<AcrcFormPaymentCollectionZk> zkList = zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(zkList)) {
            //处理描述字段
            PaymentCollectionUtils.convertDesc(true, null, zkList);
        }
        EasyExcelUtil<AcrcFormPaymentCollectionZk> excelUtil = new EasyExcelUtil<>(AcrcFormPaymentCollectionZk.class);
        excelUtil.exportEasyExcelWithHeaders(response, zkList, cols, "回款账扣明细");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto submitForm(String nodeType, PaymentCollectionFormVO formVO) {

        List<AcrcFormPaymentCollectionZk> zkList = formVO.getZkList();
        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVO.getInvoiceList();
        if(CollUtil.isEmpty(zkList) && CollUtil.isEmpty(invoiceList)){
            throw new ServiceException("账扣明细和发票明细都为空，不能提交！");
        }
        //字段填充
        fillFields(formVO);

        String checkStacStr = checkFromStac(formVO);
        if (StringUtils.isNotEmpty(checkStacStr)) {
            throw new ServiceException(checkStacStr);
        }

        // 先保存表单，再提交流程
        if (saveSingleForm(true, formVO)) {
            CommCcpHead commHead = formVO.getCommHead();
            String businessId = commHead.getBusinessId();
            //如果是明细至共享的，有账扣数据，需要触发账扣处理流程
            Integer isToFssc = PaymentCollectionUtils.isToFssc(businessId, null);
            if (null != isToFssc && 1 == isToFssc && !SpringUtils.getAopProxy(this).triggerZkHandleProc(businessId)) {
                throw new ServiceException("触发账扣费用处理流程失败!");
            }
            //校验数据
            String checkStr = SpringUtils.getAopProxy(this).checkForSubmit(businessId);
            if (StringUtils.isNotEmpty(checkStr)) {
                throw new ServiceException(checkStr);
            }
            boolean flag = true;
            //首次提交流程，nodeType=0并且流程号为空
            if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(commHead.getFlowInstanceId())) {
                //业务员
                List<String> approvers = new ArrayList<>();
                if (StringUtils.isNotEmpty(commHead.getSaleEmployees())) {
                    approvers.add(commHead.getSaleEmployees());
                }
                flag = processService.startProc(commHead, approvers);
            } else {
                flag = processService.resubmit(businessId);
            }
            if (flag) {
                CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
                commFormSaveRespDto.setBusinessId(commHead.getBusinessId());
                return commFormSaveRespDto;
            }
        }
        throw new ServiceException("回款明细获取流程提交失败!");
    }

    @Override
    public CommFormSaveRespDto batchTriggerProc(String nodeType, PaymentCollectionFormVO formVO) {
        String checkStacStr = checkFromStac(formVO);
        if (StringUtils.isNotEmpty(checkStacStr)) {
            throw new ServiceException(checkStacStr);
        }
        //字段填充
        fillFields(formVO);
        List<PaymentCollectionFormVO> formList = groupByBizKey(formVO);
        if (CollUtil.isEmpty(formList)) {
            throw new ServiceException("表单数据为空!");
        }

        CommFormSaveRespDto firstResult = SpringUtils.getAopProxy(this).submitForm(nodeType, formList.getFirst());
        //除第一个之外的，要通过循环处理
        if (formList.size() > 1) {
            for (PaymentCollectionFormVO form : formList.subList(1, formList.size())) {
                form.setNodeType(nodeType);
                RabbitmqMessageEntity<PaymentCollectionFormVO> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(form);
                messageEntity.setRoutingKey(RabbitmqPaymentCollectionConfig.ROUTING_KEY_START_PROC);
                startPaymentCollectionProducer.sendTriggerProcMsg(messageEntity);
            }
        }
        return firstResult;
    }

    @Override
    public String checkForSubmit(String businessId) {
        /*
         * 提交流程校验
         * ①必填性校验：【发票明细】金税发票号与结算单号二者必填其一，销售组织、事业部、客户不能为空
         * 【账扣明细】均为空值是不做校验，若任一字段有值，则校验该行账单扣费名称、扣费金额（含税）、销售组织、事业部、客户必须有值
         * ②记录同一销售组织+信贷范围+客户下的发票明细和账扣明细汇总金额，及该金额对应的明细数据
         * 记录字段：发票明细：销售组织、信贷范围、客户、金税发票号、结算单号、发票金额（含税）、是否部分清账、清账金额
         * 账扣明细：销售组织、信贷范围、客户、序号、账单扣费名称、扣费金额（含税）
         * 注意：当“是否部分清账”为“是”时，RV单金额匹配回款金额时，发票金额取清账金额，当“是否部分清账”为“否”或者空值时，发票金额取原发票金额（含税）
         * 例如：回款明细单号 SD202508AR12000001SDSO810121010564，总金额120000，关联的发票明细及账扣明细，用于后续匹配清账数据
         * ③提交时根据销售组织+事业部+客户的清账规则-回款明细信息来源判断审批链：客户回款明细至共享，直接归档；客户回款明细至业务，流转至共享中心审核
         * ④重复性校验：若识别到上传附件与前期已上传完全一致的数据（文件名称+文件修改日期完全一致），则报错提醒：该数据系统中已存在
         * ⑤【账扣明细】中销售组织、客户、事业部需与【发票明细】中销售组织、客户、事业部完全一致，若存在不一致弹框报错
         */

        CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isNotEmpty(commHead)) {
            AcrcRuleForm ruleForm = ruleService.queryRuleFormByBusKey(commHead.getSalesOrg(),
                    commHead.getBu(),
                    commHead.getCustomer());
            if (ObjectUtil.isEmpty(ruleForm)) {
                throw new ServiceException("该客户未上线3.0");
            }
        }

        //校验发票明细
        List<AcrcFormPaymentCollectionInvoice> invoiceList = invoiceService.list(
                new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                        .eq(AcrcFormPaymentCollectionInvoice::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(invoiceList)) {
            if (invoiceList.stream().anyMatch(item ->
                    StringUtils.isEmpty(item.getVatNum()) && StringUtils.isEmpty(item.getDocNo()))) {
                throw new ServiceException("发票明细金税发票号与结算单号二者必填其一！");
            }
            if (invoiceList.stream().anyMatch(item ->
                    StringUtils.isEmpty(item.getSalesOrg()) || StringUtils.isEmpty(item.getBu()) || StringUtils.isEmpty(item.getCust()))) {
                throw new ServiceException("发票明细销售组织、事业部、客户不能为空！");
            }
            //如果partClear==1，校验清账金额clearAmount不能大于金额（如果sapVatAmount则不能大于sapVatAmount，否则不能大于vatAmount）

            if (invoiceList.stream().anyMatch(item -> {
                if (null == item.getPartStac() || 0 == item.getPartStac()) {
                    return false;
                }
                BigDecimal clearAmount = NumberUtil.nullToZero(item.getClearAmount());
                BigDecimal sapVatAmount = NumberUtil.nullToZero(item.getSapVatAmount());
                BigDecimal vatAmount = NumberUtil.nullToZero(item.getVatAmount());
                BigDecimal compareAmt = 0 == sapVatAmount.compareTo(BigDecimal.ZERO) ? vatAmount : sapVatAmount;
                return null != clearAmount && clearAmount.compareTo(compareAmt) > 0;
            })) {
                throw new ServiceException("清账金额不能大于发票金额！");
            }
        }

        //校验账扣明细:若任一字段有值，则校验该行账单扣费名称、扣费金额（含税）、销售组织、事业部、客户必须有值
        List<AcrcFormPaymentCollectionZk> zkList = zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(zkList)) {
            if (zkList.stream().anyMatch(item ->
                    (StringUtils.isNotEmpty(item.getDeductionName()) || null != item.getDeductionAmount()
                            || StringUtils.isNotEmpty(item.getDocNo()) || StringUtils.isNotEmpty(item.getDeductionNo())
                            || StringUtils.isNotEmpty(item.getDeductionRemark()) || StringUtils.isNotEmpty(item.getStoreName())
                            || StringUtils.isNotEmpty(item.getDeductionInterval()) || StringUtils.isNotEmpty(item.getSalesOrg())
                            || StringUtils.isNotEmpty(item.getKkber()) || StringUtils.isNotEmpty(item.getCust())
                            || StringUtils.isNotEmpty(item.getBu()))
                            && (StringUtils.isEmpty(item.getDeductionName()) || null == item.getDeductionAmount() ||
                            StringUtils.isEmpty(item.getSalesOrg()) || StringUtils.isEmpty(item.getCust())
                            || StringUtils.isEmpty(item.getBu())))) {
                throw new ServiceException("账单扣费名称、扣费金额（含税）、销售组织、事业部、客户不能为空！");
            }
        }

        Integer isToFssc = PaymentCollectionUtils.isToFssc(businessId, null);
        if (null == isToFssc) {
            throw new ServiceException("回款明细信息来源不是明细至共享或者明细至业务的，不能提交！");
        }
        if (1 == isToFssc && CollUtil.isNotEmpty(zkList) && zkList.stream().anyMatch(
                obj -> StringUtils.isEmpty(obj.getZkBusinessId()))) {
            throw new ServiceException("所有账扣明细都需要触发账扣费用处理流程才能提交!");
        }
        return StringUtils.EMPTY;
    }

    private String checkForUpdate(PaymentCollectionFormVO formVo) {
        //保存只校验必填字段

        //校验发票明细
        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVo.getInvoiceList();
        if (CollUtil.isNotEmpty(invoiceList)) {
            if (invoiceList.stream().anyMatch(item ->
                    StringUtils.isEmpty(item.getVatNum()) && StringUtils.isEmpty(item.getDocNo()))) {
                return "发票明细金税发票号与结算单号二者必填其一！";
            }
            if (invoiceList.stream().anyMatch(item ->
                    StringUtils.isEmpty(item.getSalesOrg()) || StringUtils.isEmpty(item.getBu()) || StringUtils.isEmpty(item.getCust()))) {
                return "发票明细销售组织、事业部、客户不能为空！";
            }
        }

        //校验账扣明细:销售组织、事业部、客户必须有值
        List<AcrcFormPaymentCollectionZk> zkList = formVo.getZkList();
        if (CollUtil.isNotEmpty(zkList)) {
            if (zkList.stream().anyMatch(item ->
                    StringUtils.isEmpty(item.getSalesOrg()) || StringUtils.isEmpty(item.getCust()) || StringUtils.isEmpty(item.getBu()))) {
                return "账扣明细销售组织、事业部、客户不能为空！";
            }
        }

        return StringUtils.EMPTY;
    }

    @Override
    public String checkForReview(String businessId) {
        /*
         * 复核数据校验
         * ①必填性校验：【发票明细】金税发票号与结算单号二者必填其一，销售组织、事业部、客户不能为空
         * 【账扣明细】均为空值是不做校验，若任一字段有值，则校验该行账单扣费名称、扣费金额（含税）、销售组织、事业部、客户必须有值
         * ②后台记录同一销售组织+事业部+客户下的发票明细和账扣明细汇总金额，及该金额对应的明细数据
         * 例如：回款明细单号 SD202508AR12000001SDSO810121010564，总金额120000，关联的发票明细及账扣明细，用于后续匹配清账数据
         * ③提交时根据销售组织+事业部+客户的清账规则-回款明细信息来源判断审批链：客户回款明细至共享，直接归档；客户回款明细至业务，流转至共享中心审核；
         * 客户无明细，则报错：该客户为客户无明细，无需发起此流程
         * ④重复性校验：若识别到上传附件与前期已上传完全一致的数据（文件名称+文件修改日期完全一致），则报错提醒：该数据系统中已存在
         * ⑤【账扣明细】中销售组织、客户、事业部需与【发票明细】中销售组织、客户、事业部完全一致，若存在不一致弹框报错
         */

        //校验发票明细
        List<AcrcFormPaymentCollectionInvoice> invoiceList = invoiceService.list(
                new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                        .eq(AcrcFormPaymentCollectionInvoice::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(invoiceList)) {
            if (invoiceList.stream().anyMatch(item ->
                    StringUtils.isEmpty(item.getVatNum()) && StringUtils.isEmpty(item.getDocNo()))) {
                throw new ServiceException("发票明细金税发票号与结算单号二者必填其一！");
            }
            if (invoiceList.stream().anyMatch(item ->
                    StringUtils.isEmpty(item.getSalesOrg()) || StringUtils.isEmpty(item.getBu()) || StringUtils.isEmpty(item.getCust()))) {
                throw new ServiceException("发票明细销售组织、事业部、客户不能为空！");
            }
        }

        //校验账扣明细:若任一字段有值，则校验该行账单扣费名称、扣费金额（含税）、销售组织、事业部、客户必须有值
        List<AcrcFormPaymentCollectionZk> zkList = zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(zkList)) {
            if (zkList.stream().anyMatch(item ->
                    (StringUtils.isNotEmpty(item.getDeductionName()) || null != item.getDeductionAmount()
                            || StringUtils.isNotEmpty(item.getDocNo()) || StringUtils.isNotEmpty(item.getDeductionNo())
                            || StringUtils.isNotEmpty(item.getDeductionRemark()) || StringUtils.isNotEmpty(item.getStoreName())
                            || StringUtils.isNotEmpty(item.getDeductionInterval()) || StringUtils.isNotEmpty(item.getSalesOrg())
                            || StringUtils.isNotEmpty(item.getKkber()) || StringUtils.isNotEmpty(item.getCust())
                            || StringUtils.isNotEmpty(item.getBu()))
                            && (StringUtils.isEmpty(item.getDeductionName()) || null == item.getDeductionAmount() ||
                            StringUtils.isEmpty(item.getSalesOrg()) || StringUtils.isEmpty(item.getCust())
                            || StringUtils.isEmpty(item.getBu())))) {
                throw new ServiceException("账单扣费名称、扣费金额（含税）、销售组织、事业部、客户不能为空！");
            }
        }

        if (CollUtil.isEmpty(zkList) && CollUtil.isEmpty(invoiceList)) {
            throw new ServiceException("账扣明细和发票明细都为空，不能提交！");
        }

        //如果是明细至业务，有账扣数据，共享审核提交时需要触发账扣处理流程
        Integer isToFssc = PaymentCollectionUtils.isToFssc(businessId, null);
        if (null != isToFssc && 0 == isToFssc && !SpringUtils.getAopProxy(this).triggerZkHandleProc(businessId)) {
            throw new ServiceException("触发账扣费用处理流程失败!");
        }
        //triggerZkHandleProc会更新数据，需要重新获取
        zkList = zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getBusinessId, businessId));
        //TODO
//        if(null != isToFssc && 0 == isToFssc && CollUtil.isNotEmpty(zkList)
//                && zkList.stream().anyMatch(obj -> StringUtils.isEmpty(obj.getZkBusinessId()))){
//            throw new ServiceException("所有账扣明细都需要触发账扣费用处理流程才能提交!");
//        }
        return StringUtils.EMPTY;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean handleAttachment(String businessId, String operateType, MultipartFile file) {
        if (StringUtils.isEmpty(businessId) || StringUtils.isEmpty(operateType) || file == null) {
            return false;
        }

        String fileMd5 = null;
        try {
            fileMd5 = MD5Utils.md5Hex(file.getBytes());
        } catch (Exception e) {
            log.error("文件MD5计算失败!", e);
            throw new ServiceException("文件MD5计算失败!");
        }

        if (StringUtils.isEmpty(fileMd5)) {
            return false;
        }

        if (AcrcConstant.OP_TYPE_ADD.equals(operateType)) {
            //判断附件是否重复上传
            List<AcrcFormAttachment> dbList = attachmentService.list(new LambdaQueryWrapper<AcrcFormAttachment>()
                    .eq(AcrcFormAttachment::getFileMd5, fileMd5));
            if (CollUtil.isNotEmpty(dbList)) {
                String dbBusinessId = dbList.getFirst().getBusinessId();
                String msg = MessageFormat.format("附件已使用，不能重复上传!单据号{0}", dbBusinessId);
                throw new ServiceException(msg);
            }

            String originalFilename = file.getOriginalFilename();
            String suffix = StringUtils.isNotEmpty(originalFilename) && originalFilename.contains(".") ?
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : StringUtils.EMPTY;

            AcrcFormAttachment attachment = new AcrcFormAttachment();
            attachment.setBusinessId(businessId);
            attachment.setAttachmentFileName(originalFilename);
            attachment.setFileMd5(fileMd5);
            attachment.setFileSize(file.getSize());
            attachment.setFileType(file.getContentType());
            attachment.setSuffix(suffix);
            return attachmentService.save(attachment);
        } else if (AcrcConstant.OP_TYPE_DELE.equals(operateType)) {
            return attachmentService.remove(new LambdaQueryWrapper<AcrcFormAttachment>()
                    .eq(AcrcFormAttachment::getBusinessId, businessId)
                    .eq(AcrcFormAttachment::getFileMd5, fileMd5));
        }
        return false;
    }

    @Slave
    @Override
    public List<AcrcFormPaymentCollectionInvoice> getInvoiceByStacBizId(String stacBizId) {
        return invoiceService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                .eq(AcrcFormPaymentCollectionInvoice::getStacBusinessId, stacBizId));
    }

    @Slave
    @Override
    public List<AcrcFormPaymentCollectionZk> getZkByStacBizId(String stacBizId) {
        return zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getStacBusinessId, stacBizId));
    }

    @Override
    public boolean triggerZkHandleProc(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }
        CommCcpHead ar10Head = commCcpHeadService.searchHeadByBusinessId(businessId);
        List<AcrcFormPaymentCollectionZk> zkList = zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .eq(AcrcFormPaymentCollectionZk::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(zkList) &&
                zkList.stream().anyMatch(obj -> StringUtils.isEmpty(obj.getZkBusinessId()))) {
            List<AcrcFormPaymentCollectionZk> triggerZkList = zkList.stream().filter(
                    obj -> StringUtils.isEmpty(obj.getZkBusinessId())).collect(Collectors.toList());
            List<AcrcFormPaymentCollectionZk> updateList = new ArrayList<>();
            StacBillFeeDto data = new StacBillFeeDto();
            CommCcpHead commCcpHead = new CommCcpHead();
            BeanUtil.copyProperties(ar10Head, commCcpHead);
            commCcpHead.setId(null);
            commCcpHead.setBusinessId(null);
            commCcpHead.setFlowInstanceId(null);
            commCcpHead.setProcType(null);
            commCcpHead.setProcTypeTxt(null);
            commCcpHead.setBusinessType(null);
            commCcpHead.setBusinessTypeTxt(null);
            commCcpHead.setAttachmentId(null);
            commCcpHead.setAttachNum(null);
            commCcpHead.setProcStatus(null);
            commCcpHead.setPartStac(null);
            commCcpHead.setParentBusinessId(businessId);
            data.setCommCcpHead(commCcpHead);
            List<StacFormBillFeeItem> items = new ArrayList<>();
            for (AcrcFormPaymentCollectionZk zkItem : triggerZkList) {
                StacFormBillFeeItem item = new StacFormBillFeeItem();
                if (null != zkItem.getId()) {
                    // 赋值父id，用于初始记账成功后回写账扣凭证信息至回款明细获取流程
                    item.setParentId(zkItem.getId());
                }
                item.setDeductionName(zkItem.getDeductionName());
                item.setDeductionAmount(zkItem.getDeductionAmount());
                item.setStoreName(zkItem.getStoreName());
                item.setDeductionNo(zkItem.getDeductionNo());
                item.setDeductionInterval(zkItem.getDeductionInterval());
                item.setDeductionRemark(zkItem.getDeductionRemark());
                item.setDocNo(zkItem.getDocNo());
                item.setKkber(zkItem.getKkber());
                items.add(item);
            }
            data.setItems(items);
            String zkBusinessId = handleStacBillFeeService.createForm(data);
            triggerZkList.forEach(item -> item.setZkBusinessId(zkBusinessId));
            CollUtil.addAll(updateList, triggerZkList);
            if (CollUtil.isNotEmpty(updateList)) {
                zkService.updateBatchById(updateList);
            }
        }
        return true;
    }

    @Override
    public PaymentCollectionCustVO checkStacCust(PaymentCollectionFormVO formVO) {
        if (ObjectUtil.isEmpty(formVO) || CollUtil.isEmpty(formVO.getInvoiceList()) || CollUtil.isEmpty(formVO.getZkList())) {
            return null;
        }
        List<AcrcFormPaymentCollectionZk> zkList = formVO.getZkList();
        if (zkList.stream().noneMatch(item -> StringUtils.isEmpty(item.getStacCust()))) {
            return null;
        }
        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVO.getInvoiceList();

        //判断zkList中，stacCust为空的行， cust是否在invoiceList的cust中，如果不在，需要将invoiceList的cust返回让用户前端选择
        List<AcrcFormPaymentCollectionZk> tmpList = zkList.stream().filter(
                item -> StringUtils.isEmpty(item.getStacCust())).toList();
        int idx = 1;
        for (AcrcFormPaymentCollectionZk item : tmpList) {
            String zkKey = String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getKkber());
            if (invoiceList.stream().noneMatch(inv ->
                    zkKey.equals(String.join(AcrcConstant.STR_CONNECTOR, inv.getSalesOrg(), inv.getCust(), inv.getKkber())))) {
                PaymentCollectionCustVO vo = new PaymentCollectionCustVO();
                item.setCustTxt(acrcMdmService.queryCustomerName(item.getCust()));
                vo.setZkItem(item);
                List<MasterData> stacCustList = convertToMasterData(item.getSalesOrg(), invoiceList);
                vo.setStacCustList(stacCustList);
                vo.setCheckMsg("账扣明细序号" + idx + "：客户号不一致，请确认");
                idx++;
                return vo;
            }
        }
        return null;
    }

    List<MasterData> convertToMasterData(String salesOrg, List<AcrcFormPaymentCollectionInvoice> invoiceList) {
        List<String> custList = invoiceList.stream().filter(
                item -> salesOrg.equals(item.getSalesOrg())
                        && StringUtils.isNotEmpty(item.getCust())
        ).map(AcrcFormPaymentCollectionInvoice::getCust).distinct().toList();
        if (CollUtil.isEmpty(custList)) {
            throw new ServiceException("没有找到可选择的清账客户！");
        }
        List<MasterData> result = new ArrayList<>();
        custList.forEach(cust -> {
            MasterData masterData = new MasterData();
            masterData.setValue(cust);
            masterData.setLabel(acrcMdmService.queryCustomerName(cust));
            result.add(masterData);
        });
        return result;
    }

    /**
     * @MethodName: fillBu
     * @Description: 填充字段信息
     * @Author: yangmingrui
     * @Date: 2026/2/12 9:43
     * @param: formVO
     */
    void fillFields(PaymentCollectionFormVO formVO) {
        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVO.getInvoiceList();
        List<AcrcFormPaymentCollectionZk> zkList = formVO.getZkList();
        // 合并获取所有非空的kkber并去重
        Set<String> kkberSet = new HashSet<>();
        Optional.ofNullable(invoiceList).orElse(Collections.emptyList())
                .stream()
                .map(AcrcFormPaymentCollectionInvoice::getKkber)
                .filter(StringUtils::isNotEmpty)
                .forEach(kkberSet::add);

        Optional.ofNullable(zkList).orElse(Collections.emptyList())
                .stream()
                .map(AcrcFormPaymentCollectionZk::getKkber)
                .filter(StringUtils::isNotEmpty)
                .forEach(kkberSet::add);

        // 批量查询并设置
        Map<String, String> kkberBuMap = new HashMap<>();
        if (!kkberSet.isEmpty()) {
            kkberBuMap = acrcMdmService.queryYline(new ArrayList<>(kkberSet));
        }

        if (CollUtil.isNotEmpty(invoiceList)) {
            Map<String, List<StacFormPayDetail>> unClearMap = new HashMap<>();
            IAcrcFormStacService stacService = SpringUtils.getBean(IAcrcFormStacService.class);
            for (AcrcFormPaymentCollectionInvoice item : invoiceList) {
                item.setBu(kkberBuMap.get(item.getKkber()));

                String vatNum = item.getVatNum();
                if (StringUtils.isEmpty(vatNum)) {
                    continue;
                }

                String strKey = String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getKkber());

                // 从缓存获取，如果没有则查询
                List<StacFormPayDetail> payList = new ArrayList<>();
                if (unClearMap.containsKey(strKey)) {
                    payList = unClearMap.get(strKey);
                } else {
                    StacResultMsg msg = stacService.unClearVatInfo(item.getSalesOrg(), item.getCust(), item.getKkber());
                    if (StacConstant.COMM_RESULT_S.equals(msg.getEmType())) {
                        payList = msg.getPayDetailList();
                        if (CollUtil.isNotEmpty(payList)) {
                            unClearMap.put(strKey, payList);
                        }
                    }
                }

                // 查找匹配的 VAT 金额
                if (CollUtil.isNotEmpty(payList)) {
                    payList.stream()
                            .filter(pay -> vatNum.equals(pay.getInvoicenum()))
                            .findFirst()
                            .ifPresent(pay -> item.setSapVatAmount(pay.getWrbtrVat()));
                }
            }
        }
        if (CollUtil.isNotEmpty(zkList)) {
            for (AcrcFormPaymentCollectionZk item : zkList) {
                item.setBu(kkberBuMap.get(item.getKkber()));
            }
        }
    }

    /**
     * @MethodName: groupByBizKey
     * @Description: 按照业务主键分组：销售组织+客户+事业部
     * @Author: yangmingrui
     * @Date: 2026/2/14 9:37
     * @param: formVo
     * @return: java.util.List<cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO>
     */
    private List<PaymentCollectionFormVO> groupByBizKey(PaymentCollectionFormVO formVo) {
        List<PaymentCollectionFormVO> result = new ArrayList<>();
        //需要遍历formVo下的invoiceList和zkList，根据业务key进行分组，相同销售组织+客户+事业部的，生成一个新的formVo放入list，最后返回list
        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVo.getInvoiceList();
        List<AcrcFormPaymentCollectionZk> zkList = formVo.getZkList();
        Set<String> keySet = new HashSet<>();
        Optional.ofNullable(invoiceList).orElse(Collections.emptyList())
                .stream()
                .map(item -> String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getBu()))
                .forEach(keySet::add);

        Optional.ofNullable(zkList).orElse(Collections.emptyList())
                .stream()
                .map(item -> String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getBu()))
                .forEach(keySet::add);

        if (!keySet.isEmpty()) {
            for (String bizKeyStr : keySet) {
                List<AcrcFormPaymentCollectionInvoice> subInvoiceList = new ArrayList<>();
                if (CollUtil.isNotEmpty(invoiceList)) {
                    subInvoiceList = invoiceList.stream().filter(item ->
                            bizKeyStr.equals(String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getBu()))
                    ).toList();
                }
                List<AcrcFormPaymentCollectionZk> subZkList = new ArrayList<>();
                if (CollUtil.isNotEmpty(zkList)) {
                    subZkList = zkList.stream().filter(item ->
                            bizKeyStr.equals(String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getBu()))
                    ).toList();
                }
                if (CollUtil.isNotEmpty(subInvoiceList) || CollUtil.isNotEmpty(subZkList)) {
                    PaymentCollectionFormVO newFormVo = new PaymentCollectionFormVO();
                    newFormVo.setInvoiceList(subInvoiceList);
                    newFormVo.setZkList(subZkList);
                    newFormVo.setIsFromStac(formVo.getIsFromStac());
                    newFormVo.setStacBusinessId(formVo.getStacBusinessId());
                    result.add(newFormVo);
                }
            }
        }

        return result;
    }

    /**
     * @MethodName: checkFromStac
     * @Description: 源自清账流程的校验
     * @Author: yangmingrui
     * @Date: 2026/3/12 16:57
     * @param: formVO
     * @return: java.lang.String
     */
    private String checkFromStac(PaymentCollectionFormVO formVO) {
        if (ObjectUtil.isEmpty(formVO) || !BooleanUtils.isTrue(formVO.getIsFromStac())) {
            return StringUtils.EMPTY;
        }
        String stacBusinessId = formVO.getStacBusinessId();
        boolean formStac = BooleanUtils.isTrue(formVO.getIsFromStac());
        if (StringUtils.isEmpty(stacBusinessId) && formStac) {
            return "单据来自清账流程时，清账流程业务单号不能为空";
        }
        IStacFormRvDetailService rvDetailService = SpringUtils.getBean(IStacFormRvDetailService.class);
        List<StacFormRvDetail> rvDetailList = rvDetailService.list(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getBusinessId, stacBusinessId));
        if (CollUtil.isEmpty(rvDetailList)) {
            return MessageFormat.format("清账流程{0},RV单信息为空！", stacBusinessId);
        }

        Map<String, List<StacFormRvDetail>> rvMap = rvDetailList.stream().collect(Collectors.groupingBy(
                obj -> String.join(AcrcConstant.STR_CONNECTOR, obj.getVkorg(), obj.getKunnr(), obj.getKkber())));

        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVO.getInvoiceList();

        if (CollUtil.isEmpty(invoiceList)) {
            return "回款发票信息为空！";
        }

        if (CollUtil.isNotEmpty(invoiceList) && invoiceList.stream().anyMatch(
                item -> !rvMap.containsKey(
                        String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getKkber())))) {
            return MessageFormat.format("发票信息与清账流程{0},RV单信息不匹配！", stacBusinessId);
        }

        List<AcrcFormPaymentCollectionZk> zkList = formVO.getZkList();
        if (CollUtil.isNotEmpty(zkList) && zkList.stream().anyMatch(
                item -> !rvMap.containsKey(
                        String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCust(), item.getKkber())))) {
            return MessageFormat.format("账扣信息与清账流程{0},RV单信息不匹配!", stacBusinessId);
        }

        IStacFormProcService procService = SpringUtils.getBean(IStacFormProcService.class);
        StacFormProc stacHead = procService.queryStacFormById(stacBusinessId);
        if (ObjectUtil.isEmpty(stacHead)) {
            return MessageFormat.format("清账流程{0},业务表头信息为空！", stacBusinessId);
        }

        String kvgr3 = stacHead.getKvgr3();
        String zkhxldm = stacHead.getZkhxldm();

        boolean nonMatch = true;
        //校验rv单金额
        for (StacFormRvDetail rv : rvDetailList) {
            String rvKey = String.join(AcrcConstant.STR_CONNECTOR, rv.getVkorg(), rv.getKunnr(), rv.getKkber());
            //汇总发票总金额
            BigDecimal invoiceTotalAmount = invoiceList.stream().filter(obj -> rvKey.equals(
                    String.join(AcrcConstant.STR_CONNECTOR, obj.getSalesOrg(), obj.getCust(), obj.getKkber()))).map(
                    obj -> 0 == NumberUtil.nullToZero(obj.getClearAmount()).compareTo(BigDecimal.ZERO) ?
                            NumberUtil.nullToZero(obj.getVatAmount()) :
                            NumberUtil.nullToZero(obj.getClearAmount())
            ).reduce(BigDecimal.ZERO, BigDecimal::add);
            //汇总账扣总金额
            BigDecimal zkTotalAmount = BigDecimal.ZERO;
            if (CollUtil.isNotEmpty(zkList)) {
                zkTotalAmount = zkList.stream().filter(obj -> rvKey.equals(
                        String.join(AcrcConstant.STR_CONNECTOR, obj.getSalesOrg(), obj.getCust(), obj.getKkber()))).map(
                        obj -> NumberUtil.nullToZero(obj.getDeductionAmount())
                ).reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            //回款金额汇总
            BigDecimal totalAmount = invoiceTotalAmount.add(zkTotalAmount);
            //RV银行流水金额
            BigDecimal amount = NumberUtil.nullToZero(rv.getWrbtrrv());
            //尾差金额
            BigDecimal tailAmount = StacUtil.getCfgTailAmount(kvgr3, zkhxldm, rv.getBu());
            if (totalAmount.subtract(amount).abs().compareTo(tailAmount) < 1) {
                nonMatch = false;
            }
        }

        if (nonMatch) {
            return MessageFormat.format("清账单据{0}中RV单均不满足回款明细数据自动匹配条件即金额差异需在尾差范围内！", stacBusinessId);
        }

        return StringUtils.EMPTY;
    }

    StacFormRvDetail getMtchedRv(String stacBusinessId, BigDecimal totalAmount, AcrcFormPaymentCollectionInvoice invoice) {
        String kkber = invoice.getKkber();
        IStacFormRvDetailService rvDetailService = SpringUtils.getBean(IStacFormRvDetailService.class);
        List<StacFormRvDetail> rvDetailList = rvDetailService.list(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getBusinessId, stacBusinessId)
                .eq(StacFormRvDetail::getKkber, kkber));
        IStacFormProcService procService = SpringUtils.getBean(IStacFormProcService.class);
        StacFormProc stacHead = procService.queryStacFormById(stacBusinessId);
        if (ObjectUtil.isEmpty(stacHead) || CollUtil.isEmpty(rvDetailList)) {
            return null;
        }

        String kvgr3 = stacHead.getKvgr3();
        String zkhxldm = stacHead.getZkhxldm();
        for (StacFormRvDetail rvItem : rvDetailList) {
            //RV银行流水金额
            BigDecimal amount = NumberUtil.nullToZero(rvItem.getWrbtrrv());
            //尾差金额
            BigDecimal tailAmount = StacUtil.getCfgTailAmount(kvgr3, zkhxldm, rvItem.getBu());
            if (totalAmount.subtract(amount).abs().compareTo(tailAmount) < 1) {
                return rvItem;
            }
        }
        return null;
    }


}
