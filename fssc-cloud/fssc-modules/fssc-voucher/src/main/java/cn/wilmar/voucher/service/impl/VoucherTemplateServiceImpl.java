package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.*;
import cn.wilmar.voucher.enums.EnabledStatusEnum;
import cn.wilmar.voucher.enums.TemplateStatusEnum;
import cn.wilmar.voucher.mapper.VoucherTemplateMapper;
import cn.wilmar.voucher.service.IVoucherTemplateContentService;
import cn.wilmar.voucher.service.IVoucherTemplateService;
import cn.wilmar.voucher.service.IVoucherTemplateUseScopeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class VoucherTemplateServiceImpl extends ServiceImpl<VoucherTemplateMapper, VoucherTemplate> implements IVoucherTemplateService {
    /**
     * 凭证模板使用范围服务
     */
    private final IVoucherTemplateUseScopeService voucherTemplateUseScopeService;
    /**
     * 凭证模板内容Service
     */
    private final IVoucherTemplateContentService voucherTemplateContentService;

    @Autowired
    public VoucherTemplateServiceImpl(IVoucherTemplateUseScopeService voucherTemplateUseScopeService, @Lazy IVoucherTemplateContentService voucherTemplateContentService) {
        this.voucherTemplateUseScopeService = voucherTemplateUseScopeService;
        this.voucherTemplateContentService = voucherTemplateContentService;
    }

    /**
     * @see #add(VoucherTemplate)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public VoucherTemplate add(VoucherTemplate voucherTemplate) {
        if (Objects.isNull(voucherTemplate.getId())) {
            voucherTemplate.setTemplateStatus(TemplateStatusEnum.DRAFT.getCode());
            voucherTemplate.setEnabled(EnabledStatusEnum.ENABLED.getCode());
            this.save(voucherTemplate);
            List<VoucherTemplateUseScope> voucherTemplateUseScopeList = voucherTemplate.getVoucherTemplateUseScopeList();
            if (!CollectionUtils.isEmpty(voucherTemplateUseScopeList)) {
                voucherTemplateUseScopeList.forEach(voucherTemplateUseScope -> voucherTemplateUseScope.setTemplateId(voucherTemplate.getId()));
                voucherTemplateUseScopeService.batchSave(voucherTemplateUseScopeList);
            }
        } else {
            this.updateById(voucherTemplate);
            voucherTemplateUseScopeService.deleteByTemplateId(voucherTemplate.getId());
            List<VoucherTemplateUseScope> voucherTemplateUseScopeList = voucherTemplate.getVoucherTemplateUseScopeList();
            if (!CollectionUtils.isEmpty(voucherTemplateUseScopeList)) {
                voucherTemplateUseScopeList.forEach(voucherTemplateUseScope -> voucherTemplateUseScope.setTemplateId(voucherTemplate.getId()));
                voucherTemplateUseScopeService.batchSave(voucherTemplateUseScopeList);
            }
        }
        return voucherTemplate;
    }

    /**
     * @see #copy(Long, VoucherTemplate)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public VoucherTemplate copy(Long templateId, VoucherTemplate voucherTemplate) {
        this.add(voucherTemplate);
        VoucherTemplateContent voucherTemplateContent = voucherTemplateContentService.selectById(templateId);
        if (Objects.nonNull(voucherTemplateContent)) {
            voucherTemplateContent.setTemplateId(voucherTemplate.getId());
            List<VoucherCommonRule> voucherCommonRuleList = voucherTemplateContent.getVoucherCommonRuleList();
            if (!CollectionUtils.isEmpty(voucherCommonRuleList)) {
                voucherCommonRuleList.forEach(voucherCommonRule -> {
                    voucherCommonRule.setTemplateId(voucherTemplate.getId());
                    voucherCommonRule.setId(null);
                });
            }
            List<VoucherFieldRule> voucherFieldRuleList = voucherTemplateContent.getVoucherFieldRuleList();
            if (!CollectionUtils.isEmpty(voucherFieldRuleList)) {
                voucherFieldRuleList.forEach(voucherFieldRule -> {
                    voucherFieldRule.setTemplateId(voucherTemplate.getId());
                    voucherFieldRule.setId(null);
                });
            }
            voucherTemplateContentService.add(voucherTemplateContent);
        }
        return voucherTemplate;
    }

    /**
     * @see #changeEnabled(Long, Integer)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean changeEnabled(Long id, Integer enabled) {
        return this.lambdaUpdate()
                .eq(VoucherTemplate::getId, id)
                .set(VoucherTemplate::getEnabled, enabled)
                .update();
    }

    /**
     * @see #changeTemplateStatus(Long, Integer)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean changeTemplateStatus(Long id, Integer templateStatus) {
        return this.lambdaUpdate()
                .eq(VoucherTemplate::getId, id)
                .set(VoucherTemplate::getTemplateStatus, templateStatus)
                .update();
    }

    /**
     * @see #deleteById(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteById(Long id) {
        voucherTemplateUseScopeService.deleteByTemplateId(id);
        this.removeById(id);
    }

    /**
     * @see #selectById(Long)
     */
    @Slave
    @Override
    public VoucherTemplate selectById(Long id) {
        VoucherTemplate voucherTemplate = this.getById(id);
        if (Objects.nonNull(voucherTemplate)) {
            voucherTemplate.setVoucherTemplateUseScopeList(voucherTemplateUseScopeService.listByTemplateId(id));
        }
        return voucherTemplate;
    }

    /**
     * @see #selectList(VoucherTemplate)
     */
    @Slave
    @Override
    public List<VoucherTemplate> selectList(VoucherTemplate voucherTemplate) {
        return this.baseMapper.selectByCondition(voucherTemplate);
    }


    /**
     * @see #matchTemplate(BussDataBase)
     */
    @Slave
    @Override
    public VoucherTemplate matchTemplate(BussDataBase bussDataBase) {
        VoucherTemplate query = new VoucherTemplate();
        query.setAccountingSys(bussDataBase.getAccountingSys());
        query.setVoucherType(bussDataBase.getVoucherType());
        query.setFlowScope(bussDataBase.getFlowScope());
        query.setEnabled(EnabledStatusEnum.ENABLED.getCode());
        query.setTemplateStatus(TemplateStatusEnum.PUBLISHED.getCode());
        List<VoucherTemplate> voucherTemplateList = this.selectList(query);
        if (CollectionUtils.isEmpty(voucherTemplateList)) {
            return null;
        }
        voucherTemplateList = voucherTemplateList.stream().filter(voucherTemplate -> voucherTemplate.getFlowScope().contains(CommonConstants.HYPHEN) || voucherTemplate.getFlowScope().contains(bussDataBase.getFormCode())).toList();
        if (CollectionUtils.isEmpty(voucherTemplateList)) {
            return null;
        }
        return voucherTemplateList.getFirst();
    }

    /**
     * @see #checkUnique(VoucherTemplate)
     */
    @Slave
    @Override
    public VoucherTemplate checkUnique(VoucherTemplate voucherTemplate) {
        VoucherTemplate query = new VoucherTemplate();
        query.setAccountingSys(voucherTemplate.getAccountingSys());
        query.setVoucherType(voucherTemplate.getVoucherType());
        query.setEnabled(EnabledStatusEnum.ENABLED.getCode());
        List<VoucherTemplate> voucherTemplateList = this.selectList(query);
        if (CollectionUtils.isEmpty(voucherTemplateList)) {
            return null;
        }
        // 判断单据范围是否有交集
        voucherTemplateList = voucherTemplateList.stream().filter(item -> {
            String[] flowScopeArr = voucherTemplate.getFlowScope().split(CommonConstants.COMMA);
            String[] flowScopeInDbArr = item.getFlowScope().split(CommonConstants.COMMA);
            return this.hasIntersection(flowScopeArr, flowScopeInDbArr);
        }).toList();
        // 没有交集可以新增
        if (CollectionUtils.isEmpty(voucherTemplateList)) {
            return null;
        }
        // 判断公司范围是否有交集
        voucherTemplateList = voucherTemplateList.stream().filter(item -> {
            String[] voucherTemplateUseScopeArr = voucherTemplate.getVoucherTemplateUseScopeList().stream().map(VoucherTemplateUseScope::getAccountingCode).toArray(String[]::new);
            String[] voucherTemplateUseScopeInDbArr = item.getVoucherTemplateUseScopeList().stream().map(VoucherTemplateUseScope::getAccountingCode).toArray(String[]::new);
            return this.hasIntersection(voucherTemplateUseScopeArr, voucherTemplateUseScopeInDbArr);
        }).toList();
        // 没有交集可以新增
        if (CollectionUtils.isEmpty(voucherTemplateList)) {
            return null;
        }
        return voucherTemplateList.getFirst();
    }

    /**
     * 对于基本类型数组
     */
    private boolean hasIntersection(String[] array1, String[] array2) {
        if (array1 == null || array2 == null || array1.length == 0 || array2.length == 0) {
            return false;
        }

        if (Arrays.asList(array1).contains(CommonConstants.HYPHEN) || Arrays.asList(array2).contains(CommonConstants.HYPHEN)) {
            return true;
        }
        Set<String> set1 = Arrays.stream(array1).collect(Collectors.toSet());
        return Arrays.stream(array2).anyMatch(set1::contains);
    }
}
