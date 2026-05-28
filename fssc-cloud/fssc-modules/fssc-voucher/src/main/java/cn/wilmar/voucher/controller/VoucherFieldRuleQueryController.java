package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.VoucherFieldRule;
import cn.wilmar.voucher.domain.VoucherTemplate;
import cn.wilmar.voucher.dto.VoucherFieldRuleQueryResult;
import cn.wilmar.voucher.service.IVoucherFieldRuleService;
import cn.wilmar.voucher.service.IVoucherTemplateService;
import cn.wilmar.voucher.utils.AnnotatedDataConverter;
import cn.wilmar.voucher.utils.ByteBuddyDynamicClassGenerator;
import cn.wilmar.voucher.utils.DynamicClassCacheManager;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 凭证字段规则查询
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherFieldRuleQuery")
public class VoucherFieldRuleQueryController extends BaseController {
    /**
     * 凭证字段规则Service
     */
    private final IVoucherFieldRuleService voucherFieldRuleService;
    private final static String DYNAMIC_CLASS_NAME_PREFIX = "cn.wilmar.voucher.dto.VoucherFieldRuleQueryDto";
    private final IVoucherTemplateService voucherTemplateService;

    @Autowired
    public VoucherFieldRuleQueryController(IVoucherFieldRuleService voucherFieldRuleService, IVoucherTemplateService voucherTemplateService) {
        this.voucherFieldRuleService = voucherFieldRuleService;
        this.voucherTemplateService = voucherTemplateService;
    }

