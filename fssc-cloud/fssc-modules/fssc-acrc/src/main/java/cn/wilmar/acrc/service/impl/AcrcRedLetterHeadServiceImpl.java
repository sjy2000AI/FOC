package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.AcrcRedLetterDetail;
import cn.wilmar.acrc.domain.AcrcRedLetterHead;
import cn.wilmar.acrc.domain.dto.redinvoice.AcrcRedLetterFilterDto;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcRedLetterHeadMapper;
import cn.wilmar.acrc.service.IAcrcRedLetterDetailService;
import cn.wilmar.acrc.service.IAcrcRedLetterHeadService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.invoice.dto.RedConfirmOrderInfo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class AcrcRedLetterHeadServiceImpl extends ServiceImpl<AcrcRedLetterHeadMapper, AcrcRedLetterHead> implements IAcrcRedLetterHeadService {
    private final IAcrcRedLetterDetailService acrcRedLetterDetailService;
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 通知对账表头服务
     */
    private final ICommCcpHeadService commCcpHeadService;

    @Autowired
    public AcrcRedLetterHeadServiceImpl(IAcrcRedLetterDetailService acrcRedLetterDetailService, IProcessService processService, ICommCcpHeadService commCcpHeadService) {
        this.acrcRedLetterDetailService = acrcRedLetterDetailService;
        this.processService = processService;
        this.commCcpHeadService = commCcpHeadService;
    }

    /**
     * @see #receiveRedLetterInfo(RedConfirmOrderInfo)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean receiveRedLetterInfo(RedConfirmOrderInfo info) {
        AcrcRedLetterHead head = this.getAcrcRedLetterHead(info);
        AcrcRedLetterHead headInDb = this.lambdaQuery().eq(AcrcRedLetterHead::getRedLetterNumber, head.getRedLetterNumber()).one();
        if (Objects.nonNull(headInDb)) {
            head.setId(headInDb.getId());
        }
        this.saveOrUpdate(head);
        List<AcrcRedLetterDetail> details = this.getAcrcRedLetterDetails(head.getId(), info);
        acrcRedLetterDetailService.lambdaUpdate()
                .eq(AcrcRedLetterDetail::getHeadId, head.getId())
                .remove();
        acrcRedLetterDetailService.saveBatch(details);
        // 满足条件的需发起流程
        if (StringUtils.equals(head.getBillingStatus(), "0") && StringUtils.equals(info.getApplyStatus(), "03") && !StringUtils.equals(info.getCustomerBizOrderCategory(), "对账开票")) {
            // todo 字段未确认
            CommCcpHead commCcpHead = new CommCcpHead();
            commCcpHead.setProcType(AcrcProcTypeEnum.AR1901.getProcType());
            commCcpHead.setBusinessType(AcrcProcTypeEnum.AR1901.getProcType());

            commCcpHead.setSaleEmployees("");

            MasterData backendAccount = BatchFormUtils.getBackendAccount();
            String userId = backendAccount.getValue();
            String userName = backendAccount.getLabel();
            commCcpHead.setCreateBy(userId);
            commCcpHead.setCreateByTxt(userName);
            commCcpHead.setApplicant(userId);
            commCcpHead.setApplicantTxt(userName);

            commCcpHead.setBu("");
            commCcpHead.setSalesOrg("");
            commCcpHead.setBukrs("");
            commCcpHead.setCustomer("");
            commCcpHeadService.fillUpCommonFields(commCcpHead);
            //业务员
            List<String> approvers = new ArrayList<>();
            if (StringUtils.isNotEmpty(commCcpHead.getSaleEmployees())) {
                approvers.add(commCcpHead.getSaleEmployees());
            }
            processService.startProc(commCcpHead, approvers);
        }
        return true;
    }

    @Override
    public List<AcrcRedLetterHead> searchByFilter(AcrcRedLetterFilterDto filter) {
        return this.baseMapper.searchByFilter(filter);
    }

    /**
     * 获取红字确认单头信息
     *
     * @param info 红字确认单信息
     * @return AcrcRedLetterHead
     */
    private AcrcRedLetterHead getAcrcRedLetterHead(RedConfirmOrderInfo info) {
        AcrcRedLetterHead head = new AcrcRedLetterHead();
        head.setRedLetterNumber(info.getRedLetterNumber());
        head.setRedLetterStatus(info.getApplyStatus());
        head.setTotalAmountWithTax(info.getAmountWithTax());
        head.setTotalAmountWithoutTax(info.getAmountWithoutTax());
        head.setTotalTaxAmount(info.getTaxAmount());
        head.setReversalReason(info.getApplyReason());
        head.setBlueInvoiceNumber(info.getOriginalInvoiceNo());
        head.setSellerTaxNo(info.getSellerNo());
        head.setBuyerTaxNo(info.getSellerName());
        head.setBillingStatus(info.getIssueStatus().toString());
        return head;
    }

    /**
     * 获取红字确认单明细信息
     *
     * @param info 红字确认单信息
     * @return List
     */
    private List<AcrcRedLetterDetail> getAcrcRedLetterDetails(Long headId, RedConfirmOrderInfo info) {
        return info.getDetails().stream().map(item -> {
            AcrcRedLetterDetail detail = new AcrcRedLetterDetail();
            detail.setHeadId(headId);
            detail.setLineNumber(item.getItemCode());
            detail.setItemName(item.getItemName());
            detail.setSpecifications(item.getSpecifications());
            detail.setUnit(item.getUnit());
            detail.setQuantity(item.getQuantity());
            detail.setUnitPriceWithoutTax(item.getUnitPriceWithTax());
            detail.setAmountWithoutTax(item.getAmountWithoutTax());
            detail.setTaxRate(item.getTaxRate());
            detail.setTaxAmount(item.getTaxAmount());
            return detail;
        }).toList();
    }
}
