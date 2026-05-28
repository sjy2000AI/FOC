package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.acrc.domain.AcrcFuturesInvoiceHead;
import cn.wilmar.acrc.domain.AcrcFuturesInvoiceItem;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.mapper.AcrcFuturesInvoiceHeadMapper;
import cn.wilmar.acrc.domain.vo.AcrcFuturesInvoiceHeadVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 期货开票抬头服务业务层处理
 */
@Service
public class AcrcFuturesInvoiceHeadServiceImpl extends ServiceImpl<AcrcFuturesInvoiceHeadMapper, AcrcFuturesInvoiceHead> implements IAcrcFuturesInvoiceHeadService {
    /**
     * 期货开票抬头服务
     */
    private final IAcrcFuturesInvoiceItemService acrcFuturesInvoiceItemService;
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 通知对账表头服务
     */
    private final ICommCcpHeadService commCcpHeadService;
    /**
     * 票平台服务
     */
    private final IInvoicePlateFormService invoicePlateFormService;
    /**
     * 主数据服务
     */
    private final IAcrcMdmService acrcMdmService;
    /**
     * 公司服务
     */
    private final RemoteMdmSapBukrsService remoteMdmSapBukrsService;

    @Autowired
    public AcrcFuturesInvoiceHeadServiceImpl(IAcrcFuturesInvoiceItemService acrcFuturesInvoiceItemService, IProcessService processService, ICommCcpHeadService commCcpHeadService, IInvoicePlateFormService invoicePlateFormService, IAcrcMdmService acrcMdmService, RemoteMdmSapBukrsService remoteMdmSapBukrsService) {
        this.acrcFuturesInvoiceItemService = acrcFuturesInvoiceItemService;
        this.processService = processService;
        this.commCcpHeadService = commCcpHeadService;
        this.invoicePlateFormService = invoicePlateFormService;
        this.acrcMdmService = acrcMdmService;
        this.remoteMdmSapBukrsService = remoteMdmSapBukrsService;
    }

    /**
     * @see #submitForm(AcrcFuturesInvoiceHeadVO, String)
     */
    @Override
    public CommFormSaveRespDto submitForm(AcrcFuturesInvoiceHeadVO vo, String nodeType) {
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(vo, nodeType);
        boolean flag = true;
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

            // todo 调用开票平台接口
        } else {
            flag = processService.resubmit(head.getBusinessId());
        }
        if (flag) {
            CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
            commFormSaveRespDto.setBusinessId(head.getBusinessId());
            return commFormSaveRespDto;
        }
        throw new ServiceException("开票流程提交失败!");
    }

    /**
     * @see #saveForm(AcrcFuturesInvoiceHeadVO, String)
     */
    @Override
    public CommFormSaveRespDto saveForm(AcrcFuturesInvoiceHeadVO vo, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead head = vo.getHead();
        commCcpHeadService.fillUpCommonFields(head);
        AcrcFuturesInvoiceHead acrcFuturesInvoiceHead = vo.getAcrcFuturesInvoiceHead();
        String businessId = head.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            // 赋值流程类型和业务类型，描述统一在公共表头服务中处理
            head.setProcType(AcrcProcTypeEnum.AR18.getProcType());
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(head);
            acrcFuturesInvoiceHead.setBusinessId(businessId);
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
        throw new ServiceException("开票表单数据保存失败!");
    }

    /**
     * @see #saveOrUpdate(AcrcFuturesInvoiceHeadVO)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveOrUpdate(AcrcFuturesInvoiceHeadVO vo) {
        AcrcFuturesInvoiceHead acrcFuturesInvoiceHead = vo.getAcrcFuturesInvoiceHead();
        if (Objects.nonNull(acrcFuturesInvoiceHead)) {
            AcrcFuturesInvoiceHead oldHead = this.lambdaQuery()
                    .eq(AcrcFuturesInvoiceHead::getBusinessId, acrcFuturesInvoiceHead.getBusinessId())
                    .one();

            if (Objects.nonNull(oldHead)) {
                acrcFuturesInvoiceHead.setId(oldHead.getId());
            }
            this.saveOrUpdate(acrcFuturesInvoiceHead);
            List<AcrcFuturesInvoiceItem> invoiceItemList = acrcFuturesInvoiceHead.getInvoiceItemList();
            acrcFuturesInvoiceItemService.lambdaUpdate()
                    .eq(AcrcFuturesInvoiceItem::getHeadId, acrcFuturesInvoiceHead.getId())
                    .remove();
            if (!CollectionUtils.isEmpty(invoiceItemList)) {
                invoiceItemList.forEach(item -> {
                    item.setId(null);
                    item.setHeadId(acrcFuturesInvoiceHead.getId());
                });
                acrcFuturesInvoiceItemService.saveBatch(invoiceItemList);
            }
        }
        return true;
    }

    @Override
    public AcrcFuturesInvoiceHeadVO getFormData(String businessId) {
        return null;
    }

    @Override
    public Boolean invoiceInstructionApply(String businessId) {
        return IAcrcFuturesInvoiceHeadService.super.invoiceInstructionApply(businessId);
    }

    @Override
    public InvoiceRequireDTO getRequireAndBizOrderList(String businessId) {
        return null;
    }
}