package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareItem;
import cn.wilmar.acrc.domain.dto.CfgBillDiscountMrtlShareDto;
import cn.wilmar.acrc.domain.dto.CfgBillDiscountMrtlShareLogicDto;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.mapper.CfgBillDiscountMrtlShareHeadMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【cfg_bill_discount_mrtl_share_head(票折物料分摊配置表头)】的数据库操作Service实现
 * @createDate 2024-12-05 14:53:55
 */
@Service
public class CfgBillDiscountMrtlShareHeadServiceImpl extends ServiceImpl<CfgBillDiscountMrtlShareHeadMapper, CfgBillDiscountMrtlShareHead>
        implements ICfgBillDiscountMrtlShareHeadService {
    private final ICfgBillDiscountMrtlShareItemService itemService;
    private final IAcrcFormRuleBasisService ruleBasisService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IAcrcMdmService mdmService;

    @Autowired
    public CfgBillDiscountMrtlShareHeadServiceImpl(ICfgBillDiscountMrtlShareItemService itemService,
                                                   IAcrcFormRuleBasisService ruleBasisService,
                                                   IDiffFormBatchHeadService diffFormBatchHeadService,
                                                   IAcrcMdmService mdmService) {
        this.itemService = itemService;
        this.ruleBasisService = ruleBasisService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.mdmService = mdmService;
    }

    @Override
    public List<CfgBillDiscountMrtlShareDto> getConfigData() {
        // 查询配置数据
        List<CfgBillDiscountMrtlShareDto> output = this.baseMapper.getConfigData();
        // 补充行项目数据
        Map<Long, List<CfgBillDiscountMrtlShareItem>> itemMap = itemService.list()
                .stream()
                .collect(Collectors.groupingBy(CfgBillDiscountMrtlShareItem::getHeadId));
        // 字典码
        Map<String, List<DicDataDto>> dicData = DictUtil.getDicData(
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_TYPE,
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_DIMENSION,
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_LIMIT_TYPE,
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_LIMIT_VALUE_TYPE);
        Map<String, String> shareTypeMap = dicData.get(StringUtils.toCamelCase(DictConstant.BILL_DISCOUNT_MRTL_SHARE_TYPE))
                .stream().collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel, (k1, k2) -> k1));
        Map<String, String> shareDimensionMap = dicData.get(StringUtils.toCamelCase(DictConstant.BILL_DISCOUNT_MRTL_SHARE_DIMENSION))
                .stream().collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel, (k1, k2) -> k1));
        Map<String, String> limitTypeMap = dicData.get(StringUtils.toCamelCase(DictConstant.BILL_DISCOUNT_MRTL_SHARE_LIMIT_TYPE))
                .stream().collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel, (k1, k2) -> k1));
        Map<String, String> limitValueTypeMap = dicData.get(StringUtils.toCamelCase(DictConstant.BILL_DISCOUNT_MRTL_SHARE_LIMIT_VALUE_TYPE))
                .stream().collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel, (k1, k2) -> k1));
        output.forEach(dto -> {
            // 分摊限制类型描述
            dto.setLimitTypeTxt(limitTypeMap.get(dto.getLimitType()));
            //分摊限制值类型描述
            dto.setLimitValueTypeTxt(limitValueTypeMap.get(dto.getLimitValueType()));
            List<CfgBillDiscountMrtlShareItem> cfgItems = itemMap.get(dto.getId());
            if (CollUtil.isNotEmpty(cfgItems)) {
                List<CfgBillDiscountMrtlShareLogicDto> logicItems = new ArrayList<>();
                // 已配置逻辑分组
                cfgItems.stream()
                        .collect(Collectors.groupingBy(CfgBillDiscountMrtlShareItem::getCfgLogic, LinkedHashMap::new, Collectors.toList()))
                        .forEach((cfgLogic, values) -> {
                            CfgBillDiscountMrtlShareLogicDto logicDto = new CfgBillDiscountMrtlShareLogicDto();
                            CfgBillDiscountMrtlShareItem valuesFirst = values.getFirst();
                            BeanUtils.copyProperties(valuesFirst, logicDto);
                            // 赋值配置类型描述
                            logicDto.setCfgTypeTxt(shareTypeMap.get(valuesFirst.getCfgType()));
                            List<DicDataDto> cfgDimensionList = new ArrayList<>();
                            values.forEach(cfgItem -> {
                                String cfgDimension = cfgItem.getCfgDimension();
                                DicDataDto dimensionDto = new DicDataDto();
                                dimensionDto.setValue(cfgDimension);
                                dimensionDto.setLabel(shareDimensionMap.get(cfgDimension));
                                cfgDimensionList.add(dimensionDto);
                            });
                            logicDto.setCfgDimensionList(cfgDimensionList);
                            logicItems.add(logicDto);
                        });
                dto.setLogicItems(logicItems);
            }
        });
        return output;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateConfig(List<CfgBillDiscountMrtlShareDto> input) {
        // 转换数据
        if (CollUtil.isNotEmpty(input)) {
            // 增加校验：方案名称不能重复，不同方案下的配置逻辑清单不能一样
            checkSaveConfigData(input);
            boolean rs;

            List<CfgBillDiscountMrtlShareHead> headList = new ArrayList<>();
            convertToHeadData(input, headList);
            ICfgBillDiscountMrtlShareHeadService currentProxy = (ICfgBillDiscountMrtlShareHeadService) AopContext.currentProxy();
            rs = currentProxy.saveOrUpdateBatch(headList);
            List<CfgBillDiscountMrtlShareItem> itemList = new ArrayList<>();
            headList.forEach(head -> {
                if (CollUtil.isNotEmpty(head.getItemList())) {
                    head.getItemList().forEach(item -> item.setHeadId(head.getId()));
                    itemList.addAll(head.getItemList());
                }
            });
            // 行项目先删除后新增
            List<Long> headIdList = headList.stream().map(CfgBillDiscountMrtlShareHead::getId).toList();
            itemService.remove(new LambdaQueryWrapper<CfgBillDiscountMrtlShareItem>()
                    .and(wrapper -> ListUtil.partition(headIdList, 500)
                            .forEach(subList -> wrapper.or().in(CfgBillDiscountMrtlShareItem::getHeadId, subList))));
            if (CollUtil.isNotEmpty(itemList)) {
                rs = itemService.saveOrUpdateBatch(itemList);
            }
            return rs;
        }
        return true;
    }

    /**
     * @Description 转换表头数据
     * @param input 前端入参
     * @param headList 表头数据
     * @Author xinpu
     * @Date 2024-12-05 18:19
     */
    private static void convertToHeadData(List<CfgBillDiscountMrtlShareDto> input, List<CfgBillDiscountMrtlShareHead> headList) {
        // 确保 headList 是线程安全的
        List<CfgBillDiscountMrtlShareHead> threadSafeHeadList = Collections.synchronizedList(headList);

        input.parallelStream().forEach(dto -> {
            //设置限制类型默认值
            if(StringUtils.isEmpty(dto.getLimitType())){
                dto.setLimitType(DiscountConstant.LIMIT_TYPE_LOWER_LIMIT);
            }
            CfgBillDiscountMrtlShareHead head = new CfgBillDiscountMrtlShareHead();
            BeanUtils.copyProperties(dto, head);

            List<CfgBillDiscountMrtlShareItem> itemList = new ArrayList<>();
            // 行项目数据
            List<CfgBillDiscountMrtlShareLogicDto> logicItems = dto.getLogicItems();
            if (CollUtil.isNotEmpty(logicItems)) {
                for (int i = 0; i < logicItems.size(); i++) {
                    CfgBillDiscountMrtlShareLogicDto logicItem = logicItems.get(i);
                    List<DicDataDto> cfgDimensionList = logicItem.getCfgDimensionList();
                    if (CollUtil.isNotEmpty(cfgDimensionList)) {
                        for (DicDataDto cfgDimensionDto : cfgDimensionList) {
                            CfgBillDiscountMrtlShareItem item = new CfgBillDiscountMrtlShareItem();
                            BeanUtils.copyProperties(logicItem, item);
                            item.setCfgLogic(String.valueOf(i + 1));
                            item.setCfgDimension(cfgDimensionDto.getValue());
                            item.setHeadId(head.getId());
                            itemList.add(item);
                        }
                    }
                }
            }
            head.setItemList(itemList);
            threadSafeHeadList.add(head);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConfig(List<Long> idList) {
        if (CollUtil.isNotEmpty(idList)) {
            // 校验是否被激活的客户结算金额使用
            checkDeleteConfigData(idList);
            boolean rs;
            ICfgBillDiscountMrtlShareHeadService currentProxy = (ICfgBillDiscountMrtlShareHeadService) AopContext.currentProxy();
            rs = currentProxy.removeBatchByIds(idList, 500);
            if (rs) {
                rs = itemService.remove(new LambdaQueryWrapper<CfgBillDiscountMrtlShareItem>()
                        .and(wrapper -> ListUtil.partition(idList, 500)
                                .forEach(subList -> wrapper.or().in(CfgBillDiscountMrtlShareItem::getHeadId, subList))));
            }

            return rs;
        }
        return true;
    }

    @Override
    public List<Long> checkConfigIsUsed(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return new ArrayList<>();
        }
        // 查询Id是否在非作废的票折表头中
        List<List<Long>> partition = ListUtil.partition(idList, 500);
        List<DiffFormBatchHead> diffHeadList = diffFormBatchHeadService.list(new LambdaQueryWrapper<DiffFormBatchHead>()
                .and (wrapper -> partition.forEach(subList -> wrapper.or().in(DiffFormBatchHead::getBillDiscountShare, subList))));
        if (CollUtil.isEmpty(diffHeadList)) {
            return new ArrayList<>();
        }
        // 查询业务单据是否作废
        List<String> busidList = new ArrayList<>(diffHeadList.stream().map(DiffFormBatchHead::getBusinessId).toList());
        List<FlowInstance> procList = mdmService.queryProcStatusMap(busidList);
        if (CollUtil.isNotEmpty(procList)) {
            List<String> cancledList = procList.stream().filter(item -> ProcessConstants.Status.CANCELED.getState().equals(item.getStatus()))
                    .map(FlowInstance::getBusinessId).toList();
            if (CollUtil.isNotEmpty(cancledList)) {
                // 从清单中移除作废单据
                busidList.removeAll(cancledList);
            }
        }
        if (CollUtil.isNotEmpty(busidList)) {
            // 查询业务单据是否在审批中
            return diffHeadList.stream().filter(item -> busidList.contains(item.getBusinessId()))
                    .map(DiffFormBatchHead::getBillDiscountShare)
                    .distinct().toList();
        }
        return new ArrayList<>();
    }

    /**
     * @Description 保存时数据校验：方案名称不能重复，不同配置名称下的配置逻辑清单不能一样
     * @param input 前端入参
     * @Author xinpu
     * @Date 2024-12-19 16:16
     */
    private void checkSaveConfigData(List<CfgBillDiscountMrtlShareDto> input) {
        List<String> msgList = new ArrayList<>();
        // 校验入参
        List<String> inputDuplicateNameList = input.stream()
                .collect(Collectors.groupingBy(CfgBillDiscountMrtlShareDto::getCfgName, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey).toList();
        if (CollUtil.isNotEmpty(inputDuplicateNameList)) {
            msgList.add(MessageFormat.format("待保存数据中，方案名称{0}重复", String.join(",", inputDuplicateNameList)));

        }
        Map<String, List<String>> inputCfgNameItemsMap = input.stream()
                .collect(Collectors.groupingBy(CfgBillDiscountMrtlShareDto::getCheckValue,
                        Collectors.mapping(CfgBillDiscountMrtlShareDto::getCfgName, Collectors.toList())));
        inputCfgNameItemsMap.forEach((key, value) -> {
            if (value.size() > 1) {
                msgList.add(MessageFormat.format("待保存数据中，配置名称：{0}的配置逻辑重复", String.join(AcrcRuleConstant.DELIMITER_CN, value)));
            }
        });

        // 校验已存在的数据
        Set<String> cfgNameSet = new HashSet<>();
        List<Long> cfgIdList = new ArrayList<>();
        input.forEach(dto -> {
            cfgNameSet.add(dto.getCfgName());
            if (dto.getId() != null) {
                cfgIdList.add(dto.getId());
            }
        });
        List<CfgBillDiscountMrtlShareDto> configData = getConfigData();
        // 根据id排除入参数据
        configData.removeIf(dto -> cfgIdList.contains(dto.getId()));
        if (CollUtil.isNotEmpty(configData)) {
            // 校验方案名是否重复
            List<String> cfgDuplicateNameList = configData.stream()
                    .map(CfgBillDiscountMrtlShareDto::getCfgName)
                    .filter(cfgNameSet::contains)
                    .toList();
            if (CollUtil.isNotEmpty(cfgDuplicateNameList)) {
                msgList.add(MessageFormat.format("名称重复校验：【{0}】名称已经存在，不能创建", String.join(AcrcRuleConstant.DELIMITER_CN, cfgDuplicateNameList)));
            }
            // 校验配置逻辑是否重复
            Map<String, String> cfgNameItemsMap = configData.stream()
                    .collect(Collectors.toMap(CfgBillDiscountMrtlShareDto::getCheckValue, CfgBillDiscountMrtlShareDto::getCfgName, (key1, key2) -> key1));
            cfgNameItemsMap.forEach((key, value) -> {
                if (inputCfgNameItemsMap.containsKey(key)) {
                    msgList.add(MessageFormat.format("逻辑重复校验：待保存方案【{0}】与已配置逻辑（{1}）重复，不能创建", String.join(AcrcRuleConstant.DELIMITER_CN, inputCfgNameItemsMap.get(key)), value));
                }
            });
        }

        if (CollUtil.isNotEmpty(msgList)) {
            throw new ServiceException(String.join(AcrcRuleConstant.SEMICOLON_CN, msgList));
        }
    }

    /**
     * @Description 删除数据前的校验：是否被激活的客户结算规则使用
     * @param idList 待删除的配置ID
     * @Author xinpu
     * @Date 2024-12-19 16:27
     */
    private void checkDeleteConfigData(List<Long> idList) {
        // 1、校验是否被激活的客户结算金额使用
        List<String> msgList = new ArrayList<>();
        // 查询方案名
        List<CfgBillDiscountMrtlShareHead> cfgHeadList = listByIds(idList);
        if (CollUtil.isNotEmpty(cfgHeadList)) {
            Map<Long, String> cfgIdNameMap = cfgHeadList.stream()
                    .collect(Collectors.toMap(CfgBillDiscountMrtlShareHead::getId, CfgBillDiscountMrtlShareHead::getCfgName, (key1, key2) -> key1));
            Map<Long, Long> ruleMap = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                            .select(AcrcFormRuleBasis::getSalesOrg, AcrcFormRuleBasis::getBu, AcrcFormRuleBasis::getCustomer, AcrcFormRuleBasis::getBillDiscountShare)
                            .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                            .and(wrapper -> ListUtil.partition(idList, 500)
                                    .forEach(subList -> wrapper.or().in(AcrcFormRuleBasis::getBillDiscountShare, subList))))
                    .stream().collect(Collectors.groupingBy(AcrcFormRuleBasis::getBillDiscountShare, Collectors.counting()));
            if (CollUtil.isNotEmpty(ruleMap)) {
                ruleMap.forEach((key, value) -> msgList.add(MessageFormat.format("【{0}】已被{1}个客户结算规则使用", cfgIdNameMap.get(key), value)));
            }
            // 校验是否被非作废单据使用
            List<Long> usedIdList = checkConfigIsUsed(idList);
            if (CollUtil.isNotEmpty(usedIdList)) {
                List<String> usedNameList = usedIdList.stream().map(cfgIdNameMap::get).toList();
                msgList.add(MessageFormat.format("【{0}】已被业务单据使用", String.join(AcrcRuleConstant.DELIMITER_CN, usedNameList)));
            }
        }

        // 有错误消息，抛出异常
        if (CollUtil.isNotEmpty(msgList)) {
            throw new ServiceException(CollUtil.join(msgList, AcrcRuleConstant.SEMICOLON_CN));
        }
    }
}