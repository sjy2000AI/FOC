package cn.wilmar.voucher.controller;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.BussDataFieldSet;
import cn.wilmar.voucher.domain.VoucherCfgRefContent;
import cn.wilmar.voucher.domain.VoucherCfgRefHeader;
import cn.wilmar.voucher.dto.*;
import cn.wilmar.voucher.enums.RuleTypeEnum;
import cn.wilmar.voucher.service.IBussDataFieldSetService;
import cn.wilmar.voucher.service.IVoucherCfgRefContentService;
import cn.wilmar.voucher.service.IVoucherCfgRefHeaderService;
import cn.wilmar.voucher.utils.ByteBuddyDynamicClassGenerator;
import cn.wilmar.voucher.utils.DynamicClassCacheManager;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * 凭证映射配置内容
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherCfgRefContent")
public class VoucherCfgRefContentController extends BaseController {
    /**
     * 凭证映射配置内容Service
     */
    private final IVoucherCfgRefContentService voucherCfgRefContentService;
    private final IVoucherCfgRefHeaderService voucherCfgRefHeaderService;
    private final IBussDataFieldSetService bussDataFieldSetService;
    private static final String DYNAMIC_CLASS_NAME_PREFIX = "cn.wilmar.voucher.dto.VoucherCfgRefContentExportDto";
    private static final String PRIORITY = "priority";
    private static final String PRIORITY_NAME = "优先级";
    private static final String CONDITION = "condition";
    private static final String CONDITION_NAME = "条件";
    private static final String SOURCE$ = "source$";
    private static final String SOURCE$_NAME = "源数据->";
    private static final String TARGET$ = "target$";
    private static final String TARGET$_NAME = "目标数据->";

    @Autowired
    public VoucherCfgRefContentController(IVoucherCfgRefContentService voucherCfgRefContentService, IVoucherCfgRefHeaderService voucherCfgRefHeaderService, IBussDataFieldSetService bussDataFieldSetService) {
        this.voucherCfgRefContentService = voucherCfgRefContentService;
        this.voucherCfgRefHeaderService = voucherCfgRefHeaderService;
        this.bussDataFieldSetService = bussDataFieldSetService;
    }

    /**
     * 保存凭证映射配置内容字段
     */
    @Log(title = "保存凭证映射配置内容字段", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody VoucherCfgRefContent voucherCfgRefContent) {
        return R.ok(voucherCfgRefContentService.add(voucherCfgRefContent));
    }

