package cn.wilmar.work.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.domain.MasterData;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import cn.wilmar.acrc.api.RemoteAcrcReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.spilitConfigArMapper;
import cn.wilmar.work.domain.spilitConfigAr;
import cn.wilmar.work.service.IspilitConfigArService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * AR单据分单规则配置Service业务层处理
 * 
 * @author lujunda
 * @date 2026-02-12
 */
@Service
public class spilitConfigArServiceImpl extends ServiceImpl<spilitConfigArMapper, spilitConfigAr> implements IspilitConfigArService
{
    @Autowired
    private spilitConfigArMapper spilitConfigArMapper;

    @Autowired
    private RemoteAcrcReportService remoteAcrcReportService ;

    private static final Logger log = LoggerFactory.getLogger(spilitConfigArServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id AR单据分单规则配置主键
     * @return AR单据分单规则配置
     */
    @Slave
    @Override
    public spilitConfigAr selectspilitConfigArById(String id) {
        LambdaQueryWrapper<spilitConfigAr> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(spilitConfigAr::getId, id)
            .orderByDesc(spilitConfigAr::getCreateTime)
            .last("limit 1");
        return spilitConfigArMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return AR单据分单规则配置
     */
    @Slave
    @Override
    public List<spilitConfigAr> selectspilitConfigArList(spilitConfigAr spilitConfigAr) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<spilitConfigAr> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(spilitConfigAr.getXxx()), spilitConfigAr::getXxx, spilitConfigAr.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return spilitConfigArMapper.selectspilitConfigArList(spilitConfigAr);
    }

    /**
     * 新增
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return 结果
     */
    @Override
    public boolean insertspilitConfigAr(spilitConfigAr spilitConfigAr) {
        spilitConfigAr.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(spilitConfigAr);
    }

    /**
     * 修改
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return 结果
     */
    @Override
    public boolean updatespilitConfigAr(spilitConfigAr spilitConfigAr)
    {
        spilitConfigAr.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(spilitConfigAr);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的AR单据分单规则配置主键
     * @return 结果
     */
    @Override
    public boolean deletespilitConfigArByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id AR单据分单规则配置主键
     * @return 结果
     */
    @Override
    public boolean deletespilitConfigArById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    @Transactional
    public String importspilitConfigAr(List<spilitConfigAr> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }

        // 1. 遍历数据，补全系统名称和客户名称
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();

        for (int i = 0; i < dataList.size(); i++) {
            spilitConfigAr config = dataList.get(i);
            try {
                // 补全系统名称和客户名称
                completeDataInfo(config);
                // 校验数据唯一性（集团 + 系统代码 + 客户代码）
                boolean isDuplicate = validateDuplicate(config);
                if (!isDuplicate) {
                    // 如果允许更新，则检查是否是重复数据
                    if (updateSupport) {
                        // 查询已存在的记录
                        spilitConfigAr existConfig = getExistConfig(config);
                        if (existConfig != null) {
                            // 复制 ID，用于更新操作
                            config.setId(existConfig.getId());
                            log.info("第{}行数据已存在，执行更新操作", i + 1);
                        } else {
                            throw new ServiceException("该组合已存在但未找到记录，请联系管理员");
                        }
                    } else {
                        throw new ServiceException("该集团、系统代码和客户代码的组合已存在");
                    }
                }
                successCount++;
            } catch (Exception e) {
                log.error("第{}行数据处理失败：{}", i + 1, e.getMessage());
                errorMessages.add(String.format("第%d行：%s", i + 1, e.getMessage()));
                failCount++;
            }
        }

        // 2. 如果有失败数据，返回错误信息
        if (failCount > 0) {
            String errorMsg = String.format("导入失败！成功%d条，失败%d条。\n失败详情：\n%s",
                    successCount, failCount, String.join("\n", errorMessages));
            throw new ServiceException(errorMsg);
        }

        // 3. mp 批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return String.format("excel 导入成功！共导入%d条数据", dataList.size());
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("批量保存数据失败", e);
            return "excel 导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    /**
     * 查询已存在的配置记录（根据集团、系统代码、客户代码）
     *
     * @param config AR 单据分单规则配置
     * @return 已存在的记录，不存在返回 null
     */
    private spilitConfigAr getExistConfig(spilitConfigAr config) {
        QueryWrapper<spilitConfigAr> wrapper = new QueryWrapper<>();

        // 处理空值
        String groupName = StringUtils.isEmpty(config.getGroupName()) ? null : config.getGroupName();
        String systemCode = StringUtils.isEmpty(config.getSystemCode()) ? null : config.getSystemCode();
        String client = StringUtils.isEmpty(config.getClient()) ? null : config.getClient();

        // 构建查询条件
        if (groupName == null) {
            wrapper.isNull("group_name");
        } else {
            wrapper.eq("group_name", groupName);
        }

        if (systemCode == null) {
            wrapper.isNull("system_code");
        } else {
            wrapper.eq("system_code", systemCode);
        }

        if (client == null) {
            wrapper.isNull("client");
        } else {
            wrapper.eq("client", client);
        }

        // 只查询未删除的数据
        wrapper.eq("is_deleted", "0");

        // 查询一条记录
        return this.getOne(wrapper);
    }

    /**
     * 补全数据的系统名称和客户名称
     *
     * @param config AR 单据分单规则配置
     */
    private void completeDataInfo(spilitConfigAr config) {
        // 1. 补全系统名称
        if (StringUtils.isNotEmpty(config.getSystemCode())) {
            List<MasterData> systems = getAllSystems();
            MasterData system = systems.stream()
                    .filter(s -> config.getSystemCode().equals(s.getValue()))
                    .findFirst()
                    .orElse(null);

            if (system != null) {
                config.setSystemName(system.getLabel());
            } else {
                throw new ServiceException("系统代码不存在：" + config.getSystemCode());
            }
        }

// 2. 补全客户名称
        if (StringUtils.isNotEmpty(config.getClient())) {
            // 调用远程接口获取客户信息（传入集团和系统代码）
            String grp = StringUtils.isEmpty(config.getGroupName()) ? null : config.getGroupName();
            String systemCode = StringUtils.isEmpty(config.getSystemCode()) ? null : config.getSystemCode();

            log.info("开始查询客户信息，grp: {}, systemCode: {}, client: {}", grp, systemCode, config.getClient());

            List<MasterData> customers = getClientListByGroupAndSystem(grp, systemCode, config.getClient());

            log.info("获取到的客户信息数量：{}, 客户代码：{}", customers.size(), config.getClient());

            MasterData customer = customers.stream()
                    .filter(c -> config.getClient().equals(c.getValue()))
                    .findFirst()
                    .orElse(null);

            if (customer != null) {
                config.setClientName(customer.getLabel());
                log.info("匹配到客户信息：{} - {}", config.getClient(), customer.getLabel());
            } else {
                log.error("未找到客户代码：{}, 可用客户列表：{}", config.getClient(),
                        customers.stream().map(MasterData::getValue).collect(Collectors.joining(", ")));
                throw new ServiceException("客户代码不存在：" + config.getClient());
            }
        }
    }

    /**
     * 获取所有系统列表（带缓存）
     *
     * @return 系统列表
     */
    private List<MasterData> getAllSystems() {
        try {
            String source = FopSecurityUtils.getUsername();
            R<List<MasterData>> result = remoteAcrcReportService.getSystemInfo(source);

            if (result != null && result.getCode() == 200 && result.getData() != null) {
                return result.getData();
            } else {
                log.warn("调用 ACRC 系统接口返回异常，result: {}", result);
                return CollUtil.newArrayList();
            }
        } catch (Exception e) {
            log.error("获取系统列表失败", e);
            throw new ServiceException("获取系统列表失败：" + e.getMessage());
        }
    }
    /**
     * 查询下拉列表数据
     *
     * @return 包含客户所属集团和 SAP 系统主数据的 Map
     */
    @Override
    public Map<String, Object> listDropList() {
        try {
            String source = FopSecurityUtils.getUsername();

            // 1. 调用客户所属集团接口（同步等待执行完成）
            R<List<String>> groupResult = remoteAcrcReportService.getGroupInfo(source);
            List<String> groups = (groupResult != null && groupResult.getCode() == 200)
                    ? groupResult.getData() : CollUtil.newArrayList();

            // 2. 调用所有 SAP 系统主数据接口（同步等待执行完成）
            R<List<MasterData>> sysResult = remoteAcrcReportService.getSystemInfo(source);
            List<MasterData> sapSystems = (sysResult != null && sysResult.getCode() == 200)
                    ? sysResult.getData() : CollUtil.newArrayList();

            // 3. 封装返回结果
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("groups", groups);
            resultMap.put("sapSystems", sapSystems);

            return resultMap;
        } catch (Exception e) {
            log.error("查询下拉列表失败", e);
            throw new ServiceException("查询下拉列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据集团和系统代码获取客户列表
     *
     * @param grp 集团代码（可选）
     * @param system 系统代码（可选）
     * @return 客户信息列表
     */
    @Override
    public List<MasterData> getClientListByGroupAndSystem(String grp, String system, String client) {
        try {

            // 跨服务调用 ACRC 接口
            R<List<MasterData>> result = remoteAcrcReportService.queryCustomerByGrpOrSystem(
                    StringUtils.isEmpty(grp) ? null : grp,
                    StringUtils.isEmpty(system) ? null : system,
                    StringUtils.isEmpty(client) ? null : client,
                    SecurityConstants.FROM_SOURCE
            );

            // 处理返回结果
            if (result != null && result.getCode() == 200 && result.getData() != null) {
                return result.getData();
            } else {
                log.warn("调用 ACRC 客户接口返回异常，result: {}", result);
                return CollUtil.newArrayList();
            }
        } catch (Exception e) {
            log.error("根据集团和系统代码获取客户列表失败，grp: {}, system: {}", grp, system, e);
            throw new ServiceException("获取客户列表失败：" + e.getMessage());
        }
    }

    /**
     * 校验是否存在重复的 AR 分单规则配置
     * 校验规则：集团 + 系统代码 + 客户代码 不能重复（字段可以为空，为空也属于一种唯一）
     *
     * @param spilitConfigAr AR 单据分单规则配置
     * @return true=不存在重复，false=存在重复
     */
    @Override
    public boolean validateDuplicate(spilitConfigAr spilitConfigAr) {
        if (spilitConfigAr == null) {
            return true;
        }

        // 处理空字符串为 null，确保 "" 和 null 被视为相同
        String groupName = StringUtils.isEmpty(spilitConfigAr.getGroupName()) ? null : spilitConfigAr.getGroupName();
        String systemCode = StringUtils.isEmpty(spilitConfigAr.getSystemCode()) ? null : spilitConfigAr.getSystemCode();
        String client = StringUtils.isEmpty(spilitConfigAr.getClient()) ? null : spilitConfigAr.getClient();


        // 构建查询条件
        QueryWrapper<spilitConfigAr> wrapper = new QueryWrapper<>();

        // 根据字段是否为空来构建不同的 SQL 条件
        if (groupName == null) {
            wrapper.isNull("group_name");
        } else {
            wrapper.eq("group_name", groupName);
        }

        if (systemCode == null) {
            wrapper.isNull("system_code");
        } else {
            wrapper.eq("system_code", systemCode);
        }

        if (client == null) {
            wrapper.isNull("client");
        } else {
            wrapper.eq("client", client);
        }

        // 只查询未删除的数据
        wrapper.eq("is_deleted", "0");

        // 如果是修改操作，排除当前记录
        if (StringUtils.isNotEmpty(spilitConfigAr.getId())) {
            wrapper.ne("id", spilitConfigAr.getId());
        }

        // 查询是否存在符合条件的记录
        Long count = this.count(wrapper);

        if (count > 0) {
            log.warn("发现重复的 AR 分单规则配置，groupName: {}, systemCode: {}, client: {}",
                    groupName, systemCode, client);
            return false;
        }

        return true;
    }

}
