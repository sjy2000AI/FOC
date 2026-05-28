package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.CapacityUtilization;
import cn.wilmar.mdm.domain.ProfitBudgetEnterprise;
import cn.wilmar.mdm.domain.ProfitBudgetGroup;
import cn.wilmar.mdm.domain.dto.UploadResult;
import cn.wilmar.mdm.domain.dto.ValidationError;
import cn.wilmar.mdm.domain.enums.UploadEntryEnum;
import cn.wilmar.mdm.prft.CapacitySheetParser;
import cn.wilmar.mdm.prft.EnterpriseProfitSheetParser;
import cn.wilmar.mdm.prft.GroupFinanceSheetParser;
import cn.wilmar.mdm.prft.ProfitTargetUploadValidator;
import cn.wilmar.mdm.mapper.CapacityUtilizationMapper;
import cn.wilmar.mdm.mapper.ProfitBudgetEnterpriseMapper;
import cn.wilmar.mdm.mapper.ProfitBudgetGroupMapper;
import cn.wilmar.mdm.service.*;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 利润目标达成上传编排：入口校验 → 解析 → 公司权限 → 业务校验 → 目标列权限 → 计算字段 → 全量覆盖写入。
 */
@Service
public class ProfitTargetUploadServiceImpl implements IProfitTargetUploadService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final String ALLOWED_EXT = ".xlsx";

    private final IUploadEntryConfigService entryConfigService;
    private final IUploadCompanyPermissionService companyPermissionService;
    private final IUploadTargetSwitchService targetSwitchService;
    private final GroupFinanceSheetParser groupFinanceSheetParser;
    private final EnterpriseProfitSheetParser enterpriseProfitSheetParser;
    private final CapacitySheetParser capacitySheetParser;
    private final ProfitTargetUploadValidator validator;
    private final IProfitTargetCalculator calculator;
    private final ProfitBudgetGroupMapper groupMapper;
    private final ProfitBudgetEnterpriseMapper enterpriseMapper;
    private final CapacityUtilizationMapper capacityMapper;

    public ProfitTargetUploadServiceImpl(IUploadEntryConfigService entryConfigService,
                                          IUploadCompanyPermissionService companyPermissionService,
                                          IUploadTargetSwitchService targetSwitchService,
                                          GroupFinanceSheetParser groupFinanceSheetParser,
                                          EnterpriseProfitSheetParser enterpriseProfitSheetParser,
                                          CapacitySheetParser capacitySheetParser,
                                          ProfitTargetUploadValidator validator,
                                          IProfitTargetCalculator calculator,
                                          ProfitBudgetGroupMapper groupMapper,
                                          ProfitBudgetEnterpriseMapper enterpriseMapper,
                                          CapacityUtilizationMapper capacityMapper) {
        this.entryConfigService = entryConfigService;
        this.companyPermissionService = companyPermissionService;
        this.targetSwitchService = targetSwitchService;
        this.groupFinanceSheetParser = groupFinanceSheetParser;
        this.enterpriseProfitSheetParser = enterpriseProfitSheetParser;
        this.capacitySheetParser = capacitySheetParser;
        this.validator = validator;
        this.calculator = calculator;
        this.groupMapper = groupMapper;
        this.enterpriseMapper = enterpriseMapper;
        this.capacityMapper = capacityMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadResult upload(UploadEntryEnum entry, MultipartFile file, String yearPeriod) {
        if (entry == null) {
            return failResult("上传入口不能为空", null);
        }
        if (!entryConfigService.isEnabled(entry)) {
            return failResult("该上传入口未开放", null);
        }
        String period = yearPeriod != null ? yearPeriod.trim() : "";
        if (period.isEmpty()) {
            return failResult("年度期间不能为空", null);
        }

        if (file == null || file.isEmpty()) {
            return failResult("请选择上传文件", null);
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(ALLOWED_EXT)) {
            return failResult("仅支持 .xlsx 文件", null);
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return failResult("文件大小不能超过 5MB", null);
        }

        String username = SecurityUtils.getUsername();
        if (username != null) {
            username = username.trim();
        }
        if (username == null || username.isEmpty()) {
            username = "";
        }
        // 公司代码权限按 username（域账号）校验

        List<ValidationError> errors;
        try (InputStream is = file.getInputStream()) {
            switch (entry) {
                case GROUP_FINANCE: {
                    List<ProfitBudgetGroup> list = groupFinanceSheetParser.parse(is, period);
                    errors = validator.validateGroup(list);
                    if (!errors.isEmpty()) {
                        return failResult("校验未通过", errors);
                    }
                    fillAuditFieldsGroup(list, username);
                    calculator.fillCalculatedFields(list);
                    groupMapper.deleteByYearPeriod(period);
                    if (!list.isEmpty()) {
                        groupMapper.batchInsert(list);
                    }
                    return successResult(list.size(), "上传成功，已处理 " + list.size() + " 条，全量覆盖。");
                }
                case ENTERPRISE_BUDGET: {
                    List<ProfitBudgetEnterprise> list = enterpriseProfitSheetParser.parse(is, period);
                    List<String> companyCodes = list.stream()
                            .map(ProfitBudgetEnterprise::getCompanyCode)
                            .filter(Objects::nonNull).map(String::trim).distinct()
                            .collect(Collectors.toList());
                    List<String> unauthorized = companyPermissionService.findUnauthorizedCompanyCodes(username, companyCodes);
                    if (!unauthorized.isEmpty()) {
                        return failResult("您无权限上传公司代码：" + String.join("、", unauthorized) + "，请确认权限或联系管理员", null);
                    }
                    boolean targetAllowedEnterprise = targetSwitchService.canUploadTarget(username, entry);
                    if (!targetAllowedEnterprise) {
                        boolean hasTarget = list.stream().anyMatch(e -> e.getProfitTarget() != null);
                        if (hasTarget) {
                            return failResult("当前阶段未开放目标列数据上传权限，请清空「年度目标（万元）」列后尝试", null);
                        }
                    }
                    // 目标列规则：填写则覆盖，为空则不覆盖
                    // 第一步：从同期旧数据中回填（当前期间库中有目标值时优先使用）
                    List<ProfitBudgetEnterprise> oldListEnterprise = list.isEmpty()
                            ? Collections.emptyList()
                            : enterpriseMapper.selectByCompositeKeys(period, list);
                    Map<String, java.math.BigDecimal> samePeriodEnterpriseMap = oldListEnterprise.stream()
                            .filter(o -> o.getProfitTarget() != null)
                            .collect(Collectors.toMap(
                                    o -> o.getCompanyCode() + "|" + o.getLineCategory(),
                                    ProfitBudgetEnterprise::getProfitTarget,
                                    (a, b) -> a));
                    list.forEach(row -> {
                        if (row.getProfitTarget() == null) {
                            String key = row.getCompanyCode() + "|" + row.getLineCategory();
                            row.setProfitTarget(samePeriodEnterpriseMap.get(key));
                        }
                    });
                    // 第二步：上传目标为空 且 同期库中也无目标值 → 在本年度内追溯最新期间目标值自动填入
                    String yearPrefixEnterprise = period.length() >= 4 ? period.substring(0, 4) : period;
                    List<ProfitBudgetEnterprise> stillNullEnterprise = list.stream()
                            .filter(r -> r.getProfitTarget() == null)
                            .collect(Collectors.toList());
                    if (!stillNullEnterprise.isEmpty()) {
                        List<ProfitBudgetEnterprise> latestEnterpriseList =
                                enterpriseMapper.selectLatestTargetByCompanyAndLineCategory(stillNullEnterprise, yearPrefixEnterprise);
                        if (!latestEnterpriseList.isEmpty()) {
                            Map<String, java.math.BigDecimal> latestEnterpriseMap = latestEnterpriseList.stream()
                                    .collect(Collectors.toMap(
                                            o -> o.getCompanyCode() + "|" + o.getLineCategory(),
                                            ProfitBudgetEnterprise::getProfitTarget,
                                            (a, b) -> a));
                            stillNullEnterprise.forEach(row -> {
                                String key = row.getCompanyCode() + "|" + row.getLineCategory();
                                row.setProfitTarget(latestEnterpriseMap.get(key));
                            });
                        }
                    }
                    errors = validator.validateEnterprise(list);
                    if (!errors.isEmpty()) {
                        return failResult("校验未通过", errors);
                    }
                    fillAuditFieldsEnterprise(list, username);
                    calculator.fillCalculatedFieldsEnterprise(list);
                    // 按三维组合键删除：只覆盖本次上传的 (期间+公司+产线类别) 维度，其余行不受影响
                    if (!list.isEmpty()) {
                        enterpriseMapper.deleteByCompositeKeys(period, list);
                    }
                    if (!list.isEmpty()) {
                        enterpriseMapper.batchInsert(list);
                    }
                    return successResult(list.size(), "上传成功，已处理 " + list.size() + " 条，全量覆盖。");
                }
                case ENTERPRISE_CAPACITY: {
                    List<CapacityUtilization> list = capacitySheetParser.parse(is, period);
                    List<String> companyCodes = list.stream()
                            .map(CapacityUtilization::getCompanyCode)
                            .filter(Objects::nonNull).map(String::trim).distinct()
                            .collect(Collectors.toList());
                    List<String> unauthorized = companyPermissionService.findUnauthorizedCompanyCodes(username, companyCodes);
                    if (!unauthorized.isEmpty()) {
                        return failResult("您无权限上传公司代码：" + String.join("、", unauthorized) + "，请确认权限或联系管理员", null);
                    }
                    boolean targetAllowedCapacity = targetSwitchService.canUploadTarget(username, entry);
                    if (!targetAllowedCapacity) {
                        boolean hasTarget = list.stream().anyMatch(e -> e.getYearTarget() != null);
                        if (hasTarget) {
                            return failResult("当前阶段未开放目标列数据上传权限，请清空「年度目标」列后尝试", null);
                        }
                    }
                    // 目标列规则：填写则覆盖，为空则不覆盖
                    // 第一步：从同期旧数据中回填（当前期间库中有目标值时优先使用）
                    List<CapacityUtilization> oldListCapacity = list.isEmpty()
                            ? Collections.emptyList()
                            : capacityMapper.selectByCompositeKeys(period, list);
                    Map<String, java.math.BigDecimal> samePeriodCapacityMap = oldListCapacity.stream()
                            .filter(o -> o.getYearTarget() != null)
                            .collect(Collectors.toMap(
                                    o -> o.getCompanyCode() + "|" + o.getLineCategory(),
                                    CapacityUtilization::getYearTarget,
                                    (a, b) -> a));
                    list.forEach(row -> {
                        if (row.getYearTarget() == null) {
                            String key = row.getCompanyCode() + "|" + row.getLineCategory();
                            row.setYearTarget(samePeriodCapacityMap.get(key));
                        }
                    });
                    // 第二步：上传目标为空 且 同期库中也无目标值 → 在本年度内追溯最新期间目标值自动填入
                    String yearPrefixCapacity = period.length() >= 4 ? period.substring(0, 4) : period;
                    List<CapacityUtilization> stillNullCapacity = list.stream()
                            .filter(r -> r.getYearTarget() == null)
                            .collect(Collectors.toList());
                    if (!stillNullCapacity.isEmpty()) {
                        List<CapacityUtilization> latestCapacityList =
                                capacityMapper.selectLatestTargetByCompanyAndLineCategory(stillNullCapacity, yearPrefixCapacity);
                        if (!latestCapacityList.isEmpty()) {
                            Map<String, java.math.BigDecimal> latestCapacityMap = latestCapacityList.stream()
                                    .collect(Collectors.toMap(
                                            o -> o.getCompanyCode() + "|" + o.getLineCategory(),
                                            CapacityUtilization::getYearTarget,
                                            (a, b) -> a));
                            stillNullCapacity.forEach(row -> {
                                String key = row.getCompanyCode() + "|" + row.getLineCategory();
                                row.setYearTarget(latestCapacityMap.get(key));
                            });
                        }
                    }
                    errors = validator.validateCapacity(list);
                    if (!errors.isEmpty()) {
                        return failResult("校验未通过", errors);
                    }
                    fillAuditFieldsCapacity(list, username);
                    calculator.fillCalculatedFieldsCapacity(list);
                    // 按三维组合键删除：只覆盖本次上传的 (期间+公司+产线类别) 维度，其余行不受影响
                    if (!list.isEmpty()) {
                        capacityMapper.deleteByCompositeKeys(period, list);
                    }
                    if (!list.isEmpty()) {
                        capacityMapper.batchInsert(list);
                    }
                    return successResult(list.size(), "上传成功，已处理 " + list.size() + " 条，全量覆盖。");
                }
                default:
                    return failResult("未知上传入口", null);
            }
        } catch (Exception e) {
            return failResult("解析或写入失败：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), null);
        }
    }

    private void fillAuditFieldsGroup(List<ProfitBudgetGroup> list, String username) {
        Date now = new Date();
        for (ProfitBudgetGroup e : list) {
            e.setCreateBy(username);
            e.setUpdateBy(username);
            e.setCreateTime(now);
            e.setUpdateTime(now);
        }
    }

    private void fillAuditFieldsEnterprise(List<ProfitBudgetEnterprise> list, String username) {
        Date now = new Date();
        for (ProfitBudgetEnterprise e : list) {
            e.setCreateBy(username);
            e.setUpdateBy(username);
            e.setCreateTime(now);
            e.setUpdateTime(now);
        }
    }

    private void fillAuditFieldsCapacity(List<CapacityUtilization> list, String username) {
        Date now = new Date();
        for (CapacityUtilization e : list) {
            e.setCreateBy(username);
            e.setUpdateBy(username);
            e.setCreateTime(now);
            e.setUpdateTime(now);
        }
    }

    private static UploadResult successResult(int count, String message) {
        return UploadResult.builder()
                .success(true)
                .successCount(count)
                .errors(Collections.emptyList())
                .message(message)
                .build();
    }

    private static UploadResult failResult(String message, List<ValidationError> errors) {
        return UploadResult.builder()
                .success(false)
                .successCount(0)
                .errors(errors != null ? errors : Collections.emptyList())
                .message(message)
                .build();
    }
}
