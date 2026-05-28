package cn.wilmar.work.service.impl;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.LinkedHashMap;

import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.flowable.api.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.mapper.FlawpendingMapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.web.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.WorkFirstpageConfigMapper;
import cn.wilmar.work.domain.WorkFirstpageConfig;
import cn.wilmar.work.service.IWorkFirstpageConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import javax.sql.DataSource;

/**
 * 首页展示卡片配置Service业务层处理
 * 
 * @author lujunda
 * @date 2026-04-15
 */
@Service
public class WorkFirstpageConfigServiceImpl extends ServiceImpl<WorkFirstpageConfigMapper, WorkFirstpageConfig> implements IWorkFirstpageConfigService
{
    @Autowired
    private WorkFirstpageConfigMapper workFirstpageConfigMapper;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private RemoteFlowTaskService remoteFlowTaskService;

    @Autowired
    private FlawpendingMapper flawpendingMapper;

    private static final Logger log = LoggerFactory.getLogger(WorkFirstpageConfigServiceImpl.class);

    @Override
    public List<WorkFirstpageConfig> selectUserTaskList(String userMypost)
    {
        LambdaQueryWrapper<WorkFirstpageConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(WorkFirstpageConfig::getCurrentPost, userMypost)
                .eq(WorkFirstpageConfig::getIsDeleted, "0")
                .eq(WorkFirstpageConfig::getCurrentType, "任务管理")
                .eq(WorkFirstpageConfig::getCurrentVisible, "1");
        return workFirstpageConfigMapper.selectList(queryWrapper);
    }

