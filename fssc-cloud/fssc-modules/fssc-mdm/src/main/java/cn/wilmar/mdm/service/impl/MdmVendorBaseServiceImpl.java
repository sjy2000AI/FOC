package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.MdmVendorBank;
import cn.wilmar.mdm.domain.MdmVendorBase;
import cn.wilmar.mdm.domain.MdmVendorCompany;
import cn.wilmar.mdm.domain.MdmVendorPurchase;
import cn.wilmar.mdm.mapper.MdmVendorBaseMapper;
import cn.wilmar.mdm.service.IMdmVendorBankService;
import cn.wilmar.mdm.service.IMdmVendorBaseService;
import cn.wilmar.mdm.service.IMdmVendorCompanyService;
import cn.wilmar.mdm.service.IMdmVendorPurchaseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.vo.MdmVendorDataVO;
import com.ruoyi.system.api.domain.vo.SignatureInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class MdmVendorBaseServiceImpl extends ServiceImpl<MdmVendorBaseMapper, MdmVendorBase> implements IMdmVendorBaseService {
    /**
     * 厂商银行信息
     */
    private final IMdmVendorBankService mdmVendorBankService;
    /**
     * 厂商公司信息
     */
    private final IMdmVendorCompanyService mdmVendorCompanyService;
    /**
     * 厂商采购信息
     */
    private final IMdmVendorPurchaseService mdmVendorPurchaseService;

    @Autowired
    public MdmVendorBaseServiceImpl(IMdmVendorBankService mdmVendorBankService, IMdmVendorCompanyService mdmVendorCompanyService, IMdmVendorPurchaseService mdmVendorPurchaseService) {
        this.mdmVendorBankService = mdmVendorBankService;
        this.mdmVendorCompanyService = mdmVendorCompanyService;
        this.mdmVendorPurchaseService = mdmVendorPurchaseService;
    }

    /**
     * @see #receive(List)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean receive(List<MdmVendorDataVO> vendorDataVOList) {
        if (CollectionUtils.isEmpty(vendorDataVOList)) {
            return true;
        }
        vendorDataVOList.forEach(vendorDataVO -> {
            String serial = vendorDataVO.getIdocInfo().getSerial();
            List<MdmVendorBase> mdmVendorBaseList = new ArrayList<>();
            List<MdmVendorPurchase> mdmVendorPurchaseList = new ArrayList<>();
            List<MdmVendorBank> mdmVendorBankList = new ArrayList<>();
            List<MdmVendorCompany> mdmVendorCompanyList = new ArrayList<>();
            List<MdmVendorDataVO.VendorBasicDTO> vendors = vendorDataVO.getVendors();
            if (CollectionUtils.isEmpty(vendors)) {
                return;
            }
            vendors.forEach(vendor -> {
                MdmVendorBase inDb = this.lambdaQuery().eq(MdmVendorBase::getVendorCode, vendor.getVendorCode()).one();
                // 判断序列号是否是最新的，不是最新的不处理
                if (Objects.nonNull(inDb) && Long.parseLong(serial) < Long.parseLong(inDb.getSerial())) {
                    return;
                }
                MdmVendorBase mdmVendorBase = new MdmVendorBase();
                BeanUtils.copyProperties(vendor, mdmVendorBase);
                mdmVendorBase.setDelFlag(CommonConstants.NORMAL);
                // 判断状态存在任意一个为X 就标记成删除
                if (StringUtils.equals(SapConstant.DELETE_X, mdmVendorBase.getDeletionFlag())
                        || StringUtils.equals(SapConstant.DELETE_X, mdmVendorBase.getAccountingBlocked())
                        || StringUtils.equals(SapConstant.DELETE_X, mdmVendorBase.getPurchasingBlocked())) {
                    mdmVendorBase.setDelFlag(CommonConstants.DELETED);
                }
                mdmVendorBase.setSerial(serial);
                mdmVendorBaseList.add(mdmVendorBase);
                List<MdmVendorDataVO.VendorBasicDTO.VendorPurchaseDTO> purchasingOrgs = vendor.getPurchasingOrgs();
                if (CollectionUtils.isNotEmpty(purchasingOrgs)) {
                    purchasingOrgs.forEach(purchasingOrg -> {
                        MdmVendorPurchase mdmVendorPurchase = new MdmVendorPurchase();
                        BeanUtils.copyProperties(purchasingOrg, mdmVendorPurchase);
                        mdmVendorPurchaseList.add(mdmVendorPurchase);
                    });
                }
                List<MdmVendorDataVO.VendorBasicDTO.VendorBankDTO> banks = vendor.getBanks();
                if (CollectionUtils.isNotEmpty(banks)) {
                    banks.forEach(bank -> {
                        MdmVendorBank mdmVendorBank = new MdmVendorBank();
                        BeanUtils.copyProperties(bank, mdmVendorBank);
                        List<SignatureInfo> bankSign1 = bank.getBankSign1();
                        StringBuilder bankSign = new StringBuilder();
                        if (CollectionUtils.isNotEmpty(bankSign1)) {
                            bankSign.append(bankSign1.getFirst().getZsignature());
                        }
                        List<SignatureInfo> bankSign2 = bank.getBankSign2();
                        if (CollectionUtils.isNotEmpty(bankSign2)) {
                            bankSign.append(bankSign2.getFirst().getZsignature());
                        }
                        List<SignatureInfo> bankSign3 = bank.getBankSign3();
                        if (CollectionUtils.isNotEmpty(bankSign3)) {
                            bankSign.append(bankSign3.getFirst().getZsignature());
                        }
                        List<SignatureInfo> bankSign4 = bank.getBankSign4();
                        if (CollectionUtils.isNotEmpty(bankSign4)) {
                            bankSign.append(bankSign4.getFirst().getZsignature());
                        }
                        List<SignatureInfo> bankSign5 = bank.getBankSign5();
                        if (CollectionUtils.isNotEmpty(bankSign5)) {
                            bankSign.append(bankSign5.getFirst().getZsignature());
                        }
                        mdmVendorBank.setBankSign(bankSign.toString());
                        mdmVendorBankList.add(mdmVendorBank);
                    });
                }
                List<MdmVendorDataVO.VendorBasicDTO.VendorCompanyDTO> companies = vendor.getCompanies();
                if (CollectionUtils.isNotEmpty(companies)) {
                    companies.forEach(company -> {
                        MdmVendorCompany mdmVendorCompany = new MdmVendorCompany();
                        BeanUtils.copyProperties(company, mdmVendorCompany);
                        mdmVendorCompany.setDelFlag(CommonConstants.NORMAL);
                        // 判断状态存在任意一个为X 就标记成删除
                        if (StringUtils.equals(SapConstant.DELETE_X, mdmVendorCompany.getDeletionFlag())
                                || StringUtils.equals(SapConstant.DELETE_X, mdmVendorCompany.getAccountingBlocked())
                                || StringUtils.equals(SapConstant.DELETE_X, mdmVendorCompany.getDeletionBlocked())) {
                            mdmVendorCompany.setDelFlag(CommonConstants.DELETED);
                        }
                        mdmVendorCompanyList.add(mdmVendorCompany);
                    });
                }
            });
            if (CollectionUtils.isNotEmpty(mdmVendorBaseList)) {
                this.baseMapper.batchSaveOrUpdate(mdmVendorBaseList);
            }
            if (CollectionUtils.isNotEmpty(mdmVendorPurchaseList)) {
                mdmVendorPurchaseService.batchSaveOrUpdate(mdmVendorPurchaseList);
            }
            if (CollectionUtils.isNotEmpty(mdmVendorBankList)) {
                mdmVendorBankService.batchSaveOrUpdate(mdmVendorBankList);
            }
            if (CollectionUtils.isNotEmpty(mdmVendorCompanyList)) {
                mdmVendorCompanyService.batchSaveOrUpdate(mdmVendorCompanyList);
            }
        });
        return true;
    }
}
