package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleCa;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionHead;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.dto.CustomerKkberDTO;
import cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionHeadService;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapBukrs;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.util
 * @ClassName: PaymentCollectionUtils
 * @Description: 回款明细获取流程工具类
 * @Author: yangmingrui
 * @CreateAt: 2026-02-14 10:34
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-14 10:34
 * @Comments: 回款明细获取流程工具类
 * @version: V1.0
 */
public class PaymentCollectionUtils {

    public PaymentCollectionUtils() {
    }

    /**
     * @MethodName: genCommHead
     * @Description: 生成公共表头
     * @Author: yangmingrui
     * @Date: 2026/2/14 10:37
     * @param: formVo
     * @return: cn.wilmar.acrc.api.domain.CommCcpHead
     */
    public static CommCcpHead genCommHead(PaymentCollectionFormVO formVo){
        List<AcrcFormPaymentCollectionInvoice> invoiceList = formVo.getInvoiceList();
        List<AcrcFormPaymentCollectionZk> zkList = formVo.getZkList();
        String salesOrg = null;
        String cust = null;
        String bu = null;

        if (CollUtil.isNotEmpty(invoiceList)) {
            salesOrg = invoiceList.getFirst().getSalesOrg();
            cust = invoiceList.getFirst().getCust();
            bu = invoiceList.getFirst().getBu();
        }

        if (CollUtil.isNotEmpty(zkList)) {
            salesOrg = zkList.getFirst().getSalesOrg();
            cust = zkList.getFirst().getCust();
            bu = zkList.getFirst().getBu();
        }

        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);

        CommCcpHead commCcpHead = new CommCcpHead();
        commCcpHead.setSalesOrg(salesOrg);
        commCcpHead.setSalesOrgTxt(acrcMdmService.queryVkorgTxt(salesOrg));
        commCcpHead.setCustomer(cust);
        commCcpHead.setCustomerTxt(acrcMdmService.queryCustomerName(cust));
        commCcpHead.setBu(bu);
        commCcpHead.setBuTxt(acrcMdmService.queryBuTxt(bu));
        MdmSapBukrs mdmSapBukrs = acrcMdmService.queryBukrsByVkorg(salesOrg);
        if (ObjectUtil.isNotEmpty(mdmSapBukrs)) {
            commCcpHead.setBukrs(mdmSapBukrs.getBukrs());
            commCcpHead.setBukrsTxt(mdmSapBukrs.getName1());
        }

        //设置gsType,Kvgr3,Bzirk,Zkhxldm
        commCcpHeadService.completeHead(commCcpHead);
//        commCcpHead.setGstype(0);
//        commCcpHead.setKvgr3(null);
//        commCcpHead.setZkhxldm(null);
//        commCcpHead.setBzirk(null);

        //设置Applicant,ApplicantTxt,CreateByTxt,Company,CompanyTxt,Department,DepartmentTxt,TelNum,ApplicantLevel,InvoiceMethod,InvoiceMethodTxt
        commCcpHeadService.fillUpCommonFields(commCcpHead);
//        commCcpHead.setApplicant(null);
//        commCcpHead.setApplicantTxt(null);
//        commCcpHead.setApplicantLevel(null);
//        commCcpHead.setApplicantLevelTxt(null);
//        commCcpHead.setCreateByTxt(null);
//        commCcpHead.setCompany(null);
//        commCcpHead.setCompanyTxt(null);
//        commCcpHead.setDepartment(null);
//        commCcpHead.setDepartmentTxt(null);
//        commCcpHead.setTelNum(null);
//        commCcpHead.setInvoiceMethod(null);
//        commCcpHead.setInvoiceMethodTxt(null);


        commCcpHead.setBusinessId(acrcMdmService.genBusinessId(commCcpHead.getBukrs(), AcrcProcTypeEnum.AR10.getProcType()));
        commCcpHead.setProcType(AcrcProcTypeEnum.AR10.getProcType());
        commCcpHead.setProcTypeTxt(AcrcProcTypeEnum.AR10.getProcTypeDesc());
        commCcpHead.setBusinessType(null);
        commCcpHead.setBusinessTypeTxt(null);
        commCcpHead.setAdvance(0);


