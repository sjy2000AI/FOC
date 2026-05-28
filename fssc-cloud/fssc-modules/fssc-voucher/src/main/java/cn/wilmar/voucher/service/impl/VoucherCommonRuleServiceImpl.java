package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.domain.TemplateCommonRuleRef;
import cn.wilmar.voucher.domain.VoucherCommonRule;
import cn.wilmar.voucher.dto.Condition;
import cn.wilmar.voucher.mapper.VoucherCommonRuleMapper;
import cn.wilmar.voucher.service.ITemplateCommonRuleRefService;
import cn.wilmar.voucher.service.IVoucherCommonRuleService;
import cn.wilmar.voucher.utils.MvelUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class VoucherCommonRuleServiceImpl extends ServiceImpl<VoucherCommonRuleMapper, VoucherCommonRule> implements IVoucherCommonRuleService {
    /**
     * 模板通用规则关联Service
     */
    private final ITemplateCommonRuleRefService templateCommonRuleRefService;

    @Autowired
    public VoucherCommonRuleServiceImpl(ITemplateCommonRuleRefService templateCommonRuleRefService) {
        this.templateCommonRuleRefService = templateCommonRuleRefService;
    }

    /**
     * @see #selectList(VoucherCommonRule)
     */
    @Slave
    @Override
    public List<VoucherCommonRule> selectList(VoucherCommonRule voucherCommonRule) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(voucherCommonRule.getId()), VoucherCommonRule::getId, voucherCommonRule.getId())
                .like(StringUtils.isNotBlank(voucherCommonRule.getRuleName()), VoucherCommonRule::getRuleName, voucherCommonRule.getRuleName())
                .eq(Objects.nonNull(voucherCommonRule.getRuleType()), VoucherCommonRule::getRuleType, voucherCommonRule.getRuleType())
                .list();
    }

    /**
     * @see #getByTemplateId(Long)
     */
    @Slave
    @Override
    public List<VoucherCommonRule> getByTemplateId(Long templateId) {
        return this.baseMapper.getByTemplateId(templateId);
    }

    /**
     * @see #add(List, Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(List<VoucherCommonRule> voucherCommonRuleList, Long templateId) {
        if (CollectionUtils.isEmpty(voucherCommonRuleList)) {
            templateCommonRuleRefService.lambdaUpdate()
                    .eq(TemplateCommonRuleRef::getTemplateId, templateId)
                    .remove();
            return;
        }
        List<TemplateCommonRuleRef> templateCommonRuleRefList = new ArrayList<>();
        voucherCommonRuleList.forEach(voucherCommonRule -> {
            List<Condition> conditionList = voucherCommonRule.getConditionList();
            if (!CollectionUtils.isEmpty(conditionList)) {
                voucherCommonRule.setRule(JSONUtil.toJsonStr(conditionList));
                voucherCommonRule.setRuleExp(MvelUtils.convertToScript(conditionList));
            }
            this.saveOrUpdate(voucherCommonRule);
            TemplateCommonRuleRef templateCommonRuleRef = new TemplateCommonRuleRef();
            templateCommonRuleRef.setTemplateId(templateId);
            templateCommonRuleRef.setRuleId(voucherCommonRule.getId());
            templateCommonRuleRefList.add(templateCommonRuleRef);
        });
        templateCommonRuleRefService.lambdaUpdate()
                .eq(TemplateCommonRuleRef::getTemplateId, templateId)
                .remove();
        templateCommonRuleRefService.saveBatch(templateCommonRuleRefList);
    }

    /**
     * @see #deleteById(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteById(Long id) {
        templateCommonRuleRefService.lambdaUpdate()
                .eq(TemplateCommonRuleRef::getRuleId, id)
                .remove();
        return this.removeById(id);
    }
}
