package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.DiffReductionConstant;
import cn.wilmar.acrc.domain.DiffFormReductionDetail;
import cn.wilmar.acrc.domain.DiffFormReductionHead;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.DiffFormReductionDto;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.vo.DiffFormReductionVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.MatchUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 扣费差异表 服务实现类
 * @date 2025/7/19 14:58
 */
@Service
public class DiffFormReductionServiceImpl implements IDiffFormReductionService {

    private final ICommCcpHeadService commCcpHeadService;
    private final IProcessService processService;
    private final IDiffFormReductionHeadService diffFormReductionHeadService;
    private final IDiffFormReductionDetailService diffFormReductionDetailService;
    private final RemoteUserService userService;
    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;

    @Autowired
    public DiffFormReductionServiceImpl(ICommCcpHeadService commCcpHeadService, 
                                        IProcessService processService, 
                                        IDiffFormReductionHeadService diffFormReductionHeadService, 
                                        IDiffFormReductionDetailService diffFormReductionDetailService, 
                                        RemoteUserService userService, 
                                        IAcrcFormBatchHeadService acrcFormBatchHeadService) {
        this.commCcpHeadService = commCcpHeadService;
        this.processService = processService;
        this.diffFormReductionHeadService = diffFormReductionHeadService;
        this.diffFormReductionDetailService = diffFormReductionDetailService;
        this.userService = userService;
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
    }

    @Transactional
    @Override
    public CommFormSaveRespDto saveForm(DiffFormReductionVO diffFormReductionVO, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead ccpHead = diffFormReductionVO.getCommCcpHead();
        DiffFormReductionHead reductionHead = diffFormReductionVO.getReductionHead();
        // 填充通用字段
        commCcpHeadService.fillUpCommonFields(ccpHead);
        commCcpHeadService.completeHead(ccpHead);
        ccpHead.setProcType(AcrcProcTypeEnum.AR07.getProcType());
        ccpHead.setProcTypeTxt(AcrcProcTypeEnum.AR07.getProcTypeDesc());
        String businessId = ccpHead.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(ccpHead);
            if (StringUtils.isEmpty(businessId)) {
                throw new ServiceException("生成业务单号失败!");
            }
            reductionHead.setBusinessId(businessId);
            ccpHead.setBusinessId(businessId);
        }
        commFormSaveRespDto.setBusinessId(businessId);
        //保存扣费差异表头信息
        if (!diffFormReductionHeadService.saveOrUpdate(reductionHead)) {
            throw new ServiceException("扣费差异表头保存失败");
        }

        // 处理明细数据
        List<DiffFormReductionDetail> details = diffFormReductionVO.getReductionDetails();
        if (details == null || details.isEmpty()) {
            throw new ServiceException("扣费差异明细数据为空!");
        }
        //先删后插
        diffFormReductionDetailService.deleteByBusinessId(businessId);
        String finalBusinessId = businessId;
        AtomicInteger itemIndex = new AtomicInteger(1);
        details.forEach(item -> {
            item.setBusinessId(finalBusinessId);
            item.setItemIndex(itemIndex.getAndIncrement());
        });
        //根据details的扣款类型字段进行分组，按扣费金额进行合计
        Map<String, List<DiffFormReductionDetail>> groupMap = details.stream().collect(Collectors.groupingBy(DiffFormReductionDetail::getDeductionType));
        groupMap.forEach((key, value) -> {
            BigDecimal totalAmount = value.stream().map(DiffFormReductionDetail::getBuckleAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (StringUtils.equals(key, DiffReductionConstant.REDUCTION_TYPE_INCORRECT)) {
                reductionHead.setTotalBuckleIncorrectAmount(totalAmount);
            } else if (StringUtils.equals(key, DiffReductionConstant.REDUCTION_TYPE_TEMP)) {
                reductionHead.setTotalBuckleTempAmount(totalAmount);
            }
        });
        //扣费差异金额=错扣金额合计+暂扣金额合计
        reductionHead.setTotalBuckleDiffAmount(NumberUtil.add(reductionHead.getTotalBuckleIncorrectAmount(), reductionHead.getTotalBuckleTempAmount()));
        //扣费差异金额占比=扣费差异金额合计/扣费金额合计,百分比保留两位小数
        reductionHead.setTotalBuckleDiffAmountPercentage(NumberUtil.div(reductionHead.getTotalBuckleDiffAmount(), reductionHead.getTotalBuckleAmount(), 4, RoundingMode.HALF_UP));
        //错扣金额合计占比=错扣金额合计/扣费金额合计,百分比保留两位小数
        reductionHead.setTotalBuckleIncorrectAmountPercentage(NumberUtil.div(reductionHead.getTotalBuckleIncorrectAmount(), reductionHead.getTotalBuckleAmount(), 4, RoundingMode.HALF_UP));
        //暂扣金额合计占比=暂扣金额合计/扣费金额合计,百分比保留两位小数
        reductionHead.setTotalBuckleTempAmountPercentage(NumberUtil.div(reductionHead.getTotalBuckleTempAmount(), reductionHead.getTotalBuckleAmount(), 4, RoundingMode.HALF_UP));

        if (!diffFormReductionDetailService.saveBatch(details)) {
            throw new ServiceException("扣费差异明细批量保存失败");
        }
        // 保存草稿
        String draftState = OaNodeType.CREATE.getCode().equals(nodeType)
                && StringUtils.isEmpty(ccpHead.getFlowInstanceId())
                ? ProcessConstants.Status.APPL.getState()
                : ProcessConstants.Status.IN_PROCESS.getState();
        if (!processService.saveDraft(ccpHead, draftState)) {
            throw new ServiceException("扣费差异流程信息保存失败");
        }
        return commFormSaveRespDto;
    }

