package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.domain.SysRptAuth;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.constant.SystemCacheConstants;
import com.ruoyi.system.domain.MasterData;
import com.ruoyi.system.domain.dto.GroupedRptAuthDTO;
import com.ruoyi.system.domain.dto.ValidationResult;
import com.ruoyi.system.mapper.MdmSapBukrsMapper;
import com.ruoyi.system.mapper.SysDictDataMapper;
import com.ruoyi.system.mapper.SysRptAuthMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysRptAuthService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static feign.Util.isNotBlank;
import static org.apache.commons.lang3.StringUtils.defaultIfEmpty;

/**
 * @author zhanliangliang
 * @description 针对表【sys_rpt_auth(报表数据权限)】的数据库操作Service实现
 * @createDate 2024-10-08 16:44:47
 */
@Service
public class SysRptAuthServiceImpl extends ServiceImpl<SysRptAuthMapper, SysRptAuth>
        implements ISysRptAuthService {

    private final SysUserMapper userMapper;
    private final SysDictDataMapper dictDataMapper;
    private final MdmSapBukrsMapper bukrsMapper;

    public SysRptAuthServiceImpl(
            SysUserMapper userMapper,
            SysDictDataMapper dictDataMapper,
            MdmSapBukrsMapper bukrsMapper) {
        this.userMapper = userMapper;
        this.dictDataMapper = dictDataMapper;
        this.bukrsMapper = bukrsMapper;
    }

    @Slave
    @Override
    public List<SysRptAuth> listAll() {
        return list();
    }

    @Slave
    @Override
    public List<SysRptAuth> getByReportId(String userName, String reportId) {
        return list(
                new LambdaQueryWrapper<SysRptAuth>()
                        .eq(SysRptAuth::getUserName, userName)
                        .eq(SysRptAuth::getReportId, reportId)
        );
    }

    @Override
    public boolean insertSysRptAuth(SysRptAuth sysRptAuth) {
        return save(sysRptAuth);
    }

    @Override
    public List<MasterData> getReportList() {
        String key = SystemCacheConstants.DICT_TYPE_REPORT_LIST;
        List<SysDictData> reportList = DictUtils.getDictCache(key);
        if(CollUtil.isNotEmpty(reportList)){
            return reportList.stream().map(report -> new MasterData(report.getDictValue(), report.getDictLabel())).toList();
        }
        return ListUtil.empty();
    }

    @Override
    public int deleteByUserAndReport(String userName, String reportId) {
        LambdaQueryWrapper<SysRptAuth> queryWrapper = new LambdaQueryWrapper<SysRptAuth>()
                .eq(SysRptAuth::getUserName, userName)
                .eq(SysRptAuth::getReportId, reportId);

        return baseMapper.delete(queryWrapper);
    }

    @Slave
    @Override
    public List<String> checkBukrsDuplicate(String userName, String reportId, List<String> bukrsList) {
        if (bukrsList == null || bukrsList.isEmpty()) {
            return Collections.emptyList();
        }

        // 使用IN查询一次性检查所有公司代码
        List<SysRptAuth> existList = lambdaQuery()
                .eq(SysRptAuth::getUserName, userName)
                .eq(SysRptAuth::getReportId, reportId)
                .in(SysRptAuth::getBukrs, bukrsList)
                .list();

        // 提取重复的公司代码
        return existList.stream()
                .map(SysRptAuth::getBukrs)
                .toList();
    }

    @Slave
    @Override
    public List<GroupedRptAuthDTO> selectGroupedList(String userName, String reportId, String bukrs) {
        // 查询原始报表权限数据
        List<SysRptAuth> list = baseMapper.selectList(
                new LambdaQueryWrapper<SysRptAuth>()
                        .eq(isNotBlank(userName), SysRptAuth::getUserName, userName)
                        .eq(isNotBlank(reportId), SysRptAuth::getReportId, reportId)
                        .eq(isNotBlank(bukrs), SysRptAuth::getBukrs, bukrs)
                        .orderByAsc(SysRptAuth::getCreateTime)
        );

        // 获取所有不重复的用户名
        Set<String> userNames = list.stream()
                .map(SysRptAuth::getUserName)
                .collect(Collectors.toSet());

        // 批量查询用户信息
        Map<String, String> userFullNameMap = new HashMap<>();
        if (CollUtil.isNotEmpty(userNames)) {
            List<SysUser> users = userMapper.selectList(
                    new LambdaQueryWrapper<SysUser>()
                            .select(SysUser::getUserName, SysUser::getNickName)
                            .in(SysUser::getUserName, userNames)
            );

            // 构建用户名到完整姓名的映射
            users.forEach(user ->
                    userFullNameMap.put(
                            user.getUserName(),
                            defaultIfEmpty(user.getNickName(), user.getUserName())
                    )
            );
        }

        // 分组处理
        return list.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getUserName() + "|" + r.getReportId(),
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                group -> {
                                    GroupedRptAuthDTO dto = new GroupedRptAuthDTO();
                                    SysRptAuth first = group.getFirst();

                                    dto.setId(first.getId());
                                    dto.setUserName(first.getUserName());
                                    dto.setReportId(first.getReportId());
                                    dto.setUserFullName(
                                            userFullNameMap.getOrDefault(
                                                    first.getUserName(),
                                                    first.getUserName()
                                            )
                                    );
                                    dto.setBukrsList(group.stream()
                                            .map(SysRptAuth::getBukrs)
                                            .toList());
                                    dto.setCreateBy(first.getCreateBy());
                                    dto.setCreateTime(first.getCreateTime());
                                    dto.setUpdateBy(first.getUpdateBy());
                                    dto.setUpdateTime(first.getUpdateTime());

                                    return dto;
                                }
                        )
                ))
                .values().stream()
                .toList();
    }

    @Override
    public List<SysRptAuth> selectRptAuthList(SysRptAuth rptAuth) {
        return lambdaQuery()
                .eq(StringUtils.isNotEmpty(rptAuth.getUserName()), SysRptAuth::getUserName, rptAuth.getUserName())
                .eq(StringUtils.isNotEmpty(rptAuth.getReportId()), SysRptAuth::getReportId, rptAuth.getReportId())
                .eq(StringUtils.isNotEmpty(rptAuth.getBukrs()), SysRptAuth::getBukrs, rptAuth.getBukrs())
                .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importRptAuth(List<SysRptAuth> list, Boolean isUpdateSupport) {
        if (CollUtil.isEmpty(list)) {
            throw new ServiceException("导入数据不能为空");
        }

        ValidationResult validationResult = validateImportData(list);
        if (!validationResult.isValid()) {
            throw new ServiceException("导入数据校验失败：" + validationResult.getMessage());
        }

        // 查询数据库中已存在的“所有公司”记录
        List<SysRptAuth> dbAllCompanyRecords = lambdaQuery()
                .in(SysRptAuth::getUserName,
                        list.stream().map(SysRptAuth::getUserName).distinct().toList())
                .in(SysRptAuth::getReportId,
                        list.stream().map(SysRptAuth::getReportId).distinct().toList())
                .eq(SysRptAuth::getBukrs, "-")
                .list();

        // 构建所有公司代码快速查找Map
        Map<String, SysRptAuth> dbAllCompanyMap = dbAllCompanyRecords.stream()
                .collect(Collectors.toMap(
                        e -> e.getUserName() + "|" + e.getReportId(),
                        e -> e
                ));

        // 批量收集所有检查条件
        List<String> userNames = list.stream().map(SysRptAuth::getUserName).distinct().toList();
        List<String> reportIds = list.stream().map(SysRptAuth::getReportId).distinct().toList();
        List<String> bukrsList = list.stream().map(SysRptAuth::getBukrs).distinct().toList();

        // 单次IN查询获取所有可能存在的记录
        List<SysRptAuth> existList = lambdaQuery()
                .in(SysRptAuth::getUserName, userNames)
                .in(SysRptAuth::getReportId, reportIds)
                .in(SysRptAuth::getBukrs, bukrsList)
                .list();

        // 构建快速查找Map
        Map<String, SysRptAuth> existMap = existList.stream()
                .collect(Collectors.toMap(
                        e -> e.getUserName() + "|" + e.getReportId() + "|" + e.getBukrs(),
                        e -> e
                ));

        // 处理导入数据
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        for (SysRptAuth data : list) {
            try {
                // 校验必填字段
                if (StringUtils.isEmpty(data.getUserName()) || StringUtils.isEmpty(data.getReportId())) {
                    throw new ServiceException("域账号和报表ID不能为空");
                }

                String compositeKey = data.getUserName() + "|" + data.getReportId();

                // 检查数据库中是否已存在“所有公司”记录
                boolean hasAllCompanyInDb = dbAllCompanyMap.containsKey(compositeKey);

                // 处理“所有公司”记录
                if ("-".equals(data.getBukrs())) {
                    handleAllCompanyRecord(data, existList);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、记录 ")
                            .append(data.getUserName()).append("/").append(data.getReportId())
                            .append("/- 已设置为所有公司（自动删除其他公司代码）");
                    continue;
                }

                // 如果数据库中存在“所有公司”
                if (hasAllCompanyInDb) {
                    if (!isUpdateSupport) {
                        // 未开启更新模式时，拒绝导入
                        failureNum++;
                        failureMsg.append("<br/>").append(failureNum).append("、记录 ")
                                .append(data.getUserName()).append("/").append(data.getReportId()).append("/").append(data.getBukrs())
                                .append("<br/>")
                                .append(data.getUserName()).append("/").append(data.getReportId())
                                .append(" 已有全部公司代码，不允许添加具体公司");
                        continue;
                    } else {
                        // 开启更新模式时，删除“所有公司”记录
                        lambdaUpdate()
                                .eq(SysRptAuth::getUserName, data.getUserName())
                                .eq(SysRptAuth::getReportId, data.getReportId())
                                .eq(SysRptAuth::getBukrs, "-")
                                .remove();
                    }
                }

                // 常规记录处理
                String key = data.getUserName() + "|" + data.getReportId() + "|" + data.getBukrs();
                SysRptAuth exist = existMap.get(key);

                if (exist == null) {
                    // 新增
                    save(data);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、记录 ")
                            .append(data.getUserName()).append("/").append(data.getReportId())
                            .append("/").append(data.getBukrs())
                            .append(" 导入成功");
                } else if (isUpdateSupport) {
                    // 更新
                    data.setId(exist.getId());
                    updateById(data);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、记录 ")
                            .append(data.getUserName()).append("/").append(data.getReportId())
                            .append("/").append(data.getBukrs())
                            .append(" 更新成功");
                } else {
                    // 记录已存在且不更新
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、记录 ")
                            .append(data.getUserName()).append("/").append(data.getReportId())
                            .append("/").append(data.getBukrs())
                            .append(" 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、导入失败：")
                        .append(e.getMessage());
                log.error("导入失败：", e);
            }
        }

        if (failureNum > 0) {
            failureMsg.insert(0, "导入失败！共 " + failureNum + " 条数据异常：");
            throw new ServiceException(failureMsg.toString());
        }
        return successMsg.insert(0, "导入成功！共 " + successNum + " 条数据").toString();
    }

    /**
     * 处理所有公司代码记录
     */
    private void handleAllCompanyRecord(SysRptAuth data, List<SysRptAuth> existList) {
        // 删除该用户+报表下的所有具体公司代码记录
        lambdaUpdate()
                .eq(SysRptAuth::getUserName, data.getUserName())
                .eq(SysRptAuth::getReportId, data.getReportId())
                .notIn(SysRptAuth::getBukrs, Collections.singletonList("-"))
                .remove();

        // 检查是否已存在所有公司记录
        boolean exists = existList.stream()
                .anyMatch(e -> e.getUserName().equals(data.getUserName())
                        && e.getReportId().equals(data.getReportId())
                        && "-".equals(e.getBukrs()));

        // 不存在则新增，存在则更新
        if (!exists) {
            save(data);
        } else {
            lambdaUpdate()
                    .eq(SysRptAuth::getUserName, data.getUserName())
                    .eq(SysRptAuth::getReportId, data.getReportId())
                    .eq(SysRptAuth::getBukrs, "-")
                    .update();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ValidationResult validateImportData(List<SysRptAuth> list) {
        ValidationResult result = new ValidationResult();

        // 1. 校验域账号
        Set<String> inputNames = list.stream()
                .map(SysRptAuth::getUserName)
                .collect(Collectors.toSet());
        if (!inputNames.isEmpty()) {
            List<String> existNames = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                    .select(SysUser::getUserName)
                    .in(SysUser::getUserName, inputNames)
            ).stream().map(SysUser::getUserName).toList();
            inputNames.removeAll(existNames);
            result.getInvalidUsers().addAll(inputNames);
        }

        // 2. 校验报表ID
        Set<String> inputReports = list.stream()
                .map(SysRptAuth::getReportId)
                .collect(Collectors.toSet());
        if (!inputReports.isEmpty()) {
            List<String> validReports = dictDataMapper.selectList(new LambdaQueryWrapper<SysDictData>()
                    .select(SysDictData::getDictValue)
                    .eq(SysDictData::getDictType, SystemCacheConstants.DICT_TYPE_REPORT_LIST)
                    .in(SysDictData::getDictValue, inputReports)
            ).stream().map(SysDictData::getDictValue).toList();
            inputReports.removeAll(validReports);
            result.getInvalidReports().addAll(inputReports);
        }

        // 3. 校验公司代码（排除"-"）
        Set<String> inputBukrs = list.stream()
                .map(SysRptAuth::getBukrs)
                .filter(b -> !"-".equals(b))
                .collect(Collectors.toSet());
        if (!inputBukrs.isEmpty()) {
            List<String> existBukrs = bukrsMapper.selectList(new LambdaQueryWrapper<MdmSapBukrs>()
                    .select(MdmSapBukrs::getBukrs)
                    .in(MdmSapBukrs::getBukrs, inputBukrs)
            ).stream().map(MdmSapBukrs::getBukrs).toList();
            inputBukrs.removeAll(existBukrs);
            result.getInvalidBukrs().addAll(inputBukrs);
        }

        return result;
    }
}