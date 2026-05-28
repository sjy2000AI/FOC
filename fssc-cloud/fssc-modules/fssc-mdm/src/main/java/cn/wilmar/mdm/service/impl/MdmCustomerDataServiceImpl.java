package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.mapper.*;
import cn.wilmar.mdm.service.IMdmCustomerDataService;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据实现类
 * @date 2024/1/18 16:42
 */
@Slf4j
@Service
public class MdmCustomerDataServiceImpl implements IMdmCustomerDataService {

    private final MdmCustomerBasicMapper customerBasicMapper;

    private final MdmCustomerAreaMapper customerAreaMapper;

    private final MdmCustomerBankMapper customerBankMapper;

    private final MdmCustomerCompanyMapper customerCompanyMapper;

    private final MdmCustomerPartnerMapper customerPartnerMapper;

    private final MdmCustomerSalesMapper customerSalesMapper;

    private final MdmCustomerRelationshipMapper customerRelationshipMapper;

    private final MdmCustomerMgtAttrMapper customerMgtAttrMapper;

    @Autowired
    public MdmCustomerDataServiceImpl(MdmCustomerBasicMapper customerBasicMapper, MdmCustomerAreaMapper customerAreaMapper, MdmCustomerBankMapper customerBankMapper, MdmCustomerCompanyMapper customerCompanyMapper, MdmCustomerPartnerMapper customerPartnerMapper, MdmCustomerSalesMapper customerSalesMapper, MdmCustomerRelationshipMapper customerRelationshipMapper, MdmCustomerMgtAttrMapper customerMgtAttrMapper) {
        this.customerBasicMapper = customerBasicMapper;
        this.customerAreaMapper = customerAreaMapper;
        this.customerBankMapper = customerBankMapper;
        this.customerCompanyMapper = customerCompanyMapper;
        this.customerPartnerMapper = customerPartnerMapper;
        this.customerSalesMapper = customerSalesMapper;
        this.customerRelationshipMapper = customerRelationshipMapper;
        this.customerMgtAttrMapper = customerMgtAttrMapper;
    }

    @Override
    public boolean receiveCustomerData(List<MdmCustomerBasic> customerDataList) {
        List<MdmCustomerBasic> basics = new ArrayList<>();
        List<MdmCustomerCompany> companies = new ArrayList<>();
        List<MdmCustomerSales> sales = new ArrayList<>();
        List<MdmCustomerBank> banks = new ArrayList<>();
        List<MdmCustomerPartner> partners = new ArrayList<>();
        List<MdmCustomerArea> areas = new ArrayList<>();
        List<MdmCustomerRelationship> relationships = new ArrayList<>();
        List<MdmCustomerMgtAttr> managementAttributes = new ArrayList<>();
        for (MdmCustomerBasic customerBasic : customerDataList) {
            if (StringUtils.isNotEmpty(customerBasic.getKunnr())) {
                basics.add(customerBasic);
            }
            if (CollUtil.isNotEmpty(customerBasic.getCompanies())) {
                companies.addAll(customerBasic.getCompanies());
            }
            if (CollUtil.isNotEmpty(customerBasic.getSales())) {
                sales.addAll(customerBasic.getSales());
            }
            if (CollUtil.isNotEmpty(customerBasic.getBanks())) {
                banks.addAll(customerBasic.getBanks());
            }
            if (CollUtil.isNotEmpty(customerBasic.getPartners())) {
                partners.addAll(customerBasic.getPartners());
            }
            if (CollUtil.isNotEmpty(customerBasic.getCreditInformation())) {
                areas.addAll(customerBasic.getCreditInformation());
            }
            if (CollUtil.isNotEmpty(customerBasic.getRelationship())) {
                relationships.addAll(customerBasic.getRelationship());
            }
            if (CollUtil.isNotEmpty(customerBasic.getManagementAttributes())) {
                managementAttributes.addAll(customerBasic.getManagementAttributes());
            }
        }
        boolean flag = true;
        //保存客户基本信息
        if (!basics.isEmpty()) {
            customerBasicMapper.saveOrUpdate(basics);
        }
        try {
            if (CollUtil.isNotEmpty(companies)) {
                customerCompanyMapper.saveOrUpdate(companies);
            }
        } catch (Exception e) {
            flag = false;
            log.error("保存客户基本信息失败：{}", e.getMessage());
        }
        //客户销售视图数据
        try {
            if (CollUtil.isNotEmpty(sales)) {
                customerSalesMapper.saveOrUpdate(sales);
            }
        } catch (Exception e) {
            flag = false;
            log.error("保存客户销售视图数据失败：{}", e.getMessage());
        }
        //客户银行视图主数据
        try {
            if (CollUtil.isNotEmpty(banks)) {
                customerBankMapper.saveOrUpdate(banks);
            }
        } catch (Exception e) {
            flag = false;
            log.error("保存客户银行视图主数据失败：{}", e.getMessage());
        }
        //客户合作伙伴视图
        try {
            if (CollUtil.isNotEmpty(partners)) {
                partners = partners.stream()
                        .filter(item ->
                                StringUtils.isNotEmpty(item.getKunnr())
                                        && StringUtils.isNotEmpty(item.getVkorg())
                                        && StringUtils.isNotEmpty(item.getVtweg())
                                        && StringUtils.isNotEmpty(item.getSpart())
                                        && StringUtils.isNotEmpty(item.getParvw())
                        )
                        .toList();
                customerPartnerMapper.saveOrUpdate(partners);
            }
        } catch (Exception e) {
            flag = false;
            log.error("保存客户合作伙伴视图失败：{}", e.getMessage());
        }
        //客户信贷范围视图
        try {
            if (CollUtil.isNotEmpty(areas)) {
                areas = areas.stream()
                        .filter(item ->
                                StringUtils.isNotEmpty(item.getKunnr())
                                        && StringUtils.isNotEmpty(item.getBukrs())
                                        && StringUtils.isNotEmpty(item.getKkber())
                        )
                        .toList();
                customerAreaMapper.saveOrUpdate(areas);
            }
        } catch (Exception e) {
            flag = false;
            log.error("保存客户信贷范围视图失败：{}", e.getMessage());
        }
        //保存客户主子关系
        try {
            if (CollUtil.isNotEmpty(relationships)) {
                relationships = relationships.stream()
                        .filter(item ->
                                StringUtils.isNotEmpty(item.getZykunnr())
                                        && StringUtils.isNotEmpty(item.getVkorg())
                                        && StringUtils.isNotEmpty(item.getVtweg())
                                        && StringUtils.isNotEmpty(item.getZywx())
                                        && StringUtils.isNotEmpty(item.getZekunnr())
                        )
                        .toList();
                customerRelationshipMapper.saveOrUpdate(relationships);
            }
        } catch (Exception e) {
            flag = false;
            log.error("保存客户主子关系失败：{}", e.getMessage());
        }
        //保存客户管理属性
        try {
            if (CollUtil.isNotEmpty(managementAttributes)) {
                //过滤掉主键为空的数据
                managementAttributes = managementAttributes.stream()
                        .filter(item ->
                                StringUtils.isNotEmpty(item.getZywx())
                                        && StringUtils.isNotEmpty(item.getKunnr())
                                        && StringUtils.isNotEmpty(item.getVkorg())
                                        && StringUtils.isNotEmpty(item.getVtweg())
                        )
                        .toList();
                customerMgtAttrMapper.saveOrUpdate(managementAttributes);
            }
        } catch (Exception e) {
            flag = false;
            log.error("保存客户管理属性失败：{}", e.getMessage());
        }
        return flag;
    }
}