    @Override
    public Map<String, Object> getHomeData(String myDept, String myTeam, String myPost, String userCode, String userName)
    {
        Map<String, Object> result = new HashMap<>();

        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{call getFirstpage_Task_Dept(?, ?, ?, ?, " +
                     "?)}")) {

            callableStatement.setString(1, myDept);
            callableStatement.setString(2, myTeam);
            callableStatement.setString(3, myPost);
            callableStatement.setString(4, userCode);
            callableStatement.setString(5, userName);
            callableStatement.execute();

            try (ResultSet resultSet = callableStatement.getResultSet()) {
                if (resultSet.next()) {
                    int columnCount = resultSet.getMetaData().getColumnCount();

                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = resultSet.getMetaData().getColumnName(i);
                        Object columnValue = resultSet.getObject(i);
                        result.put(columnName, columnValue);
                    }
                }
            }

            log.info("调用存储过程 getFirstpage_Task_Dept 成功，结果{}", result);
            // 获取瑕疵审批待办数量（完全复用 deptlist 逻辑）
            try {
                FlowQueryVo flowQueryVo = new FlowQueryVo();
                flowQueryVo.setPageNum(1);
                flowQueryVo.setPageSize(500);

                TableDataInfo<FlowTodoVo> getTodoList = remoteFlowTaskService.getTodoList(
                        "1",
                        "500",
                        flowQueryVo,
                        SecurityConstants.INNER
                );

                List<String> businessIds = new ArrayList<>();
                if (getTodoList != null) {
                    List<FlowTodoVo> flowTodoVoList = getTodoList.getRows();
                    if (flowTodoVoList != null && !flowTodoVoList.isEmpty()) {
                        for (FlowTodoVo item : flowTodoVoList) {
                            if (item.getBusinessId() != null) {
                                businessIds.add(item.getBusinessId());
                            }
                        }
                    }
                }

                long flawPendingCount = 0;
                if (!businessIds.isEmpty()) {
                    Flawpending flawpending = new Flawpending();
                    flawpending.setBusinessIds(businessIds);
                    flawPendingCount = flawpendingMapper.selectDeptFlawpendingCount(flawpending);
                }

                result.put("瑕疵审批待办", flawPendingCount);
                log.info("查询瑕疵审批待办数量: {}, businessIds数量: {}", flawPendingCount, businessIds.size());
            } catch (Exception e) {
                log.error("查询瑕疵审批待办数量失败", e);
                result.put("瑕疵审批待办", 0);
            }

            // 对数据进行进一步处理：字段名转换
            Map<String, Object> convertedResult = convertFieldNames(result);
            return convertedResult;

        } catch (SQLException e) {
            log.error("调用存储过程 getFirstpage_Task_Dept 失败，参数: myDept={}, myPost={}, userCode={}, userName={}",
                    myDept, myPost, userCode, userName, e);
            throw new ServiceException("调用存储过程失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getTeamTaskWarnRiskList(String myDept, String myTeam, String myPost, String userCode, String userName)
    {
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{call getFirstpage_Task_Dept_Warn_risk(?, ?, ?, ?, ?)}"))
        {
            callableStatement.setString(1, myDept);
            callableStatement.setString(2, myTeam);
            callableStatement.setString(3, myPost);
            callableStatement.setString(4, userCode);
            callableStatement.setString(5, userName);
            callableStatement.execute();

            List<Map<String, Object>> rows = new ArrayList<>();
            try (ResultSet resultSet = callableStatement.getResultSet())
            {
                if (resultSet != null)
                {
                    int columnCount = resultSet.getMetaData().getColumnCount();
                    while (resultSet.next())
                    {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= columnCount; i++)
                        {
                            String col = resultSet.getMetaData().getColumnLabel(i);
                            if (col == null || col.isEmpty())
                            {
                                col = resultSet.getMetaData().getColumnName(i);
                            }
                            row.put(col, resultSet.getObject(i));
                        }

                        // 标准化输出，便于前端直接渲染 RiskWarningCard（name/count）
                        Object name = firstNonNull(
                                row.get("name"), row.get("NAME"),
                                row.get("taskName"), row.get("TASK_NAME"),
                                row.get("warnName"), row.get("WARN_NAME"),
                                row.get("type"), row.get("TYPE"),
                                row.get("warnType"), row.get("WARN_TYPE")
                        );
                        Object count = firstNonNull(
                                row.get("count"), row.get("COUNT"),
                                row.get("num"), row.get("NUM"),
                                row.get("total"), row.get("TOTAL"),
                                row.get("warnCount"), row.get("WARN_COUNT")
                        );

                        if (name == null || String.valueOf(name).trim().isEmpty())
                        {
                            // 兜底：取第一个 String/可展示的字段
                            for (Object v : row.values())
                            {
                                if (v != null && !(v instanceof Number))
                                {
                                    name = v;
                                    break;
                                }
                            }
                        }
                        if (count == null)
                        {
                            // 兜底：取第一个数值字段
                            for (Object v : row.values())
                            {
                                if (v instanceof Number)
                                {
                                    count = v;
                                    break;
                                }
                            }
                        }

                        row.put("name", name == null ? "" : String.valueOf(name));
                        row.put("count", normalizeToLong(count));
                        rows.add(row);
                    }
                }
            }

            log.info("调用存储过程 getFirstpage_Task_Dept_Warn_risk 成功，返回{}条", rows.size());
            return rows;
        }
        catch (SQLException e)
        {
            log.error("调用存储过程 getFirstpage_Task_Dept_Warn_risk 失败，参数: myDept={}, myTeam={}, myPost={}, userCode={}, userName={}",
                    myDept, myTeam, myPost, userCode, userName, e);
            throw new ServiceException("调用存储过程失败：" + e.getMessage());
        }
        catch (Exception e)
        {
            log.error("获取团队任务预警列表失败", e);
            throw new ServiceException("获取团队任务预警列表失败：" + e.getMessage());
        }
    }

    @Override
    public List<WorkFirstpageConfig> selectTeamPerList(String userMypost) {
        LambdaQueryWrapper<WorkFirstpageConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(WorkFirstpageConfig::getCurrentPost, userMypost)
                .eq(WorkFirstpageConfig::getIsDeleted, "0")
                .eq(WorkFirstpageConfig::getCurrentType, "团队表现")
                .eq(WorkFirstpageConfig::getCurrentVisible, "1");
        return workFirstpageConfigMapper.selectList(queryWrapper);
    }

    @Override
    public List<WorkFirstpageConfig> selectTeamTaskManageList(String userMypost)
    {
        LambdaQueryWrapper<WorkFirstpageConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(WorkFirstpageConfig::getCurrentPost, userMypost)
                .eq(WorkFirstpageConfig::getIsDeleted, "0")
                .eq(WorkFirstpageConfig::getCurrentType, "团队任务管理")
                .eq(WorkFirstpageConfig::getCurrentVisible, "1");
        return workFirstpageConfigMapper.selectList(queryWrapper);
    }

    @Override
    public List<Map<String, Object>> getTeamTaskManageList(String myDept, String myTeam, String myPost, String userCode, String userName)
    {
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{call getFirstpage_Task_Dept_Warn(?, ?, ?, ?, ?)}"))
        {
            callableStatement.setString(1, myDept);
            callableStatement.setString(2, myTeam);
            callableStatement.setString(3, myPost);
            callableStatement.setString(4, userCode);
            callableStatement.setString(5, userName);
            callableStatement.execute();

            List<Map<String, Object>> rows = new ArrayList<>();
            try (ResultSet resultSet = callableStatement.getResultSet())
            {
                if (resultSet != null)
                {
                    int columnCount = resultSet.getMetaData().getColumnCount();
                    while (resultSet.next())
                    {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= columnCount; i++)
                        {
                            String col = resultSet.getMetaData().getColumnLabel(i);
                            if (col == null || col.isEmpty())
                            {
                                col = resultSet.getMetaData().getColumnName(i);
                            }
                            row.put(col, resultSet.getObject(i));
                        }
                        rows.add(row);
                    }
                }
            }

            log.info("调用存储过程 getFirstpage_Task_Dept_Warn 成功，返回{}条", rows.size());
            return rows;
        }
        catch (SQLException e)
        {
            log.error("调用存储过程 getFirstpage_Task_Dept_Warn 失败，参数: myDept={}, myTeam={}, myPost={}, userCode={}, userName={}",
                    myDept, myTeam, myPost, userCode, userName, e);
            throw new ServiceException("调用存储过程失败：" + e.getMessage());
        }
        catch (Exception e)
        {
            log.error("获取团队任务管理列表失败", e);
            throw new ServiceException("获取团队任务管理列表失败：" + e.getMessage());
        }
    }