    @Transactional
    @Override
    public CommFormSaveRespDto submitForm(DiffFormReductionVO diffFormReductionVO, String nodeType) {
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(diffFormReductionVO, nodeType);
        CommCcpHead ccpHead = diffFormReductionVO.getCommCcpHead();
        //首次提交流程，nodeType=0并且流程号为空
        boolean flag;
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(ccpHead.getFlowInstanceId())) {
            flag = processService.startProc(ccpHead, ListUtil.empty());
        } else {
            flag = processService.resubmit(ccpHead.getBusinessId());
        }
        if (flag) {
            CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
            commFormSaveRespDto.setBusinessId(ccpHead.getBusinessId());
            return commFormSaveRespDto;
        }
        throw new ServiceException("扣费差异流程提交失败!");
    }

    @Override
    public CommFormSaveRespDto submitFormByInvoiceDiscount(DiffFormReductionVO diffFormReductionVO) {
        CommCcpHead ccpHead = diffFormReductionVO.getCommCcpHead();
        ccpHead.setProcType(AcrcProcTypeEnum.AR07.getProcType());
        ccpHead.setProcTypeTxt(AcrcProcTypeEnum.AR07.getProcTypeDesc());
        ccpHead.setBusinessType(AcrcProcTypeEnum.AR0702.getProcType());
        ccpHead.setBusinessTypeTxt(AcrcProcTypeEnum.AR0702.getProcTypeDesc());
        return SpringUtils.getAopProxy(this).submitForm(diffFormReductionVO, OaNodeType.CREATE.getCode());
    }

    @Slave
    @Override
    public DiffFormReductionDto getFormData(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.getOne(Wrappers.<CommCcpHead>lambdaQuery().eq(CommCcpHead::getBusinessId, businessId));
        //获取当前人
        R<SysUser> userByAd = userService.getUserByAd(commCcpHead.getCreateBy(), SecurityConstants.INNER);
        if (ObjectUtil.isNotEmpty(userByAd.getData())) {
            SysUser sysUser = userByAd.getData();
            commCcpHead.setCreateByTxt(sysUser.getUserFullName());
        } else {
            //后台系统账号
            MasterData backendAccount = BatchFormUtils.getBackendAccount();
            if (StringUtils.equals(commCcpHead.getCreateBy(), backendAccount.getValue())) {
                commCcpHead.setCreateByTxt(backendAccount.getLabel());
            }
        }
        String batchNo = commCcpHead.getBatchNo();
        String compareAmountTypeTxt = StringUtils.EMPTY;
        if(StringUtils.isNotEmpty(batchNo)){
            AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            if(ObjectUtil.isNotEmpty(batchHead)){
                String compareAmountType = batchHead.getBalanceCompareAmountType();
                compareAmountTypeTxt = MatchUtil.convertBalanceAmountDesc(compareAmountType);
            }
        }
        DiffFormReductionDto diffFormReductionDto = new DiffFormReductionDto();
        diffFormReductionDto.setCommCcpHead(commCcpHead);
        DiffFormReductionHead reductionHead = diffFormReductionHeadService.getByBusinessId(businessId);
        reductionHead.setCompareAmountTypeTxt(compareAmountTypeTxt);
        diffFormReductionDto.setReductionHead(reductionHead);
        List<DiffFormReductionDetail> reductionDetails = diffFormReductionDetailService.getByBusinessId(businessId);
        if (CollUtil.isNotEmpty(reductionDetails)) {
            //将reductionDetails按照扣款类型分组
            Map<String, List<DiffFormReductionDetail>> reductionDetail =
                    reductionDetails.stream().collect(Collectors.groupingBy(DiffFormReductionDetail::getDeductionType));
            //错扣差异明细
            diffFormReductionDto.setIncorrectReductionDetails(reductionDetail.get(DiffReductionConstant.REDUCTION_TYPE_INCORRECT));
            //暂扣差异明细
            diffFormReductionDto.setTempReductionDetails(reductionDetail.get(DiffReductionConstant.REDUCTION_TYPE_TEMP));
        }
        return diffFormReductionDto;
    }

    @Override
    public CommFormSaveRespDto submitFormStacFee(DiffFormReductionVO formVo) {
        CommCcpHead ccpHead = formVo.getCommCcpHead();
        ccpHead.setProcType(AcrcProcTypeEnum.AR07.getProcType());
        ccpHead.setProcTypeTxt(AcrcProcTypeEnum.AR07.getProcTypeDesc());
        ccpHead.setBusinessType(AcrcProcTypeEnum.AR0703.getProcType());
        ccpHead.setBusinessTypeTxt(AcrcProcTypeEnum.AR0703.getProcTypeDesc());
        return SpringUtils.getAopProxy(this).submitForm(formVo, OaNodeType.CREATE.getCode());
    }

}
