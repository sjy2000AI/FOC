package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.acrc.domain.AcrcNonProcessManualInvoiceHead;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcNonProcessManualInvoiceHeadVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcNonProcessManualInvoiceHeadMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteMdmCustomerService;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.MdmCustomerBasic;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
public class AcrcNonBizProcessManualInvoiceServiceImpl extends ServiceImpl<AcrcNonProcessManualInvoiceHeadMapper, AcrcNonProcessManualInvoiceHead> implements IAcrcNonBizProcessManualInvoiceService {
    /**
     * 通知对账表头服务
     */
    private final ICommCcpHeadService commCcpHeadService;
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 主数据服务
     */
    private final RemoteMdmCustomerService remoteMdmCustomerService;
    /**
     * 公司服务
     */
    private final RemoteMdmSapBukrsService remoteMdmSapBukrsService;
    /**
     * 智能对账系统配置操作接口
     */
    private final IAcrcFormRuleService acrcFormRuleService;
    /**
     * 主数据服务
     */
    private final IAcrcMdmService acrcMdmService;

    public AcrcNonBizProcessManualInvoiceServiceImpl(ICommCcpHeadService commCcpHeadService, IProcessService processService, RemoteMdmCustomerService remoteMdmCustomerService, RemoteMdmSapBukrsService remoteMdmSapBukrsService, IAcrcFormRuleService acrcFormRuleService, IAcrcMdmService acrcMdmService) {
        this.commCcpHeadService = commCcpHeadService;
        this.processService = processService;
        this.remoteMdmCustomerService = remoteMdmCustomerService;
        this.remoteMdmSapBukrsService = remoteMdmSapBukrsService;
        this.acrcFormRuleService = acrcFormRuleService;
        this.acrcMdmService = acrcMdmService;
    }