    /**
     * 查询凭证字段规则
     */
    @GetMapping("/query")
    public R<List<VoucherFieldRuleQueryResult>> getByTemplateId(@RequestParam("templateId") Long templateId,
                                                                @RequestParam(value = "entryAreaType", required = false) String entryAreaType,
                                                                @RequestParam(value = "entryAreaName", required = false) String entryAreaName,
                                                                @RequestParam(value = "entryAreaDesc", required = false) String entryAreaDesc) {
        VoucherTemplate voucherTemplate = voucherTemplateService.selectById(templateId);
        List<VoucherFieldRule> headVoucherFieldRuleList = voucherFieldRuleService.getByQuery(templateId, 1, null, null, null);
        List<VoucherFieldRule> detailVoucherFieldRuleList = voucherFieldRuleService.getByQuery(templateId, 2, entryAreaType, entryAreaName, entryAreaDesc);
        List<VoucherFieldRuleQueryResult> voucherFieldRuleQueryResultList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(detailVoucherFieldRuleList)) {
            Map<Triple<String, String, Integer>, List<VoucherFieldRule>> groupByTypePos = detailVoucherFieldRuleList
                    .stream()
                    .collect(Collectors.groupingBy(voucherFieldRule -> new ImmutableTriple<>(voucherFieldRule.getEntryAreaType(), voucherFieldRule.getEntryAreaName(), voucherFieldRule.getPos())));
            groupByTypePos.forEach((entry, list) -> {
                VoucherFieldRuleQueryResult voucherFieldRuleQueryResult = new VoucherFieldRuleQueryResult();
                voucherFieldRuleQueryResult.setHeadVoucherFieldRuleList(headVoucherFieldRuleList);
                voucherFieldRuleQueryResult.setDetailVoucherFieldRuleList(list);
                voucherFieldRuleQueryResult.setTemplateName(voucherTemplate.getTemplateName());
                voucherFieldRuleQueryResult.setPos(entry.getRight());
                voucherFieldRuleQueryResult.setEntryAreaName(entry.getMiddle());
                voucherFieldRuleQueryResult.setEntryAreaType(entry.getLeft());
                if (!CollectionUtils.isEmpty(list)) {
                    voucherFieldRuleQueryResult.setEntryAreaDesc(list.getFirst().getEntryAreaDesc());
                }
                voucherFieldRuleQueryResultList.add(voucherFieldRuleQueryResult);
            });
        } else {
            VoucherFieldRuleQueryResult voucherFieldRuleQueryResult = new VoucherFieldRuleQueryResult();
            voucherFieldRuleQueryResult.setHeadVoucherFieldRuleList(headVoucherFieldRuleList);
            voucherFieldRuleQueryResult.setTemplateName(headVoucherFieldRuleList.getFirst().getTemplateName());
            voucherFieldRuleQueryResultList.add(voucherFieldRuleQueryResult);
        }
        return R.ok(voucherFieldRuleQueryResultList);
    }

    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestParam("templateId") Long templateId,
                       @RequestParam(value = "entryAreaType", required = false) String entryAreaType,
                       @RequestParam(value = "entryAreaName", required = false) String entryAreaName,
                       @RequestParam(value = "entryAreaDesc", required = false) String entryAreaDesc) {
        try {
            List result = new ArrayList<>();
            List<VoucherFieldRule> originHeadVoucherFieldRuleList = voucherFieldRuleService.getByQuery(templateId, 1, null, null, null);
            List<VoucherFieldRule> detailVoucherFieldRuleList = voucherFieldRuleService.getByQuery(templateId, 2, entryAreaType, entryAreaName, entryAreaDesc);

            Class<?> exportClass = null;
            if (!CollectionUtils.isEmpty(detailVoucherFieldRuleList)) {
                Map<Triple<String, String, Integer>, List<VoucherFieldRule>> groupByTypePos = detailVoucherFieldRuleList.stream().collect(Collectors.groupingBy(voucherFieldRule -> new ImmutableTriple<>(voucherFieldRule.getEntryAreaType(), voucherFieldRule.getEntryAreaName(), voucherFieldRule.getPos())));

                VoucherFieldRule entryAreaTypeField = new VoucherFieldRule();
                entryAreaTypeField.setFieldId("entryAreaType");
                entryAreaTypeField.setFieldName("分录区类型");
                entryAreaTypeField.setSort(3);
                originHeadVoucherFieldRuleList.add(entryAreaTypeField);
                VoucherFieldRule entryAreaNameField = new VoucherFieldRule();
                entryAreaNameField.setFieldId("entryAreaName");
                entryAreaNameField.setFieldName("分录区名称");
                entryAreaNameField.setSort(2);
                originHeadVoucherFieldRuleList.add(entryAreaNameField);
                VoucherFieldRule templateNameField = new VoucherFieldRule();
                templateNameField.setFieldId("templateName");
                templateNameField.setFieldName("模板名称");
                templateNameField.setSort(1);
                originHeadVoucherFieldRuleList.add(templateNameField);

                List<VoucherFieldRule> fieldRuleList = new ArrayList<>(originHeadVoucherFieldRuleList);
                Set<String> cacheKeySet = new HashSet<>();
                groupByTypePos.forEach((entry, list) -> {
                    list.forEach(voucherFieldRule -> {
                        String fieldId = voucherFieldRule.getFieldId().split("\\$")[0];
                        if (!cacheKeySet.contains(fieldId)) {
                            voucherFieldRule.setFieldId(fieldId);
                            fieldRuleList.add(voucherFieldRule);
                            cacheKeySet.add(fieldId);
                        }
                    });
                });
                for (Map.Entry<Triple<String, String, Integer>, List<VoucherFieldRule>> entry : groupByTypePos.entrySet()) {
                    List<VoucherFieldRule> headVoucherFieldRuleList = new ArrayList<>(originHeadVoucherFieldRuleList);
                    entryAreaTypeField.setRule((entry.getKey().getLeft().equals("1") ? "借方" : "贷方"));
                    entryAreaTypeField.setSort(3);
                    headVoucherFieldRuleList.add(entryAreaTypeField);
                    entryAreaNameField.setRule(entry.getKey().getMiddle());
                    entryAreaNameField.setSort(2);
                    headVoucherFieldRuleList.add(entryAreaNameField);
                    templateNameField.setRule(entry.getValue().getFirst().getTemplateName());
                    templateNameField.setSort(1);
                    headVoucherFieldRuleList.add(templateNameField);

                    entry.getValue().forEach(voucherFieldRule -> {
                        String fieldId = voucherFieldRule.getFieldId().split("\\$")[0];
                        voucherFieldRule.setFieldId(fieldId);
                        headVoucherFieldRuleList.add(voucherFieldRule);
                    });

                    if (Objects.isNull(exportClass)) {
                        exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                                DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(fieldRuleList),
                                fieldRuleList, false);
                    }
                    result.add(AnnotatedDataConverter.convertToObject(headVoucherFieldRuleList, exportClass));
                }
            } else {
                exportClass = ByteBuddyDynamicClassGenerator.generateClass(
                        DYNAMIC_CLASS_NAME_PREFIX + DynamicClassCacheManager.generateCacheKey(originHeadVoucherFieldRuleList),
                        originHeadVoucherFieldRuleList, false);
                result.add(AnnotatedDataConverter.convertToObject(originHeadVoucherFieldRuleList, exportClass));
            }
            ExcelUtil<?> util = new ExcelUtil<>(exportClass);
            util.exportExcel(response, result, "凭证字段规则查询数据");

        } catch (Exception e) {
            throw new ServiceException("导出失败: " + e.getMessage());
        }
    }
}
