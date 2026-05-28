package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.domain.TemplateFieldRuleRef;
import cn.wilmar.voucher.domain.VoucherFieldRule;
import cn.wilmar.voucher.domain.VoucherTemplate;
import cn.wilmar.voucher.dto.Condition;
import cn.wilmar.voucher.enums.RuleTypeEnum;
import cn.wilmar.voucher.mapper.VoucherFieldRuleMapper;
import cn.wilmar.voucher.service.ITemplateFieldRuleRefService;
import cn.wilmar.voucher.service.IVoucherFieldRuleService;
import cn.wilmar.voucher.service.IVoucherTemplateService;
import cn.wilmar.voucher.utils.MvelUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class VoucherFieldRuleServiceImpl extends ServiceImpl<VoucherFieldRuleMapper, VoucherFieldRule> implements IVoucherFieldRuleService {
    /**
     * 模板字段规则关联Service
     */
    private final ITemplateFieldRuleRefService templateFieldRuleRefService;
    private final IVoucherTemplateService voucherTemplateService;

    @Autowired
    public VoucherFieldRuleServiceImpl(ITemplateFieldRuleRefService templateFieldRuleRefService, IVoucherTemplateService voucherTemplateService) {
        this.templateFieldRuleRefService = templateFieldRuleRefService;
        this.voucherTemplateService = voucherTemplateService;
    }

    /**
     * @see #getByTemplateId(Long, String)
     */
    @Slave
    @Override
    public List<VoucherFieldRule> getByTemplateId(Long templateId, String fieldId) {
        return this.baseMapper.getByTemplateId(templateId, fieldId);
    }

    /**
     * @see #add(List, Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(List<VoucherFieldRule> voucherFieldRuleList, Long templateId) {
        if (CollectionUtils.isEmpty(voucherFieldRuleList)) {
            templateFieldRuleRefService.lambdaUpdate()
                    .eq(TemplateFieldRuleRef::getTemplateId, templateId)
                    .remove();
            return;
        }
        List<TemplateFieldRuleRef> templateFieldRuleRefList = new ArrayList<>();
        voucherFieldRuleList.forEach(voucherFieldRule -> {
            if (Objects.equals(RuleTypeEnum.CONDITION.getCode(), voucherFieldRule.getRuleType()) && !CollectionUtils.isEmpty(voucherFieldRule.getConditionList())) {
                List<Condition> conditionList = voucherFieldRule.getConditionList();
                voucherFieldRule.setRule(JSONUtil.toJsonStr(conditionList));
                voucherFieldRule.setRuleExp(MvelUtils.convertToScript(conditionList));
            }
            if(StringUtils.isBlank(voucherFieldRule.getRule())){
                return;
            }
            this.saveOrUpdate(voucherFieldRule);
            TemplateFieldRuleRef templateFieldRuleRef = new TemplateFieldRuleRef();
            templateFieldRuleRef.setTemplateId(templateId);
            templateFieldRuleRef.setFieldId(voucherFieldRule.getFieldId());
            templateFieldRuleRef.setFieldName(voucherFieldRule.getFieldName());
            templateFieldRuleRef.setRuleId(voucherFieldRule.getId());
            templateFieldRuleRef.setEntryAreaType(voucherFieldRule.getEntryAreaType());
            templateFieldRuleRef.setEntryAreaName(voucherFieldRule.getEntryAreaName());
            templateFieldRuleRef.setFieldPosition(voucherFieldRule.getFieldPosition());
            templateFieldRuleRef.setPos(voucherFieldRule.getPos());
            templateFieldRuleRef.setEntryAreaDesc(voucherFieldRule.getEntryAreaDesc());
            templateFieldRuleRefList.add(templateFieldRuleRef);
        });
        templateFieldRuleRefService.lambdaUpdate()
                .eq(TemplateFieldRuleRef::getTemplateId, templateId)
                .remove();
        templateFieldRuleRefService.saveBatch(templateFieldRuleRefList);
    }

    /**
     * @see #deleteById(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteById(Long id) {
        templateFieldRuleRefService.lambdaUpdate()
                .eq(TemplateFieldRuleRef::getRuleId, id)
                .remove();
        return this.removeById(id);
    }

    /**
     * @see #getByQuery(Long, Integer, String, String, String)
     */
    @Slave
    @Override
    public List<VoucherFieldRule> getByQuery(Long templateId, Integer fieldPosition, String entryAreaType, String entryAreaName, String entryAreaDesc) {
        VoucherTemplate voucherTemplate = voucherTemplateService.selectById(templateId);
        List<String> list = new ArrayList<>();
        if (StringUtils.isNotBlank(entryAreaType)) {
            list = Arrays.asList(entryAreaType.split(","));
        }
        List<VoucherFieldRule> voucherFieldRuleList = this.baseMapper.getByQuery(templateId, fieldPosition, list, entryAreaName, entryAreaDesc);
        if (!CollectionUtils.isEmpty(voucherFieldRuleList)) {
            voucherFieldRuleList.forEach(voucherFieldRule -> {
                voucherFieldRule.setTemplateName(voucherTemplate.getTemplateName());
            });
        }
        return voucherFieldRuleList;
    }
}
