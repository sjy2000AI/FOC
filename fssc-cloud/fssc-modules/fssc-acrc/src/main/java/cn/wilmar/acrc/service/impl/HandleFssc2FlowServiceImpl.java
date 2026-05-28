package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.Fssc2ReimbInfo;
import cn.wilmar.acrc.api.domain.Fssc2ReturnMessage;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.DiffFormBillReimbRelation;
import cn.wilmar.acrc.domain.dto.BrcrCostDetailDTO;
import cn.wilmar.acrc.domain.dto.BrcrCostInfoDTO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.EncryptUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: HandleFssc2FlowServiceImpl
 * @Description: 2.0流程处理接口实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-10-24 11:02
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-10-24 11:02
 * @Comments: 2.0流程处理接口实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class HandleFssc2FlowServiceImpl implements IHandleFssc2FlowService {

    private final IHandleBillItemService handleBillItemService;
    private final IDiffFormBillReimbRelationService reimbRelationService;
    private final IDiffFormBillItemService diffFormBillItemService;
    private final ICommCcpHeadService commCcpHeadService;
    private final RedisService redisService;
    private final IStacFormBillFeeItemService stacBillFeeService;
    
    @Value("${epm.secret.epmEncryptKey}")
    private String epmEncryptKey;

    @Autowired
    public HandleFssc2FlowServiceImpl(IHandleBillItemService handleBillItemService,
                                      IDiffFormBillReimbRelationService reimbRelationService,
                                      IDiffFormBillItemService diffFormBillItemService,
                                      ICommCcpHeadService commCcpHeadService,
                                      RedisService redisService,
                                      IStacFormBillFeeItemService stacBillFeeService) {
        this.handleBillItemService = handleBillItemService;
        this.reimbRelationService = reimbRelationService;
        this.diffFormBillItemService = diffFormBillItemService;
        this.commCcpHeadService = commCcpHeadService;
        this.redisService = redisService;
        this.stacBillFeeService = stacBillFeeService;
    }

    @Override
    public boolean handleReimburseProc(Fssc2ReimbInfo fssc2ReimbInfo) {
        if(StringUtils.equals(AcrcProcTypeEnum.AR05.getProcType(), fssc2ReimbInfo.getCcp3ProcType())
        ||StringUtils.contains(fssc2ReimbInfo.getCcp3BusinessId(), AcrcProcTypeEnum.AR05.getProcType())){
            return handleBillItemService.handleBillReimburseProc(fssc2ReimbInfo);
        }
        if( StringUtils.equals(AcrcProcTypeEnum.AR11.getProcType(), fssc2ReimbInfo.getCcp3ProcType())
                ||StringUtils.contains(fssc2ReimbInfo.getCcp3BusinessId(), AcrcProcTypeEnum.AR11.getProcType())){
            return stacBillFeeService.handleBillReimburseProc(fssc2ReimbInfo);
        }
        return true;
    }

    @Slave
    @Override
    public BrcrCostInfoDTO findReimbLoanList(String reimbBusinessId) {
        //查询3.0可报销借贷项信息
        BrcrCostInfoDTO brcrCostInfoDTO = new BrcrCostInfoDTO();
        Fssc2ReturnMessage msg = new Fssc2ReturnMessage();
        if(StringUtils.isEmpty(reimbBusinessId)){
            msg.setResult(StacConstant.COMM_RESULT_E);
            msg.setResultTxt("没有查询参数！");
            brcrCostInfoDTO.setMsg(msg);
            return brcrCostInfoDTO;
        }
        //根据报销单查询票折行项目信息
        List<DiffFormBillReimbRelation> relateList = reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                .eq(DiffFormBillReimbRelation::getReimbBusinessId, reimbBusinessId));
        if(CollUtil.isNotEmpty(relateList)){
            List<BrcrCostDetailDTO> infoList = new ArrayList<>();
            Map<String, List<DiffFormBillReimbRelation>> reimbMap = relateList.stream().collect(
                    Collectors.groupingBy(DiffFormBillReimbRelation::getBillBusinessId));
            if(ObjectUtil.isNotEmpty(reimbMap)){
                //查询票折流程
                for(String billBusinessId : reimbMap.keySet()){
                    CollUtil.addAll(infoList, handleBillItemService.findReimbLoanList(billBusinessId, reimbMap.get(billBusinessId)));
                }
            }
            brcrCostInfoDTO.setMsg(msg);
            brcrCostInfoDTO.setInfoList(infoList);
        }
        return brcrCostInfoDTO;
    }

    @Slave
    @Override
    public BrcrCostInfoDTO findReimbBrcrKeys(List<BrcrCostDetailDTO> input) {
        BrcrCostInfoDTO brcrCostInfoDTO = new BrcrCostInfoDTO();
        Fssc2ReturnMessage msg = new Fssc2ReturnMessage();
        // 参数校验
        if (CollUtil.isEmpty(input)) {
            msg.setResult(StacConstant.COMM_RESULT_E);
            msg.setResultTxt("没有查询参数！");
            brcrCostInfoDTO.setMsg(msg);
            return brcrCostInfoDTO;
        }

        // 提取查询条件
        List<String> billBizId = input.stream()
                .map(BrcrCostDetailDTO::getBrcrId)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();

        Set<String> keySet = input.stream()
                .map(item -> String.join(AcrcConstant.STR_CONNECTOR, item.getBrcrId(), item.getExpenseName()))
                .collect(Collectors.toSet());

        if (CollUtil.isEmpty(billBizId) || CollUtil.isEmpty(keySet)) {
            return brcrCostInfoDTO;
        }

        // 查询差旅单明细项
        List<DiffFormBillItem> itemList = diffFormBillItemService.list(
                new LambdaQueryWrapper<DiffFormBillItem>()
                        .in(DiffFormBillItem::getBusinessId, billBizId)
        );

        if (CollUtil.isEmpty(itemList)) {
            return brcrCostInfoDTO;
        }

        // 过滤目标明细项
        List<DiffFormBillItem> aimedItemList = itemList.stream()
                .filter(item -> keySet.contains(String.join(
                        AcrcConstant.STR_CONNECTOR,
                        item.getBusinessId(),
                        item.getExpenseName(),
                        String.valueOf(item.getId())
                )))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(aimedItemList)) {
            return brcrCostInfoDTO;
        }

        // 批量查询关联数据
        List<DiffFormBillReimbRelation> relateList = reimbRelationService.list(
                new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .in(DiffFormBillReimbRelation::getBillBusinessId, billBizId)
        );

        Map<String, String> actApplyNoMap = relateList.stream()
                .collect(Collectors.toMap(
                        rel -> String.join(AcrcConstant.STR_CONNECTOR,
                                rel.getBillBusinessId(),
                                rel.getBillItemId().toString()),
                        DiffFormBillReimbRelation::getActApplyNo,
                        (first, second) -> first
                ));

        // 查询抬头信息
        List<CommCcpHead> headList = commCcpHeadService.list(
                new LambdaQueryWrapper<CommCcpHead>()
                        .in(CommCcpHead::getBusinessId, billBizId)
        );

        Map<String, CommCcpHead> headMap = headList.stream()
                .collect(Collectors.toMap(
                        CommCcpHead::getBusinessId,
                        head -> head,
                        (first, second) -> first
                ));

        // 构建结果
        List<BrcrCostDetailDTO> result = aimedItemList.stream()
                .map(item -> {
                    String itemKey = String.join(AcrcConstant.STR_CONNECTOR,
                            item.getBusinessId(),
                            String.valueOf(item.getId()));
                    String actApplyNo = actApplyNoMap.get(itemKey);
                    CommCcpHead head = headMap.getOrDefault(item.getBusinessId(), new CommCcpHead());
                    return TicketDiscountUtils.buildBrcrCostDetail(item, head, actApplyNo);
                })
                .collect(Collectors.toList());

        brcrCostInfoDTO.setInfoList(result);
        msg.setResult(StacConstant.COMM_RESULT_S);
        brcrCostInfoDTO.setMsg(msg);
        return brcrCostInfoDTO;
    }

    @Override
    public String getReimbUrl(String reimbBusinessId, String formType) {
        if (org.apache.commons.lang3.StringUtils.equalsAny(formType, AcrcConstant.URL_TYPE_TODO, AcrcConstant.URL_TYPE_HIS)) {
            if (StringUtils.isEmpty(reimbBusinessId)) {
                return StringUtils.EMPTY;
            }

            try {
                // 获取所有必要参数
                Map<String, String> params = getReimbUrlParams(reimbBusinessId);
                if (ObjectUtil.isEmpty(params)) {
                    return StringUtils.EMPTY;
                }

                // 构建并返回URL
                return buildReimbUrl(params, formType);

            } catch (Exception e) {
                log.error("获取EPM报销单加密地址失败！", e);
                throw new ServiceException("获取EPM报销单加密地址失败！");
            }
        } else {
            throw new ServiceException("不支持的报销单类型！");
        }
    }

    private Map<String, String> getReimbUrlParams(String reimbBusinessId) throws Exception {
        // 获取配置
        String epmHost = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.FSSC2_DOMAIN_URL);
        String encryptKey = epmEncryptKey;

        // 确定流程类型和路径
        String path = null;
        String procType = null;

        if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E02)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E02;
            path = "actv";
        } else if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E07)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E07;
            path = "prom";
        } else if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E11)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E11;
            path = "actv";
        } else if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E17)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E17;
            path = "actv";
        }

        if (StringUtils.isEmpty(procType)) {
            return null;
        }

        // 生成SSO票据
        String userName = SecurityContextHolder.getUserName();
        String dateStr = DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
        log.info("生成SSO票据：userName={},dateStr={},encryptKey={}", userName, dateStr, encryptKey);
        String ssoTicket = EncryptUtils.aesEncrypt(
                userName + "@@" + dateStr,
                encryptKey, EncryptUtils.AESCBCPKCS7Padding, EncryptUtils.IV_SPEC_STR
        );

        // 返回所有参数
        Map<String, String> params = new HashMap<>();
        params.put("epmHost", epmHost);
        params.put("businessId", reimbBusinessId);
        params.put("procType", procType);
        params.put("path", path);
        params.put("ssoTicket", ssoTicket);

        log.info("EPM2系统参数：epmHost={},businessId={},procType={},path={},ssoTicket={},encryptKey={}",
                epmHost, reimbBusinessId, procType, path, ssoTicket, encryptKey);

        return params;
    }

    private String buildReimbUrl(Map<String, String> params, String type) {
        if (AcrcConstant.URL_TYPE_HIS.equals(type)) {
            return String.format(
                    "%s/form~me/%s/index.html?businessId=%s&procType=%s&status=6&from=HIS&source=ProcHisRep&ISEXEC=N&saml2=disabled&sso_ticket=%s#/formMain",
                    params.get("epmHost"),
                    params.get("path"),
                    params.get("businessId"),
                    params.get("procType"),
                    params.get("ssoTicket")
            );
        }else if (AcrcConstant.URL_TYPE_TODO.equals(type)){
            return String.format(
                    "%s/form~me/%s/index.html?businessId=%s&procType=%s&status=5&saml2=disabled&sso_ticket=%s#/formMain",
                    params.get("epmHost"),
                    params.get("path"),
                    params.get("businessId"),
                    params.get("procType"),
                    params.get("ssoTicket")
            );
        }
        return StringUtils.EMPTY;
    }
}
