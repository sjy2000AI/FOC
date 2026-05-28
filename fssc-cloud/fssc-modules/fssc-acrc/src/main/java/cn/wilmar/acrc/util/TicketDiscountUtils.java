package cn.wilmar.acrc.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteMdmDataService;
import com.ruoyi.system.api.RemoteSapDivisionService;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.*;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.time.Year;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.util
 * @ClassName: TicketDiscountUtils
 * @Description: 票折工具类
 * @Author: yangmingrui
 * @CreateAt: 2024-11-07 18:07
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-07 18:07
 * @Comments: 票折工具类
 * @version: V1.0
 */
@Slf4j
public class TicketDiscountUtils {

    private TicketDiscountUtils() {

    }

    /**
     * 近 N 年费用投入小类查询的年份上限，防止外部传入过大导致大量重复远程请求
     */
    private static final int MAX_RECENT_YEAR_NUM = 5;
    /**
     * @MethodName: convertDeductionCauseDesc
     * @Description: 转换扣款类型和原因分类描述
     * @Author: yangmingrui
     * @Date: 2024/11/7 18:10
     * @param: list
     */
    public static void convertDeductionCauseDesc(List<CfgDeductionTypeCauseRelation> list) {
        //处理描述字段
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(true,
                    DictConstant.FORM_TYPE,
                    DiscountConstant.DEDUCTION_TYPE,
                    DiscountConstant.CAUSE_CATEGORY);
            //获取扣款类型及原因分类key-value map
            Map<String, String> procTypeMap = output.get(StringUtils.toCamelCase(DictConstant.FORM_TYPE));
            Map<String, String> dtMap = output.get(StringUtils.toCamelCase(DiscountConstant.DEDUCTION_TYPE));
            Map<String, String> ccMap = output.get(StringUtils.toCamelCase(DiscountConstant.CAUSE_CATEGORY));
            AtomicInteger idx = new AtomicInteger(1);
            list.forEach(item -> {
                item.setItemNo(idx.getAndIncrement());
                item.setProcTypeTxt(procTypeMap.getOrDefault(item.getProcType(), AcrcConstant.EMPTY_STRING));
                item.setDeductionTypeTxt(dtMap.getOrDefault(item.getDeductionTypeCode(), AcrcConstant.EMPTY_STRING));
                item.setCauseCategoryTxt(ccMap.getOrDefault(item.getCauseCategoryCode(), AcrcConstant.EMPTY_STRING));
                item.setAmountTypeTxt(DiscountConstant.AMOUNT_TYPE_UNRESTRICTED != item.getAmountTypeCode() ?
                        (DiscountConstant.AMOUNT_TYPE_POSITIVE == item.getAmountTypeCode() ? "正数" : "负数")
                        : "正数/负数");
            });
        }
    }

    /**
     * @MethodName: converDeductionBearDesc
     * @Description: 转换扣款类型和差异承担方配置描述字段
     * @Author: yangmingrui
     * @Date: 2024/11/25 10:58
     * @param: list
     */
    public static void converDeductionBearDesc(List<CfgDiscountTypeBear> list) {
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(true,
                    DictConstant.FORM_TYPE,
                    DiscountConstant.DEDUCTION_TYPE,
                    DiscountConstant.AR05_DIFF_BEARER);
            //获取扣款类型及原因分类key-value map
            Map<String, String> procTypeMap = output.get(StringUtils.toCamelCase(DictConstant.FORM_TYPE));
            Map<String, String> dtMap = output.get(StringUtils.toCamelCase(DiscountConstant.DEDUCTION_TYPE));
            Map<String, String> bearMap = output.get(StringUtils.toCamelCase(DiscountConstant.AR05_DIFF_BEARER));
            list.forEach(item -> {
                item.setProcTypeTxt(procTypeMap.getOrDefault(item.getProcType(), AcrcConstant.EMPTY_STRING));
                item.setDeductionTypeTxt(dtMap.getOrDefault(item.getDeductionTypeCode(), AcrcConstant.EMPTY_STRING));
                item.setBearTxt(bearMap.getOrDefault(item.getBearCode(), AcrcConstant.EMPTY_STRING));
            });
        }
    }

    /**
     * @MethodName: converDeductionModeCfgDesc
     * @Description: 转换扣款类型&处理方式&订单原因配置描述字段
     * @Author: yangmingrui
     * @Date: 2024/11/25 11:12
     * @param: list
     */
    public static void converDeductionModeCfgDesc(List<CfgDiscountTypeMode> list) {
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(true,
                    DictConstant.FORM_TYPE,
                    DiscountConstant.DEDUCTION_TYPE,
                    DiscountConstant.AR05_HANDE_MODE);
            //获取扣款类型及原因分类key-value map
            Map<String, String> procTypeMap = output.get(StringUtils.toCamelCase(DictConstant.FORM_TYPE));
            Map<String, String> dtMap = output.get(StringUtils.toCamelCase(DiscountConstant.DEDUCTION_TYPE));
            Map<String, String> dealTypeMap = output.get(StringUtils.toCamelCase(DiscountConstant.AR05_HANDE_MODE));
            ICfgLoanBusinessReasonService cfgLoanBusinessReasonService = SpringUtils.getBean(ICfgLoanBusinessReasonService.class);
            List<CfgLoanBusinessReason> orderTypeList = cfgLoanBusinessReasonService.list(new QueryWrapper<CfgLoanBusinessReason>()
                    .select("distinct order_type, order_type_txt")
                    .lambda()
                    .orderByAsc(CfgLoanBusinessReason::getOrderType));
            Map<String, String> otMap = new HashMap<>();
            if (CollUtil.isNotEmpty(orderTypeList)) {
                otMap = orderTypeList.stream()
                        .collect(Collectors.toMap(
                                CfgLoanBusinessReason::getOrderType,
                                obj -> obj.getOrderType() + "-" + obj.getOrderTypeTxt(),
                                (oldValue, newValue) -> oldValue
                        ));
            }
            Map<String, String> finalOtMap = otMap;
            list.forEach(item -> {
                item.setProcTypeTxt(procTypeMap.getOrDefault(item.getProcType(), AcrcConstant.EMPTY_STRING));
                item.setDeductionTypeTxt(dtMap.getOrDefault(item.getDeductionTypeCode(), AcrcConstant.EMPTY_STRING));
                item.setDiscountModeTxt(dealTypeMap.getOrDefault(item.getDiscountModeCode(), AcrcConstant.EMPTY_STRING));
                int amtTypeCode = NumberUtil.nullToZero(item.getAmountTypeCode());
                String amtTypeTxt = DiscountConstant.AMOUNT_TYPE_UNRESTRICTED != amtTypeCode ?
                        (DiscountConstant.AMOUNT_TYPE_POSITIVE == amtTypeCode ? "正数" : "负数")
                        : "正数/负数";
                item.setAmountTypeTxt(amtTypeTxt);
                item.setOrderTypeTxt(finalOtMap.getOrDefault(item.getOrderTypeCode(), AcrcConstant.EMPTY_STRING));
            });
        }
    }

    /**
     * @MethodName: convertToCcp3ReturnData
     * @Description: 将2.0关联返还数据转换为3.0格式
     * @Author: yangmingrui
     * @Date: 2024/12/18 19:10
     * @param: data
     * @return: cn.wilmar.acrc.domain.DiffFormFeeAssociation
     */
    public static DiffFormFeeAssociation convertToCcp3ReturnData(Fssc2ReturnData data) {
        DiffFormFeeAssociation bean = new DiffFormFeeAssociation();
        bean.setId(null);
        //销售组织代码
        bean.setSalesOrg(data.getSalesOrg());
        //事业部代码
        bean.setBu(data.getBu());
        //客户代码
        bean.setCust(data.getCust());
        //单据号
        bean.setBusinessId(data.getBusinessId());
        //行项目序号
        bean.setItemIndex(NumberUtil.toBigDecimal(data.getStrItemNum()));
        //费用金额
        bean.setFeeAmount(data.getBuckleAmount());
        //关联业务单号
        bean.setRelationBusId(data.getRelationBusId());
        //关联行项目序号
        bean.setRelationItemIndex(NumberUtil.toBigDecimal(data.getRelationItemNum()));
        //关联行的费用金额
        bean.setReFeeAmount(data.getReBuckleAmount());
        //当前已被关联金额
        bean.setPaidAmount(data.getPaidAmount());
        //本次返还金额
        bean.setCurrAmount(data.getCurrAmount());
        return bean;
    }

    /**
     * @MethodName: convertToCcp3ReturnList
     * @Description: 将2.0关联返还数据转换为3.0格式
     * @Author: yangmingrui
     * @Date: 2024/12/18 19:11
     * @param: fssc2List
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormFeeAssociation>
     */
    public static List<DiffFormFeeAssociation> convertToCcp3ReturnList(List<Fssc2ReturnData> fssc2List) {
        List<DiffFormFeeAssociation> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(fssc2List)) {
            for (Fssc2ReturnData bean : fssc2List) {
                DiffFormFeeAssociation item = convertToCcp3ReturnData(bean);
                list.add(item);
            }
        }
        return list;
    }

    /**
     * @MethodName: queryAcrcRuleForm
     * @Description: 查询对账规则
     * @Author: yangmingrui
     * @Date: 2025/4/8 14:32
     * @param: acrcCustDataForm
     * @return: cn.wilmar.acrc.api.domain.AcrcRuleForm
     */
    public static AcrcRuleForm queryAcrcRuleForm(AcrcCustDataFormDTO acrcCustDataForm) {
        if (ObjectUtil.isNotEmpty(acrcCustDataForm)) {
            List<CustDataTemplate> stExcelList = acrcCustDataForm.getStExcelList();
            List<AcrcFormDiscountFeeDTO> dfExcelList = acrcCustDataForm.getDfExcelList();
            String gsdm = StringUtils.EMPTY;
            String bu = StringUtils.EMPTY;
            String sudf = StringUtils.EMPTY;
            if (CollUtil.isNotEmpty(stExcelList)) {
                CustDataTemplate first = stExcelList.getFirst();
                //按第一行的销售组织，事业部，客户，获取智能对账系统配置信息
                gsdm = first.getGsdm();
                bu = first.getBu();
                sudf = first.getSudf();
            } else if (CollUtil.isNotEmpty(dfExcelList)) {
                AcrcFormDiscountFeeDTO first = dfExcelList.getFirst();
                //按第一行的销售组织，事业部，客户，获取智能对账系统配置信息
                gsdm = first.getGsdm();
                bu = first.getBu();
                sudf = first.getSudf();
            }

            IAcrcFormRuleService ruleService = SpringUtils.getBean(IAcrcFormRuleService.class);
            return ruleService.queryRuleFormByBusKey(gsdm, bu, sudf);
        }
        return null;
    }

    /**
     * @MethodName: genFiter
     * @Description: 生成过滤条件类
     * @Author: yangmingrui
     * @Date: 2025/1/22 9:31
     * @param: acrcCustDataForm
     * @return: cn.wilmar.acrc.domain.vo.BaseBatchVO
     */
    public static BaseBatchVO genFiter(AcrcCustDataFormDTO acrcCustDataForm) {
        BaseBatchVO filter = new BaseBatchVO();
        if (ObjectUtil.isNotEmpty(acrcCustDataForm)) {
            List<CustDataTemplate> stExcelList = acrcCustDataForm.getStExcelList();
            List<AcrcFormDiscountFeeDTO> dfExcelList = acrcCustDataForm.getDfExcelList();
            String gsdm = "";
            String bu = "";
            String sudf = "";
            String batchNo = "";
            if (CollUtil.isNotEmpty(stExcelList)) {
                CustDataTemplate first = stExcelList.getFirst();
                //按第一行的销售组织，事业部，客户，获取智能对账系统配置信息
                gsdm = first.getGsdm();
                bu = first.getBu();
                sudf = first.getSudf();
                batchNo = first.getBatchNo();
            } else if (CollUtil.isNotEmpty(dfExcelList)) {
                AcrcFormDiscountFeeDTO first = dfExcelList.getFirst();
                //按第一行的销售组织，事业部，客户，获取智能对账系统配置信息
                gsdm = first.getGsdm();
                bu = first.getBu();
                sudf = first.getSudf();
                batchNo = first.getBatchNo();
            }
            filter.setSalesOrg(gsdm);
            filter.setCust(sudf);
            filter.setBu(bu);
            filter.setBatchNo(batchNo);
        }
        return filter;
    }

    /**
     * @MethodName: getProjectTeamMap
     * @Description: 获取归属项目组
     * @Author: yangmingrui
     * @Date: 2025/2/27 14:09
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getProjectTeamMap() {
        Map<String, String> map = new HashMap<>();
        RemoteMdmDataService mdmDataService = SpringUtils.getBean(RemoteMdmDataService.class);
        R<List<MdmSapProjectTeam>> result = mdmDataService.queryProjectTeam(SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            List<MdmSapProjectTeam> list = result.getData();
            for (MdmSapProjectTeam bean : list) {
                map.put(bean.getProjectTeam(), bean.getProjectTeamTxt());
            }
        }
        return map;
    }

    /**
     * @MethodName: getMaterialGroupMap
     * @Description: 获取物料组-产线
     * @Author: yangmingrui
     * @Date: 2025/2/27 14:10
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getMaterialGroupMap() {
        Map<String, String> map = new HashMap<>();
        RemoteMdmDataService mdmDataService = SpringUtils.getBean(RemoteMdmDataService.class);
        R<List<MdmSapMaterialGroup>> result = mdmDataService.queryMaterialGroup(SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            List<MdmSapMaterialGroup> list = result.getData();
            for (MdmSapMaterialGroup bean : list) {
                map.put(bean.getMaterialGroup(), bean.getMaterialGroupTxt());
            }
        }
        return map;
    }

    /**
     * @Description 查询所有产品组TSPAT
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @Author xinpu
     * @Date 2025-03-03 19:06
     */
    public static Map<String, String> getAllSapDivision() {
        Map<String, String> map = new HashMap<>();
        RemoteSapDivisionService sapDivisionService = SpringUtils.getBean(RemoteSapDivisionService.class);
        R<List<MdmSapDivision>> result = sapDivisionService.getAll(SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            List<MdmSapDivision> list = result.getData();
            for (MdmSapDivision bean : list) {
                map.put(bean.getSpart(), bean.getVtext());
            }
        }
        return map;
    }

    /**
     * @MethodName: existUnMtchSettlement
     * @Description: 判断对账批次是否存在未匹配的收退货结算单
     * @Author: yangmingrui
     * @Date: 2025/3/3 18:12
     * @param: batchNo
     * @return: boolean
     */
    public static boolean existUnMtchSettlement(String batchNo) {
        if (StringUtils.isNotEmpty(batchNo)) {
            IAcrcFormMarketDataService formMarketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
            List<AcrcFormMarketData> list = formMarketDataService.queryFormMarketDataFromMaster(
                    batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            return CollUtil.isNotEmpty(list) && list.stream().anyMatch(
                    bean -> StringUtils.equals(AcrcConstant.CUST_DATA_TYPE_SETTLEMENT, bean.getSlDataType()));
        }
        return true;
    }

    /**
     * @MethodName: getItemFileMap
     * @Description: 根据业务单号查询行项目附件
     * @Author: yangmingrui
     * @Date: 2025-7-18 11:07:49
     * @param: businessId
     * @return: java.util.Map<java.lang.String, java.lang.Integer>
     */
    public static Map<String, Integer> getItemFileMap(String businessId) {
        Map<String, Integer> map = new HashMap<>();
        if (StringUtils.isEmpty(businessId)) {
            return map;
        }

        RemoteFileService fileService = SpringUtils.getBean(RemoteFileService.class);
        R<List<FileFormInfo>> result = fileService.getItemFileList(businessId, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            for (FileFormInfo fileInfo : result.getData()) {
                String fullBusinessId = fileInfo.getBusinessId();
                int connectorIndex = fullBusinessId.indexOf(AcrcConstant.STR_CONNECTOR);
                if (connectorIndex != -1) {
                    String itemNo = fullBusinessId.substring(connectorIndex + 1);
                    map.merge(itemNo, 1, Integer::sum);
                }
            }
        }

        return map;
    }

    /**
     * @MethodName: convertContractTermFormVo
     * @Description: 转换合同条款表单
     * @Author: yangmingrui
     * @Date: 2025/7/19 14:00
     * @param: commCcpHead
     * @param: diffBatchHead
     * @param: itemList
     * @return: cn.wilmar.acrc.domain.vo.TBpmContractTermFormVO
     */
    public static TBpmContractTermFormVO convertContractTermFormVo(
            CommCcpHead commCcpHead, DiffFormBatchHead diffBatchHead, List<DiffFormBillItem> itemList) {
        TBpmContractTermFormVO formVo = new TBpmContractTermFormVO();
        //表头信息
        TBpmContractTermHead header = new TBpmContractTermHead();
        header.setProcType(AcrcConstant.SUB_PROC_CODE_HT02);
        header.setProcTypeTxt(AcrcConstant.SUB_PROC_DESC_HT02);
        header.setBusinessType(AcrcConstant.SUB_BUSI_CODE_HT02003);
        header.setBusinessTypeTxt(AcrcConstant.SUB_BUSI_DESC_HT02003);
        header.setVkorg(diffBatchHead.getSalesOrg());
        header.setVkorgTxt(diffBatchHead.getSalesOrgTxt());
        header.setBukrs(commCcpHead.getCompany());
        header.setBuktx(commCcpHead.getCompanyTxt());
        header.setKdgrp(diffBatchHead.getSys());
        header.setKtext(diffBatchHead.getSysTxt());
        // 数据类型:01-手工,02-上传
        header.setDataType("01");

        //获取当前人
        SysUser sysUser = null;
        RemoteUserService userService = SpringUtils.getBean(RemoteUserService.class);
        R<SysUser> userByAd = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        if (ObjectUtil.isNotEmpty(userByAd.getData())) {
            sysUser = userByAd.getData();
        }
        //如果当前人的HrUserId不为空，获取HR表中员工信息
        if (ObjectUtil.isNotEmpty(sysUser)) {
            //按员工号获取员工主数据
            header.setApplicant(sysUser.getUserName());
            header.setApplicantTxt(sysUser.getUserFullName());
            header.setCompany(sysUser.getBukrs());
            RemoteMdmDataService mdmDataService = SpringUtils.getBean(RemoteMdmDataService.class);
            R<MdmSapBukrs> byBukrs = mdmDataService.getByBukrs(sysUser.getBukrs());
            if (ObjectUtil.isNotEmpty(byBukrs.getData())) {
                header.setCompanyTxt(byBukrs.getData().getName1());
            }
            header.setDepartment(sysUser.getDeptId());
            header.setDepartmentTxt(sysUser.getDeptName());
            header.setCreateBy(sysUser.getUserName());
            header.setCreateByTxt(sysUser.getUserFullName());
            header.setCreateAt(DateUtils.getNowDate());
            header.setLastModified(DateUtils.getNowDate());
            header.setLastModifiedBy(sysUser.getUserName());
            header.setLastModifiedByTxt(sysUser.getUserFullName());
        }

        header.setParentBusinessId(diffBatchHead.getBusinessId());
        header.setParentProcessId(commCcpHead.getFlowInstanceId());
        formVo.setHeader(header);

        //行项目信息
        List<String> wlList = itemList.stream().map(DiffFormBillItem::getMrtl).distinct().toList();
        Map<String, MdmSapMaterialHead> mrtlMap = BatchFormUtils.getMatHeadMap(wlList);
        List<TBpmContractTermItem> items = new ArrayList<>();
        int itemId = 1;
        for (DiffFormBillItem item : itemList) {
            TBpmContractTermItem itemBean = new TBpmContractTermItem();
            //物料小小类
            String mrtl = item.getMrtl();
            if (StringUtils.isNotEmpty(mrtl) && mrtlMap.containsKey(mrtl)) {
                itemBean.setMatnrSmallType(mrtlMap.get(mrtl).getXxlei2());
            }
            // 行项目序号自增
            itemBean.setItemId("" + (itemId++));
            // 生成记账凭证是否成功，如果默认为空时，视图找不到记录
            itemBean.setTyp(CommonConstants.NO_FLAG);
            itemBean.setBukrs(commCcpHead.getCompany());
            itemBean.setVkorg(diffBatchHead.getSalesOrg());
            itemBean.setBu(diffBatchHead.getBu());
            // 信贷范围
            itemBean.setKkber(null);
            // 产线
            itemBean.setYline(null);
            itemBean.setKunnr(commCcpHead.getCustomer());
            itemBean.setKuntx(commCcpHead.getCustomerTxt());
            // 是否含税扣除:是
            itemBean.setTaxInclusive("01");
            // 计算基础是否含税:是
            itemBean.setCountBasisTax("01");
            // 计提/调整/冲销金额：折后含税金额
            itemBean.setAmount(item.getBuckleAmount());
            // 内部审批单号
            itemBean.setOrderid(item.getOrderId());
            // 合同条款编号
            itemBean.setContractTermsId(item.getContractTermsId());
            // 合同约定条款
            itemBean.setContractTermsTxt(null);
            // 合同条款内容
            itemBean.setContractTermsType(item.getContractTermsType());
            items.add(itemBean);
        }

        formVo.setItems(items);
        return formVo;
    }

    /**
     * @MethodName: convertDiffReductionFormVo
     * @Description: 转换扣费差异审批流程表单数据
     * @Author: yangmingrui
     * @Date: 2025/7/23 13:37
     * @param: commCcpHead
     * @param: diffBatchHead
     * @param: itemList
     * @return: cn.wilmar.acrc.domain.vo.DiffFormReductionVO
     */
    public static DiffFormReductionVO convertDiffReductionFormVo(String remarks,
                                                                 CommCcpHead commCcpHead, DiffFormBatchHead diffBatchHead, List<DiffFormBillItem> itemList) {
        if (ObjectUtil.isEmpty(commCcpHead) || ObjectUtil.isEmpty(diffBatchHead) || CollUtil.isEmpty(itemList)) {
            return null;
        }

        DiffFormReductionVO formVo = new DiffFormReductionVO();
        //1、公共表头
        CommCcpHead commHead = new CommCcpHead();
        commHead.setId(null);
        commHead.setBusinessId(null);
        commHead.setAttachNum(null);
        commHead.setAttachmentId(null);
        commHead.setBatchNo(diffBatchHead.getBatchNo());
        commHead.setParentBusinessId(diffBatchHead.getBusinessId());
        commHead.setParentProcessId(commCcpHead.getFlowInstanceId());
        commHead.setSalesOrg(diffBatchHead.getSalesOrg());
        commHead.setSalesOrgTxt(diffBatchHead.getSalesOrgTxt());
        commHead.setBukrs(commCcpHead.getBukrs());
        commHead.setBukrsTxt(commCcpHead.getBukrsTxt());
        commHead.setGrpDesc(diffBatchHead.getGrp());
        commHead.setSysCode(diffBatchHead.getSys());
        commHead.setSysTxt(diffBatchHead.getSysTxt());
        commHead.setBu(diffBatchHead.getBu());
        commHead.setBuTxt(diffBatchHead.getBuTxt());
        commHead.setCustomer(diffBatchHead.getCust());
        commHead.setCustomerTxt(diffBatchHead.getCustTxt());
        commHead.setProcStatus(null);
        commHead.setRemarks(remarks);
        commHead.setAdvance(0);
        commHead.setSaleEmployees(BatchFormUtils.getSaleEmployees(commHead.getSalesOrg(), commHead.getCustomer(), commHead.getBu()));
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        //补全申请人信息
        commCcpHeadService.fillUpCommonFields(commHead);
        //补全公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3 编码，销售区域信息
        commCcpHeadService.completeHead(commHead);
        //补全开票方式信息
        BatchFormUtils.fillOutInvoiceMethod(commHead);
        formVo.setCommCcpHead(commHead);

        //2、业务表头
        DiffFormReductionHead reductionHead = new DiffFormReductionHead();
        //单据号
        reductionHead.setBusinessId(null);
        //票折流程业务单号
        reductionHead.setDiffBillBusinessId(diffBatchHead.getBusinessId());
        //票折流程整体扣费金额合计
        BigDecimal totalAmt = NumberUtil.nullToZero(diffBatchHead.getBillTotalBuckleAmount());
        //扣费差异金额合计:①票折流程中，是否错扣=错扣/暂扣款 且扣费金额（含税）＜0 且扣费差异审批完成的行明细  实扣金额（含税）或拆分金额合计
        //②当前扣费差异审批流，错扣金额合计+暂扣金额合计
        BigDecimal otherAmt = TicketDiscountUtils.getTotalDiffReductionAmt(diffBatchHead.getBusinessId());
        BigDecimal totalBuckleDiffAmount = itemList.stream()
                .map(i -> i.getSplitOriginalIndex() != null ? i.getSplitAmount() : i.getBuckleAmount())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalBuckleDiffAmount = NumberUtil.add(totalBuckleDiffAmount, otherAmt);
        reductionHead.setTotalBuckleDiffAmount(totalBuckleDiffAmount);
        //扣费差异金额占比
        reductionHead.setTotalBuckleDiffAmountPercentage(0 == totalAmt.compareTo(BigDecimal.ZERO) ? BigDecimal.ZERO
                : NumberUtil.div(NumberUtil.mul(totalBuckleDiffAmount, new BigDecimal("100")), totalAmt, 2, RoundingMode.HALF_UP));
        //对账比较金额
        reductionHead.setBatchAmount(diffBatchHead.getBillTotalBuckleBatch());
        //扣费金额合计：票折流程实扣金额(折后含税)合计
        reductionHead.setTotalBuckleAmount(diffBatchHead.getBillTotalBuckleAmount());
        //错扣金额合计:扣费差异审批流程-错扣明细部分：扣费金额合计
        BigDecimal ckAmount = itemList.stream().filter(item -> DiscountConstant.DEDUCTION_TYPE_INCORRECT_DEDUCTION.equals(item.getDeductionType()))
                .map(i -> i.getSplitOriginalIndex() != null ? i.getSplitAmount() : i.getBuckleAmount())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        reductionHead.setTotalBuckleIncorrectAmount(ckAmount);
        //错扣差异金额占比
        reductionHead.setTotalBuckleIncorrectAmountPercentage(0 == totalAmt.compareTo(BigDecimal.ZERO) ? BigDecimal.ZERO
                : NumberUtil.div(NumberUtil.mul(ckAmount, new BigDecimal("100")), totalAmt, 2, RoundingMode.HALF_UP));
        //暂扣金额合计:扣费差异审批流程-暂扣款（客户原因）明细部分：扣费金额合计
        BigDecimal zkAmount = itemList.stream().filter(item -> DiscountConstant.DEDUCTION_TYPE_WITHHELD.equals(item.getDeductionType()))
                .map(i -> i.getSplitOriginalIndex() != null ? i.getSplitAmount() : i.getBuckleAmount())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        reductionHead.setTotalBuckleTempAmount(zkAmount);
        //暂扣差异金额占比
        reductionHead.setTotalBuckleTempAmountPercentage(0 == totalAmt.compareTo(BigDecimal.ZERO) ? BigDecimal.ZERO
                : NumberUtil.div(NumberUtil.mul(zkAmount, new BigDecimal("100")), totalAmt, 2, RoundingMode.HALF_UP));
        formVo.setReductionHead(reductionHead);

        //3、行项目明细
        List<DiffFormReductionDetail> reductionDetails = new ArrayList<>();
        for (DiffFormBillItem item : itemList) {
            DiffFormReductionDetail reductionDetail = new DiffFormReductionDetail();
            BigDecimal splitOriginalIndex = item.getSplitOriginalIndex();
            //业务单号
            reductionDetail.setBusinessId(null);
            //账单扣费名称
            reductionDetail.setExpenseName(item.getExpenseName());
            //扣费金额(含税)
            if (null == splitOriginalIndex) {
                reductionDetail.setBuckleAmount(item.getBuckleAmount());
            } else {
                //拆分行项目取拆分金额
                reductionDetail.setBuckleAmount(item.getSplitAmount());
            }
            //处理方式
            reductionDetail.setRefundType(item.getRefundType());
            //原因分类
            reductionDetail.setReasonType(item.getReasonType());
            //扣款类型
            reductionDetail.setDeductionType(item.getDeductionType());
            //备注
            reductionDetail.setRemarks(item.getComments());
            //父流程行项目ID
            reductionDetail.setParentItemId(item.getId());
            reductionDetails.add(reductionDetail);
        }

        formVo.setReductionDetails(reductionDetails);
        return formVo;
    }

    /**
     * @MethodName: convertCfgFeeMappingDesc
     * @Description: 转换费用配置表描述字段
     * @Author: yangmingrui
     * @Date: 2025/8/14 15:36
     * @param: list
     */
    public static void convertCfgFeeMappingDesc(boolean linked, List<CfgDiscountFeeMapping> list) {
        if (CollUtil.isNotEmpty(list)) {
            IAcrcMdmService mdmService = SpringUtil.getBean(IAcrcMdmService.class);
            Map<String, String> vkorgMap = mdmService.queryVkorgMap();
            Map<String, String> sysMap = mdmService.getSysMap();
            Map<String, String> littleCostTypeMap = TicketDiscountUtils.getLittleCostTypeMap();
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(false, DiscountConstant.DICT_DEDUCTION_METHOD);
            //获取扣款方式key-value map
            Map<String, String> dmMap = output.get(StringUtils.toCamelCase(DiscountConstant.DICT_DEDUCTION_METHOD));
            for (CfgDiscountFeeMapping item : list) {
                String vkorg = item.getVkorg();
                String vkorgTxt = vkorgMap.get(vkorg);
                item.setVkorgTxt(linked ? BatchFormUtils.linkCodeDesc("-", vkorg, vkorgTxt) : vkorgTxt);

                String kdgrp = item.getKdgrp();
                String kdgrpTxt = sysMap.get(kdgrp);
                item.setKdgrpTxt(linked ? BatchFormUtils.linkCodeDesc("-", kdgrp, kdgrpTxt) : kdgrpTxt);

                String deductionMethod = item.getDeductionMethod();
                String deductionMethodTxt = dmMap.get(deductionMethod);
                item.setDeductionMethodTxt(linked ? BatchFormUtils.linkCodeDesc(
                        "-", deductionMethod, deductionMethodTxt) : deductionMethodTxt);
                item.setCsTxt(item.getCscode());
                item.setInvestSubCategoryTxt(littleCostTypeMap.get(item.getInvestSubCategory()));
            }
        }
    }

    /**
     * @MethodName: convertCfgMtchContractDesc
     * @Description: 转换匹配合同条款配置表描述字段
     * @Author: yangmingrui
     * @Date: 2025/8/14 22:00
     * @param: linked
     * @param: list
     */
    public static void convertCfgMtchContractDesc(boolean linked, List<CfgMatchContractTerm> list) {
        if (CollUtil.isNotEmpty(list)) {
            IAcrcMdmService mdmService = SpringUtil.getBean(IAcrcMdmService.class);
            Map<String, String> vkorgMap = mdmService.queryVkorgMap();
            Map<String, String> sysMap = mdmService.getSysMap();
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(false, DiscountConstant.MATCH_DIMENSION);
            //获取匹配维度key-value map
            Map<String, String> mdMap = output.get(StringUtils.toCamelCase(DiscountConstant.MATCH_DIMENSION));
            for (CfgMatchContractTerm item : list) {
                String vkorg = item.getVkorg();
                String vkorgTxt = vkorgMap.get(vkorg);
                item.setVkorgTxt(linked ? BatchFormUtils.linkCodeDesc("-", vkorg, vkorgTxt) : vkorgTxt);

                String kdgrp = item.getKdgrp();
                String kdgrpTxt = sysMap.get(kdgrp);
                item.setKdgrpTxt(linked ? BatchFormUtils.linkCodeDesc("-", kdgrp, kdgrpTxt) : kdgrpTxt);

                String mtchDimension = item.getMatchDimension();
                String mtchDimensionTxt = null;
                if (mtchDimension.contains(",")) {
                    String[] str = mtchDimension.split(",");
                    StringBuilder sbd = new StringBuilder();
                    for (String s : str) {
                        String txt = mdMap.get(s);
                        sbd.append(txt).append(";");
                    }
                    mtchDimensionTxt = sbd.toString();
                } else {
                    mtchDimensionTxt = mdMap.get(mtchDimension);
                }
                item.setMatchDimensionTxt(mtchDimensionTxt);
            }
        }
    }

    /**
     * @MethodName: convertBillAccountItemDesc
     * @Description: 转换记账明细描述字段
     * @Author: yangmingrui
     * @Date: 2025/8/21 20:15
     * @param: linked
     * @param: list
     */
    public static void convertBillAccountItemDesc(boolean linked, List<DiffFormAccountItem> list) {
        Map<String, Map<String, String>> output = DictUtil.getDictDataMap(linked, DiscountConstant.COST_CATEGORY);
        //获取匹配维度key-value map
        Map<String, String> ccMap = output.get(StringUtils.toCamelCase(DiscountConstant.COST_CATEGORY));
        for (DiffFormAccountItem item : list) {
            String prodLine = item.getProdLine();
            String prodLineTxt = TicketDiscountUtils.getAllSapDivision().get(prodLine);
            item.setProdLineTxt(BatchFormUtils.linkCodeDesc("-", prodLine, prodLineTxt));
            String dalei = item.getDalei();
            String datxt = item.getDatxt();
            item.setDatxt(BatchFormUtils.linkCodeDesc("-", dalei, datxt));
            String xilei = item.getXilei();
            String xicht = item.getXicht();
            item.setXicht(BatchFormUtils.linkCodeDesc("-", xilei, xicht));
            String xxlei2 = item.getXxlei2();
            String xxtxt2 = item.getXxtxt2();
            item.setXxtxt2(BatchFormUtils.linkCodeDesc("-", xxlei2, xxtxt2));
            item.setCostCategoryTxt(ccMap.getOrDefault(item.getCostCategory(), AcrcConstant.EMPTY_STRING));
        }
    }

    public static void convertContractDetailDesc(boolean linked, List<ContractTermDetailDTO> list) {
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(linked,
                    DictConstant.ACRC_CONTRACT_COST_TYPE);
            //获取扣款类型及原因分类key-value map
            Map<String, String> costTypeMap = output.get(StringUtils.toCamelCase(DictConstant.ACRC_CONTRACT_COST_TYPE));
            list.forEach(item -> {
                item.setCostTypeTxt(costTypeMap.getOrDefault(item.getCostType(), AcrcConstant.EMPTY_STRING));
            });
        }
    }

    /**
     * @MethodName: convertBillItemDesc
     * @Description: 转换账单明细描述字段
     * @Author: yangmingrui
     * @Date: 2025/9/22 16:06
     * @param: billItemList
     */
    public static void convertBillItemDesc(List<DiffFormBillItem> billItemList) {
        Map<String, Map<String, String>> output = DictUtil.getDictDataMap(true, DiscountConstant.COST_CATEGORY);
        //获取匹配维度key-value map
        Map<String, String> ccMap = output.get(StringUtils.toCamelCase(DiscountConstant.COST_CATEGORY));

        if (CollUtil.isNotEmpty(billItemList)) {
            Integer ar07OFormId = BatchFormUtils.getFormId(AcrcProcTypeEnum.AR07.getProcType(), AcrcProcTypeEnum.AR0702.getProcType());
            Map<String, String> orderReasonMap = new HashMap<>();
            Map<String, String> bizReasonMap = new HashMap<>();
            fillOrderAndBizReasonMap(orderReasonMap, bizReasonMap);
            Map<String, String> littleCostTypeMap = TicketDiscountUtils.getLittleCostTypeMap();

            Map<String, String> diffApproveProcStatusMap = TicketDiscountUtils.getDiffApproveProctatusMap(billItemList);

            for (DiffFormBillItem item : billItemList) {
                item.setOrderReasonTxt(orderReasonMap.getOrDefault(item.getOrderReason(), AcrcConstant.EMPTY_STRING));
                item.setBusiReasonTxt(bizReasonMap.getOrDefault(item.getBusiReason(), AcrcConstant.EMPTY_STRING));

                // 处理多选的CostSubType
                String costSubTypeTxt = convertMultiValue(item.getCostSubType(), littleCostTypeMap);
                item.setCostSubTypeTxt(costSubTypeTxt);

                item.setRelateDeductionFormId(ar07OFormId);
                item.setCostCategoryTxt(ccMap.getOrDefault(item.getCostCategory(), AcrcConstant.EMPTY_STRING));
                item.setDiffApproveStatus(diffApproveProcStatusMap.getOrDefault(item.getDiffApproveBid(), AcrcConstant.EMPTY_STRING));
                //扣费差异驳回作废后，处理方式未清空
                if (ProcessConstants.Status.CANCELED.getState().equals(item.getDiffApproveStatus())) {
                    item.setRefundType(null);
                }
            }
        }
    }

    /**
     * 将用逗号分隔的多选值转换为对应的文本描述
     * @param multiValue 用逗号分隔的多个值（如："value1,value2,value3"）
     * @param valueMap 值到文本的映射Map
     * @return 用逗号分隔的多个文本描述
     */
    public static String convertMultiValue(String multiValue, Map<String, String> valueMap) {
        if (StringUtils.isBlank(multiValue)) {
            return AcrcConstant.EMPTY_STRING;
        }

        // 分割多选值
        String[] values = multiValue.split(",");
        List<String> texts = new ArrayList<>();

        for (String value : values) {
            String trimmedValue = value.trim();
            if (StringUtils.isNotBlank(trimmedValue)) {
                // 从Map中获取对应的文本，如果没有则使用空字符串
                String text = valueMap.getOrDefault(trimmedValue, AcrcConstant.EMPTY_STRING);
                texts.add(text);
            }
        }

        // 用逗号拼接所有文本
        return String.join(",", texts);
    }

    public static void fillOrderAndBizReasonMap(Map<String, String> orderReasonMap, Map<String, String> bizReasonMap) {
        ICfgLoanBusinessReasonService cfgLoanBusinessReasonService = SpringUtil.getBean(ICfgLoanBusinessReasonService.class);
        List<CfgLoanBusinessReason> list = cfgLoanBusinessReasonService.list();
        if (CollUtil.isNotEmpty(list)) {
            for (CfgLoanBusinessReason item : list) {
                orderReasonMap.put(item.getOrderType(), BatchFormUtils.linkCodeDesc("-", item.getOrderType(), item.getOrderTypeTxt()));
                bizReasonMap.put(item.getBusiReason(), BatchFormUtils.linkCodeDesc("-", item.getBusiReason(), item.getBusiReasonTxt()));
            }
        }
    }

    /**
     * @MethodName: genMtchContractKey
     * @Description: 生成匹配合同条款key
     * @Author: yangmingrui
     * @Date: 2025/8/25 15:39
     * @param: mtchDimension
     * @return: java.lang.String
     */
    public static String genMtchContractKey(String mtchDimension, DiffFormBillItem item) {
        StringBuilder sbd = new StringBuilder();
        Arrays.asList(mtchDimension.split(",")).forEach(attrName -> {
            String tmpStr = BeanUtil.getProperty(item, attrName);
            sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
        });
        return sbd.toString();
    }

    public static String genMtchContractKey(String mtchDimension, StacFormBillFeeItem item) {
        StringBuilder sbd = new StringBuilder();
        Arrays.asList(mtchDimension.split(",")).forEach(attrName -> {
            String tmpStr = BeanUtil.getProperty(item, attrName);
            sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
        });
        return sbd.toString();
    }

    /**
     * @MethodName: getContractTermKey
     * @Description: 获取匹配合同条款key
     * @Author: yangmingrui
     * @Date: 2025/8/25 16:04
     * @param: mtchDimension
     * @param: term
     * @return: java.lang.String
     */
    public static String getContractTermKey(String mtchDimension, ContractTermDetailDTO term) {
        final Map<String, String> ATTRIBUTE_MAPPING = Map.of(
                "saleTo", "kunnr",
                "cscode", "csCode",
                "mrtlMidClss", "xilei"
        );

        return Arrays.stream(mtchDimension.split(","))
                .map(attrName -> ATTRIBUTE_MAPPING.getOrDefault(attrName, attrName))
                .map(attrName -> StringUtils.trim(BeanUtil.getProperty(term, attrName)))
                .collect(Collectors.joining(AcrcConstant.STR_CONNECTOR, AcrcConstant.STR_CONNECTOR, ""));
    }

    /**
     * @MethodName: getMtchedContractTerm
     * @Description: 获取匹配的合同条款
     * @Author: yangmingrui
     * @Date: 2025/8/25 16:17
     * @param: billItem
     * @param: list
     * @return: cn.wilmar.acrc.domain.dto.ContractTermDetailDTO
     */
    public static ContractTermDetailDTO getMtchedContractTerm(String mtchDimension, DiffFormBillItem billItem, List<ContractTermDetailDTO> list) {
        /*
         * 3、根据费用映射表自动带出是否合同内费用，费用投入小类，厂编，合同费用名称（配置表合同条款内容），不在映射表中的费用是否合同内费用、费用投入小类为空，人工编辑;
         * 5、根据合同条款匹配基本逻辑（销售组织+系统+账单扣费名称+合同扣费区间）及匹配逻辑配置表匹配合同条款：
         * ①根据票折流程中销售组织+系统在合同条款报表中找相同销售组织+系统的数据
         * ②账单扣费名称或映射的费用名称与合同条款内容一致
         * ③合同条款的生效日期和结束时间完全覆盖合同费用区间：生效日期≤合同费用区间开始日期，结束时间≥合同费用区间截止日期
         * 5.1若匹配到唯一合同条款，则自动带出该合同条款的合同条款编号（后台记录key值：合同条款编号+合同条款附加编号+内部审批单号）
         * 5.2若不能匹配到合同条款或者匹配到2个及以上合同条款，则不自动带出合同条款，需人工选择
         */
        if (CollUtil.isEmpty(list)) {
            return null;
        }

        // 提取账单项关键信息
        String expenseName = billItem.getExpenseName();
        String contractTermsType = billItem.getContractTermsType();
        Date startDate = billItem.getContractStartDate();
        Date endDate = billItem.getContractEndDate();

        //如果合同费用区间为空，则不匹配，留待前端选择
        if (null == startDate || null == endDate) {
            return null;
        }

        List<ContractTermDetailDTO> result = list.stream()
                .filter(term -> {
                    // 1. 维度匹配检查
                    if (StringUtils.isNotEmpty(mtchDimension)) {
                        String billItemKey = TicketDiscountUtils.genMtchContractKey(mtchDimension, billItem);
                        String termKey = TicketDiscountUtils.getContractTermKey(mtchDimension, term);
                        if (!StringUtils.equals(billItemKey, termKey)) {
                            return false;
                        }
                    }

                    // 2. 费用名称匹配检查
                    String termContractTermsType = term.getContractTermsType();
                    boolean isNameMatched = StringUtils.equals(expenseName, termContractTermsType)
                            || StringUtils.contains(contractTermsType, termContractTermsType);
                    if (!isNameMatched) {
                        return false;
                    }

                    // 3. 日期范围匹配检查：生效日期≤合同费用区间开始日期，结束时间≥合同费用区间截止日期
                    // startDate >= termStartDate
                    boolean isStartDateValid = DateUtil.compare(startDate, term.getStartDate()) >= 0;
                    // endDate <= termEndDate
                    boolean isEndDateValid = DateUtil.compare(endDate, term.getEndDate()) <= 0;

                    return isStartDateValid && isEndDateValid;
                })
                .toList();

        // 若不能匹配到合同条款或者匹配到2个及以上合同条款，则不自动带出合同条款，需人工选择
        return CollUtil.isNotEmpty(result) && result.size() == 1 ? result.getFirst() : null;
    }

    /**
     * @MethodName: getTotalDiffReductionAmt
     * @Description: 计算票折流程扣费差异金额
     * @Author: yangmingrui
     * @Date: 2025/8/30 21:14
     * @param: businessId
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getTotalDiffReductionAmt(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return BigDecimal.ZERO;
        }

        IDiffFormBillItemService billItemService = SpringUtil.getBean(IDiffFormBillItemService.class);
        List<DiffFormBillItem> list = billItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
        );

        if (CollUtil.isEmpty(list) || list.stream().allMatch(obj -> StringUtils.isEmpty(obj.getDiffApproveBid()))) {
            return BigDecimal.ZERO;
        }

        //扣费差异累计金额：①票折流程中，是否错扣=错扣/暂扣款 且扣费金额（含税）＜0 且扣费差异审批完成的行明细  实扣金额（含税）或拆分金额合计②当前扣费差异审批流，错扣金额合计+暂扣金额合计
        return list.stream().filter(obj -> StringUtils.isNotEmpty(obj.getDiffApproveBid())
                        && ProcessConstants.Status.COMPLETED.getState().equals(obj.getDiffApproveStatus())
                        && 0 > NumberUtil.nullToZero(obj.getSplitOriginalIndex() != null ? obj.getSplitAmount() : obj.getBuckleAmount()).compareTo(BigDecimal.ZERO))
                .map(i -> i.getSplitOriginalIndex() != null ? i.getSplitAmount() : i.getBuckleAmount())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * @MethodName: getFssc2ProcessFormHead
     * @Description: 转换2.0通用表头
     * @Author: yangmingrui
     * @Date: 2025/9/1 17:55
     * @param: businessId
     * @return: cn.wilmar.acrc.domain.vo.Fssc2ProcessFormHead
     */
    public static Fssc2ProcessFormHead getFssc2ProcessFormHead(String businessId, BigDecimal paymentAmount,
                                                               CommCcpHead commHead, DiffFormBatchHead diffHead) {
        Fssc2ProcessFormHead head = new Fssc2ProcessFormHead();
        //原系统唯一的单据号
        head.setBillNo(businessId);
        //源系统类型
        head.setBillType(commHead.getProcType());
        //EPM流程类型(固定值，由EPM提供)
        head.setProcType(null);
        //EPM业务类型(固定值，由EPM提供)
        head.setBusinessType(null);
        //公司代码
        head.setCompanyCode(commHead.getBukrs());
        //公司名称
        head.setCompanyTxt(commHead.getBukrsTxt());

        //获取当前人
        SysUser sysUser = null;
        RemoteUserService userService = SpringUtils.getBean(RemoteUserService.class);
        R<SysUser> userByAd = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        if (ObjectUtil.isNotEmpty(userByAd.getData())) {
            sysUser = userByAd.getData();
        }
        //如果当前人的HrUserId不为空，获取HR表中员工信息
        if (ObjectUtil.isNotEmpty(sysUser)) {
            //HR部门ID
            head.setDepartment(sysUser.getDeptId());
            //HR部门名称
            head.setDepartmentTxt(sysUser.getDeptName());
            //申请人域账号
            head.setApplicantAd(sysUser.getUserName());
            //申请人HR工号
            head.setApplicant(sysUser.getUserHrId());
            //申请人姓名
            head.setApplicantTxt(sysUser.getUserFullName());
            //提单人
            head.setCreateBy(sysUser.getUserName());
            //提单人姓名
            head.setCreateByTxt(sysUser.getUserFullName());
        }


        //本次付款金额
        head.setPaymentAmount(paymentAmount);
        //期望付款日
        head.setExpectPayDate(null);
        //付款方式(不传值默认T 银行转账)
        head.setPaymentMethod(null);
        //报销事由
        head.setDescription(null);
        //成本中心
        head.setCostCenter(diffHead.getCostCenter());
        //成本中心描述
        head.setCostCenterTxt(diffHead.getCostCenterTxt());
        //币种(不传值默认CNY)
        head.setCurrency("CNY");
        //币种描述
        head.setCurrencyTxt("人民币");
        return head;
    }

    /**
     * @MethodName: getFssc2ProcessPayment
     * @Description: 获取报销收款人信息
     * @Author: yangmingrui
     * @Date: 2025/9/1 20:49
     * @param: commHead
     * @param: totalAmount
     * @return: cn.wilmar.acrc.domain.vo.Fssc2ProcessPayment
     */
    public static Fssc2ProcessPayment getFssc2ProcessPayment(CommCcpHead commHead, BigDecimal totalAmount) {
        Fssc2ProcessPayment payment = new Fssc2ProcessPayment();
        payment.setPayee(commHead.getCustomer());
        payment.setPayeeTxt(commHead.getCustomerTxt());
        payment.setPaymentAmount(totalAmount);
        payment.setSeqNo("1");
        return payment;
    }

    /**
     * @MethodName: getReimbDetail
     * @Description: 转换报销明细信息
     * @Author: yangmingrui
     * @Date: 2025/9/1 20:59
     * @param: businessId
     * @param: billItems
     * @param: actData
     * @return: cn.wilmar.acrc.domain.vo.Fssc2ProcessFormDetail
     */
    public static Fssc2ProcessFormDetail getReimbDetail(String businessId, List<DiffFormBillItem> billItems,
                                                        DiffFormBatchHead diffHead,
                                                        List<BillDiscountApplyFormInfoDto> actList) {
        BillDiscountApplyFormInfoDto actFirst = actList.getFirst();

        Fssc2ProcessFormDetail formDetail = new Fssc2ProcessFormDetail();
        //借贷项明细
        int loanSeqNo = 1;
        List<Fssc2OnLoanDetail> loanDetailList = new ArrayList<>();
        for (DiffFormBillItem billItem : billItems) {
            Fssc2OnLoanDetail loanDetail = buildLoanDetail(billItem, diffHead, actFirst);
            loanDetail.setSeqNo("" + loanSeqNo++);
            loanDetailList.add(loanDetail);
        }
        formDetail.setOnLoanDetail(loanDetailList);

        //报销明细信息
        String reimbProcType = getReimbProcType(diffHead, actFirst.getProcType());
        String expenseType = actFirst.getExpenseType();
        if (DiscountConstant.FSSC2_PROC_TYPE_E07.equals(reimbProcType)) {
            List<Fssc2PromReimbDetail> promReimbDetails = new ArrayList<>();
            int seqNo = 1;
            for (BillDiscountApplyFormInfoDto actData : actList) {
                Fssc2PromReimbDetail reimbDetail = buildPromReimbDetail(diffHead, actData);
                reimbDetail.setSeqNo("" + seqNo++);
                promReimbDetails.add(reimbDetail);
            }
            formDetail.setPromReimbDetails(promReimbDetails);
        } else if (DiscountConstant.FSSC2_PROC_TYPE_E11.equals(reimbProcType)) {
            List<Fssc2MkActvDetail> mkActvDetails = new ArrayList<>();
            for (BillDiscountApplyFormInfoDto actData : actList) {
                Fssc2MkActvDetail mkActvDetail = buildMkActvDetail(diffHead, actData);
                mkActvDetails.add(mkActvDetail);
            }
            formDetail.setMkActvDetails(mkActvDetails);
        } else if (DiscountConstant.FSSC2_PROC_TYPE_E02.equals(reimbProcType) ||
                DiscountConstant.FSSC2_PROC_TYPE_E17.equals(reimbProcType)) {
            if (DiscountConstant.FSSC2_EXPENSE_TYPE_DS.equals(expenseType)) {
                List<Fssc2DirectSaleDetail> directSaleDetails = new ArrayList<>();
                int seqNo = 1;
                for (BillDiscountApplyFormInfoDto actData : actList) {
                    Fssc2DirectSaleDetail saleDetail = buildDirectSaleDetail(diffHead, actData);
                    saleDetail.setSeqNo("" + seqNo++);
                    directSaleDetails.add(saleDetail);
                }
                formDetail.setDirectSaleDetails(directSaleDetails);
            } else if (DiscountConstant.FSSC2_EXPENSE_TYPE_PT.equals(expenseType)) {
                List<Fssc2PromDetail> promptDetails = new ArrayList<>();
                for (BillDiscountApplyFormInfoDto actData : actList) {
                    Fssc2PromDetail promptDetail = buildPromDetail(diffHead, actData);
                    promptDetails.add(promptDetail);
                }
                formDetail.setPromptDetails(promptDetails);
            }
        }
        return formDetail;
    }

    private static String getReimbProcType(DiffFormBatchHead head, String actProcType) {
        if (ObjectUtil.isEmpty(head) || StringUtils.isEmpty(actProcType)) {
            return StringUtils.EMPTY;
        }
        if (actProcType.length() > 4) {
            //活动单流程类型是E02E17的情况
            if (StringUtils.equalsIgnoreCase(DiscountConstant.SALES_ORG_KELLOGG, head.getSalesOrg())) {
                actProcType = DiscountConstant.FSSC2_PROC_TYPE_E17;
            }
            actProcType = DiscountConstant.FSSC2_PROC_TYPE_E02;
        }
        return actProcType;
    }

    private static Fssc2PromDetail buildPromDetail(DiffFormBatchHead diffHead,
                                                   BillDiscountApplyFormInfoDto actData) {
        Fssc2PromDetail detail = new Fssc2PromDetail();
        //单据号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //业务线
        detail.setBusinessLineCode(null);
        //业务线描述
        detail.setBusinessLineTxt(null);
        //kmis活动申请单ID
        detail.setActvApplyId(actData.getApplyId());
        //kmis活动申请单号
        detail.setActvApplyNo(actData.getApplyNo());
        //kmis促销费明细ID
        detail.setActvPromDetailId(actData.getApplyDetailId());
        //kmis促销费明细编号
        detail.setActvPromDetailNo(actData.getApplyDetailNo());
        //产线
        detail.setPrdLine(null);
        //产线描述
        detail.setPrdLineTxt(null);
        //品牌
        detail.setBrand(null);
        //品牌描述
        detail.setBrandTxt(null);
        //品种
        detail.setVariety(null);
        //品种描述
        detail.setVarietyTxt(null);
        //规格
        detail.setSpec(null);
        //规格描述
        detail.setSpecTxt(null);
        //终端促销价
        detail.setPromPrice(null);
        //A（我司承担金额）
        detail.setAppoAmount(null);
        //维度
        detail.setDimension(null);
        //维度描述
        detail.setDimensionTxt(null);
        //渠道
        detail.setChannel(null);
        //渠道描述
        detail.setChannelTxt(null);
        //归属项目组
        detail.setProjGroup(null);
        //归属项目组描述
        detail.setProjGroupTxt(null);
        //标准系统
        detail.setSystem(null);
        //标准系统描述
        detail.setSystemTxt(null);
        //费用分摊类型
        detail.setAppoType(null);
        //费用分摊类型描述
        detail.setAppoTypeTxt(null);
        //分摊比例
        detail.setAppoInfo(null);
        //预算金额
        detail.setBudgetAmount(null);
        //收款人类型
        detail.setVendorType(null);
        //收款人
        detail.setVendor(diffHead.getCust());
        //收款人描述
        detail.setVendorTxt(diffHead.getCustTxt());
        //费用投入大类
        detail.setBigClass(null);
        //费用投入大类描述
        detail.setBigClassTxt(null);
        //费用投入中类
        detail.setMiddleClass(null);
        //费用投入中类描述
        detail.setMiddleClassTxt(null);
        //费用投入小类
        detail.setLittleClass(null);
        //费用投入小类描述
        detail.setLittleClassTxt(null);
        //活动开始日期
        detail.setActvStartDate(actData.getApplyStartDate());
        //活动结束日期
        detail.setActvEndDate(actData.getApplyEndDate());
        //实际开始日期
        detail.setActualStartDate(null);
        //实际结束日期
        detail.setActualEndDate(null);
        //报销说明
        detail.setReimbDesc(null);
        //数量
        detail.setQuantity(null);
        //单价
        detail.setUnitPrice(null);
        //报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税码
        detail.setTaxCode(null);
        //税额
        detail.setTaxAmount(null);
        //报销金额（不含税）
        detail.setReimbAmountNoTax(null);
        //促销品领用方式
        detail.setReceiveMethod(null);
        //促销品领用方式描述
        detail.setReceiveMethodTxt(null);
        //保存的活动变更单ID
        detail.setRefActvApplyId(null);
        //保存的活动变更单号
        detail.setRefActvApplyNo(null);
        //票税金额
        detail.setVirtualInvoiceTaxAmount(null);
        //表单类型
        detail.setActPromReimbType(null);
        //赠品物料ID
        detail.setGiftMaterialID(null);
        //赠品物料Code
        detail.setGiftMaterialCode(null);
        //赠品物料描述
        detail.setGiftMaterialDesc(null);
        //数量
        detail.setGiftNumber(null);
        //标准单价
        detail.setStandardPrice(null);
        //纠偏金额
        detail.setCorrectionAmount(null);
        //打包营销费用投入类型标识
        detail.setRefIDLastYear(null);
        //产线编码
        detail.setPrdLineCode(null);
        //品牌Code
        detail.setBrandCode(null);
        //品种Code
        detail.setVarietyCode(null);
        //归属项目组Code
        detail.setProjGroupCode(null);
        //促销项目类型ID
        detail.setSpItemTypeID(null);
        //促销项目类型名称
        detail.setSpItemTypeName(null);
        //子单单号
        detail.setSubBusinessId(null);
        //业务线ID
        detail.setBusinessLineId(null);
        //原始报销金额
        detail.setOrgReimbAmount(null);
        return detail;
    }

    /**
     * @MethodName: buildDirectSaleDetail
     * @Description: 转换直销费用
     * @Author: yangmingrui
     * @Date: 2025/9/2 14:22
     * @param: diffHead
     * @param: actData
     * @return: cn.wilmar.acrc.domain.vo.Fssc2DirectSaleDetail
     */
    private static Fssc2DirectSaleDetail buildDirectSaleDetail(DiffFormBatchHead diffHead,
                                                               BillDiscountApplyFormInfoDto actData) {
        Fssc2DirectSaleDetail detail = new Fssc2DirectSaleDetail();
        //单据号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //业务线
        detail.setBusinessLineCode(null);
        //业务线
        detail.setBusinessLineTxt(null);
        //kmis活动申请单ID
        detail.setActvApplyId(actData.getApplyId());
        //kmis活动申请单号
        detail.setActvApplyNo(actData.getApplyNo());
        //kmis直销费明细ID
        detail.setActvDsDetailId(actData.getApplyDetailId());
        //kmis直销费明细编号
        detail.setActvDsDetailNo(actData.getApplyDetailNo());
        //产线
        detail.setPrdLine(null);
        //产线描述
        detail.setPrdLineTxt(null);
        //标准系统
        detail.setSystem(null);
        //标准系统描述
        detail.setSystemTxt(null);
        //预算金额
        detail.setBudgetAmount(null);
        //收款人类型
        detail.setVendorType(null);
        //收款人
        detail.setVendor(diffHead.getCust());
        //收款人描述
        detail.setVendorTxt(diffHead.getCustTxt());
        //费用投入大类
        detail.setBigClass(null);
        //费用投入大类描述
        detail.setBigClassTxt(null);
        //费用投入中类
        detail.setMiddleClass(null);
        //费用投入中类描述
        detail.setMiddleClassTxt(null);
        //费用投入小类
        detail.setLittleClass(null);
        //费用投入小类描述
        detail.setLittleClassTxt(null);
        //活动开始日期
        detail.setActvStartDate(actData.getApplyStartDate());
        //活动结束日期
        detail.setActvEndDate(actData.getApplyEndDate());
        //门店
        detail.setStore(null);
        //门店描述
        detail.setStoreTxt(null);
        //实际开始日期
        detail.setActualStartDate(null);
        //实际结束日期
        detail.setActualEndDate(null);
        //报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税码
        detail.setTaxCode(null);
        //税额
        detail.setTaxAmount(null);
        //报销金额（不含税）
        detail.setReimbAmountNoTax(null);
        //收款人SAP CODE（费用投入小类为677直销佣金时，需存客户号）
        detail.setVendorSapCode(null);
        //票税金额
        detail.setVirtualInvoiceTaxAmount(null);
        //促销品领用方式
        detail.setReceiveMethod(null);
        //促销品领用方式描述
        detail.setReceiveMethodTxt(null);
        //赠品物料ID
        detail.setGiftMaterialID(null);
        //赠品物料Code
        detail.setGiftMaterialCode(null);
        //赠品物料描述
        detail.setGiftMaterialDesc(null);
        //数量
        detail.setGiftNumber(null);
        //标准单价
        detail.setStandardPrice(null);
        //摘要
        detail.setDescription(null);
        //成本中心
        detail.setCostCenter(diffHead.getCostCenter());
        //成本中心描述
        detail.setCostCenterTxt(diffHead.getCostCenterTxt());
        //纠偏金额
        detail.setCorrectionAmount(null);
        //信贷范围编码
        detail.setKkber(null);
        //信贷范围描述
        detail.setKkbtx(null);
        return detail;
    }

    /**
     * @MethodName: buildMkActvDetail
     * @Description: 转换营销活动明细表
     * @Author: yangmingrui
     * @Date: 2025/9/2 13:20
     * @param: diffHead
     * @param: actData
     * @return: cn.wilmar.acrc.domain.vo.Fssc2MkActvDetail
     */
    private static Fssc2MkActvDetail buildMkActvDetail(DiffFormBatchHead diffHead,
                                                       BillDiscountApplyFormInfoDto actData) {
        Fssc2MkActvDetail detail = new Fssc2MkActvDetail();
        //单据号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //业务线
        detail.setBusinessLineCode(null);
        //业务线描述
        detail.setBusinessLineTxt(null);
        //kmis活动申请单ID
        detail.setActvApplyId(actData.getApplyId());
        //kmis活动申请单号
        detail.setActvApplyNo(actData.getApplyNo());
        //kmis营销活动费明细ID
        detail.setActvMkActvDetailId(actData.getApplyDetailId());
        //kmis营销活动费明细编号
        detail.setActvMkActvDetailNo(actData.getApplyDetailNo());
        //城市
        detail.setCity(null);
        //城市描述
        detail.setCityTxt(null);
        //实际开展城市
        detail.setActualCity(null);
        //实际开展城市描述
        detail.setActualCityTxt(null);
        //费用投入大类
        detail.setBigClass(null);
        //费用投入大类描述
        detail.setBigClassTxt(null);
        //费用投入中类
        detail.setMiddleClass(null);
        //费用投入中类描述
        detail.setMiddleClassTxt(null);
        //费用投入小类
        detail.setLittleClass(null);
        //费用投入小类描述
        detail.setLittleClassTxt(null);
        //产线
        detail.setPrdLine(null);
        //产线描述
        detail.setPrdLineTxt(null);
        //品牌
        detail.setBrand(null);
        //品牌描述
        detail.setBrandTxt(null);
        //客户类型
        detail.setCustomerType(null);
        //客户类型描述
        detail.setCustomerTypeTxt(null);
        //产品线
        detail.setSapTyxl(null);
        //产品线描述
        detail.setSapTyxlTxt(null);
        //收款人类型
        detail.setVendorType(null);
        //收款人
        detail.setVendor(diffHead.getCust());
        //收款人描述
        detail.setVendorTxt(diffHead.getCustTxt());
        //活动开始日期
        detail.setActvStartDate(actData.getApplyStartDate());
        //活动结束日期
        detail.setActvEndDate(actData.getApplyEndDate());
        //实际开始日期
        detail.setActualStartDate(null);
        //实际结束日期
        detail.setActualEndDate(null);
        //预算金额
        detail.setBudgetAmount(null);
        //报销说明
        detail.setReimbDesc(null);
        //报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税码
        detail.setTaxCode(null);
        //税额
        detail.setTaxAmount(null);
        //报销金额（不含税）
        detail.setReimbAmountNoTax(null);
        //促销品领用方式
        detail.setReceiveMethod(null);
        //促销品领用方式描述
        detail.setReceiveMethodTxt(null);
        //产品类别
        detail.setProductType(null);
        //产品类别描述
        detail.setProductTypeTxt(null);
        //票税金额
        detail.setVirtualInvoiceTaxAmount(null);

        //20200221 餐饮经销商 shimin
        //客户分摊明细ID
        detail.setCustDetailId(null);
        //20220829 增加业务项目 shimin
        //业务项目ID
        detail.setBusinessItemID(null);
        //业务项目名称
        detail.setBusinessItemName(null);
        return detail;
    }

    /**
     * @MethodName: buildPromReimbDetail
     * @Description: 转换基本促销费报销明细
     * @Author: yangmingrui
     * @Date: 2025/9/2 13:04
     * @param: diffHead
     * @param: actData
     * @return: cn.wilmar.acrc.domain.vo.Fssc2PromReimbDetail
     */
    private static Fssc2PromReimbDetail buildPromReimbDetail(DiffFormBatchHead diffHead,
                                                             BillDiscountApplyFormInfoDto actData) {
        Fssc2PromReimbDetail detail = new Fssc2PromReimbDetail();
        //单据编号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //费用申请单ID
        detail.setApplyId(actData.getApplyId());
        //费用单编号
        detail.setApplyNo(actData.getApplyNo());
        //费用单明细编号
        detail.setItemFeeNo(actData.getApplyDetailNo());
        //费用预算类型
        detail.setBudgetCostId(null);
        //费用预算类型描述
        detail.setBudgetCostTxt(null);
        //分公司
        detail.setBranchCompanyId(null);
        //分公司描述
        detail.setBranchCompanyTxt(null);
        //渠道类型
        detail.setChannelTypeId(null);
        //渠道类型描述
        detail.setChannelTypeTxt(null);
        //年
        detail.setYear(null);
        //月
        detail.setMonth(null);
        //直销部
        detail.setDirectMarkDepId(null);
        //直销部描述
        detail.setDirectMarkDepTxt(null);
        //产品线
        detail.setProductLineId(null);
        //产品线描述
        detail.setProductLineTxt(null);
        //归属项目组
        detail.setProjGroupId(null);
        //归属项目组描述
        detail.setProjGroupTxt(null);
        //标准系统
        detail.setSystemId(null);
        //标准系统描述
        detail.setSystemTxt(null);
        //门店
        detail.setStore(null);
        //门店描述
        detail.setStoreTxt(null);
        //收款人
        detail.setVendor(diffHead.getCust());
        //收款人描述
        detail.setVendorTxt(diffHead.getCustTxt());
        //收款人类型
        detail.setVendorType(null);
        //核准A（营销公司承担）金额
        detail.setCheckAmountA(null);
        //核准B（经销商/直销部承担）金额
        detail.setCheckAmountB(null);
        //费用可支付A（营销公司承担）金额
        detail.setPayAmountA(null);
        //费用可支付B（经销商/直销部承担）金额
        detail.setPayAmountB(null);
        //本次报销营销公司承担金额
        detail.setUndtkAmountA(null);
        //本次报销直销部承担金额
        detail.setUndtkAmountB(null);
        //本次报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税额
        detail.setTaxAmount(null);
        //本次报销金额（不含税）
        detail.setReimbAmountNotax(null);
        //城市级别
        detail.setCityLevel(null);
        //城市级别描述
        detail.setCityLevelTxt(null);
        //业务员类型
        detail.setSalesmanType(null);
        //成本中心
        detail.setCostCenter(diffHead.getCostCenter());
        //成本中心描述
        detail.setCostCenterTxt(diffHead.getCostCenterTxt());
        //关联费用申请单ID
        detail.setRefApplyId(null);
        //关联费用申请单号
        detail.setRefApplyNo(null);
        //费用明细单ID
        detail.setItemFeeId(null);
        //票税金额
        detail.setInvTaxAmount(null);
        //营销公司承担票税金额
        detail.setUndtkTaxAmountA(null);
        //直销部承担票税金额
        detail.setUndtkTaxAmountB(null);
        //品牌ID
        detail.setBrandId(null);
        //品牌
        detail.setBrandTxt(null);
        //品种ID
        detail.setVarietyId(null);
        //品种
        detail.setVarietyTxt(null);
        //促销目录类别
        detail.setSalesCategoryId(null);
        //经销/直销标识ID
        detail.setSaleTypeId(null);
        //经销/直销标识NAME
        detail.setSaleTypeName(null);
        //产品线Code
        detail.setProductLineCode(null);
        //品牌Code
        detail.setBrandCode(null);
        //品种Code
        detail.setVarietyCode(null);
        //归属项目组Code
        detail.setProjGroupCode(null);
        return detail;
    }

    /**
     * @MethodName: buildLoanDetail
     * @Description: 转换报销单借贷项明细
     * @Author: yangmingrui
     * @Date: 2025/9/2 10:48
     * @param: loan
     * @param: billMap
     * @param: loanBillIdMap
     * @param: diffHead
     * @param: actData
     * @return: cn.wilmar.acrc.api.domain.Fssc2OnLoanDetail
     */
    public static Fssc2OnLoanDetail buildLoanDetail(DiffFormBillItem billItem,
                                                    DiffFormBatchHead diffHead, BillDiscountApplyFormInfoDto actData) {
        Fssc2OnLoanDetail loanDetail = new Fssc2OnLoanDetail();
        loanDetail.setSys(diffHead.getSys());
        loanDetail.setBatchno(billItem.getBatchNo());
        loanDetail.setBrcrid(billItem.getBusinessId());
        loanDetail.setBrcritemnum(billItem.getId().toString());
        loanDetail.setBrcritemindex(NumberUtil.nullToZero(billItem.getItemIndex()).stripTrailingZeros().toPlainString());
        loanDetail.setExpensename(String.join(AcrcConstant.STR_CONNECTOR, billItem.getExpenseName(), billItem.getId().toString()));
        loanDetail.setContracttermsid(billItem.getContractTermsId());
        loanDetail.setOrderid(billItem.getOrderId());
        loanDetail.setContracttermstxt(billItem.getContractTermsTxt());
        loanDetail.setActid(actData.getApplyNo());
        //应扣金额 合同费用可扣金额
        loanDetail.setAmount(NumberUtil.nullToZero(billItem.getContractDeductibleAmount()));
        //实扣金额 费用行的实扣，折后含税或者拆分金额取反
        BigDecimal splitAmt = NumberUtil.nullToZero(billItem.getSplitAmount());
        BigDecimal buckleAmt = NumberUtil.nullToZero(billItem.getBuckleAmount());
        loanDetail.setBuckleamount(0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt.negate() : splitAmt.negate());
        //条款已占用金额
        loanDetail.setUsedamount(null);
        //是否活动状态
        loanDetail.setActive(null);
        //报销金额
        loanDetail.setReamount(null);
        loanDetail.setStatus(null);
        loanDetail.setPayee(diffHead.getCust());
        loanDetail.setBusinessId(null);
        loanDetail.setProcessId(null);
        //合同费用标识
        loanDetail.setHtfyType(null);
        //行号
        loanDetail.setRowno(null);
        //合同编号
        loanDetail.setContractid(billItem.getContractId());
        loanDetail.setQz01BusiId(null);
        loanDetail.setQz01ItemNum(null);
        //是否优先处理字段：Y是，N否
        loanDetail.setPriority(null);

        return loanDetail;
    }

    /**
     * @MethodName: getLoanToBillItemMap
     * @Description: 获取借贷项与账单明细的映射关系
     * @Author: yangmingrui
     * @Date: 2025/9/1 21:46
     * @param: businessId
     * @param: billItems
     * @param: loanList
     * @return: java.util.Map<java.lang.Long, java.lang.Long>
     */
    public static Map<Long, Long> getLoanToBillItemMap(String businessId,
                                                       List<DiffFormBillItem> billItems,
                                                       List<DiffFormLoan> loanList) {
        // 提前返回空列表情况
        if (CollUtil.isEmpty(loanList) || CollUtil.isEmpty(billItems)) {
            return Collections.emptyMap();
        }

        // 创建billItem的index到id的映射
        Map<BigDecimal, Long> indexToBillItemIdMap = billItems.stream()
                .collect(Collectors.toMap(
                        item -> NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros(),
                        DiffFormBillItem::getId,
                        (existing, replacement) -> existing
                ));

        // 获取物料分摊数据
        IDiffFormBillMrtlService billMrtlService = SpringUtil.getBean(IDiffFormBillMrtlService.class);
        List<DiffFormBillMrtl> billMrtlList = billMrtlService.list(
                new LambdaQueryWrapper<DiffFormBillMrtl>()
                        .eq(DiffFormBillMrtl::getBusinessId, businessId)
                        .eq(DiffFormBillMrtl::isHasSplit, false)
        );

        if (CollUtil.isEmpty(billMrtlList)) {
            return Collections.emptyMap();
        }

        // 创建procId到itemIndex的映射
        Map<Long, BigDecimal> procIdToIndexMap = billMrtlList.stream()
                .filter(mrtl -> indexToBillItemIdMap.containsKey(
                        null == mrtl.getSplitOriginalIndex() ? NumberUtil.nullToZero(mrtl.getItemIndex()).stripTrailingZeros()
                                : NumberUtil.nullToZero(mrtl.getSplitOriginalIndex()).stripTrailingZeros()))
                .collect(Collectors.toMap(
                        DiffFormBillMrtl::getId,
                        mrtl -> NumberUtil.nullToZero(mrtl.getItemIndex()).stripTrailingZeros(),
                        (existing, replacement) -> existing
                ));

        // 构建结果映射：loanId -> billItemId
        Map<Long, Long> result = new HashMap<>();
        for (DiffFormLoan loan : loanList) {
            if (procIdToIndexMap.containsKey(loan.getProcId())) {
                BigDecimal itemIndex = procIdToIndexMap.get(loan.getProcId());
                Long billItemId = indexToBillItemIdMap.get(itemIndex);
                result.put(loan.getId(), billItemId);
            }
        }

        return result;
    }

    /**
     * @MethodName: getPaymentMethod
     * @Description: 获取报销单付款方式
     * @Author: yangmingrui
     * @Date: 2025/9/2 17:39
     * @param: billItems
     * @return: java.lang.String
     */
    public static String getPaymentMethod(List<DiffFormBillItem> billItems) {
        /*
         * 根据扣费方式判断：
         * 有条件返利和无条件返利  传合同折扣，  固定金额和固定单价 传促销折让
         */
        if (billItems.stream().allMatch(item ->
                StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_01, item.getContractCostType())
                        || StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_02, item.getContractCostType()))) {
            return DiscountConstant.PAYMENT_METHOD_O5;
        }

        if (billItems.stream().allMatch(item ->
                StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_03, item.getContractCostType())
                        || StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_04, item.getContractCostType()))) {
            return DiscountConstant.PAYMENT_METHOD_O4;
        }

        return null;
    }

    /**
     * @MethodName: getLittleCostTypeMap
     * @Description: 获取费用投入小类map
     * @Author: yangmingrui
     * @Date: 2025/9/22 14:22
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getLittleCostTypeMap() {
        // 获取当前年份
        int year = DateUtil.thisYear();
        IFssc2Service fssc2Service = SpringUtil.getBean(IFssc2Service.class);
        List<MasterData> list = fssc2Service.getLittleCostType(year + "", null);

        // 如果列表为空，返回空Map
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyMap();
        }

        // 使用Stream API直接构建Map，避免创建中间可变列表
        Map<String, String> resultMap = list.stream()
                .collect(Collectors.toMap(
                        MasterData::getValue,
                        MasterData::getLabel,
                        (existing, replacement) -> existing
                ));

        // 添加常量数据
        resultMap.put(DiscountConstant.CXMLL_CODE_CC, DiscountConstant.CXMLL_DESC_CC);

        return resultMap;
    }

    /**
     * @MethodName: getMrtlSendToMap
     * @Description:
     * @Author: yangmingrui
     * @Date: 2025/9/26 16:40
     * @param: batchNo
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getMrtlSendToMap(String batchNo) {
        if (StringUtils.isEmpty(batchNo)) {
            return Collections.emptyMap();
        }
        IAcrcFormSapDataService sapDataService = SpringUtil.getBean(IAcrcFormSapDataService.class);
        List<AcrcFormSapData> list = sapDataService.queryFormSapData(batchNo, null);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyMap();
        }

        return list.stream().filter(obj -> StringUtils.isNotEmpty(obj.getSendTo()))
                .collect(Collectors.toMap(
                        AcrcFormSapData::getMrtl,
                        AcrcFormSapData::getSendTo,
                        (key1, key2) -> key1)
                );
    }

    /**
     * @MethodName: convertPercentToBigDecimal
     * @Description: 百分比转成BigDecimal
     * @Author: yangmingrui
     * @Date: 2025/10/28 14:37
     * @param: amountUnits
     * @param: divide100
     * @return: java.math.BigDecimal
     */
    public static BigDecimal convertPercentToBigDecimal(String amountUnits, boolean divide100) {
        if (amountUnits == null || amountUnits.isEmpty()) {
            return BigDecimal.ZERO;
        }

        String trimmedValue = amountUnits.trim();
        boolean isPercentage = trimmedValue.endsWith("%");

        // 去除百分号和可能的空格
        String numericValue = isPercentage ?
                trimmedValue.substring(0, trimmedValue.length() - 1).trim() :
                trimmedValue;

        try {
            BigDecimal result = new BigDecimal(numericValue);
            return divide100 ? result.divide(BigDecimal.valueOf(100)) : result;
        } catch (NumberFormatException e) {
            // 处理转换失败的情况，可以抛出异常或返回默认值
            return BigDecimal.ZERO;
        }
    }

    /**
     * @MethodName: setRebateInfo
     * @Description: 设置返利信息
     * @Author: yangmingrui
     * @Date: 2025/10/28 14:56
     * @param: billItem
     * @param: contractTerm
     * @param: accrueItem
     */
    public static void setRebateInfo(DiffFormBillItem billItem, ContractTermDetailDTO contractTerm,
                                     Map<String, List<ContractTermItemDTO>> accrueMap, Map<String, BigDecimal> deductMap) {

        if (CommonConstants.YES_FLAG.equals(billItem.getRebateNeedConfirm()) &&
                0 == NumberUtil.nullToZero(billItem.getRebateRate()).compareTo(BigDecimal.ZERO)) {
            //需要确认的，需要等手动选择完坎级，比例再做处理
            return;
        }


        BigDecimal rebateRate = BigDecimal.ZERO;
        String businessId = billItem.getBusinessId();
        Long id = billItem.getId();
        BigDecimal itemIndex = billItem.getItemIndex();

        String itemKey = String.join(AcrcConstant.STR_CONNECTOR,
                billItem.getContractTermsId(),
                billItem.getContractTermsSubId(),
                billItem.getOrderId());

        log.info("处理返利信息setRebateInfo: {}, {}, {}, {}", businessId, id, itemIndex, itemKey);
        log.info("处理返利信息contractTerm: {}", JSON.toJSONString(contractTerm));
        log.info("处理返利信息 deductMap: {}", deductMap);
        if (accrueMap.containsKey(itemKey) && CollUtil.isNotEmpty(accrueMap.get(itemKey))) {
            List<ContractTermItemDTO> accrueList = accrueMap.get(itemKey);
            BigDecimal accrueAmt = accrueList.stream().map(obj ->
                    NumberUtil.nullToZero(obj.getAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal accrueBaseAmt = accrueList.stream().map(obj ->
                    0 == TicketDiscountUtils.convertPercentToBigDecimal(obj.getAmountUnits(), false).compareTo(BigDecimal.ZERO)
                            ? BigDecimal.ZERO
                            : NumberUtil.div(obj.getAmount(), TicketDiscountUtils.convertPercentToBigDecimal(obj.getAmountUnits(), false), 4)
            ).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal accruePercent = NumberUtil.nullToZero(accrueList.getFirst().getAccruePercent());

            log.info("返利信息:{},accrueAmt={},accrueBaseAmt={},accruePercent={}", businessId, accrueAmt, accrueBaseAmt, accruePercent);

            // 创建梯度和对应费率的数组
            BigDecimal[] tiers = {
                    NumberUtil.nullToZero(contractTerm.getRebateTier1()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier2()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier3()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier4()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier5())
            };

            BigDecimal[] rates = {
                    NumberUtil.nullToZero(contractTerm.getRebateRate1()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate2()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate3()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate4()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate5())
            };

            // 从最高档开始检查
            for (int i = tiers.length - 1; i >= 0; i--) {
                if (tiers[i].compareTo(BigDecimal.ZERO) > 0 && accrueBaseAmt.compareTo(tiers[i]) >= 0) {
                    rebateRate = rates[i];
                }
            }

            // 如果手动填写返利比例，则使用手动填写的返利比例
            if (CommonConstants.YES_FLAG.equals(billItem.getRebateNeedConfirm())) {
                rebateRate = NumberUtil.nullToZero(billItem.getRebateRate());
            }

            /*
             * 计算可扣金额
             * 1、每月月初计提后获取计提基数（计提金额/计提比例）并记录在系统中，
             * 根据累计计提基数确定返利达成坎级及对应比例（判断依据为返利条件），若比例发生变化则更新至“本期达成比例”字段中;
             * 2、若本期达成比例=计提比例，可扣金额=计提金额剩余金额
             * 3、若本期达成比例≠计提比例，可扣金额=累计计提基数*本期达成比例-往期扣费合计
             * 注：计提基数=计提金额÷计提比例，每月计提后系统自动记录计提基数并计算累计计提基数
             */
            BigDecimal contractDeductibleAmount = BigDecimal.ZERO;
            String costType = billItem.getContractCostType();
            BigDecimal deductAmt = NumberUtil.nullToZero(deductMap.get(itemKey));
            if (DiscountConstant.CONTRACT_COST_TYPE_01.equals(costType)) {
                if (0 == accruePercent.compareTo(rebateRate)) {
                    log.info("返利信息:{},accrueBaseAmt={},accruePercent={},deductAmt={}", businessId, accrueBaseAmt, accruePercent, deductAmt);
                    contractDeductibleAmount = NumberUtil.nullToZero(accrueBaseAmt).multiply(accruePercent).subtract(deductAmt);
                } else {
                    log.info("返利信息:{},accrueBaseAmt={},rebateRate={},deductAmt={}", businessId, accrueBaseAmt, rebateRate, deductAmt);
                    contractDeductibleAmount = NumberUtil.nullToZero(accrueBaseAmt).multiply(rebateRate).subtract(deductAmt);
                }
            } else {
                //非有条件返利的，可扣金额=计提金额
                log.info("返利信息:{},accrueAmt={},deductAmt={}", businessId, accrueAmt, deductAmt);
                contractDeductibleAmount = accrueAmt.subtract(deductAmt);
            }

            //赋值
            log.info("返利信息:{},accrueAmt={},,rebateRate={},contractDeductibleAmount={}", businessId, accrueAmt, rebateRate, contractDeductibleAmount);
            if (!CommonConstants.YES_FLAG.equals(billItem.getRebateNeedConfirm())) {
                billItem.setRebateTier(accrueAmt);
            }
            billItem.setRebateRate(rebateRate);
            billItem.setContractDeductibleAmount(contractDeductibleAmount);
        }
    }

    /**
     * @MethodName: numToStr
     * @Description: bigDecimal转字符串
     * @Author: yangmingrui
     * @Date: 2025/11/13 12:51
     * @param: bd
     * @param: scale
     * @return: java.lang.String
     */
    public static String numToStr(BigDecimal bd, int scale) {
        // 1. 如果bd是null则返回""
        if (bd == null) {
            return StringUtils.EMPTY;
        }

        // 2. 如果bd不是null的处理
        // 2.1 如果bd是整数，则返回整数部分
        if (isInteger(bd)) {
            return bd.toBigInteger().toString();
        }

        // 2.2 如果bd不是整数，则截取到小数点后scale位
        BigDecimal scaled = bd.setScale(scale, BigDecimal.ROUND_DOWN);

        // 去掉后面多余的无效0或小数点
        return removeTrailingZeros(scaled);
    }

    /**
     * 判断BigDecimal是否为整数
     */
    private static boolean isInteger(BigDecimal bd) {
        return bd.stripTrailingZeros().scale() <= 0;
    }

    /**
     * 去掉尾部多余的0和小数点
     */
    private static String removeTrailingZeros(BigDecimal bd) {
        String str = bd.toPlainString();

        // 如果包含小数点
        if (str.contains(".")) {
            // 去掉尾部的0
            str = str.replaceAll("0*$", "");
            // 如果小数点后没有数字了，去掉小数点
            str = str.replaceAll("\\.$", "");
        }

        return str;
    }

    /**
     * @MethodName: extractCostSubType
     * @Description: 提取不同行之间费用投入小类的交集（行内费用头投入小类可多选用,连接，行间用&连接）
     * @Author: yangmingrui
     * @Date: 2025/11/18 17:39
     * @param: costSubType
     * @return: java.util.List<java.lang.String>
     */
    public static List<String> extractCostSubType(String costSubType) {
        //将拼接的费用投入小类提取公共部分
        if (StringUtils.isEmpty(costSubType)) {
            return Collections.emptyList();
        }

        // 检查是否包含&符号
        if (!costSubType.contains("&")) {
            // 如果不包含&，直接按,分隔并返回去重后的列表
            return Arrays.stream(costSubType.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
        }

        // 1. 按&分隔
        String[] partsByAmpersand = costSubType.split("&");

        // 如果只有一个部分，返回这个部分按,分隔后的列表
        if (partsByAmpersand.length == 1) {
            return Arrays.stream(partsByAmpersand[0].split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
        }

        // 存储每个&分隔部分的最小元素集合
        List<Set<String>> allPartsMinUnits = new ArrayList<>();

        for (String part : partsByAmpersand) {
            // 2. 对每个部分再用,分隔，并转换为集合（去重）
            Set<String> minUnits = Arrays.stream(part.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
            allPartsMinUnits.add(minUnits);
        }

        // 3. 找出在所有&分隔部分中都存在的最小元素
        // 从第一个部分的元素开始检查
        Set<String> firstPartUnits = allPartsMinUnits.getFirst();
        List<String> result = new ArrayList<>();

        for (String unit : firstPartUnits) {
            boolean existsInAllParts = true;

            // 检查这个元素是否在所有的部分中都存在
            for (int i = 1; i < allPartsMinUnits.size(); i++) {
                if (!allPartsMinUnits.get(i).contains(unit)) {
                    existsInAllParts = false;
                    break;
                }
            }

            if (existsInAllParts) {
                result.add(unit);
            }
        }

        return result;
    }

    /**
     * @MethodName: judgeOverDeductibleFlag
     * @Description: 扣费金额超过合同费用可扣金额标识
     * @Author: yangmingrui
     * @Date: 2025/11/23 21:01
     * @param: item
     */
    public static void judgeOverDeductibleFlag(DiffFormBillItem item) {
        //是否存在超可扣金额的合同费用是指是否合同内费用为是，合同条款费用分类为合约内费用的，比较同一合同条款扣费金额与合同费用可扣金额大小，
        //若扣费金额+可扣金额＜0，则是否存在超可扣金额的合同费用为是，否则为否
        if (null != item && !item.isHasSplit()) {
            BigDecimal deductibleAmount = NumberUtil.nullToZero(item.getContractDeductibleAmount());
            BigDecimal buckleAmount = NumberUtil.nullToZero(item.getBuckleAmount());
            BigDecimal sumAmt = deductibleAmount.add(buckleAmount);
            item.setOverDeductibleFlag(sumAmt.compareTo(BigDecimal.ZERO) < 0
                    && 1 == NumberUtil.nullToZero(item.getContractFeeFlag())
                    && StringUtils.equals(DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS, item.getSimplify()) ? 1 : 0);
        }
    }

    /**
     * @MethodName: judgeDeductionAmtFlag
     * @Description: 否存在超可扣金额的有条件返利
     * @Author: yangmingrui
     * @Date: 2025/12/18 10:46
     * @param: item
     */
    public static Integer judgeDeductionAmtFlag(DiffFormBillItem item) {
        //是否存在超可扣金额的有条件返利是指需要人工确认达成条件的有条件返利费用，比较该合同条款的扣费金额与合同费用可扣金额大小，若扣费金额+
        //可扣金额＜0，则是否存在超可扣金额的有条件返利为是，否则为否
        if (null != item && !item.isHasSplit()) {
            BigDecimal deductibleAmount = NumberUtil.nullToZero(item.getContractDeductibleAmount());
            BigDecimal buckleAmount = NumberUtil.nullToZero(item.getBuckleAmount());
            BigDecimal sumAmt = deductibleAmount.add(buckleAmount);
            return sumAmt.compareTo(BigDecimal.ZERO) < 0
                    && StringUtils.equals(CommonConstants.YES_FLAG, item.getRebateNeedConfirm())
                    && StringUtils.equals(DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS, item.getSimplify()) ? 1 : 0;
        }
        return 0;
    }

    /**
     * @MethodName: getDeductionRecords
     * @Description: 获取扣费记录
     * @Author: yangmingrui
     * @Date: 2025/11/25 14:05
     * @param: head
     * @return: java.util.Map<java.lang.String, java.math.BigDecimal>
     */
    public static Map<String, BigDecimal> getDeductionRecords(DiffFormBatchHead head) {
        List<ContractTermQcDTO> result = new ArrayList<>();
        //查询2.0扣费记录
        if (TicketDiscountUtils.queryFssc2DeductRecords()) {
            IFssc2Service fssc2Service = SpringUtils.getBean(IFssc2Service.class);
            Fssc2ContractDeductionFilterVO filter = new Fssc2ContractDeductionFilterVO();
            filter.setVkorg(head.getSalesOrg());
            filter.setCust(head.getCust());
            filter.setSys(head.getSys());
            filter.setDeductType(DiscountConstant.DEDUCTION_TYPE_TICKET);
            List<ContractTermQcDTO> fssc2List = fssc2Service.queryContractDeductList(filter);
            if (CollUtil.isNotEmpty(fssc2List)) {
                CollUtil.addAll(result, fssc2List);
            }
        }

        //查询3.0扣费记录
        IAcrcFormContractDeductDetailService contractDeductDetailService = SpringUtils.getBean(IAcrcFormContractDeductDetailService.class);
        List<AcrcFormContractDeductDetail> fssc3List = contractDeductDetailService.list(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                .eq(StringUtils.isNotEmpty(head.getSalesOrg()), AcrcFormContractDeductDetail::getVkorg, head.getSalesOrg())
                .eq(StringUtils.isNotEmpty(head.getCust()), AcrcFormContractDeductDetail::getKunnr, head.getCust())
                .eq(StringUtils.isNotEmpty(head.getSys()), AcrcFormContractDeductDetail::getKdgrp, head.getSys())
                .eq(AcrcFormContractDeductDetail::getCcpProcType, AcrcProcTypeEnum.AR05.getProcType())
                //排除作废的
                .ne(AcrcFormContractDeductDetail::getStatus, ProcessConstants.Status.CANCELED.getState()));
        if (CollUtil.isNotEmpty(fssc3List)) {
            log.info("查询到3.0扣费记录：{}", JSON.toJSONString(fssc3List));
            //将fssc3List转成List<ContractTermQcDTO>类型
            List<ContractTermQcDTO> fssc3ListDTO = fssc3List.stream()
                    .map(detail -> {
                        ContractTermQcDTO dto = new ContractTermQcDTO();
                        BeanUtil.copyProperties(detail, dto, true);
                        return dto;
                    })
                    .collect(Collectors.toList());
            CollUtil.addAll(result, fssc3ListDTO);
        }

        //将contractTermsId+contractTermsSubId+orderid作为key，相同key的deduction累加作为value，deduction为null的要转为0不处理
        return result.stream()
                .collect(Collectors.toMap(
                        dto -> String.join(AcrcConstant.STR_CONNECTOR, dto.getContractTermsId(), dto.getContractTermsSubId(), dto.getOrderid()),
                        dto -> NumberUtil.nullToZero(dto.getDeduction()),
                        BigDecimal::add
                ));
    }

    public static Map<String, BigDecimal> getStacBillFeeDeductionRecords(CommCcpHead head) {
        List<ContractTermQcDTO> result = new ArrayList<>();
        //查询2.0扣费记录
        if (TicketDiscountUtils.queryFssc2DeductRecords()) {
            IFssc2Service fssc2Service = SpringUtils.getBean(IFssc2Service.class);
            Fssc2ContractDeductionFilterVO filter = new Fssc2ContractDeductionFilterVO();
            filter.setVkorg(head.getSalesOrg());
            filter.setCust(head.getCustomer());
            filter.setSys(head.getSysCode());
            // 账扣
            filter.setDeductType(DiscountConstant.DEDUCTION_TYPE_ACCT);
            List<ContractTermQcDTO> fssc2List = fssc2Service.queryContractDeductList(filter);
            if (CollUtil.isNotEmpty(fssc2List)) {
                CollUtil.addAll(result, fssc2List);
            }
        }

        //查询3.0扣费记录
        IAcrcFormContractDeductDetailService contractDeductDetailService = SpringUtils.getBean(IAcrcFormContractDeductDetailService.class);
        List<AcrcFormContractDeductDetail> fssc3List = contractDeductDetailService.list(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                .eq(StringUtils.isNotEmpty(head.getSalesOrg()), AcrcFormContractDeductDetail::getVkorg, head.getSalesOrg())
                .eq(StringUtils.isNotEmpty(head.getCustomer()), AcrcFormContractDeductDetail::getKunnr, head.getCustomer())
                .eq(StringUtils.isNotEmpty(head.getSysCode()), AcrcFormContractDeductDetail::getKdgrp, head.getSysCode())
                .eq(AcrcFormContractDeductDetail::getCcpProcType, AcrcProcTypeEnum.AR11.getProcType())
                //排除作废的
                .ne(AcrcFormContractDeductDetail::getStatus, ProcessConstants.Status.CANCELED.getState()));
        if (CollUtil.isNotEmpty(fssc3List)) {
            log.info("查询到3.0扣费记录：{}", JSON.toJSONString(fssc3List));
            //将fssc3List转成List<ContractTermQcDTO>类型
            List<ContractTermQcDTO> fssc3ListDTO = fssc3List.stream()
                    .map(detail -> {
                        ContractTermQcDTO dto = new ContractTermQcDTO();
                        BeanUtil.copyProperties(detail, dto, true);
                        return dto;
                    })
                    .toList();
            CollUtil.addAll(result, fssc3ListDTO);
        }

        //将contractTermsId+contractTermsSubId+orderid作为key，相同key的deduction累加作为value，deduction为null的要转为0不处理
        return result.stream()
                .collect(Collectors.toMap(
                        dto -> String.join(AcrcConstant.STR_CONNECTOR, dto.getContractTermsId(), dto.getContractTermsSubId(), dto.getOrderid()),
                        dto -> NumberUtil.nullToZero(dto.getDeduction()),
                        BigDecimal::add
                ));
    }

    /**
     * @MethodName: convertToDeductRecords
     * @Description: 转换为扣费记录
     * @Author: yangmingrui
     * @Date: 2025/11/25 14:05
     * @param: diffHead
     * @param: list
     * @return: java.util.List<cn.wilmar.acrc.entity.AcrcFormContractDeductDetail>
     */
    public static List<AcrcFormContractDeductDetail> convertToDeductRecords(CommCcpHead head, List<DiffFormBillItem> list) {
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }

        String businessId = head.getBusinessId();
        String processId = head.getFlowInstanceId();
        String vkorg = head.getSalesOrg();
        String kunnr = head.getCustomer();
        String kdgrp = head.getSysCode();
        String ktext = head.getSysTxt();
        String occupyMonth = DateUtils.parseDateToStr("yyyyMM", DateUtils.getNowDate());

        return list.stream()
                .filter(item -> !item.isHasSplit())
                .map(item -> {
                    AcrcFormContractDeductDetail detail = new AcrcFormContractDeductDetail();
                    detail.setBusinessId(businessId);
                    detail.setProcessId(processId);
                    detail.setItemId(item.getId() + "");
                    detail.setVkorg(vkorg);
                    detail.setKunnr(kunnr);
                    detail.setContractId(item.getContractId());
                    detail.setContractTermsId(item.getContractTermsId());
                    detail.setContractTermsSubId(item.getContractTermsSubId());
                    detail.setOrderId(item.getOrderId());
                    //计提金额
                    detail.setAmount(null);
                    //扣费金额
                    BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                    BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
                    BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                    detail.setDeduction(feeAmt.negate());
                    detail.setStatus(ProcessConstants.Status.IN_PROCESS.getState());
                    detail.setKdgrp(kdgrp);
                    detail.setKtext(ktext);
                    detail.setDeductionRange(null);
                    detail.setBelnr(null);
                    detail.setBuzei(null);
                    detail.setGjahr(null);
                    detail.setEaNo(null);
                    detail.setEaItemNo(null);
                    detail.setEaDate(null);
                    detail.setEaType(null);
                    detail.setEaAmount(null);
                    detail.setCcpProcType(AcrcProcTypeEnum.AR05.getProcType());
                    detail.setCostName(item.getExpenseName());
                    detail.setEaOrderNo(null);
                    detail.setEaCreateAt(null);
                    detail.setEaLastModifyAt(null);
                    detail.setEaPayType(null);
                    detail.setValid(null);
                    detail.setUploadBy(null);
                    detail.setUploadAt(null);
                    detail.setChargesDateFrom(item.getContractStartDate());
                    detail.setChargesDateTo(item.getContractEndDate());
                    detail.setOccupyMonth(occupyMonth);
                    detail.setCalcuSection(null);
                    detail.setCreateBy(null);
                    detail.setCreateTime(DateUtils.getNowDate());
                    detail.setUpdateBy(null);
                    detail.setUpdateTime(DateUtils.getNowDate());
                    detail.setRebateNeedConfirm(item.getRebateNeedConfirm());
                    detail.setAchievementRate(item.getRebateRate());
                    detail.setContractDeductibleAmount(item.getContractDeductibleAmount());
                    return detail;
                })
                .collect(Collectors.toList());
    }

    public static List<AcrcFormContractDeductDetail> convertToDeductRecordsByAr11(CommCcpHead head, List<StacFormBillFeeItem> list) {
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }

        String businessId = head.getBusinessId();
        String processId = head.getFlowInstanceId();
        String vkorg = head.getSalesOrg();
        String kunnr = head.getCustomer();
        String kdgrp = head.getSysCode();
        String ktext = head.getSysTxt();
        String occupyMonth = DateUtils.parseDateToStr("yyyyMM", DateUtils.getNowDate());

        return list.stream()
                .filter(item -> item.getHasSplit() == 0)
                .map(item -> {
                    AcrcFormContractDeductDetail detail = new AcrcFormContractDeductDetail();
                    detail.setBusinessId(businessId);
                    detail.setProcessId(processId);
                    detail.setItemId(item.getId() + "");
                    detail.setVkorg(vkorg);
                    detail.setKunnr(kunnr);
                    detail.setContractId(null);
                    detail.setContractTermsId(item.getContractTermsId());
                    detail.setContractTermsSubId(item.getContractTermsSubId());
                    detail.setOrderId(item.getContractOrderId());
                    //计提金额
                    detail.setAmount(null);
                    //扣费金额
                    BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                    BigDecimal buckleAmt = NumberUtil.nullToZero(item.getDeductionAmount());
                    BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                    detail.setDeduction(feeAmt.negate());
                    detail.setStatus(ProcessConstants.Status.IN_PROCESS.getState());
                    detail.setKdgrp(kdgrp);
                    detail.setKtext(ktext);
                    detail.setDeductionRange(null);
                    detail.setBelnr(null);
                    detail.setBuzei(null);
                    detail.setGjahr(null);
                    detail.setEaNo(null);
                    detail.setEaItemNo(null);
                    detail.setEaDate(null);
                    detail.setEaType(null);
                    detail.setEaAmount(null);
                    detail.setCcpProcType(AcrcProcTypeEnum.AR05.getProcType());
                    detail.setCostName(item.getDeductionName());
                    detail.setEaOrderNo(null);
                    detail.setEaCreateAt(null);
                    detail.setEaLastModifyAt(null);
                    detail.setEaPayType(null);
                    detail.setValid(null);
                    detail.setUploadBy(null);
                    detail.setUploadAt(null);
                    detail.setChargesDateFrom(item.getContractStartDate());
                    detail.setChargesDateTo(item.getContractEndDate());
                    detail.setOccupyMonth(occupyMonth);
                    detail.setCalcuSection(null);
                    detail.setCreateBy(null);
                    detail.setCreateTime(DateUtils.getNowDate());
                    detail.setUpdateBy(null);
                    detail.setUpdateTime(DateUtils.getNowDate());
                    detail.setRebateNeedConfirm(item.getRebateNeedConfirm());
                    detail.setAchievementRate(null);
                    detail.setContractDeductibleAmount(item.getContractDeductibleAmount());
                    return detail;
                }).toList();
    }

    /**
     * @MethodName: queryFssc2DeductRecords
     * @Description: 是否需要查询FSSC2扣费记录
     * @Author: yangmingrui
     * @Date: 2025/11/28 9:09
     * @return: boolean
     */
    public static boolean queryFssc2DeductRecords() {
        RedisService redisService = SpringUtils.getBean(RedisService.class);
        String cfgDate = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + DiscountConstant.CCP2_CONTRACT_DEDUCT_DATE);
        if (StringUtils.isEmpty(cfgDate)) {
            return false;
        }

        Date startDate = DateUtil.parse(cfgDate, AcrcConstant.DATE_FORMAT_PART2);
        Date curDate = DateUtils.getNowDate();
        return startDate.before(curDate);
    }

    /**
     * @MethodName: isSettlementDataMtched
     * @Description: 对账批次收退货对账完成：每一行的收退货都是已匹配状态，且不含已取消待更新数据
     * @Author: yangmingrui
     * @Date: 2025/12/18 10:38
     * @param: batchNo
     * @return: boolean
     */
    public static boolean isSettlementDataMtched(String batchNo) {
        IAcrcFormMarketDataService marketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
        IAcrcFormMarketDataDeleService marketDataDeleService = SpringUtils.getBean(IAcrcFormMarketDataDeleService.class);
        List<AcrcFormMarketData> mktDataList = marketDataService.queryFormMarketData(batchNo, null);
        List<AcrcFormMarketDataDele> mktDeleDataList = marketDataDeleService.queryData(batchNo, null);
        if ((CollUtil.isNotEmpty(mktDataList) && (mktDataList.stream().anyMatch(item ->
                AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(item.getSourceType())
                        && AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(item.getSlDataType()))
                || mktDataList.stream().anyMatch(item ->
                AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(item.getSourceType())))) || (
                CollUtil.isNotEmpty(mktDeleDataList) && mktDeleDataList.stream().anyMatch(item ->
                        AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(item.getSourceType())))) {
            return false;
        }
        return true;
    }

    /**
     * @MethodName: handleOriginalItemResolvedFlag
     * @Description: 处理原始行项目是否解决标识
     * @Author: yangmingrui
     * @Date: 2025/12/18 16:54
     * @param: items
     */
    public static void handleOriginalItemResolvedFlag(List<DiffFormBillItem> allItemList, List<DiffFormBillItem> items) {
        if (CollUtil.isEmpty(items)) {
            return;
        }

        // 1. 按 splitOriginalIndex 分组，只处理有值的分组
        Map<String, List<DiffFormBillItem>> groupedByOriginalIndex = items.stream()
                .filter(item -> item.getSplitOriginalIndex() != null)
                .collect(Collectors.groupingBy(x -> x.getSplitOriginalIndex().stripTrailingZeros().toPlainString()));

        if (groupedByOriginalIndex.isEmpty()) {
            return;
        }

        // 2. 找出所有行项目都已解决的原始索引
        Set<String> resolvedOriginalIndexes = groupedByOriginalIndex.entrySet().stream()
                .filter(entry -> entry.getValue().stream()
                        .allMatch(item -> item.getResolvedFlag() != null && item.getResolvedFlag() == 1))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        if (CollUtil.isEmpty(resolvedOriginalIndexes)) {
            return;
        }

        // 3. 构建原始ID到项目的映射，提高查找效率
        Map<String, DiffFormBillItem> originItemMap = allItemList.stream()
                .filter(item -> item.getId() != null)
                .collect(Collectors.toMap(
                        item -> NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString(),
                        item -> item,
                        (existing, replacement) -> existing));

        // 4. 处理已解决的原始项目
        List<DiffFormBillItem> originList = new ArrayList<>();
        for (String originalIndex : resolvedOriginalIndexes) {
            DiffFormBillItem originItem = originItemMap.get(originalIndex);
            if (originItem != null) {
                originItem.setResolvedFlag(1);
                originItem.setResolvedDate(DateUtils.getNowDate());
                originItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                // 避免重复添加已在items中的原始项目
                boolean alreadyExists = items.stream()
                        .anyMatch(item -> originalIndex.equals(NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString()));
                if (!alreadyExists) {
                    originList.add(originItem);
                }
            }
        }

        // 5. 添加到原列表
        if (CollUtil.isNotEmpty(originList)) {
            items.addAll(originList);
        }
    }

    /**
     * @MethodName: handleOriginalItemResolvedFlag
     * @Description: 处理原始行项目是否解决标识
     */
    public static void handleStacFeeOriginalItemResolvedFlag(List<StacFormBillFeeItem> allItemList, List<StacFormBillFeeItem> items) {
        if (CollUtil.isEmpty(items)) {
            return;
        }

        // 1. 按 splitOriginalIndex 分组，只处理有值的分组
        Map<String, List<StacFormBillFeeItem>> groupedByOriginalIndex = items.stream()
                .filter(item -> item.getSplitOriginalIndex() != null)
                .collect(Collectors.groupingBy(x -> x.getSplitOriginalIndex().stripTrailingZeros().toPlainString()));

        if (groupedByOriginalIndex.isEmpty()) {
            return;
        }

        // 2. 找出所有行项目都已解决的原始索引
        Set<String> resolvedOriginalIndexes = groupedByOriginalIndex.entrySet().stream()
                .filter(entry -> entry.getValue().stream()
                        .allMatch(item -> item.getResolvedStatus() == 1))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        if (CollUtil.isEmpty(resolvedOriginalIndexes)) {
            return;
        }

        // 3. 构建原始ID到项目的映射，提高查找效率
        Map<String, StacFormBillFeeItem> originItemMap = allItemList.stream()
                .filter(item -> item.getId() != null)
                .collect(Collectors.toMap(
                        item -> NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString(),
                        item -> item,
                        (existing, replacement) -> existing));

        // 4. 处理已解决的原始项目
        List<StacFormBillFeeItem> originList = new ArrayList<>();
        for (String originalIndex : resolvedOriginalIndexes) {
            StacFormBillFeeItem originItem = originItemMap.get(originalIndex);
            if (originItem != null) {
                originItem.setResolvedStatus(1);
                originItem.setResolvedDate(DateUtils.getNowDate());
                // 避免重复添加已在items中的原始项目
                boolean alreadyExists = items.stream()
                        .anyMatch(item -> originalIndex.equals(NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString()));
                if (!alreadyExists) {
                    originList.add(originItem);
                }
            }
        }

        // 5. 添加到原列表
        if (CollUtil.isNotEmpty(originList)) {
            items.addAll(originList);
        }
    }

    public static ValidateList<DiffFormBillItem> changeToValidList(List<DiffFormBillItem> items) {
        if (CollUtil.isEmpty(items)) {
            return new ValidateList<>();
        }

        ValidateList<DiffFormBillItem> result = new ValidateList<>();
        result.addAll(items);
        return result;
    }

    /**
     * @MethodName: getFileInfoMap
     * @Description: 获取文件信息
     * @Author: yangmingrui
     * @Date: 2025/12/21 11:18
     * @param: businessId
     * @return: java.util.Map<java.lang.String, java.util.List < cn.wilmar.file.api.domain.FileFormInfo>>
     */
    public static Map<String, List<FileFormInfo>> getFileInfoMap(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return Collections.emptyMap();
        }
        RemoteFileService remoteFileService = SpringUtils.getBean(RemoteFileService.class);
        R<List<FileFormInfo>> result = remoteFileService.fuzzySearchByBizId(businessId, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            return result.getData().stream().collect(Collectors.groupingBy(FileFormInfo::getBusinessId));
        }
        return Collections.emptyMap();
    }

    /**
     * @MethodName: getNeedAdjustList
     * @Description: 获取需要调整的单据list
     * @Author: yangmingrui
     * @Date: 2025/12/23 20:29
     * @param: businessId
     * @return: java.util.List<java.lang.String>
     */
    public static List<String> getNeedAdjustList(String businessId) {
        //作废票折流程时，需要修正相同销售组织+系统的其他审批中的票折单据
        if (StringUtils.isEmpty(businessId)) {
            return Collections.emptyList();
        }
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isEmpty(head)) {
            return Collections.emptyList();
        }

        String vkorg = head.getSalesOrg();
        String sys = head.getSysCode();
        List<CommCcpHead> list = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getSalesOrg, vkorg)
                .eq(CommCcpHead::getSysCode, sys)
                .eq(CommCcpHead::getProcType, AcrcProcTypeEnum.AR05.getProcType())
                .ne(CommCcpHead::getBusinessId, businessId));
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }

        List<String> busIdList = list.stream().map(CommCcpHead::getBusinessId)
                .filter(StringUtils::isNotEmpty).toList();
        if (CollUtil.isNotEmpty(busIdList)) {
            Map<String, String> procMap = BatchFormUtils.getProcStatus(busIdList);
            if (CollUtil.isNotEmpty(procMap)) {
                // 1. 过滤出值不是 "1" 或 "3" 的单据
                return procMap.entrySet().stream()
                        .filter(entry -> !ProcessConstants.Status.COMPLETED.getState().equals(entry.getValue())
                                && !ProcessConstants.Status.CANCELED.getState().equals(entry.getValue()))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    /**
     * @MethodName: buildBrcrCostDetail
     * @Description: 构建报销借贷项信息
     * @Author: yangmingrui
     * @Date: 2025/12/29 13:25
     * @param: loan
     * @param: billMap
     * @param: loanBillIdMap
     * @param: commHead
     * @param: actApplyNo
     * @return: cn.wilmar.acrc.domain.dto.BrcrCostDetailDTO
     */
    public static BrcrCostDetailDTO buildBrcrCostDetail(DiffFormBillItem billItem,
                                                        CommCcpHead commHead, String actApplyNo) {
        BrcrCostDetailDTO dto = new BrcrCostDetailDTO();
        dto.setSys(commHead.getSysCode());
        dto.setBatchNo(commHead.getBatchNo());
        dto.setBrcrId(commHead.getBusinessId());
        dto.setBrcrItemNum(NumberUtil.parseInt(billItem.getId().toString()));
        dto.setBrcrItemIndex(billItem.getItemIndex());
        dto.setExpenseName(String.join(AcrcConstant.STR_CONNECTOR, billItem.getExpenseName(), billItem.getId().toString()));
        dto.setContractTermsId(billItem.getContractTermsId());
        dto.setOrderid(billItem.getOrderId());
        dto.setContractTermsTxt(billItem.getContractTermsTxt());
        dto.setActId(actApplyNo);
        //应扣金额 合同费用可扣金额
        dto.setAmount(NumberUtil.nullToZero(billItem.getContractDeductibleAmount()));
        //实扣金额 费用行的实扣，折后含税或者拆分金额取反
        BigDecimal splitAmt = NumberUtil.nullToZero(billItem.getSplitAmount());
        BigDecimal buckleAmt = NumberUtil.nullToZero(billItem.getBuckleAmount());
        dto.setBuckleAmount(0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt.negate() : splitAmt.negate());
        dto.setUsedAmount(null);
        dto.setPayee(commHead.getCustomer());
        dto.setContractId(billItem.getContractId());
        dto.setBu(commHead.getBu());
        String priority = CommonConstants.NO_FLAG;
        String advance = StringUtils.equals(AcrcConstant.BUSINESS_TYPE_BILL_PRE, commHead.getBusinessType()) ? "X" : "";
        if (!"X".equals(advance)) {
            // 非前置流程优先级=Y
            priority = CommonConstants.YES_FLAG;
        }
        dto.setAdvance(advance);
        dto.setPriority(priority);

        return dto;
    }

    /**
     * @MethodName: sameSymbol
     * @Description:
     * @Author: yangmingrui
     * @Date: 2025/12/29 16:11
     * @param: bd1
     * @param: bd2
     * @return: java.math.BigDecimal
     */
    public static BigDecimal sameSymbol(BigDecimal bd1, BigDecimal bd2) {
        if (bd1 == null || bd2 == null) {
            return bd2;
        }

        int sign1 = bd1.signum();
        int sign2 = bd2.signum();

        if (sign1 == 0) {
            return bd2;
        }

        // 如果符号相同，返回原值；否则取反
        return sign1 == sign2 ? bd2 : bd2.negate();
    }

    /**
     * @MethodName: getOriginItemFilter
     * @Description: 获取原始行项目过滤条件
     * @Author: yangmingrui
     * @Date: 2025/12/29 16:11
     * @param: filter
     * @return: cn.wilmar.acrc.domain.DiffFormBillReimbRelation
     */
    public static DiffFormBillReimbRelation getOriginItemFilter(DiffFormBillReimbRelation filter) {
        if (filter == null) {
            return null;
        }

        BigDecimal splitOriginalIndex = NumberUtil.nullToZero(filter.getSplitOriginalIndex());
        String businessId = filter.getBillBusinessId();

        // 如果splitOriginalIndex为0或businessId为空，直接返回null
        if (splitOriginalIndex.compareTo(BigDecimal.ZERO) == 0 || StringUtils.isEmpty(businessId)) {
            return null;
        }

        IDiffFormBillItemService billItemService = SpringUtils.getBean(IDiffFormBillItemService.class);
        List<DiffFormBillItem> list = billItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId));

        if (CollUtil.isEmpty(list)) {
            return null;
        }

        // 查找匹配的原始行项目
        return list.stream()
                .filter(item -> splitOriginalIndex.compareTo(NumberUtil.nullToZero(item.getItemIndex())) == 0)
                .findFirst()
                .map(matchedItem -> {
                    filter.setBillItemId(matchedItem.getId());
                    return filter;
                })
                .orElse(null);
    }

    /**
     * @MethodName: getDiffApproveProctatusMap
     * @Description: 获取扣费差异审批流程审批转台
     * @Author: yangmingrui
     * @Date: 2026/1/15 18:00
     * @param: items
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getDiffApproveProctatusMap(List<DiffFormBillItem> items) {
        List<String> busIdList = items.stream().map(DiffFormBillItem::getDiffApproveBid)
                .filter(StringUtils::isNotEmpty).distinct().toList();
        if (CollUtil.isEmpty(busIdList)) {
            return Collections.emptyMap();
        }
        return BatchFormUtils.getProcStatus(busIdList);
    }

    /**
     * @MethodName: isFirstSplitItem
     * @Description: 判断是否是第一个拆分行项目
     * @Author: yangmingrui
     * @Date: 2026/1/22 14:35
     * @param: itemId
     * @return: boolean
     */
    public static boolean isFirstSplitItem(Long itemId) {
        IDiffFormBillItemService billItemService = SpringUtils.getBean(IDiffFormBillItemService.class);
        List<DiffFormBillItem> itemList = billItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getId, itemId));
        if (CollUtil.isNotEmpty(itemList)) {
            DiffFormBillItem item = itemList.getFirst();
            return NumberUtil.nullToZero(item.getSplitOriginalIndex()).compareTo(BigDecimal.ZERO) != 0
                    && NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString().endsWith("001");
        }
        return false;
    }

    /**
     * @MethodName: batchAddLock
     * @Description: 票折批量加锁
     * @Author: yangmingrui
     * @Date: 2026/1/25 11:06
     * @param: bizIdList
     */
    public static void batchAddLock(List<String> bizIdList) {
        if (CollUtil.isEmpty(bizIdList)) {
            return;
        }
        IAcrcWebLockService lockService = SpringUtils.getBean(IAcrcWebLockService.class);
        for (String businessId : bizIdList) {
            if (!lockService.isLocked(businessId)) {
                lockService.newOrRestoreLock(businessId, 600L);
            } else {
                throw new ServiceException(MessageFormat.format("单据{0}正在后台处理中，请稍后刷新后再试!", businessId));
            }
        }
    }

    public static String getBizIdByIdList(Long[] ids) {
        if (null == ids || ids.length == 0) {
            return StringUtils.EMPTY;
        }
        IDiffFormBillItemService billItemService = SpringUtils.getBean(IDiffFormBillItemService.class);
        List<DiffFormBillItem> itemList = billItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .in(DiffFormBillItem::getId, Arrays.asList(ids)));
        return CollUtil.isNotEmpty(itemList) ? itemList.getFirst().getBusinessId() : StringUtils.EMPTY;
    }

    /**
     * @MethodName: getFilterLittleCostType
     * @Description: 获取要过滤的费用投入小类
     * @Author: yangmingrui
     * @Date: 2026/2/28 16:36
     * @param: costSubType
     * @return: java.util.List<java.lang.String>
     *
     */
    public static List<String> getFilterLittleCostType(String costSubType) {
        List<String> costSubTypeList = TicketDiscountUtils.extractCostSubType(costSubType);
        if (CollUtil.isEmpty(costSubTypeList)) {
            return Collections.emptyList();
        }

        List<KmisCostTypeDTO> fssc2List = getRecentYearLittleCostType(5);
        if (CollUtil.isEmpty(fssc2List)) {
            return Collections.emptyList();
        }

        return fssc2List.stream()
                .filter(Objects::nonNull)
                .filter(item -> {
                    String txt = item.getLittleClassTxt();
                    return txt != null && costSubTypeList.stream()
                            .filter(Objects::nonNull)
                            .anyMatch(obj -> obj.contains(txt));
                })
                .map(KmisCostTypeDTO::getLittleClass)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    public static List<KmisCostTypeDTO> getRecentYearLittleCostType(int num){
        List<String> years = getRecentYearsDesc(num);
        if(CollUtil.isEmpty(years)){
            return Collections.emptyList();
        }

        List<KmisCostTypeDTO> result = new ArrayList<>();
        IFssc2Service fssc2Service = SpringUtils.getBean(IFssc2Service.class);
        for(String year : years){
            List<KmisCostTypeDTO> tmp = fssc2Service.getLittleCostTypeList(year);
            if(CollUtil.isNotEmpty(tmp)){
                CollUtil.addAll(result, tmp);
            }
        }

        return result;
    }

    public static List<String> getRecentYearsDesc(int years) {
        if (years <= 0) {
            return Collections.emptyList();
        }

        List<String> yearList = new ArrayList<>();
        int currentYear = Year.now().getValue();

        // 从当前年份开始往前推
        for (int i = 0; i < years; i++) {
            yearList.add(String.valueOf(currentYear - i));
        }

        return yearList;
    }

}
