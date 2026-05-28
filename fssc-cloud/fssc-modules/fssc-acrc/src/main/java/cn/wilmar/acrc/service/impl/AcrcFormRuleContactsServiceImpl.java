package cn.wilmar.acrc.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleContacts;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.dto.RuleContactsExcelDTO;
import cn.wilmar.acrc.domain.rfc.ItKhlxfs;
import cn.wilmar.acrc.mapper.AcrcFormRuleContactsMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleContactsService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_contacts(联系人信息)】的数据库操作Service实现
 * @createDate 2023-12-26 08:40:03
 */
@Slf4j
@Service
public class AcrcFormRuleContactsServiceImpl extends ServiceImpl<AcrcFormRuleContactsMapper, AcrcFormRuleContacts>
        implements IAcrcFormRuleContactsService {

    public final AcrcFormRuleContactsMapper ruleContactsMapper;
    public final IAcrcMdmService acrcMdmService;

    @Autowired
    public AcrcFormRuleContactsServiceImpl(AcrcFormRuleContactsMapper ruleContactsMapper,
                                           IAcrcMdmService acrcMdmService) {
        this.ruleContactsMapper = ruleContactsMapper;
        this.acrcMdmService = acrcMdmService;
    }

    /***
     * @MethodName: queryRuleItemByBusId
     * @Description: 按业务单号获取联系人信息
     * @Author: guofeng5
     * @Date: 2023/12/27 17:44
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormRuleItem>
     */
    @Slave
    @Override
    public List<AcrcFormRuleContacts> queryRuleContactsByBusId(String businessId) {
        List<AcrcFormRuleContacts> ruleContactList = new ArrayList<>();
        if (StringUtils.isEmpty(businessId)) {
            return ruleContactList;
        }
        ruleContactList = ruleContactsMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleContacts>()
                        .eq(AcrcFormRuleContacts::getBusinessId, businessId));
        return ruleContactList;
    }

    @Override
    public List<String> checkRuleSalesManData(List<AcrcFormRuleContacts> ruleContactsList, String bukrs) {
        List<String> errorMsg = new ArrayList<>();
        //按公司代码获取当前用户数据
        SysUser sysUser = new SysUser();
        sysUser.setBukrs(bukrs);
        //TODO 暂时不验证用户是否在公司代码下
        //Map<String, SysUser> userMap = acrcMdmService.querySysUserMap(sysUser);
        if (CollUtil.size(ruleContactsList) > 1) {
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.ACRC_LIMIT_SALESMAN_SIZE));
        }
        //业务员信息验证
        List<AcrcFormRuleContacts> salesManlist = ruleContactsList.stream().filter(item -> AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN == item.getContactsType()).toList();
        salesManlist.forEach(item -> {
            StringBuilder builder = new StringBuilder();
            if (StringUtils.isEmpty(item.getContactsEmpId())) {
                builder.append(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.SALES_MAN, AcrcRuleConstant.EMPAD_ID, AcrcRuleConstant.CAN_NOT_EMPTY));
            } else {
                //TODO 暂时不验证用户是否在公司代码下
//                if(!userMap.containsKey(item.getContactsEmpId())){
//                    builder.append(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.SALES_MAN,AcrcRuleConstant.EMPAD_ID));
//                    builder.append(item.getContactsEmpId());
//                    builder.append(MessageUtil.getMessage(AcrcRuleConstant.NOT_EXISTS));
//                }
            }
            if (StringUtils.isNotEmpty(builder.toString())) {
                errorMsg.add(builder.toString());
            }
        });
        return errorMsg;
    }

    @Override
    public List<String> checkRuleContactsData(List<AcrcFormRuleContacts> ruleContactsList) {
        List<String> errorMsg = new ArrayList<>();
        //税票接收人、询征人信息验证
        ruleContactsList.forEach(item -> {
            StringBuilder builder = new StringBuilder();
            boolean isTax = ObjectUtil.isNotEmpty(item.getIsTax()) && 1 == item.getIsTax();
            boolean isInquirer = ObjectUtil.isNotEmpty(item.getIsInquirer()) && 1 == item.getIsInquirer();
            if (!isTax && !isInquirer) {
                builder.append("接收税票与接收询证不能同时为空，");
            }
            if (StringUtils.isNotEmpty(builder.toString())) {
                errorMsg.add(builder.toString());
            }
        });
        return errorMsg;
    }

    @Override
    public List<AcrcFormRuleContacts> generateSalesManContacts(List<RuleContactsExcelDTO> dtoList) {
        List<AcrcFormRuleContacts> ruleContacts = new ArrayList<>();
        // 一个客户结算规则维度只有一个业务员
        for (RuleContactsExcelDTO item : dtoList) {
            String salesMan = item.getSalesMan();
            if (StringUtils.isNotEmpty(salesMan)) {
                AcrcFormRuleContacts constant = new AcrcFormRuleContacts();
                constant.setContactsType(AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN);
                constant.setContactsEmpId(salesMan);
                SysUser sysUser = acrcMdmService.querySysUser(salesMan);
                if (ObjectUtil.isNotEmpty(sysUser)) {
                    constant.setContactsName(sysUser.getNickName());
                }
                constant.setContactsPhone(item.getSalesManPhone());
                ruleContacts.add(constant);
                break;
            }
        }
        return ruleContacts;
    }

    @Override
    public List<AcrcFormRuleContacts> generateCustomContacts(List<RuleContactsExcelDTO> dtoList) {
        List<AcrcFormRuleContacts> ruleContacts = new ArrayList<>();
        //联系人
        dtoList.forEach(contactsItem -> {
            AcrcFormRuleContacts constant = new AcrcFormRuleContacts();
            if (StringUtils.isNotEmpty(contactsItem.getContactsName())) {
                constant.setContactsType(AcrcRuleConstant.RULE_CONTACTS_TYPE_TAX_INQUIRER);
                constant.setContactsName(contactsItem.getContactsName());
                constant.setContactsPhone(contactsItem.getContactsPhone());
                constant.setContactsEmail(contactsItem.getContactsEmail());
                constant.setIsTax(AcrcRuleConstant.ACRC_COMMON_NO);//默认不接收税票
                constant.setIsInquirer(AcrcRuleConstant.ACRC_COMMON_NO);//默认不接收询征
                if (StringUtils.isNotEmpty(contactsItem.getIsTax()) && AcrcRuleConstant.COMMON_YES.equals(contactsItem.getIsTax())) {
                    constant.setIsTax(AcrcRuleConstant.ACRC_COMMON_YES);
                }
                if (StringUtils.isNotEmpty(contactsItem.getIsInquirer()) && AcrcRuleConstant.COMMON_YES.equals(contactsItem.getIsInquirer())) {
                    constant.setIsInquirer(AcrcRuleConstant.ACRC_COMMON_YES);
                }
                ruleContacts.add(constant);
            }
        });
        return ruleContacts;
    }

    @Override
    public List<RuleContactsExcelDTO> exportConvertRuleInvoice(AcrcRuleForm ruleForm) {
        List<RuleContactsExcelDTO> list = new ArrayList<>();
        //销售组织
        String salesOrg = AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSalesOrg(), ruleForm.getSalesOrgTxt());
        //事业部
        String bu = AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBu(), ruleForm.getBuTxt());
        //客户
        String customer = AcrcRuleUtil.queryExportFieldDesc(ruleForm.getCustomer(), ruleForm.getCustomerTxt());
        //集团
        String grpDesc = ruleForm.getGrpDesc();
        //标准系统
        String sysCode = AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSysCode(), ruleForm.getSysTxt());


        List<AcrcFormRuleContacts> salesMan = ruleForm.getSalesMan();
        salesMan.forEach(item -> {
            RuleContactsExcelDTO bean = new RuleContactsExcelDTO();
            bean.setGrpDesc(grpDesc);
            bean.setSysCode(sysCode);
            bean.setSalesOrg(salesOrg);
            bean.setBu(bu);
            bean.setCustomer(customer);
            bean.setSalesMan(item.getContactsName());
            bean.setSalesManPhone(item.getContactsPhone());
            list.add(bean);
        });
        int salesManSize = list.size() - 1;
        List<AcrcFormRuleContacts> customContactors = ruleForm.getCustomContactors();
        for (int i = 0; i < customContactors.size(); i++) {
            AcrcFormRuleContacts bean = customContactors.get(i);
            String contactsName = bean.getContactsName();
            String contactsEmail = bean.getContactsEmail();
            String contactsPhone = bean.getContactsPhone();
            String isTax = bean.getIsTax() == 1 ? "接受税票" : "";
            String isInquirer = bean.getIsInquirer() == 1 ? "接受询证" : "";
            RuleContactsExcelDTO dto = new RuleContactsExcelDTO();
            dto.setSalesOrg(salesOrg);
            dto.setBu(bu);
            dto.setCustomer(customer);
            if (i <= salesManSize) {
                dto = list.get(i);
                dto.setContactsName(contactsName);
                dto.setContactsEmail(contactsEmail);
                dto.setContactsPhone(contactsPhone);
                dto.setIsTax(isTax);
                dto.setIsInquirer(isInquirer);
            } else {
                dto.setContactsName(contactsName);
                dto.setContactsEmail(contactsEmail);
                dto.setContactsPhone(contactsPhone);
                dto.setIsTax(isTax);
                dto.setIsInquirer(isInquirer);
                list.add(dto);
            }

        }
        return list;
    }

    @Slave
    @Override
    public List<ItKhlxfs> querySynRuleContacts(List<AcrcFormRuleBasis> ruleBasisList) {
        // 最终推送SAP的联系人数据
        List<ItKhlxfs> result = new ArrayList<>();
        //获取所有业务单号
        List<String> busIdList = ruleBasisList
                .stream()
                .map(AcrcFormRuleBasis::getBusinessId).toList();
        //将list转换成业务单号为键,业务数据为value的Map
        Map<String, AcrcFormRuleBasis> ruleBasisMap = ruleBasisList.stream().collect(
                Collectors.toMap(AcrcFormRuleBasis::getBusinessId,
                        ruleBasis -> ruleBasis, (key1, key2) -> key1));
        //拆分查询条件,每个in最多1000个业务单号
        List<List<String>> lists = ListUtil.partition(busIdList, 1000);
        //按业务单号查询税票接收人，询证人
        LambdaQueryWrapper<AcrcFormRuleContacts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(o -> {
            for (List<String> busIds : lists) {
                o.or().in(AcrcFormRuleContacts::getBusinessId, busIds);
            }
        });
        queryWrapper.eq(AcrcFormRuleContacts::getContactsType, AcrcRuleConstant.RULE_CONTACTS_TYPE_TAX_INQUIRER);

        List<AcrcFormRuleContacts> list = ruleContactsMapper.selectList(queryWrapper);
        // 以业务单号分组
        list.stream().collect(Collectors.groupingBy(AcrcFormRuleContacts::getBusinessId)).forEach((businessId, busValues) -> {
            // 待处理数据清单
            List<ItKhlxfs> handleData = new ArrayList<>();
            // sap联系人去重key：按销售组织、业务线、客户、邮箱、手机 5个排重，由于一个单据销售组织，业务线，客户相同，所以只需要校验邮箱和手机
            List<String> keyList = new ArrayList<>();
            AcrcFormRuleBasis basisData = ruleBasisMap.get(businessId);
            //税票接收人
            List<AcrcFormRuleContacts> taxList = busValues.stream().filter(item -> AcrcRuleConstant.ACRC_COMMON_YES == item.getIsTax()).toList();
            if (CollUtil.isNotEmpty(taxList)) {
                taxList.forEach(item -> {
                    String key = String.join(AcrcRuleConstant.SPECIAL_DELIMITER, item.getContactsPhone(), item.getContactsEmail());
                    if (!keyList.contains(key)) {
                        keyList.add(key);
                        ItKhlxfs itKhlxfs = convertItKhlxfs(item, basisData);
                        //数据用途，询证人1，税票接收人，1
                        itKhlxfs.setZsjyt(AcrcRuleConstant.DATA_USAGE_TAX);
                        handleData.add(itKhlxfs);
                    }
                });

                for (int i = 0; i < handleData.size(); i++) {
                    if (i == 0) {
                        //税票接收人的第一条记录，设置基本联系人为1
                        handleData.getFirst().setZjblxr(AcrcRuleConstant.BASIC_CONTACTS);
                    } else {
                        //非税票接收人的第一条记录，设置基本联系人为2
                        handleData.get(i).setZjblxr(AcrcRuleConstant.BASIC_CONTACTS_NO);
                    }
                }
            }
            //询证人
            List<AcrcFormRuleContacts> isInquirerList = busValues.stream().filter(item -> AcrcRuleConstant.ACRC_COMMON_YES == item.getIsInquirer()).toList();
            if (CollUtil.isNotEmpty(isInquirerList)) {
                isInquirerList.forEach(item -> {
                    String key = String.join(AcrcRuleConstant.SPECIAL_DELIMITER, item.getContactsPhone(), item.getContactsEmail());
                    if (!keyList.contains(key)) {
                        keyList.add(key);
                        ItKhlxfs itKhlxfs = convertItKhlxfs(item, basisData);
                        //数据用途，询证人5，税票接收人，1
                        //#3547 询证人暂时传2，2025-7-4 09:42:33-ymr
                        itKhlxfs.setZsjyt(AcrcRuleConstant.DATA_USAGE_INQUIRER);
                        //非税票接收人，设置基本联系人为2
                        itKhlxfs.setZjblxr(AcrcRuleConstant.BASIC_CONTACTS_NO);
                        handleData.add(itKhlxfs);
                    }
                });
            }
            result.addAll(handleData);
        });

        //有相同代码的信息类型记录数 seqnr 1\2\3\4\5
        for (int i = 0; i < result.size(); i++) {
            result.get(i).setSeqnr(i + 1);
        }
        return result;
    }

    public ItKhlxfs convertItKhlxfs(AcrcFormRuleContacts item, AcrcFormRuleBasis ruleBasis) {
        ItKhlxfs bean = new ItKhlxfs();
        //公司代码 USER STORY 138035 TASK 138036
        // bean.setBukrs(ruleBasis.getBukrs());
        //销售组织
        bean.setVkorg(ruleBasis.getSalesOrg());
        //销售业务线
        bean.setYline(ruleBasis.getBu());
        //客户代码
        bean.setKunnr(ruleBasis.getCustomer());
        //姓名
        bean.setNachn(item.getContactsName());
        //手机号
        bean.setZiphone(item.getContactsPhone());
        //邮箱地址
        bean.setZemail(item.getContactsEmail());
        //是否已审核
        // 审批完成A-传X，其他传空，USER STORY 137907 TASK 137912
        if (AcrcRuleConstant.RULE_STATUS_A.equals(ruleBasis.getRuleStatus())) {
            bean.setZsfysh(SpreadConstant.SAP_STR_TRUE);
        }
        //申请人
        bean.setCuser(AcrcRuleConstant.INT_PORTAL);
        String currDate = DateUtils.parseDateToStr("yyyyMMdd", DateUtils.getNowDate());
        //最后记录修改日期
        bean.setErdat(currDate);
        //审批日期
        bean.setZshdate(currDate);
        //审批人
        bean.setZshname(AcrcRuleConstant.INT_PORTAL);
        return bean;
    }
}