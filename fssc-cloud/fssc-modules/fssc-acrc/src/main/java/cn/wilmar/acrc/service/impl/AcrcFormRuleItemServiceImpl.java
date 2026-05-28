package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleItem;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import cn.wilmar.acrc.mapper.AcrcFormRuleItemMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleItemService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_item(智能对账客户对账规则)】的数据库操作Service实现
 * @createDate 2023-12-26 08:40:03
 */
@Slf4j
@Service
public class AcrcFormRuleItemServiceImpl extends ServiceImpl<AcrcFormRuleItemMapper, AcrcFormRuleItem>
        implements IAcrcFormRuleItemService {
    private final AcrcFormRuleItemMapper ruleItemMapper;
    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public AcrcFormRuleItemServiceImpl(AcrcFormRuleItemMapper ruleItemMapper,
                                       IAcrcMdmService acrcMdmService){
        this.ruleItemMapper = ruleItemMapper;
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRuleItem(List<String> balanceAccountRule, String businessId) {
        remove(new LambdaQueryWrapper<AcrcFormRuleItem>().eq(AcrcFormRuleItem::getBusinessId, businessId));
        List<AcrcFormRuleItem> ruleItemList = new ArrayList<>();
        if(CollUtil.isNotEmpty(balanceAccountRule)){
            balanceAccountRule.forEach(item -> {
                AcrcFormRuleItem ruleItem = new AcrcFormRuleItem();
                ruleItem.setBusinessId(businessId);
                ruleItem.setBalanceAccountRule(item);
            });
            saveOrUpdateBatch(ruleItemList);
        }
    }

    /***
     * @MethodName: queryRuleItemByBusId
     * @Description: 按业务单号获取对账规则信息
     * @Author: guofeng5
     * @Date: 2023/12/27 17:44
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormRuleItem>
     */
    @Slave
    @Override
    public List<AcrcFormRuleItem> queryRuleItemByBusId(String businessId) {
        List<AcrcFormRuleItem> list = new ArrayList<>();
        if (StringUtils.isEmpty(businessId)) {
            return list;
        }
        list = ruleItemMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleItem>().eq(
                        AcrcFormRuleItem::getBusinessId, businessId));
        return list;
    }
    @Override
    public String exportConvertRuleItem(AcrcRuleForm ruleForm, Map<String, String> ruleItemMap){
        StringBuilder builder = new StringBuilder();
        List<AcrcFormRuleItem> ruleItemList = ruleForm.getRuleItemList();
        ruleItemList.forEach(item->{
            String balanceAccountRule = item.getBalanceAccountRule();
            if(balanceAccountRule.contains(",")){
                String[] split = balanceAccountRule.split(AcrcRuleConstant.DELIMITER);
                for (String s : split) {
                    builder.append(s);
                    builder.append("-");
                    builder.append(ruleItemMap.get(s));
                    builder.append(AcrcRuleConstant.DELIMITER);
                }
            } else {
                builder.append(balanceAccountRule);
                builder.append("-");
                builder.append(ruleItemMap.get(balanceAccountRule));
            }
        });
        return builder.toString();
    }

    @Slave
    @Override
    public Map<String, String> querySynRuleItem(List<String> busIdList) {
        Map<String, String> ruleItemMap = new HashMap<>();
        //拆分查询条件,每个in最多1000个业务单号
        List<List<String>> lists = ListUtil.partition(busIdList, 1000);
        LambdaQueryWrapper<AcrcFormRuleItem> queryWrapper = new LambdaQueryWrapper<>();
        for(List<String> busIds: lists){
            queryWrapper.or().in(AcrcFormRuleItem::getBusinessId, busIds);
        }
        queryWrapper.select(AcrcFormRuleItem::getBalanceAccountRule);
        List<AcrcFormRuleItem> ruleItemList = ruleItemMapper.selectList(queryWrapper);

        ruleItemList.forEach(item->
            ruleItemMap.put(item.getBusinessId(),
                    StringUtils.trimToEmpty(item.getBalanceAccountRule()).replace(AcrcRuleConstant.DELIMITER,"/"))
        );
        return ruleItemMap;
    }

    @Override
    public AcrcFormRuleModifyLog compareRuleItem(String businessId, String applicant, List<AcrcFormRuleItem> ruleItemList, List<AcrcFormRuleItem> oldRuleItemList) {
        //原值，修改值，最大500
        String ruleItem = "";
        if(CollUtil.isNotEmpty(ruleItemList)){
            ruleItem = CollUtil.join(ruleItemList.stream().map(AcrcFormRuleItem::getBalanceAccountRule).toList(), AcrcRuleConstant.DELIMITER);
        }
        String oldRuleItem = "";
        if(CollUtil.isNotEmpty(oldRuleItemList)){
            oldRuleItem = CollUtil.join(ruleItemList.stream().map(AcrcFormRuleItem::getBalanceAccountRule).toList(), AcrcRuleConstant.DELIMITER);
        }
        if(!ruleItem.equals(oldRuleItem)){
            AcrcFormRuleModifyLog ruleItemLog = new AcrcFormRuleModifyLog();
            ruleItemLog.setBusinessId(businessId);
            Map<String, String> ruleItemMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_RULE);
            if(StringUtils.isNotEmpty(ruleItem)){
                ruleItemLog.setModifyValue(AcrcRuleUtil.getMultipleItemDesc(ruleItem, ruleItemMap));
            }
            if(StringUtils.isNotEmpty(oldRuleItem)){
                ruleItemLog.setOldValue(AcrcRuleUtil.getMultipleItemDesc(oldRuleItem, ruleItemMap));
            }
            ruleItemLog.setFieldDesc("对账规则");
            ruleItemLog.setFieldName("ruleItem");
            ruleItemLog.setCreateBy(applicant);
            ruleItemLog.setUpdateBy(applicant);
            return ruleItemLog;
        }
        return null;
    }
}