        commCcpHead.setAttachNum(null);
        commCcpHead.setAttachmentId(null);
        commCcpHead.setBatchNo(null);
        commCcpHead.setParentBusinessId(null);
        commCcpHead.setParentProcessId(null);


        commCcpHead.setOrgId(null);
        commCcpHead.setOrgTxt(null);
        IAcrcFormRuleService ruleService = SpringUtils.getBean(IAcrcFormRuleService.class);
        AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(salesOrg, bu, cust);
        if (ObjectUtil.isNotEmpty(acrcRuleForm)) {
            commCcpHead.setGrpDesc(acrcRuleForm.getGrpDesc());
            commCcpHead.setSysCode(acrcRuleForm.getSysCode());
            commCcpHead.setSysTxt(acrcRuleForm.getSysTxt());
        }

        commCcpHead.setProcStatus(null);
        commCcpHead.setRemarks(null);
        commCcpHead.setFormId(null);


        commCcpHead.setAttr1(null);
        commCcpHead.setPartStac(null);
        commCcpHead.setInventoryCompleted(null);
        commCcpHead.setSaleEmployees(BatchFormUtils.getSaleEmployees(salesOrg, cust, bu));

        return commCcpHead;
    }

    /**
     * @MethodName: genBizHead
     * @Description: 生成业务表头
     * @Author: yangmingrui
     * @Date: 2026/2/14 11:42
     * @param: businessId
     * @param: invoiceList
     * @param: zkList
     * @return: cn.wilmar.acrc.domain.AcrcFormPaymentCollectionHead
     *
     */
    public static AcrcFormPaymentCollectionHead genBizHead(String businessId, List<AcrcFormPaymentCollectionInvoice> invoiceList, List<AcrcFormPaymentCollectionZk> zkList){
        AcrcFormPaymentCollectionHead bizHead = new AcrcFormPaymentCollectionHead();
        String salesOrg = null;
        String cust = null;
        String bu = null;
        bizHead.setBusinessId(businessId);
        BigDecimal totalInvoiceAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(invoiceList)) {
            salesOrg = invoiceList.getFirst().getSalesOrg();
            cust = invoiceList.getFirst().getCust();
            bu = invoiceList.getFirst().getBu();
            totalInvoiceAmount = invoiceList.stream().map(
                    item -> NumberUtil.nullToZero(item.getVatAmount())
            ).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        bizHead.setTotalInvoiceAmount(totalInvoiceAmount);
        BigDecimal totalZkAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(zkList)) {
            salesOrg = zkList.getFirst().getSalesOrg();
            cust = zkList.getFirst().getCust();
            bu = zkList.getFirst().getBu();
            totalZkAmount = zkList.stream().map(
                    item -> NumberUtil.nullToZero(item.getDeductionAmount())
            ).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        bizHead.setTotalZkAmount(totalZkAmount);
        bizHead.setTotalAmount(totalInvoiceAmount.add(totalZkAmount));
        IAcrcFormRuleService acrcFormRuleService = SpringUtils.getBean(IAcrcFormRuleService.class);
        List<AcrcFormRuleCa> ruleCaList = acrcFormRuleService.queryRuleCaList(salesOrg, cust, bu);
        if(CollUtil.isNotEmpty(ruleCaList)){
            String inforSources = ruleCaList.getFirst().getInforSources();
            bizHead.setInforSources(inforSources);
        }
        IAcrcFormRuleBasisService ruleBasisService = SpringUtils.getBean(IAcrcFormRuleBasisService.class);
        AcrcFormRuleBasis ruleBasis = ruleBasisService.getOne(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                .eq(AcrcFormRuleBasis::getCustomer, cust)
                .eq(AcrcFormRuleBasis::getBu, bu)
                .eq(AcrcFormRuleBasis::getRuleStatus,  AcrcRuleConstant.RULE_STATUS_A));
        if(ObjectUtil.isNotEmpty(ruleBasis)){
            bizHead.setExistAccountDeduction(ruleBasis.getExistAccountDeduction());
        }
        return bizHead;
    }

    /**
     * @MethodName: isToFssc
     * @Description: 回款明细来源是否至共享中心
     * @Author: yangmingrui
     * @Date: 2026/3/9 10:09
     * @param: businessId
     * @return: boolean
     *
     */
    public static Integer isToFssc(String businessId, String infoSource){
        if (StringUtils.isEmpty(infoSource) && StringUtils.isNotEmpty(businessId)) {
            IAcrcFormPaymentCollectionHeadService acrcFormPaymentCollectionHeadService = SpringUtils.getBean(IAcrcFormPaymentCollectionHeadService.class);
            AcrcFormPaymentCollectionHead bizHead = acrcFormPaymentCollectionHeadService.getOne(new LambdaQueryWrapper<AcrcFormPaymentCollectionHead>()
                    .eq(AcrcFormPaymentCollectionHead::getBusinessId, businessId));
            if(ObjectUtil.isNotEmpty(bizHead)){
                infoSource = bizHead.getInforSources();
            }
        }

        return switch (infoSource) {
            case AcrcRuleConstant.ACRC_INFO_SOURCE_DIRECT, AcrcRuleConstant.ACRC_INFO_SOURCE_SITE,
                 AcrcRuleConstant.ACRC_INFO_SOURCE_E_BANK, AcrcRuleConstant.ACRC_INFO_SOURCE_E_MAIL,
                 AcrcRuleConstant.ACRC_INFO_SOURCE_COMMUNICATE_TOOLS -> 1;
            case AcrcRuleConstant.ACRC_INFO_SOURCE_DETAIL_BUSINESS_TRADE -> 0;
            default -> null;
        };
    }

    /**
     * @MethodName: convertDesc
     * @Description: 转换描述
     * @Author: yangmingrui
     * @Date: 2026/3/9 14:25
     * @param: form
     */
    public static void convertDesc(boolean linked, PaymentCollectionFormVO form){
        convertDesc(linked, form.getInvoiceList(), form.getZkList());
    }

    public static void convertDesc(boolean linked, List<AcrcFormPaymentCollectionInvoice> invoiceList, List<AcrcFormPaymentCollectionZk> zkList){
        Map<String, String> allVkorgMap = SpringUtils.getBean(IAcrcMdmService.class).queryVkorgMap();
        Map<String, String> allBuMap = SpringUtils.getBean(IAcrcMdmService.class).queryBuMap();
        Map<String, String> custMap = new HashMap<>();
        Map<String, String> kkberMap = new HashMap<>();
        IAcrcMdmService mdmService = SpringUtils.getBean(IAcrcMdmService.class);
        if (CollUtil.isNotEmpty(invoiceList)) {
            for (AcrcFormPaymentCollectionInvoice item : invoiceList) {
                String salesOrgTxt = allVkorgMap.get(item.getSalesOrg());
                salesOrgTxt = linked ? BatchFormUtils.linkCodeDesc("-", item.getSalesOrg(), salesOrgTxt) : salesOrgTxt;
                item.setSalesOrgTxt(salesOrgTxt);
                String buTxt = allBuMap.get(item.getBu());
                buTxt = linked ? BatchFormUtils.linkCodeDesc("-", item.getBu(), buTxt) : buTxt;
                item.setBuTxt(buTxt);
                String cust = item.getCust();
                String custTxt = "";
                if(custMap.containsKey(cust)){
                    custTxt = linked ? BatchFormUtils.linkCodeDesc("-", cust, custMap.get(cust)) : custMap.get(cust);
                }else{
                    custTxt = mdmService.queryCustomerName(cust);
                    custTxt = linked ? BatchFormUtils.linkCodeDesc("-", cust, custTxt) : custTxt;

                    custMap.put(cust, custTxt);
                }
                item.setCustTxt(custTxt);
                String kkber = item.getKkber();
                String kkberTxt = "";
                if(kkberMap.containsKey(kkber)){
                    kkberTxt = linked ? BatchFormUtils.linkCodeDesc("-", kkber, kkberMap.get(kkber)) : kkberMap.get(kkber);
                }else{
                    List<CustomerKkberDTO> kkberList = mdmService.queryCustomerKkber(item.getSalesOrg(), item.getCust(), item.getBu());
                    if (CollUtil.isNotEmpty(kkberList)) {
                        List<CustomerKkberDTO> filteredList = kkberList.stream().filter(obj -> obj.getKkber().equals(kkber)).toList();
                        if(CollUtil.isNotEmpty(filteredList)){
                            kkberTxt = filteredList.getFirst().getKkberTxt();
                            kkberTxt = linked ? BatchFormUtils.linkCodeDesc("-", kkber, kkberTxt) : kkberTxt;
                            kkberMap.put(kkber, kkberTxt);
                        }
                    }
                }
                item.setKkberTxt(kkberTxt);
            }
        }

        if (CollUtil.isNotEmpty(zkList)) {
            zkList.forEach(item -> {
                String salesOrgTxt = allVkorgMap.get(item.getSalesOrg());
                salesOrgTxt = linked ? BatchFormUtils.linkCodeDesc("-", item.getSalesOrg(), salesOrgTxt) : salesOrgTxt;
                item.setSalesOrgTxt(salesOrgTxt);
                String buTxt = allBuMap.get(item.getBu());
                buTxt = linked ? BatchFormUtils.linkCodeDesc("-", item.getBu(), buTxt) : buTxt;
                item.setBuTxt(buTxt);

                String stacCust = item.getStacCust();
                String stacCustTxt = "";
                if(custMap.containsKey(stacCust)){
                    stacCustTxt = linked ? BatchFormUtils.linkCodeDesc("-", stacCust, custMap.get(stacCust)) : custMap.get(stacCust);
                }else{
                    stacCustTxt = linked ? BatchFormUtils.linkCodeDesc("-", stacCust, mdmService.queryCustomerName(stacCust)) : mdmService.queryCustomerName(stacCust);
                    custMap.put(stacCust, stacCustTxt);
                }
                item.setStacCustTxt(stacCustTxt);

                String cust = item.getCust();
                String custTxt = "";
                if(custMap.containsKey(cust)){
                    custTxt = linked ? BatchFormUtils.linkCodeDesc("-", cust, custMap.get(cust)) : custMap.get(cust);
                }else{
                    custTxt = linked ? BatchFormUtils.linkCodeDesc("-", cust, mdmService.queryCustomerName(cust)) : mdmService.queryCustomerName(cust);
                    custMap.put(cust, custTxt);
                }
                item.setCustTxt(custTxt);

                String kkber = item.getKkber();
                String kkberTxt = "";
                if(kkberMap.containsKey(kkber)){
                    kkberTxt = linked ? BatchFormUtils.linkCodeDesc("-", kkber, kkberMap.get(kkber)) : kkberMap.get(kkber);
                }else{
                    List<CustomerKkberDTO> kkberList = mdmService.queryCustomerKkber(item.getSalesOrg(), item.getCust(), item.getBu());
                    if (CollUtil.isNotEmpty(kkberList)) {
                        List<CustomerKkberDTO> filteredList = kkberList.stream().filter(obj -> obj.getKkber().equals(kkber)).toList();
                        if(CollUtil.isNotEmpty(filteredList)){
                            kkberTxt = filteredList.getFirst().getKkberTxt();
                            kkberTxt = linked ? BatchFormUtils.linkCodeDesc("-", kkber, kkberTxt) : kkberTxt;
                            kkberMap.put(kkber, kkberTxt);
                        }
                    }
                }
                item.setKkberTxt(kkberTxt);
            });
        }
    }

    public static BigDecimal getPcInvoiceAmt(AcrcFormPaymentCollectionInvoice invoice){
        if (invoice == null) {
            return BigDecimal.ZERO;
        }
        return 1 == NumberUtil.nullToZero(invoice.getPartStac()) ?
                NumberUtil.nullToZero(invoice.getClearAmount())
                : NumberUtil.nullToZero(invoice.getVatAmount());
    }

}