    /**
     * @see #submitForm(AcrcNonProcessManualInvoiceHeadVO, String)
     */
    @Override
    public CommFormSaveRespDto submitForm(AcrcNonProcessManualInvoiceHeadVO vo, String nodeType) {
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(vo, nodeType);
        boolean flag;
        CommCcpHead head = vo.getHead();

        //首次提交流程，nodeType=0并且流程号为空
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            commCcpHeadService.fillUpCommonFields(head);
            //业务员
            List<String> approvers = new ArrayList<>();
            if (StringUtils.isNotEmpty(head.getSaleEmployees())) {
                approvers.add(head.getSaleEmployees());
            }
            flag = processService.startProc(head, approvers);
        } else {
            flag = processService.resubmit(head.getBusinessId());
        }
        if (flag) {
            CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
            commFormSaveRespDto.setBusinessId(head.getBusinessId());
            return commFormSaveRespDto;
        }
        throw new ServiceException("无流程人工开票流程提交失败!");
    }

    /**
     * @see #saveForm(AcrcNonProcessManualInvoiceHeadVO, String)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto saveForm(AcrcNonProcessManualInvoiceHeadVO vo, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead head = vo.getHead();
        commCcpHeadService.fillUpCommonFields(head);
        AcrcNonProcessManualInvoiceHead acrcNonProcessManualInvoiceHead = vo.getAcrcNonProcessManualInvoiceHead();
        String businessId = head.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            // 赋值流程类型和业务类型，描述统一在公共表头服务中处理
            head.setProcType(AcrcProcTypeEnum.AR17.getProcType());
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(head);
            acrcNonProcessManualInvoiceHead.setBusinessId(businessId);
            head.setBusinessId(businessId);
        }
        //业务员赋值
        if (StringUtils.isEmpty(head.getSaleEmployees())) {
            String salesEmployee = BatchFormUtils.getSaleEmployees(head.getSalesOrg(), head.getCustomer(), head.getBu());
            head.setSaleEmployees(salesEmployee);
        }
        commFormSaveRespDto.setBusinessId(businessId);
        //保存通知对账表单信息
        boolean flag = SpringUtils.getAopProxy(this).saveOrUpdate(vo);

        //首次提交流程才需要保存草稿
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.APPL.getState());
        } else {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        }
        if (flag) {
            return commFormSaveRespDto;
        }
        throw new ServiceException("无流程人工开票表单数据保存失败!");
    }

    /**
     * @see #saveOrUpdate(AcrcNonProcessManualInvoiceHeadVO)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveOrUpdate(AcrcNonProcessManualInvoiceHeadVO vo) {
        AcrcNonProcessManualInvoiceHead acrcNonProcessManualInvoiceHead = vo.getAcrcNonProcessManualInvoiceHead();
        if (Objects.nonNull(acrcNonProcessManualInvoiceHead)) {
            AcrcNonProcessManualInvoiceHead old = this.lambdaQuery()
                    .eq(AcrcNonProcessManualInvoiceHead::getBusinessId, acrcNonProcessManualInvoiceHead.getBusinessId())
                    .one();

            if (Objects.nonNull(old)) {
                acrcNonProcessManualInvoiceHead.setId(old.getId());
            }
            this.saveOrUpdate(acrcNonProcessManualInvoiceHead);
        }
        return true;
    }

    /**
     * @see cn.wilmar.acrc.service.IAcrcOnetimeInvoiceHeadService#onetimeInvoice()
     */
    @Override
    public Boolean createInvoiceProcess(ManualInvoiceCallback callback) {
        callback.getBillList().forEach(billInfo -> {
            String bu = billInfo.getDivisionCode();
            String salesOrg = billInfo.getSellerOrgCode();
            String bukrsTaxNo = billInfo.getSellerTaxNo();
            String customerTaxNo = billInfo.getBuyerTaxNo();
            R<List<MdmSapBukrs>> companyList = remoteMdmSapBukrsService.getAllCompanies();
            if (R.isError(companyList)) {
                throw new ServiceException("获取公司数据失败：" + companyList.getMsg());
            }

            R<List<MdmCustomerBasic>> customerList = remoteMdmCustomerService.getCustBasicByTaxNo(List.of(customerTaxNo));
            if (R.isError(customerList)) {
                throw new ServiceException("获取客户数据失败：" + customerList.getMsg());
            }

            CommCcpHead head = new CommCcpHead();
            head.setBusinessType(AcrcProcTypeEnum.AR1701.getProcType());
            head.setBu(bu);
            head.setBuTxt(acrcMdmService.queryBuTxt(head.getBu()));
            head.setSalesOrg(salesOrg);
            head.setSalesOrgTxt(acrcMdmService.queryVkorgTxt(head.getSalesOrg()));
            MdmSapBukrs company = companyList.getData().stream().filter(mdmSapBukrs -> mdmSapBukrs.getStceg().equals(bukrsTaxNo)).findFirst().orElse(null);
            if (Objects.isNull(company) || StringUtils.isBlank(company.getBukrs())) {
                return;
            }
            head.setBukrs(company.getBukrs());
            head.setBukrsTxt(company.getName1());
            MdmCustomerBasic customer = customerList.getData().stream().filter(mdmCustomerBasic -> mdmCustomerBasic.getStceg().equals(customerTaxNo)).findFirst().orElse(null);
            if (Objects.isNull(customer)) {
                return;
            }
            head.setCustomer(customer.getKunnr());
            head.setCustomerTxt(customer.getName());
            MasterData backendAccount = BatchFormUtils.getBackendAccount();
            head.setCreateBy(backendAccount.getValue());
            head.setCreateByTxt(backendAccount.getLabel());
            head.setApplicant(backendAccount.getValue());
            head.setApplicantTxt(backendAccount.getLabel());
            AcrcNonProcessManualInvoiceHeadVO vo = new AcrcNonProcessManualInvoiceHeadVO();
            vo.setHead(head);
            AcrcNonProcessManualInvoiceHead acrcNonProcessManualInvoiceHead = new AcrcNonProcessManualInvoiceHead();
            BeanUtils.copyProperties(head, acrcNonProcessManualInvoiceHead);
            Set<String> bizOrderNos = new HashSet<>(billInfo.getBizOrderNoList());
            acrcNonProcessManualInvoiceHead.setInvoicePlatformBizOrder(String.join(",", bizOrderNos));
            acrcNonProcessManualInvoiceHead.setCustomerBizOrderCategory(billInfo.getCustomerBizOrderCategory());
            AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(head.getSalesOrg(), head.getBu(), head.getCustomer());
            if (Objects.nonNull(ruleForm)) {
                acrcNonProcessManualInvoiceHead.setInvoiceRequire(ruleForm.getInvoiceRemark());
            }
            vo.setAcrcNonProcessManualInvoiceHead(acrcNonProcessManualInvoiceHead);
            try {
                CommFormSaveRespDto commFormSaveRespDto = this.submitForm(vo, OaNodeType.CREATE.getCode());
                log.info("无流程人工开票表单保存成功，业务单号：{}", commFormSaveRespDto);
            } catch (Exception e) {
                log.error("无流程人工开票表单保存失败：{}", e.getMessage());
            }
        });
        return true;
    }

    /**
     * @see #getFormData(String)
     */
    @Override
    public AcrcNonProcessManualInvoiceHeadVO getFormData(String businessId) {
        AcrcNonProcessManualInvoiceHeadVO vo = new AcrcNonProcessManualInvoiceHeadVO();
        CommCcpHead commCcpHead = commCcpHeadService.getOne(Wrappers.<CommCcpHead>lambdaQuery().eq(CommCcpHead::getBusinessId, businessId));
        if (Objects.isNull(commCcpHead)) {
            return null;
        }
        AcrcNonProcessManualInvoiceHead acrcNonProcessManualInvoiceHead = this.lambdaQuery()
                .eq(AcrcNonProcessManualInvoiceHead::getBusinessId, businessId)
                .one();
        vo.setHead(commCcpHead);
        vo.setAcrcNonProcessManualInvoiceHead(acrcNonProcessManualInvoiceHead);
        return vo;
    }

    /**
     * @see IOutputInvoiceService#getRequireAndBizOrderList(String)
     */
    @Override
    public InvoiceRequireDTO getRequireAndBizOrderList(String businessId) {
        AcrcNonProcessManualInvoiceHead head = this.lambdaQuery()
                .eq(AcrcNonProcessManualInvoiceHead::getBusinessId, businessId)
                .one();
        InvoiceRequireDTO invoiceRequireDTO = new InvoiceRequireDTO();
        invoiceRequireDTO.setRequire(head.getInvoiceRequire());
        invoiceRequireDTO.setInvoicePlatformBizOrder(head.getInvoicePlatformBizOrder());
        invoiceRequireDTO.setCustomerBizOrderCategory(head.getCustomerBizOrderCategory());
        return invoiceRequireDTO;
    }
}