    /**
     * 删除凭证映射配置内容字段
     */
    @Log(title = "删除凭证映射配置内容字段", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Boolean> list(@PathVariable List<Long> ids) {
        return R.ok(voucherCfgRefContentService.removeBatchByIds(ids));
    }

    /**
     * 查询凭证映射配置内容字段
     */
    @GetMapping("/list")
    public TableDataInfo list(VoucherCfgRefContent voucherCfgRefContent) {
        startPage();
        List<VoucherCfgRefContent> list = voucherCfgRefContentService.selectList(voucherCfgRefContent);
        return getDataTable(list);
    }

    /**
     * 导出
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, VoucherCfgRefContent voucherCfgRefContent) {
        if (Objects.isNull(voucherCfgRefContent.getRefId())) {
            throw new ServiceException("映射配置表ID不能为空");
        }
        long count = voucherCfgRefContentService.countList(voucherCfgRefContent);
        if (count > CommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", CommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        if (count == 0) {
            throw new ServiceException("导出数据为空！");
        }
        try {
            List<VoucherCfgRefContent> list = voucherCfgRefContentService.selectList(voucherCfgRefContent);
            List<VoucherCfgRefFieldInfo> sourceList = list.getFirst().getVoucherCfgRefContentInfo().getSource();
            List<VoucherCfgRefFieldInfo> targetList = list.getFirst().getVoucherCfgRefContentInfo().getTarget();
            // 获取动态类字段
            List<DynamicClassField> fields = this.getDynamicFields(sourceList, targetList);
            // 生成动态类
            Class<?> exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                    DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(fields),
                    fields, false);
            // 转换映射数据为动态类数据
            List exportData = this.convertToDynamicClassData(list, exportClass);
            ExcelUtil<?> util = new ExcelUtil<>(exportClass);
            util.exportExcel(response, exportData, "映射配置数据");
        } catch (Exception e) {
            throw new ServiceException("导出失败: " + e.getMessage());
        }
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(@RequestParam("refId") Long refId, HttpServletResponse response) {
        List<VoucherCfgRefHeader> headerList = voucherCfgRefHeaderService.lambdaQuery().eq(VoucherCfgRefHeader::getRefId, refId).list();
        headerList.forEach(item -> item.setVoucherCfgRefHeaderInfo(JSONUtil.toBean(item.getRefHeader(), VoucherCfgRefHeaderInfo.class)));
        List<VoucherCfgRefFieldInfo> sourceList = headerList.getFirst().getVoucherCfgRefHeaderInfo().getSource();
        List<VoucherCfgRefFieldInfo> targetList = headerList.getFirst().getVoucherCfgRefHeaderInfo().getTarget();
        // 获取动态类字段
        List<DynamicClassField> fields = this.getDynamicFields(sourceList, targetList);
        if (Objects.equals(0, headerList.getFirst().getVoucherCfgRefHeaderInfo().getIsPriority())) {
            fields.removeFirst();
            fields.removeFirst();
        } else {
            fields.remove(1);
        }


        // 生成动态类
        Class<?> exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(fields),
                fields, false);
        ExcelUtil<?> util = new ExcelUtil<>(exportClass);
        util.importTemplateExcel(response, "凭证映射配置数据模板");
    }

    /**
     * 导入
     */
    @Log(title = "导入", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public R<List<String>> importData(@RequestParam("refId") Long refId, MultipartFile file) throws Exception {
        List<VoucherCfgRefHeader> headerList = voucherCfgRefHeaderService.lambdaQuery().eq(VoucherCfgRefHeader::getRefId, refId).list();
        headerList.forEach(item -> item.setVoucherCfgRefHeaderInfo(JSONUtil.toBean(item.getRefHeader(), VoucherCfgRefHeaderInfo.class)));
        List<VoucherCfgRefFieldInfo> sourceList = headerList.getFirst().getVoucherCfgRefHeaderInfo().getSource();
        List<VoucherCfgRefFieldInfo> targetList = headerList.getFirst().getVoucherCfgRefHeaderInfo().getTarget();
        // 获取动态类字段
        List<DynamicClassField> fields = this.getDynamicFields(sourceList, targetList);
        fields.remove(1);
        // 生成动态类
        Class<?> exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(fields),
                fields, false);
        ExcelUtil<?> util = new ExcelUtil<>(exportClass);
        List dataList = util.importExcel(file.getInputStream());
        List<VoucherCfgRefContent> list = this.convertToVoucherCfgRefContent(refId, dataList, headerList.getFirst());
        voucherCfgRefContentService.saveBatch(list);
        return R.ok();
    }

    /**
     * 获取动态类字段
     *
     * @param sourceList 源数据
     * @param targetList 目标数据
     * @return 字段列表
     */
    private List<DynamicClassField> getDynamicFields(List<VoucherCfgRefFieldInfo> sourceList, List<VoucherCfgRefFieldInfo> targetList) {
        List<DynamicClassField> fields = new ArrayList<>();
        fields.add(new DynamicClassField() {
            @Override
            public String getDynamicField() {
                return PRIORITY;
            }

            @Override
            public String getDynamicFieldName() {
                return PRIORITY_NAME;
            }

            @Override
            public String getCacheKey() {
                return PRIORITY;
            }

            @Override
            public String getPrompt() {
                return "1,2,3...";
            }
        });
        fields.add(new DynamicClassField() {
            @Override
            public String getDynamicField() {
                return CONDITION;
            }

            @Override
            public String getDynamicFieldName() {
                return CONDITION_NAME;
            }

            @Override
            public String getCacheKey() {
                return CONDITION;
            }
        });
        // 源数据
        if (!CollectionUtils.isEmpty(sourceList)) {
            sourceList.forEach(source -> fields.add(new DynamicClassField() {
                @Override
                public String getDynamicField() {
                    return SOURCE$ + source.getFieldId();
                }

                @Override
                public String getDynamicFieldName() {
                    return SOURCE$_NAME + source.getFieldName();
                }

                @Override
                public Object getFieldValue() {
                    return source.getFieldValue();
                }

                @Override
                public String getCacheKey() {
                    return source.getFieldId();
                }

                @Override
                public String getPrompt() {
                    return "样例：WX_无锡[WX代表编码，无锡代表名称，用下划线连接]";
                }
            }));
        }
        // 目标数据
        if (!CollectionUtils.isEmpty(targetList)) {
            targetList.forEach(target -> fields.add(new DynamicClassField() {
                @Override
                public String getDynamicField() {
                    return TARGET$ + target.getFieldId();
                }

                @Override
                public String getDynamicFieldName() {
                    return TARGET$_NAME + target.getFieldName();
                }

                @Override
                public Object getFieldValue() {
                    return target.getFieldValue();
                }

                @Override
                public String getCacheKey() {
                    return target.getFieldId();
                }

                @Override
                public String getPrompt() {
                    return "样例1：0_head_billNo，[0代表单据取值，head代表业务字段位置，billNo代表业务字段ID]\n" +
                            "样例2：1_xxx，[1代表固定值，xxx代表固定值字符串]";
                }
            }));
        }
        return fields;
    }

    /**
     * 业务数据转换为动态类数据
     *
     * @param dataList     业务数据
     * @param dynamicClass 动态类
     * @return 动态类数据
     */
    private List<Object> convertToDynamicClassData(List<VoucherCfgRefContent> dataList, Class<?> dynamicClass) {
        List<Object> result = new ArrayList<>();
        for (VoucherCfgRefContent data : dataList) {
            try {
                // 使用MapStruct进行基础映射
                Object instance = dynamicClass.newInstance();
                // 基础字段映射
                Field priorityField = ReflectionUtils.findField(dynamicClass, PRIORITY);
                if (Objects.nonNull(priorityField)) {
                    priorityField.setAccessible(true);
                    ReflectionUtils.setField(priorityField, instance, data.getVoucherCfgRefContentInfo().getPriority());
                }
                Field conditionField = ReflectionUtils.findField(dynamicClass, CONDITION);
                if (Objects.nonNull(conditionField)) {
                    conditionField.setAccessible(true);
                    StringJoiner stringJoiner = new StringJoiner(CommonConstants.SEMICOLON);
                    List<Condition> conditionList = data.getVoucherCfgRefContentInfo().getConditionList();
                    if (!CollectionUtils.isEmpty(conditionList)) {
                        conditionList.forEach(condition -> {
                            List<Condition.ConditionItem> conditions = condition.getConditions();
                            StringJoiner c = new StringJoiner(" ");
                            conditions.forEach(conditionItem -> {
                                c.add(conditionItem.getName());
                            });
                            stringJoiner.add("如果:" + c);
                        });
                        ReflectionUtils.setField(conditionField, instance, stringJoiner.toString());
                    }
                }
                data.getVoucherCfgRefContentInfo().getSource().forEach(source -> {
                    Field field = ReflectionUtils.findField(dynamicClass, SOURCE$ + source.getFieldId());
                    if (Objects.nonNull(field)) {
                        field.setAccessible(true);
                        ReflectionUtils.setField(field, instance, source.getValueName());
                    }
                });
                data.getVoucherCfgRefContentInfo().getTarget().forEach(target -> {
                    Field field = ReflectionUtils.findField(dynamicClass, TARGET$ + target.getFieldId());
                    if (Objects.nonNull(field)) {
                        field.setAccessible(true);
                        ReflectionUtils.setField(field, instance, target.getValueName());
                    }
                });
                result.add(instance);
            } catch (Exception e) {
                throw new ServiceException("数据转换失败" + e.getMessage());
            }
        }
        return result;
    }

    private List<VoucherCfgRefContent> convertToVoucherCfgRefContent(Long refId, List<Object> dataList, VoucherCfgRefHeader header) {
        List<VoucherCfgRefContent> result = new ArrayList<>();
        dataList.forEach(data -> {
            VoucherCfgRefContent voucherCfgRefContent = new VoucherCfgRefContent();
            VoucherCfgRefContentInfo voucherCfgRefContentInfo = new VoucherCfgRefContentInfo();
            voucherCfgRefContent.setVoucherCfgRefContentInfo(voucherCfgRefContentInfo);
            voucherCfgRefContent.setRefId(refId);

            Class<?> clazz = data.getClass();
            Field priorityField = ReflectionUtils.findField(clazz, PRIORITY);
            if (Objects.nonNull(priorityField)) {
                ReflectionUtils.makeAccessible(priorityField);
                Object priority = ReflectionUtils.getField(priorityField, data);
                if (Objects.nonNull(priority) && StringUtils.isNotEmpty(priority + "")) {
                    voucherCfgRefContentInfo.setPriority(Integer.parseInt(priority + ""));
                }
            }
            List<VoucherCfgRefFieldInfo> headSourceList = header.getVoucherCfgRefHeaderInfo().getSource();
            List<VoucherCfgRefFieldInfo> sourceList = new ArrayList<>();
            headSourceList.forEach(origin -> {
                VoucherCfgRefFieldInfo source = new VoucherCfgRefFieldInfo();
                BeanUtils.copyProperties(origin, source);
                String fieldId = SOURCE$ + source.getFieldId();
                Field field = ReflectionUtils.findField(clazz, fieldId);
                if (Objects.nonNull(field)) {
                    ReflectionUtils.makeAccessible(field);
                    Object value = ReflectionUtils.getField(field, data);
                    if (Objects.nonNull(value)) {
                        String[] values = value.toString().split(CommonConstants.UNDERLINE);
                        if (values.length <= 1) {
                            return;
                        }
                        source.setFieldValue(values[0]);
                        source.setValueName(values[1]);
                    }
                }
                sourceList.add(source);
            });
            voucherCfgRefContentInfo.setSource(sourceList);
            List<VoucherCfgRefFieldInfo> headTargetList = header.getVoucherCfgRefHeaderInfo().getTarget();
            List<VoucherCfgRefFieldInfo> targetList = new ArrayList<>();
            headTargetList.forEach(origin -> {
                VoucherCfgRefFieldInfo target = new VoucherCfgRefFieldInfo();
                BeanUtils.copyProperties(origin, target);
                String fieldId = TARGET$ + target.getFieldId();
                Field field = ReflectionUtils.findField(clazz, fieldId);
                if (Objects.nonNull(field)) {
                    ReflectionUtils.makeAccessible(field);
                    Object value = ReflectionUtils.getField(field, data);
                    if (Objects.nonNull(value)) {
                        String[] values = value.toString().split(CommonConstants.UNDERLINE);
                        if (values.length <= 1) {
                            return;
                        }
                        Integer ruleType;
                        try {
                            ruleType = Integer.parseInt(values[0]);
                        } catch (Exception e) {
                            logger.error("数据转换失败", e);
                            return;
                        }
                        target.setRuleType(ruleType);
                        //target.setFieldId(target.getFieldId() + CommonConstants.DOLLAR + target.getFieldPosition());
                        RuleInfo ruleInfo = new RuleInfo();
                        if (ruleType.equals(RuleTypeEnum.FORM.getCode())) {
                            String position = values[1];
                            String bussFieldId = values[2];
                            BussDataFieldSet bussDataFieldSet = bussDataFieldSetService.selectByFieldId(bussFieldId, position);
                            target.setValueName(bussDataFieldSet.getFieldName());
                            ruleInfo.setContent(position + CommonConstants.DOLLAR + bussFieldId);
                            ruleInfo.setName(bussDataFieldSet.getFieldName());
                        }
                        if (ruleType.equals(RuleTypeEnum.FIXED.getCode())) {
                            String fixedValue = values[1];
                            target.setValueName(fixedValue);
                            ruleInfo.setContent(fixedValue);
                            ruleInfo.setName(fixedValue);
                        }
                        target.setRule(JSONUtil.toJsonStr(ruleInfo));
                        target.setFieldValue(JSONUtil.toJsonStr(target));
                    }
                }
                targetList.add(target);
            });
            voucherCfgRefContentInfo.setTarget(targetList);
            voucherCfgRefContent.setRefContent(JSONUtil.toJsonStr(voucherCfgRefContentInfo));
            result.add(voucherCfgRefContent);
        });
        return result;
    }
}
