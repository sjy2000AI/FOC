package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.Fssc2ReturnMessage;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.config.properties.Fssc2Properties;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IFssc2Service;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhouming
 * @version : V1.0
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.service.impl
 * @className: Fssc2ServiceImpl
 * @description:
 * @date : 2024年3月19日 17:52
 */
@Service
@Slf4j
public class Fssc2ServiceImpl implements IFssc2Service {

    private final RedisService redisService;

    private final Fssc2Properties fssc2Properties;

    private final HttpMuleService httpMuleService;

    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public Fssc2ServiceImpl(RedisService redisService,
                            Fssc2Properties fssc2Properties,
                            HttpMuleService httpMuleService,
                            IAcrcMdmService acrcMdmService) {
        this.redisService = redisService;
        this.fssc2Properties = fssc2Properties;
        this.httpMuleService = httpMuleService;
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    public List<BillDiscountApplyFormInfoDto> getBillDiscountApplyFormInfo(BillDiscountApplyFormVO filterVo) {
        log.info("获取票据优惠申请单信息开始");
        if (ObjectUtil.isEmpty(filterVo)) {
            log.error("参数错误");
            return ListUtil.empty();
        }
        List<String> procTypeList;
        String bu = filterVo.getBu();
        if (StringUtils.equals(AcrcConstant.SAP_BUSINESS_UNIT_81, bu)) {
            procTypeList = List.of(DiscountConstant.FSSC2_PROC_TYPE_E02, DiscountConstant.FSSC2_PROC_TYPE_E07);
        } else if (StringUtils.equalsIgnoreCase(DiscountConstant.SALES_ORG_KELLOGG, filterVo.getSalesOrg())) {
            //销售组织=YJSO表示家乐氏
            procTypeList = List.of(DiscountConstant.FSSC2_PROC_TYPE_E17);
        } else {
            procTypeList = List.of(DiscountConstant.FSSC2_PROC_TYPE_E11, DiscountConstant.FSSC2_PROC_TYPE_E07);
        }
        String adAccount = SecurityUtils.getLoginUser().getUsername();
        ActCbpaInfoFilterVo actCbpaInfoFilterVo = ActCbpaInfoFilterVo.builder()
                .adAccount(adAccount)
                .procTypeList(procTypeList)
                .kdgrp(filterVo.getSystem())
                .vkorg(filterVo.getSalesOrg())
                .build();
        AcrcActCbpaInfoDTo actCbpaInfo = getActCbpaInfo(actCbpaInfoFilterVo);
        List<BillDiscountApplyFormInfoDto> applyFormInfoList = new ArrayList<>();
        if (null != actCbpaInfo) {
//            String sysTxt = acrcMdmService.queryKdgrpTxt(filterVo.getSystem());
//            Map<String, String> littleCostTypeMap = TicketDiscountUtils.getLittleCostTypeMap();
            //提炼费用投入小类
            List<String> costSubTypeList = TicketDiscountUtils.extractCostSubType(filterVo.getLittleClassTxt());
            List<String> filterLittleCostTypeList = TicketDiscountUtils.getFilterLittleCostType(filterVo.getLittleClassTxt());
            if (CollUtil.isNotEmpty(actCbpaInfo.getActList())) {
                //根据查询条件中的活动单号和明细单号过滤数据
                List<AcrcActInfoDTO> filterActList = actCbpaInfo.getActList();
                if (StringUtils.isNotEmpty(filterVo.getApplyNo())) {
                    filterActList = actCbpaInfo.getActList().stream()
                            .filter(item -> StringUtils.equals(item.getActvApplyNo(), filterVo.getApplyNo()))
                            .collect(Collectors.toList());
                }
                if (StringUtils.isNotEmpty(filterVo.getApplyDetailNo())) {
                    filterActList = filterActList.stream()
                            .filter(item -> StringUtils.equals(item.getBillNo(), filterVo.getApplyDetailNo()))
                            .collect(Collectors.toList());
                }
                if (CollUtil.isNotEmpty(filterLittleCostTypeList)) {
                    filterActList = filterActList.stream()
                            .filter(item -> StringUtils.isNotEmpty(item.getLittleClassId())
                                    && filterLittleCostTypeList.contains(item.getLittleClassId()))
                            .collect(Collectors.toList());
                }


                if (StringUtils.isNotEmpty(filterVo.getLittleClassTxt()) && CollUtil.isEmpty(filterLittleCostTypeList)) {
                    filterActList = new ArrayList<>();
                }

                List<BillDiscountApplyFormInfoDto> actList = filterActList.stream()
                        .map(item -> BillDiscountApplyFormInfoDto.builder()
                                .applyNo(item.getActvApplyNo())
                                .applyDetailNo(item.getBillNo())
                                .littleClassId(item.getLittleClassId())
                                .littleClassTxt(item.getLittleClassTxt())
                                .applicantTxt(item.getApplicantTxt())
                                .departmentTxt(item.getDepartmentTxt())
                                .applyTopic(item.getActvApplyTheme())
                                .applyStartDate(item.getActvStartDate())
                                .applyEndDate(item.getActvEndDate())
                                .storeTxt(item.getStoreTxt())
                                .budgetAmount(item.getBudgetAmount())
                                .formDetailName(item.getDType())
                                .procType(StringUtils.isNotEmpty(item.getActTypeCode()) && item.getActTypeCode().split(":").length > 0 ? item.getActTypeCode().split(":")[0] : "")
                                .expenseType(StringUtils.isNotEmpty(item.getActTypeCode()) && item.getActTypeCode().split(":").length > 1 ? item.getActTypeCode().split(":")[1] : "")
                                .standardSystemTxt(item.getStandardSystemTxt())
                                // 注意：产线id取自产线编码
                                .prdLineId(item.getPrdLineCode())
                                .detailType(item.getDetailType())
                                .build())
                        .toList();
                applyFormInfoList.addAll(actList);
            }
            if (CollUtil.isNotEmpty(actCbpaInfo.getCbpaList()) && (StringUtils.isEmpty(filterVo.getLittleClassTxt())
                    || (CollUtil.isNotEmpty(costSubTypeList)
                    && costSubTypeList.contains(DiscountConstant.CXMLL_DESC_CC)))) {
                //根据查询条件中的活动单号和明细单号过滤数据
                List<AcrcCbpaInfoDTO> filterCbpaList = actCbpaInfo.getCbpaList();
                if (StringUtils.isNotEmpty(filterVo.getApplyNo())) {
                    filterCbpaList = actCbpaInfo.getCbpaList().stream()
                            .filter(item -> StringUtils.equals(item.getApplyNo(), filterVo.getApplyNo()))
                            .collect(Collectors.toList());
                }
                if (StringUtils.isNotEmpty(filterVo.getApplyDetailNo())) {
                    filterCbpaList = filterCbpaList.stream()
                            .filter(item -> StringUtils.equals(item.getItemFeeNo(), filterVo.getApplyDetailNo()))
                            .collect(Collectors.toList());
                }

                List<BillDiscountApplyFormInfoDto> cbpaList = filterCbpaList.stream()
                        .map(item -> BillDiscountApplyFormInfoDto.builder()
                                .applyNo(item.getApplyNo())
                                .applyDetailNo(item.getItemFeeNo())
                                .littleClassId(item.getBudgetCostId())
                                .littleClassTxt(item.getBudgetCostTxt())
                                .applicantTxt(item.getApplicantTxt())
                                .departmentTxt(item.getDepartmentTxt())
                                .storeTxt(item.getStoreTxt())
                                .yearMonth(item.getYears())
                                .budgetAmount(item.getPlanAmount())
                                .canpayAmount(item.getCanpayAmount())
                                .formDetailName(item.getDType())
                                .procType(StringUtils.isNotEmpty(item.getCbpaTypeCode()) && item.getCbpaTypeCode().split(":").length > 0 ? item.getCbpaTypeCode().split(":")[0] : "")
                                .expenseType(StringUtils.isNotEmpty(item.getCbpaTypeCode()) && item.getCbpaTypeCode().split(":").length > 1 ? item.getCbpaTypeCode().split(":")[1] : "")
                                .standardSystemTxt(item.getStandardSystemTxt())
                                // 注意：产线id取自产线编码
                                .prdLineId(item.getProductLineCode())
                                .projGroupTxt(item.getProjGroupTxt())
                                .build())
                        .toList();
                applyFormInfoList.addAll(cbpaList);
            }
        }
        return applyFormInfoList;
    }

    /**
     * @param filterVo 活动单列表条件
     * @return java.lang.String
     * @description 查询FSSC2 ACT/CBPA数据
     * @author zhoum
     * @date 2024-09-11 13:25
     */
    @Override
    public AcrcActCbpaInfoDTo getActCbpaInfo(ActCbpaInfoFilterVo filterVo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcConstant.FSSC2_ACT_CBPA_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(filterVo);
            log.info("查询FSSC2 ACT/CBPA数据，参数：{}", requestJson);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "查询FSSC2活动单数据", InterfaceType.FSSC2_SERVICE);
            //返回
            R<AcrcActCbpaInfoDTo> actCbpaInfoResp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == actCbpaInfoResp.getCode()) {
                return actCbpaInfoResp.getData();
            }
        } catch (Exception e) {
            log.error("查询FSSC2 ACT/CBPA数据异常，", e);
        }

        return null;
    }

    /**
     * @param dType     明细类型
     * @param actCbpaId ACT/CBPA单号
     * @param billNo    明细编号
     * @return java.lang.String
     * @Description 查询FSSC2 ACT/CBPA明细数据
     * @author xinpu
     * @date 2024-09-11 13:25
     */
    @Override
    public AcrcActInfoDTO getActDetailInfo(String dType, String actCbpaId, String billNo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcConstant.FSSC2_ACT_DETAIL_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //url参数
            Map<String, Object> params = new HashMap<>();
            params.put("dType", dType);
            params.put("actCbpaId", actCbpaId);
            params.put("billNo", billNo);
            //调用接口
            String respEntity = httpMuleService.doGet(url, params, header, "查询FSSC2 ACT明细数据", InterfaceType.FSSC2_SERVICE);
            //返回
            R<AcrcActInfoDTO> actCbpaInfoResp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == actCbpaInfoResp.getCode()) {
                return actCbpaInfoResp.getData();
            }
        } catch (Exception e) {
            log.error("查询FSSC2 ACT明细数据异常，", e);
        }

        return null;
    }

    @Override
    public Fssc2RelatedReturnDataDTO getRelatedReturnInfo(String businessId, String vkorg, String bu, String cust) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_RELATED_RETURN_DATA_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //url参数
            Map<String, Object> params = new HashMap<>();
            params.put("businessId", businessId);
            params.put("vkorg", vkorg);
            params.put("bu", bu);
            params.put("cust", cust);
            //调用接口
            String rs = httpMuleService.doGet(url, params, header, "查询FSSC2关联返还数据", InterfaceType.FSSC2_SERVICE);
            //返回
            R<Fssc2RelatedReturnDataDTO> resp = JSONUtil.toBean(rs, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("查询FSSC2关联返还数据异常，", e);
        }

        return null;
    }

    @Override
    public List<MaterialGrossProfitDTO> queryMaterialGrossProfit(MaterialGrossProfitFilterVO filter) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_MATERAIL_GROSS_PROFIT_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询FSSC2物料毛利数据", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<MaterialGrossProfitDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("查询FSSC2物料毛利数据异常，", e);
        }

        return Collections.emptyList();
    }

    @Override
    public boolean updateMaterialGrossProfit(List<MaterialGrossProfitOccupationVO> list) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_MATERAIL_GROSS_PROFIT_UPDATE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(list);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "更新FSSC2物料毛利占用数据", InterfaceType.FSSC2_SERVICE);
            //返回
            R<Boolean> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("更新FSSC2物料毛利占用数据异常，", e);
        }

        return true;
    }

    @Override
    public List<BillDiscountMergeRuleDTO> queryBillDiscountMergeRule(String vkorg, String bu, String kunnr, String formType) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_BILL_DISCOUNT_MERGE_RULE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            AcrcFormRuleBasisDTO filter = new AcrcFormRuleBasisDTO();
            filter.setSalesOrg(vkorg);
            filter.setCustomer(kunnr);
            filter.setBu(bu);
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询FSSC票折合并规则", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<BillDiscountMergeRuleDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                List<BillDiscountMergeRuleDTO> list = resp.getData();
                return StringUtils.isNotEmpty(formType)
                        ? list.stream().filter(item -> formType.equals(item.getFormType())).toList()
                        : list;
            }
        } catch (Exception e) {
            log.error("查询FSSC票折合并规则异常，", e);
        }

        return Collections.emptyList();
    }

    @Override
    public List<ContractTermDetailDTO> queryContractTermDetail(ContractTermFilterVO filter) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_CONTRACT_TERM_DETAIL_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询FSSC合同条款明细", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<ContractTermDetailDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("查询EPM2.0合同条款明细异常，", e);
        }

        return Collections.emptyList();
    }

    @Override
    public Fssc2ReturnMessage createContractTermForm(TBpmContractTermFormVO formVo) {
        Fssc2ReturnMessage returnMessage = new Fssc2ReturnMessage();
        returnMessage.setResult("S");
        returnMessage.setResultTxt("创建合同冲销流程表单成功!");
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_CONTRACT_TERM_PROC_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(formVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "创建合同冲销流程表单", InterfaceType.FSSC2_SERVICE);
            //返回
            R<Fssc2ReturnMessage> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("创建合同冲销流程表单异常，", e);
            returnMessage.setResult("E");
            returnMessage.setResultTxt("创建合同冲销流程表单失败!");
        }

        return returnMessage;
    }

    @Override
    public List<MasterData> getLittleCostType(String year, String littleCostTypeTxt) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.EPM2_COST_TYPE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            KmisCostTypeFilterVO filter = new KmisCostTypeFilterVO();
            filter.setYear(year);
            filter.setLittleClassTxt(littleCostTypeTxt);
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询费用投入小类", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<KmisCostTypeDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                List<KmisCostTypeDTO> costTypes = resp.getData();
                if (CollUtil.isNotEmpty(costTypes)) {
                    return costTypes.stream()
                            .map(costType ->
                                    new MasterData(null == costType.getRootInvestTypeId() ? StringUtils.EMPTY : costType.getRootInvestTypeId().toString(),
                                            costType.getLittleClassTxt())
                            )
                            .distinct()
                            .toList();
                }
            }
        } catch (Exception e) {
            log.error("查询EPM2.0费用投入小类异常，", e);
            throw new ServiceException("查询EPM2.0费用投入小类异常!" + e.getMessage());
        }
        return ListUtil.empty();
    }

    @Override
    public List<KmisCostTypeDTO> getLittleCostTypeList(String year) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.EPM2_COST_TYPE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            KmisCostTypeFilterVO filter = new KmisCostTypeFilterVO();
            filter.setYear(year);
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询费用投入小类", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<KmisCostTypeDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("查询EPM2.0费用投入小类清单异常，", e);
            throw new ServiceException("查询EPM2.0费用投入小类清单异常!" + e.getMessage());
        }
        return ListUtil.empty();
    }

    @Override
    public List<KmisCostTypeDTO> getLittleCostTypeListByYears(List<String> years) {
        if (CollUtil.isEmpty(years)) {
            return ListUtil.empty();
        }
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.EPM2_COST_TYPE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数：传入年份列表，一次查询多年数据
            KmisCostTypeFilterVO filter = new KmisCostTypeFilterVO();
            filter.setYearList(years);
            String requestJson = JSONUtil.toJsonStr(filter);
            log.info("批量查询EPM2.0费用投入小类清单，年份：{}", years);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "批量查询费用投入小类", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<KmisCostTypeDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("批量查询EPM2.0费用投入小类清单异常，", e);
            throw new ServiceException("批量查询EPM2.0费用投入小类清单异常!" + e.getMessage());
        }
        return ListUtil.empty();
    }

    @Override
    public Fssc2ReturnMessage createMarketingReimbForm(Fssc2ProcessFormVO formVo) {
        Fssc2ReturnMessage returnMessage = new Fssc2ReturnMessage();
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.EPM2_CREATE_FORM_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            String requestJson = JSONUtil.toJsonStr(formVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "创建营销费用报销流程表单", InterfaceType.FSSC2_SERVICE);
            //返回参数
            R<Fssc2ProcessReturnData> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()
                    && resp.getData() != null && StringUtils.isNotBlank(resp.getData().getBusinessId())) {
                returnMessage.setResult(CommonConstants.SUCCESS);
                returnMessage.setBusinessId(resp.getData().getBusinessId());
            } else {
                returnMessage.setResult(CommonConstants.FAIL);
                returnMessage.setResultTxt("创建营销费用报销流程表单失败！");
            }
        } catch (Exception e) {
            log.error("创建营销费用报销流程表单异常，", e);
            returnMessage.setResult(CommonConstants.FAIL);
            returnMessage.setResultTxt("创建营销费用报销流程表单异常，" + e);
        }
        return returnMessage;
    }

    @Override
    public List<BillDiscountReimbFormInfoDTO> getBillDiscountReimbFormInfo(List<String> billBusinessIds) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.EPM2_REIMB_INFO_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            String requestJson = JSONUtil.toJsonStr(billBusinessIds);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询营销费用报销单信息", InterfaceType.FSSC2_SERVICE);
            R<List<BillDiscountReimbFormInfoDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                List<BillDiscountReimbFormInfoDTO> data = resp.getData();
                if (CollUtil.isNotEmpty(data)) {
                    //从billBusinessIds找出在data中不存在的reimbBusinessId，不存在表示营销费用报销单草稿已经被删除
                    List<String> reimbBusinessIds = data.stream().map(BillDiscountReimbFormInfoDTO::getReimbBusinessId).toList();
                    List<String> notExistReimbBusinessIds = billBusinessIds.stream().filter(businessId -> !reimbBusinessIds.contains(businessId)).toList();
                    if (CollUtil.isNotEmpty(notExistReimbBusinessIds)) {
                        SpringUtils.getBean(DiffFormBillReimbRelationServiceImpl.class).deleteByReimbBusinessId(notExistReimbBusinessIds);
                    }
                } else {
                    SpringUtils.getBean(DiffFormBillReimbRelationServiceImpl.class).deleteByReimbBusinessId(billBusinessIds);
                }
                return resp.getData();
            } else {
                throw new ServiceException("查询营销费用报销单信息失败!");
            }
        } catch (Exception e) {
            log.error("查询营销费用报销单信息异常，", e);
            throw new ServiceException("查询营销费用报销单信息异常!" + e.getMessage());
        }
    }

    @Override
    public List<ContractTermItemDTO> queryContractAccrueInfo(String vkorg, String kunnr, String bu) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_CONTRACT_ACCRUE_DETAIL_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            AcrcFormRuleBasisDTO filter = new AcrcFormRuleBasisDTO();
            filter.setSalesOrg(vkorg);
            filter.setCustomer(kunnr);
            filter.setBu(bu);
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询2.0合同条款计提明细", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<ContractTermItemDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("查询2.0合同条款计提明细异常，", e);
        }

        return Collections.emptyList();
    }

    @Override
    public List<ContractTermQcDTO> queryContractDeductList(Fssc2ContractDeductionFilterVO filter) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.CCP2_CONTRACT_DEDUCT_DETAIL_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询2.0合同扣费记录", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<ContractTermQcDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("查询2.0合同扣费记录异常，", e);
        }

        return Collections.emptyList();
    }

    private String getAuthorization() {
        //Basic认证
        String username = fssc2Properties.getBasicAuth().getUsername();
        String password = fssc2Properties.getBasicAuth().getPassword();
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.US_ASCII));
        return "Basic " + new String(encodedAuth);
    }

    @Override
    public List<AcrcRptContractDeductionRecord> getCcp2ContractReport(String vkorg, List<String> sysList) {
        if (StringUtils.isEmpty(vkorg) || CollUtil.isEmpty(sysList)) {
            // 入参为空时，返回
            return new ArrayList<>();
        }
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + DictConstant.CCP2_SYNC_TERMS_REPORT_DATA);
        if (com.ruoyi.common.core.utils.StringUtils.isEmpty(url)) {
            log.error("获取同步CCP2的合同条款报表数据地址失败");
            throw new ServiceException("获取同步CCP2的合同条款报表数据地址失败");
        }
        // 处理请求报文
        Map<String, List<String>> requestMap = new HashMap<>();
        requestMap.put(vkorg, sysList);
        // 处理请求头
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(requestMap);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "同步Ccp2合同条款数据", InterfaceType.FSSC2_SERVICE);
            //返回
            R<List<AcrcRptContractDeductionRecord>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            }
        } catch (Exception e) {
            log.error("同步Ccp2合同条款数据异常，", e);
        }
        return new ArrayList<>();
    }

    @Override
    public List<EpmAccountDeductionFormDTO> getAccountDeductionForm(EpmAccountDeductionFormFilterVO filter) {
        //接口地址
        String url = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.EPM_ACCOUNT_DEDUCTION_FORM_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询EPM可关联报销单", InterfaceType.FSSC2_SERVICE);
            R<List<EpmAccountDeductionFormDTO>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            if (CommonConstants.FSSC2_SUCCESS == resp.getCode()) {
                return resp.getData();
            } else {
                log.warn("查询EPM可关联报销单返回非成功结果，code={}，msg={}", resp.getCode(), resp.getMsg());
            }
        } catch (Exception e) {
            log.error("查询EPM可关联报销单异常，", e);
            throw new ServiceException("查询EPM可关联报销单异常！" + e.getMessage());
        }
        return Collections.emptyList();
    }
}
