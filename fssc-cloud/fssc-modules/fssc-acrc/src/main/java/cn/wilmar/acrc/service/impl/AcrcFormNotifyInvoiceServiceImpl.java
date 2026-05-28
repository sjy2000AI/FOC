package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormNotifyInvoice;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.NotifyInvoiceDTO;
import cn.wilmar.acrc.domain.dto.VkorgDTO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcFormNotifyInvoiceMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_notify_invoice(通知开票流程)】的数据库操作Service实现
 * @createDate 2024-04-29 10:29:30
 */
@Service
public class AcrcFormNotifyInvoiceServiceImpl extends ServiceImpl<AcrcFormNotifyInvoiceMapper, AcrcFormNotifyInvoice>
        implements IAcrcFormNotifyInvoiceService {
    //对账平台表头表服务
    private final IAcrcFormBatchHeadService batchHeadService;
    //ACRC主流程查询服务
    private final IAcrcMdmService acrcMdmService;
    private final IProcessService processService;
    private final IAcrcSapWsService acrcSapWsService;

    @Autowired
    public AcrcFormNotifyInvoiceServiceImpl(IAcrcFormBatchHeadService batchHeadService,
                                            IAcrcMdmService acrcMdmService,
                                            IProcessService processService,
                                            IAcrcSapWsService acrcSapWsService) {
        this.batchHeadService = batchHeadService;
        this.acrcMdmService = acrcMdmService;
        this.processService = processService;
        this.acrcSapWsService = acrcSapWsService;
    }

    @Override
    public String triggerNotifyInvoice(AcrcFormNotifyInvoice notifyInvoice) {
        if (ObjectUtil.isEmpty(notifyInvoice)) {
            return StacConstant.COMM_RESULT_E;
        }
        //提交金税开票结果最多保存500个字符
        notifyInvoice.setInvoiceResult(StringUtils.substring(notifyInvoice.getInvoiceResult(), 0, 500));
        CommCcpHead ccpHead = convertCommCcpHead(notifyInvoice);
        boolean save = super.save(notifyInvoice);
        if (!save) {
            return StacConstant.COMM_RESULT_E;
        }
        //业务员信息
        List<String> approvers = new ArrayList<>();
        String saleEmployees = ccpHead.getSaleEmployees();
        if (StringUtils.isEmpty(saleEmployees)) {
            return "业务员为空";
        } else {
            approvers.add(saleEmployees);
        }
        boolean startProcFlag = processService.startProc(ccpHead, approvers);
        if (!startProcFlag) {
            super.remove(new LambdaQueryWrapper<AcrcFormNotifyInvoice>().eq(AcrcFormNotifyInvoice::getBusinessId, notifyInvoice.getBusinessId()));
            return MessageUtil.getMessage(StacConstant.START_PROC_FAILED);
        }
        return StacConstant.COMM_RESULT_S;
    }

    @Slave
    @Override
    public AcrcFormNotifyInvoice queryNotifyInvoiceFormById(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return null;
        }
        List<AcrcFormNotifyInvoice> list = super.list(new LambdaQueryWrapper<AcrcFormNotifyInvoice>().eq(AcrcFormNotifyInvoice::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(list)) {
            AcrcFormNotifyInvoice notifyInvoice = list.getFirst();
            //设置公司代码描述
            notifyInvoice.setBukrsDesc(AcrcRuleUtil.queryExportFieldDesc(notifyInvoice.getBukrs(), notifyInvoice.getBukrsTxt()));
            //设置销售组织描述
            notifyInvoice.setVkorgDesc(AcrcRuleUtil.queryExportFieldDesc(notifyInvoice.getVkorg(), notifyInvoice.getVkorgTxt()));
            //设置事业部描述
            notifyInvoice.setBuDesc(AcrcRuleUtil.queryExportFieldDesc(notifyInvoice.getBu(), notifyInvoice.getBuTxt()));
            //设置系统描述
            notifyInvoice.setKdgrpDesc(AcrcRuleUtil.queryExportFieldDesc(notifyInvoice.getKdgrp(), notifyInvoice.getKdgrpTxt()));
            //设置客户描述
            notifyInvoice.setCustomerDesc(AcrcRuleUtil.queryExportFieldDesc(notifyInvoice.getCustomer(), notifyInvoice.getCustomerTxt()));
            //138141，提交金税开票可能重新推送，所以结果要实时查询
            String batchNo = notifyInvoice.getBatchNo();
            AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
            notifyInvoice.setInvoiceResult(ObjectUtil.isNotEmpty(batchHead) ? batchHead.getInvoiceResult() : notifyInvoice.getInvoiceResult());
            //是否合并对账标记
            String mergeAcct = ObjectUtil.isNotEmpty(batchHead) && StringUtils.isNotEmpty(batchHead.getMergeBatchNo())
                    ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG;
            notifyInvoice.setMergeAcct(mergeAcct);
            return notifyInvoice;
        }
        return null;
    }

    /**
     * 点击同意时校验该对账批次是否已开金税，已开金税则结束流程，否则报错
     *
     * @param: batchNo
     * @return:
     */
    @Override
    public boolean checkBatchNoStatus(String batchNo) {
        if (StringUtils.isEmpty(batchNo)) {
            return false;
        }

        boolean containsComma = batchNo.contains(",");

        if(containsComma){
            //将batchNo按,分隔并转成List<String>
            List<String> batchNos = Arrays.asList(batchNo.split(","));
            List<AcrcFormBatchHead> headList = batchHeadService.list(new LambdaQueryWrapper<AcrcFormBatchHead>()
                    .in(AcrcFormBatchHead::getBatchNo, batchNos));
            return CollUtil.isNotEmpty(headList) && headList.stream().allMatch(
                    batchHead -> AcrcConstant.IS_SUBMIT_Y == batchHead.getIsInvoice());
        }else{
            AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
            if (ObjectUtil.isNotEmpty(batchHead)) {
                //先调用接口实时查询金税开票状态
                acrcSapWsService.invokeInvoiceStatusWs(batchHead);
                return AcrcConstant.IS_SUBMIT_Y == batchHead.getIsInvoice();
            }
        }

//        AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
//        if (ObjectUtil.isNotEmpty(batchHead)) {
//            //先调用接口实时查询金税开票状态
//            acrcSapWsService.invokeInvoiceStatusWs(batchHead);
//            return AcrcConstant.IS_SUBMIT_Y == batchHead.getIsInvoice();
//        }

        return false;
    }

    @Override
    public void updateRemarks(NotifyInvoiceDTO notifyInvoice) {
        if (StringUtils.isEmpty(notifyInvoice.getRemarks())) {
            return;
        }
        super.update(new LambdaUpdateWrapper<AcrcFormNotifyInvoice>()
                .set(AcrcFormNotifyInvoice::getRemarks, notifyInvoice.getRemarks())
                .eq(AcrcFormNotifyInvoice::getBusinessId, notifyInvoice.getBusinessId()));
    }

    private CommCcpHead convertCommCcpHead(AcrcFormNotifyInvoice notifyInvoice) {
        CommCcpHead head = new CommCcpHead();
        //初始化基础数据
        MasterData backendAccount = BatchFormUtils.getBackendAccount();
        String userId = backendAccount.getValue();
        String userName = backendAccount.getLabel();
        notifyInvoice.setApplicant(userId);
        notifyInvoice.setApplicantTxt(userName);
        notifyInvoice.setCreateBy(userId);
        notifyInvoice.setUpdateBy(userName);
        notifyInvoice.setProcType(AcrcProcTypeEnum.AR08.getProcType());
        notifyInvoice.setProcTypeTxt(AcrcProcTypeEnum.AR08.getProcTypeDesc());
        notifyInvoice.setBusinessType(AcrcProcTypeEnum.AR0801.getProcType());
        notifyInvoice.setBusinessTypeTxt(AcrcProcTypeEnum.AR0801.getProcTypeDesc());
        String vkorg = notifyInvoice.getVkorg();
        if (StringUtils.isNotEmpty(vkorg)) {
            Map<String, VkorgDTO> vkorgMap = acrcMdmService.queryVkorgBukrsInfo();
            if (CollUtil.isNotEmpty(vkorgMap) && vkorgMap.containsKey(vkorg)) {
                VkorgDTO dto = vkorgMap.get(vkorg);
                if (ObjectUtil.isNotEmpty(dto)) {
                    notifyInvoice.setBukrs(dto.getBukrs());
                    notifyInvoice.setBukrsTxt(dto.getBukrsTxt());
                    notifyInvoice.setVkorgTxt(dto.getVkorgTxt());
                }
            }
        }

        String businessId = acrcMdmService.genBusinessId(notifyInvoice.getBukrs(), AcrcProcTypeEnum.AR08.getProcType());

        //设置系统描述
        if (StringUtils.isEmpty(notifyInvoice.getKdgrpTxt())) {
            notifyInvoice.setKdgrpTxt(acrcMdmService.queryKdgrpTxt(notifyInvoice.getKdgrp()));
        }
        //设置事业部描述
        if (StringUtils.isEmpty(notifyInvoice.getBuTxt())) {
            notifyInvoice.setBuTxt(acrcMdmService.queryBuTxt(notifyInvoice.getBu()));
        }
        notifyInvoice.setBusinessId(businessId);
        //业务单号
        head.setBusinessId(notifyInvoice.getBusinessId());
        //流程类型
        head.setProcType(notifyInvoice.getProcType());
        //流程类型描述
        head.setProcTypeTxt(notifyInvoice.getProcTypeTxt());
        //业务类型
        head.setBusinessType(notifyInvoice.getBusinessType());
        //业务类型描述
        head.setBusinessTypeTxt(notifyInvoice.getBusinessTypeTxt());
        //申请人id
        head.setApplicant(notifyInvoice.getApplicant());
        //申请人姓名
        head.setApplicantTxt(notifyInvoice.getApplicantTxt());
        //申请人级别
        head.setApplicantLevel(notifyInvoice.getApplicantLevel());
        //申请人级别描述
        //申请人公司代码
        head.setCompany(notifyInvoice.getApplicantBukrs());
        //申请人公司名称
        head.setCustomerTxt(notifyInvoice.getApplicantBukrsTxt());
        //申请人部门id
        head.setDepartment(notifyInvoice.getDepartment());
        //申请人部门名称
        head.setDepartmentTxt(notifyInvoice.getDepartmentTxt());
        //申请人联系电话
        head.setTelNum(notifyInvoice.getTelNum());
        //销售组织代码
        head.setSalesOrg(notifyInvoice.getVkorg());
        //销售组织名称
        head.setSalesOrgTxt(notifyInvoice.getVkorgTxt());
        //销售组织对应公司代码
        head.setBukrs(notifyInvoice.getBukrs());
        //销售组织对应公司名称
        head.setBukrsTxt(notifyInvoice.getBukrsTxt());
        //集团
        head.setGrpDesc(notifyInvoice.getKonzs());
        //系统代码
        head.setSysCode(notifyInvoice.getKdgrp());
        //系统描述
        head.setSysTxt(notifyInvoice.getKdgrpTxt());
        //事业部代码
        head.setBu(notifyInvoice.getBu());
        //事业部描述
        head.setBuTxt(notifyInvoice.getBuTxt());
        //客户
        head.setCustomer(notifyInvoice.getCustomer());
        //客户描述
        head.setCustomerTxt(notifyInvoice.getCustomerTxt());
        //批次号
        String batchNo = notifyInvoice.getBatchNo();
        if (notifyInvoice.isMultiBatch()) {
            int commaIndex = batchNo.indexOf(",");
            if (commaIndex > 0) {
                // 有逗号，截取逗号之前的部分
                head.setBatchNo(batchNo.substring(0, commaIndex));
            } else {
                head.setBatchNo(batchNo);
            }
        }else{
            head.setBatchNo(batchNo);
        }
        head.setCreateBy(notifyInvoice.getApplicant());
        head.setCreateByTxt(notifyInvoice.getApplicantTxt());
        head.setCreateTime(DateUtils.getNowDate());
        head.setUpdateBy(notifyInvoice.getApplicant());
        head.setUpdateTime(DateUtils.getNowDate());
        head.setSaleEmployees(BatchFormUtils.getSaleEmployees(notifyInvoice.getVkorg(), notifyInvoice.getCustomer(), notifyInvoice.getBu()));
        //补全开票方式信息
        BatchFormUtils.fillOutInvoiceMethod(head);
        return head;
    }
}




