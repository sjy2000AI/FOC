package cn.wilmar.work.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.work.domain.PerformanceIndexInfo;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datascope.annotation.FopDataScope;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceIndexMapper;
import cn.wilmar.work.domain.PerformanceIndex;
import cn.wilmar.work.service.IPerformanceIndexService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import javax.annotation.Resource;

/**
 * 绩效指标配置Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-08-11
 */
@Service
public class PerformanceIndexServiceImpl extends ServiceImpl<PerformanceIndexMapper, PerformanceIndex> implements IPerformanceIndexService
{
    @Autowired
    private PerformanceIndexMapper performanceIndexMapper;

    @Resource
    private RemoteFopSystemService remoteFopUserService;

    @Value("${schema.fop.system}")
    private String fopSystemSchema;

    private static final Logger log = LoggerFactory.getLogger(PerformanceIndexServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 绩效指标配置主键
     * @return 绩效指标配置
     */
    @Slave
    @Override
    public PerformanceIndex selectPerformanceIndexById(String id) {
        // 1. 查询主表信息
        LambdaQueryWrapper<PerformanceIndex> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceIndex::getId, id)
                .orderByDesc(PerformanceIndex::getCreateTime)
                .last("limit 1");
        PerformanceIndex performanceIndex = performanceIndexMapper.selectOne(wrapper);

        // 2. 关联子表数据（使用同一个mapper查询子表）
        if (performanceIndex != null) {
            // 调用新增的子表查询方法
            List<PerformanceIndexInfo> subList = performanceIndexMapper.selectSubListByMainId(performanceIndex.getId());
            // 设置子表数据到主表对象
            performanceIndex.setPerformanceIndexInfoList(subList);
        }

        return performanceIndex;
    }


    /**
     * 查询列表
     * 
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置
     */
    @Slave
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u", model = "work")
    public List<PerformanceIndex> selectPerformanceIndexList(PerformanceIndex performanceIndex) {
        return performanceIndexMapper.selectPerformanceIndexList(performanceIndex,fopSystemSchema);
    }

    /**
     * 查询列表（导出）
     *
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置
     */
    @Slave
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u", model = "work")
    public List<PerformanceIndex> selectPerformanceIndexListEx(PerformanceIndex performanceIndex) {
        List<PerformanceIndex> performanceIndices =performanceIndexMapper.selectPerformanceIndexListEx(performanceIndex,fopSystemSchema);
        performanceIndices.forEach(item->{
            String id = item.getId();
            List<PerformanceIndexInfo> performanceIndexInfos = performanceIndexMapper.selectSubListByMainId(id)
                    .stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            item.setPerformanceIndexInfoList(performanceIndexInfos);
        });
        return performanceIndices;
    }

    /**
     * 查询列表（未发布）
     *
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置
     */
    @Slave
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u", model = "work")
    public List<PerformanceIndex> selectPerformanceIndexListNo(PerformanceIndex performanceIndex) {
        return performanceIndexMapper.selectPerformanceIndexListNo(performanceIndex,fopSystemSchema);
    }


