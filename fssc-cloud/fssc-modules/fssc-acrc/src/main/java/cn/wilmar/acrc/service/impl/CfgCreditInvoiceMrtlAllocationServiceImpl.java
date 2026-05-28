package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.CfgCreditInvoiceMrtlAllocation;
import cn.wilmar.acrc.service.ICfgCreditInvoiceMrtlAllocationService;
import cn.wilmar.acrc.mapper.CfgCreditInvoiceMrtlAllocationMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
* @author yangmingrui
* @description 针对表【cfg_credit_invoice_mrtl_allocation(红字发票确认特殊流程物料分摊配置表)】的数据库操作Service实现
* @createDate 2025-11-09 09:55:36
*/
@Service
public class CfgCreditInvoiceMrtlAllocationServiceImpl extends ServiceImpl<CfgCreditInvoiceMrtlAllocationMapper, CfgCreditInvoiceMrtlAllocation>
    implements ICfgCreditInvoiceMrtlAllocationService {

    @Slave
    @Override
    public List<CfgCreditInvoiceMrtlAllocation> getAll() {
        return super.list();
    }

    @Slave
    @Override
    public CfgCreditInvoiceMrtlAllocation getById(Long id) {
        //通过id获取配置信息
        return super.getById(id);
    }

    @Override
    public boolean saveOrUpdate(List<CfgCreditInvoiceMrtlAllocation> input) {
        return super.saveOrUpdateBatch(input);
    }

    private void checkData(List<CfgCreditInvoiceMrtlAllocation> input){
        List<String> msgList = new ArrayList<>();

        // 校验方案名称
        List<String> inputDuplicateNameList = input.stream()
                .collect(Collectors.groupingBy(CfgCreditInvoiceMrtlAllocation::getCfgName, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey).toList();
        if (CollUtil.isNotEmpty(inputDuplicateNameList)) {
            msgList.add(MessageFormat.format("待保存数据中，方案名称{0}重复", String.join(",", inputDuplicateNameList)));

        }

        //校验配置内容
        List<String> cfgKeyList = input.stream()
                .collect(Collectors.groupingBy(CfgCreditInvoiceMrtlAllocation::getCheckValue, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey).toList();
        if(CollUtil.isNotEmpty(cfgKeyList)){
            msgList.add(MessageFormat.format("待保存数据中，配置逻辑{0}重复", String.join(AcrcRuleConstant.DELIMITER_CN, cfgKeyList)));
        }
        if (CollUtil.isNotEmpty(msgList)) {
            throw new ServiceException(String.join(AcrcRuleConstant.SEMICOLON_CN, msgList));
        }

        Map<String, List<String>> inputCfgNameItemsMap = input.stream()
                .collect(Collectors.groupingBy(CfgCreditInvoiceMrtlAllocation::getCheckValue,
                        Collectors.mapping(CfgCreditInvoiceMrtlAllocation::getCfgName, Collectors.toList())));

        //和数据库已有数据校验
        Set<String> cfgNameSet = new HashSet<>();
        List<Long> cfgIdList = new ArrayList<>();
        input.forEach(dto -> {
            cfgNameSet.add(dto.getCfgName());
            if (dto.getId() != null) {
                cfgIdList.add(dto.getId());
            }
        });

        List<CfgCreditInvoiceMrtlAllocation> configData = getAll();
        // 根据id排除入参数据
        configData.removeIf(dto -> cfgIdList.contains(dto.getId()));
        if (CollUtil.isNotEmpty(configData)) {
            // 校验方案名是否重复
            List<String> cfgDuplicateNameList = configData.stream()
                    .map(CfgCreditInvoiceMrtlAllocation::getCfgName)
                    .filter(cfgNameSet::contains)
                    .toList();
            if (CollUtil.isNotEmpty(cfgDuplicateNameList)) {
                msgList.add(MessageFormat.format("名称重复校验：【{0}】名称已经存在，不能创建", String.join(AcrcRuleConstant.DELIMITER_CN, cfgDuplicateNameList)));
            }
            // 校验配置逻辑是否重复
            Map<String, String> cfgNameItemsMap = configData.stream()
                    .collect(Collectors.toMap(CfgCreditInvoiceMrtlAllocation::getCheckValue, CfgCreditInvoiceMrtlAllocation::getCfgName, (key1, key2) -> key1));
            cfgNameItemsMap.forEach((key, value) -> {
                if (inputCfgNameItemsMap.containsKey(key)) {
                    msgList.add(MessageFormat.format("逻辑重复校验：待保存方案【{0}】与已配置逻辑（{1}）重复，不能创建", String.join(AcrcRuleConstant.DELIMITER_CN, inputCfgNameItemsMap.get(key)), value));
                }
            });
        }

    }

}