    private static Object firstNonNull(Object... candidates)
    {
        if (candidates == null) return null;
        for (Object c : candidates)
        {
            if (c != null) return c;
        }
        return null;
    }

    private static long normalizeToLong(Object raw)
    {
        if (raw == null) return 0L;
        if (raw instanceof Number) return ((Number) raw).longValue();
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) return 0L;
        try
        {
            return Long.parseLong(s);
        }
        catch (NumberFormatException e)
        {
            return 0L;
        }
    }

    /**
     * 转换字段名为中文显示名称
     *
     * @param rawData 原始数据
     * @return 转换后的数据
     */
    private Map<String, Object> convertFieldNames(Map<String, Object> rawData)
    {
        Map<String, Object> converted = new HashMap<>();

        // 字段映射关系
        Map<String, String> fieldMapping = new HashMap<>();
        fieldMapping.put("@xc_p", "瑕疵待办");
        fieldMapping.put("@wt_p", "作业待办");
        fieldMapping.put("@wt_p_l", "加急（作业待办）");
        fieldMapping.put("@wt_p_c", "超期（作业待办）");
        fieldMapping.put("@pe_p", "流程异常待办");
        fieldMapping.put("@pi_p", "绩效改进管理待办");
        fieldMapping.put("@ts_p", "培训中心待办");
        fieldMapping.put("@bs_p", "上线企业申诉待办");
        fieldMapping.put("@qs_p", "质量抽检待办");
        fieldMapping.put("@pm_p", "专项待办");
        fieldMapping.put("@ps_p", ""); //我的建议（前端为无名字的）
        fieldMapping.put("@psp_p", "通过（''）");
        fieldMapping.put("@psr_p", "未通过（''）");
        // 团队质量-本月模块
        fieldMapping.put("@qc_m_t_percentage", "团队本月-质量瑕疵率");
        fieldMapping.put("@qc_m_a", "团队本月-质量事故");
        fieldMapping.put("@qc_m_h", "团队本月-高风险");
        fieldMapping.put("@qc_m_t_mom_percentage", "团队本月-月环比变化率");
        fieldMapping.put("@qc_m_t_mom_trend", "团队本月-月环比变化趋势");
        // 处理效率-本月模块
        fieldMapping.put("@ap_t", "处理效率-全部单据时长");
        fieldMapping.put("@ap_t_urgent", "处理效率-加急单据时长");
        fieldMapping.put("@ap_t_mom_percentage", "处理效率-月环比");
        fieldMapping.put("@ap_t_mom_trend", "处理效率-月环比变化趋势");
        // 团队效率-上一个工作日
        fieldMapping.put("@ap_t_t", "团队效率-上日人均单量");
        fieldMapping.put("@ap_t_t_mom_percentage", "团队效率-周环比");
        fieldMapping.put("@ap_t_t_mom_trend", "团队效率-周环比趋势");
        // 团队建议-本年
        fieldMapping.put("@sp_t", "团队本年-总数量");
        fieldMapping.put("@sp_t_current", "团队本年-本月新增");
        fieldMapping.put("@sp_t_mom_percentage", "团队本年-月环比");
        fieldMapping.put("@sp_t_mom_trend", "团队本年-月变化趋势");
        // 团队建议-本月
        fieldMapping.put("@sp_m_p", "团队本月-通过");
        fieldMapping.put("@sp_m_w", "团队本月-评估中");
        fieldMapping.put("@sp_m_rate", "团队本月-采纳率");
        fieldMapping.put("@sp_m_mom_percentage", "团队本月-月环比");
        fieldMapping.put("@sp_m_mom_trend", "团队本月-月变化趋势");
        // 学习成长
        fieldMapping.put("@sg_c_t", "学习成长-资质逾期");
        fieldMapping.put("@sg_c_f_t", "学习成长-90天内到期");
        fieldMapping.put("@sg_p_mom_percentage", "学习成长-学习达标率");
        // 团队质量-本周
        fieldMapping.put("@qc_w_t_percentage", "团队本周-质量瑕疵率");
        fieldMapping.put("@qc_w_a", "团队本周-质量事故");
        fieldMapping.put("@qc_w_h", "团队本周-高风险");
        fieldMapping.put("@qc_w_t_mom_percentage", "团队本周-周环比变化率");
        fieldMapping.put("@qc_w_t_mom_trend", "团队本周-周环比变化趋势");
        // 审核组-本月
        fieldMapping.put("@qc_m_sh_percentage", "审核组-错误率");
        fieldMapping.put("@qc_m_sh_mom_percentage", "审核组-错误率-月环比变化率");
        fieldMapping.put("@qc_m_sh_mom_trend", "审核组-错误率-月环比变化趋势");
        fieldMapping.put("@ap_m_sh_c", "审核组-处理量");
        fieldMapping.put("@ap_m_sh_mom_percentage", "审核组-处理量-月环比变化率");
        fieldMapping.put("@ap_m_sh_mom_trend", "审核组-处理量-月环比变化趋势");
        fieldMapping.put("@sg_m_sh_c", "审核组-改善建议");
        // 稽核组-本月
        fieldMapping.put("@qc_m_jh_percentage", "稽核组-错误率");
        fieldMapping.put("@qc_m_jh_mom_percentage", "稽核组-错误率-月环比变化率");
        fieldMapping.put("@qc_m_jh_mom_trend", "稽核组-错误率-月环比变化趋势");
        fieldMapping.put("@ap_m_jh_c", "稽核组-处理量");
        fieldMapping.put("@ap_m_jh_mom_percentage", "稽核组-处理量-月环比变化率");
        fieldMapping.put("@ap_m_jh_mom_trend", "稽核组-处理量-月环比变化趋势");
        fieldMapping.put("@sg_m_jh_c", "稽核组-改善建议");
        fieldMapping.put("@qc_m_jh_mom_percentage", "稽核组-质量抽检完成率");
        // 综合组-本月
        fieldMapping.put("@qc_m_zh_i", "综合组-标准评估未完成");
        fieldMapping.put("@qc_m_zh_t", "综合组-标准评估全部");
        fieldMapping.put("@qc_m_zh_mom_percentage", "综合组-标准评估-月环比变化率");
        fieldMapping.put("@qc_m_zh_mom_trend", "综合组-标准评估-月环比变化趋势");
        fieldMapping.put("@tc_m_zh_i", "综合组-培训管理未完成");
        fieldMapping.put("@tc_m_zh_t", "综合组-培训管理全部");
        fieldMapping.put("@qi_m_zh_mom_percentage", "综合组-质量抽检完成率");
        fieldMapping.put("@si_m_zh_mom_percentage", "综合组-体系检核完成率");
        // 遍历原始数据，进行字段名转换
        for (Map.Entry<String, Object> entry : rawData.entrySet()) {
            String originalKey = entry.getKey();
            Object value = entry.getValue();

            // 如果存在映射关系，使用中文名称；否则保留原名称
            String convertedKey = fieldMapping.getOrDefault(originalKey, originalKey);
            converted.put(convertedKey, value);
        }

        return converted;
    }

    @Override
    public void callGetFirstpageTeamAuto() {
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{call getFirstpage_Team_Auto()}")) {
            callableStatement.execute();
            log.info("调用存储过程 getFirstpage_Team_Auto 成功");
        } catch (SQLException e) {
            log.error("调用存储过程 getFirstpage_Team_Auto 失败", e);
            throw new ServiceException("调用存储过程 getFirstpage_Team_Auto 失败：" + e.getMessage());
        }
    }
}
