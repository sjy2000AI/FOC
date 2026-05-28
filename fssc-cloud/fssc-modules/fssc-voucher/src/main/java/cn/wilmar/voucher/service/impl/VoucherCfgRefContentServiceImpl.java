package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.domain.VoucherCfgRefContent;
import cn.wilmar.voucher.domain.VoucherFieldRule;
import cn.wilmar.voucher.dto.Condition;
import cn.wilmar.voucher.dto.VoucherCfgRefContentInfo;
import cn.wilmar.voucher.dto.VoucherCfgRefFieldInfo;
import cn.wilmar.voucher.enums.RuleTypeEnum;
import cn.wilmar.voucher.mapper.VoucherCfgRefContentMapper;
import cn.wilmar.voucher.service.IVoucherCfgRefContentService;
import cn.wilmar.voucher.utils.MvelUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

@Service
public class VoucherCfgRefContentServiceImpl extends ServiceImpl<VoucherCfgRefContentMapper, VoucherCfgRefContent> implements IVoucherCfgRefContentService {
    /**
     * @see #selectList(VoucherCfgRefContent)
     */
    @Slave
    @Override
    public List<VoucherCfgRefContent> selectList(VoucherCfgRefContent voucherCfgRefContent) {
        /*List<VoucherCfgRefContent> voucherCfgRefContentList = this.lambdaQuery()
                .eq(Objects.nonNull(voucherCfgRefContent.getId()), VoucherCfgRefContent::getId, voucherCfgRefContent.getId())
                .eq(Objects.nonNull(voucherCfgRefContent.getRefId()), VoucherCfgRefContent::getRefId, voucherCfgRefContent.getRefId())
                .list();*/
        List<VoucherCfgRefContent> voucherCfgRefContentList = this.baseMapper.selectList(voucherCfgRefContent);
        if (!CollectionUtils.isEmpty(voucherCfgRefContentList)) {
            voucherCfgRefContentList.forEach(item -> item.setVoucherCfgRefContentInfo(JSONUtil.toBean(item.getRefContent(), VoucherCfgRefContentInfo.class)));
        }
        return voucherCfgRefContentList;
    }

    /**
     * @see #selectList(VoucherCfgRefContent)
     */
    @Slave
    @Override
    public long countList(VoucherCfgRefContent voucherCfgRefContent) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(voucherCfgRefContent.getId()), VoucherCfgRefContent::getId, voucherCfgRefContent.getId())
                .eq(Objects.nonNull(voucherCfgRefContent.getRefId()), VoucherCfgRefContent::getRefId, voucherCfgRefContent.getRefId())
                .count();
    }

    /**
     * @see #add(VoucherCfgRefContent)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean add(VoucherCfgRefContent voucherCfgRefContent) {
        if (Objects.nonNull(voucherCfgRefContent.getVoucherCfgRefContentInfo())) {
            VoucherCfgRefContentInfo voucherCfgRefContentInfo = voucherCfgRefContent.getVoucherCfgRefContentInfo();
            VoucherCfgRefContentInfo.ContentCondition contentCondition = new VoucherCfgRefContentInfo.ContentCondition();
            contentCondition.setOriginRule(JSONUtil.toJsonStr(voucherCfgRefContentInfo.getConditionList()));
            contentCondition.setRuleExp(MvelUtils.convertToScriptNonResult(voucherCfgRefContentInfo.getConditionList()));
            voucherCfgRefContentInfo.setCondition(contentCondition);
            List<VoucherCfgRefFieldInfo> target = voucherCfgRefContentInfo.getTarget();
            if (!CollectionUtils.isEmpty(target)) {
                target.forEach(targetField -> {
                    VoucherFieldRule voucherFieldRule = JSONUtil.toBean(targetField.getFieldValue(), VoucherFieldRule.class);
                    if (Objects.equals(RuleTypeEnum.CONDITION.getCode(), voucherFieldRule.getRuleType())) {
                        List<Condition> conditionList = voucherFieldRule.getConditionList();
                        voucherFieldRule.setRule(JSONUtil.toJsonStr(conditionList));
                        voucherFieldRule.setRuleExp(MvelUtils.convertToScript(conditionList));
                        targetField.setFieldValue(JSONUtil.toJsonStr(voucherFieldRule));
                    }
                    targetField.setRuleType(voucherFieldRule.getRuleType());
                    targetField.setRule(voucherFieldRule.getRule());
                    targetField.setRuleExp(voucherFieldRule.getRuleExp());
                });
            }
            voucherCfgRefContent.setRefContent(JSONUtil.toJsonStr(voucherCfgRefContentInfo));
        }
        return this.saveOrUpdate(voucherCfgRefContent);
    }
}