    /**
     * 新增(发布配置）
     * 
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    @Override
    public boolean insertPerformanceIndex(PerformanceIndex performanceIndex) {
        performanceIndex.setCreateTime(DateUtils.getNowDate());
        performanceIndex.setBillFlag("0");
        performanceIndex.setCreateBy(SecurityUtils.getUsername());

        // 1. 处理部门/团队信息（不变）
        Map<String, String> map = remoteFopUserService.getAlldept(
                performanceIndex.getEvaluationDeptId(),
                SecurityConstants.INNER
        ).getData();
        String myTeam = map.get("myTeam");
        String myDept = map.get("myDept");
        performanceIndex.setEvaluationDept(myDept);
        performanceIndex.setEvaluationTeam(myTeam);

        // 2. 处理考核指标描述（不变）
        String staff = performanceIndex.getEmploymentNature();
        String post = performanceIndex.getEmploymentPosition();
        //判断一下title是先还是后生成的
        String originalDesc = performanceIndex.getEvaluationIndexDesc();
        String title;

        // 判断原始描述是否包含"-"符号
        if (originalDesc.contains("-")) {
            // 包含则提取"-"前的部分
            title = originalDesc.split("-")[0].trim(); // 去除可能的空格
        } else {
            // 不包含则直接使用原始描述作为标题（新生成的情况）
            title = originalDesc;
        }

        String newIndexDesc = String.format(
                "%s-(%s/%s/%s/%s)",
                title, myDept, myTeam, staff, post
        );
        performanceIndex.setEvaluationIndexDesc(newIndexDesc);

        //数据权限
        FopSysUser currUser = remoteFopUserService.getUserByUsername(SecurityUtils.getUsername(), SecurityConstants.INNER).getData();
        if (ObjectUtil.isNull(currUser)){
            throw new RuntimeException("未查询到该用户");
        }
        performanceIndex.setUserId(currUser.getUserId());
        performanceIndex.setDeptId(currUser.getDeptId());

        //保存前先做校验（系统是否存在该单）
        int count = performanceIndexMapper.countByBillFlagAndIndexDesc("0", newIndexDesc);
        if (count > 0) {
            throw new ServiceException("同一绩效指标管理下存在生效中的指标");
        }

        // 3. 先保存主表，获取自动生成的ID
        boolean mainSaved = super.saveOrUpdate(performanceIndex); // 保存后，id会自动赋值
        if (!mainSaved) {
            throw new ServiceException("主表保存失败，无法继续插入子表");
        }

        // 4. 处理子表数据（此时getId()已能获取到主表ID）
        List<PerformanceIndexInfo> performanceIndexInfoList = performanceIndex.getPerformanceIndexInfoList();
        //5.先把子表的内容都删了
        performanceIndexMapper.deletePerformanceIndexInfoById(performanceIndex.getId());
        if (performanceIndexInfoList != null && !performanceIndexInfoList.isEmpty()) {
            performanceIndexInfoList.forEach(info -> {
                info.setEvaluationIndexSn(performanceIndex.getId()); // 此时id已生成，可正常关联
                info.setCreateBy(SecurityUtils.getUsername());
                info.setCreateTime(DateUtils.getNowDate()); // 补充创建时间（可选）
            });
            // 批量插入子表
            performanceIndexMapper.batchPerformanceIndexInfo(performanceIndexInfoList);
        }

        return true;
    }

    /**
     * 暂存
     *
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    @Override
    public boolean insertPerformanceIndexNow(PerformanceIndex performanceIndex) {
        performanceIndex.setCreateTime(DateUtils.getNowDate());
        performanceIndex.setBillFlag("2");
        performanceIndex.setCreateBy(SecurityUtils.getUsername());
        // 1. 处理部门/团队信息（不变）
        Map<String, String> map = remoteFopUserService.getAlldept(
                performanceIndex.getEvaluationDeptId(),
                SecurityConstants.INNER
        ).getData();
        String myTeam = map.get("myTeam");
        String myDept = map.get("myDept");
        performanceIndex.setEvaluationDept(myDept);
        performanceIndex.setEvaluationTeam(myTeam);

        //数据权限
        FopSysUser currUser = remoteFopUserService.getUserByUsername(SecurityUtils.getUsername(), SecurityConstants.INNER).getData();
        if (ObjectUtil.isNull(currUser)){
            throw new RuntimeException("未查询到该用户");
        }
        performanceIndex.setUserId(currUser.getUserId());
        performanceIndex.setDeptId(currUser.getDeptId());

        // 2. 处理考核指标描述（不变）
        String staff = performanceIndex.getEmploymentNature();
        String post = performanceIndex.getEmploymentPosition();
        //判断一下title是先还是后生成的
        String originalDesc = performanceIndex.getEvaluationIndexDesc();
        String title;

        // 判断原始描述是否包含"-"符号
        if (originalDesc.contains("-")) {
            // 包含则提取"-"前的部分
            title = originalDesc.split("-")[0].trim(); // 去除可能的空格
        } else {
            // 不包含则直接使用原始描述作为标题（新生成的情况）
            title = originalDesc;
        }

        String newIndexDesc = String.format(
                "%s-(%s/%s/%s/%s)",
                title, myDept, myTeam, staff, post
        );
        performanceIndex.setEvaluationIndexDesc(newIndexDesc);

        // 3. 先保存主表，获取自动生成的ID
        boolean mainSaved = super.saveOrUpdate(performanceIndex);
        if (!mainSaved) {
            throw new ServiceException("主表保存失败，无法继续插入子表");
        }

        // 4. 处理子表数据（此时getId()已能获取到主表ID）
        List<PerformanceIndexInfo> performanceIndexInfoList = performanceIndex.getPerformanceIndexInfoList();
        //5.先把子表的内容都删了
        performanceIndexMapper.deletePerformanceIndexInfoById(performanceIndex.getId());
        //6.新增子表
        if (performanceIndexInfoList != null && !performanceIndexInfoList.isEmpty()) {
            performanceIndexInfoList.forEach(info -> {
                info.setEvaluationIndexSn(performanceIndex.getId()); // 此时id已生成，可正常关联
                info.setCreateBy(SecurityUtils.getUsername());
                info.setCreateTime(DateUtils.getNowDate()); // 补充创建时间（可选）
            });
            // 批量插入子表
            performanceIndexMapper.batchPerformanceIndexInfo(performanceIndexInfoList);
        }

        return true;
    }
    /**
     * 修改
     * 
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    @Override
    public boolean updatePerformanceIndex(PerformanceIndex performanceIndex)
    {
        performanceIndex.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceIndex);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效指标配置主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceIndexByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效指标配置主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceIndexById(String id)
    {
        return super.removeById(id);
    }


    /**
     * 刷新绩效指标：将当前日期≥失效日期的数据的billFlag更新为3
     */
    @Override
    public R refreshPerformanceIndex() {
        try {
            // 1. 获取当前日期（精确到天，忽略时分秒，避免时间部分影响判断）
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
            String currentYearMonth = LocalDate.now().format(formatter);

            // 2. 调用Mapper查询所有“失效日期≤当前日期”的数据
            List<PerformanceIndex> expiredList = performanceIndexMapper.selectExpiredData(currentYearMonth);

            if (CollectionUtils.isEmpty(expiredList)) {
                return R.ok("没有需要刷新的数据");
            }

            // 3. 批量更新这些数据的billFlag为3
            int updateCount = performanceIndexMapper.batchUpdateBillFlag(expiredList.stream()
                    .map(PerformanceIndex::getId)
                    .collect(Collectors.toList()), "1");

            return R.ok("刷新成功，共更新" + updateCount + "条数据");
        } catch (Exception e) {
            log.error("刷新绩效指标失败", e);
            return R.fail("刷新失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有有效的考核指标描述列表
     *
     * @return 考核指标描述列表
     */
    public List<String> getAllEvaluationIndexDesc() {
        // 使用MyBatis Plus QueryWrapper查询所有未删除记录的evaluation_index_desc字段
        QueryWrapper<PerformanceIndex> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("evaluation_index_desc")
                .eq("is_deleted", 0);  // 只查询未删除的记录

        // 查询并返回去重后的evaluation_index_desc列表
        return performanceIndexMapper.selectList(queryWrapper)
                .stream()
                .map(PerformanceIndex::getEvaluationIndexDesc)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 获取所有有效的考核指标编码列表
     *
     * @return 考核指标编码列表
     */
    public List<String> getAllEvaluationIndexId() {
        // 使用MyBatis Plus QueryWrapper查询未删除记录的指标编码
        QueryWrapper<PerformanceIndex> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id")
                .eq("is_deleted", 0);

        // 查询并返回去重后的指标编码列表
        return performanceIndexMapper.selectList(queryWrapper)
                .stream()
                .map(PerformanceIndex::getId)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 根据指标编码列表获取有效的考核指标描述组合
     *
     * @param indexSns 指标编码列表
     * @return 考核指标描述组合列表 (格式: evaluation_type_desc-evaluation_index_desc)
     */
    public List<String> getValidEvaluationIndexCombinations(List<String> indexSns) {
        if (CollUtil.isEmpty(indexSns)) {
            return new ArrayList<>();
        }

        // 调用Mapper方法直接查询work_performance_index_info表
        return performanceIndexMapper.selectValidEvaluationIndexCombinations(indexSns);
    }

}
