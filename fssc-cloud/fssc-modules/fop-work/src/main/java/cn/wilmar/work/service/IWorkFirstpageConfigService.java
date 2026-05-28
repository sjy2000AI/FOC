package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.WorkFirstpageConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 首页展示卡片配置Service接口
 * 
 * @author lujunda
 * @date 2026-04-15
 */
public interface IWorkFirstpageConfigService extends IService<WorkFirstpageConfig>
{

    /**
     * 查询用户任务列表
     *
     * @param userMypost 用户岗位
     * @return 首页展示卡片配置集合
     */
    List<WorkFirstpageConfig> selectUserTaskList(String userMypost);

    /**
     * 获取用户首页展示数据（调用存储过程）
     *
     * @param myDept 部门
     * @param myPost 岗位
     * @param userCode 用户编码
     * @param userName 用户名
     * @return 首页展示数据
     */
    public Map<String, Object> getHomeData(String myDept, String myTeam, String myPost, String userCode, String userName);

    /**
     * 获取团队任务预警数据列表（调用存储过程）
     *
     * @param myDept 部门
     * @param myTeam 组别
     * @param myPost 岗位
     * @param userCode 用户编码
     * @param userName 用户名
     * @return 团队任务预警列表（标准字段：name/count）
     */
    List<Map<String, Object>> getTeamTaskWarnRiskList(String myDept, String myTeam, String myPost, String userCode, String userName);

    /**
     * 查询用户队表现列表
     *
     * @param userMypost 用户岗位
     * @return 首页展示卡片配置集合
     */
    List<WorkFirstpageConfig> selectTeamPerList(String userMypost);

    /**
     * 刷新首页「团队表现」等聚合数据（调用存储过程 getFirstpage_Team_Auto）。
     * 由定时任务触发，建议每日晚间与次日凌晨各执行一次。
     */
    void callGetFirstpageTeamAuto();

    /**
     * 查询团队任务管理配置列表
     *
     * @param userMypost 用户岗位
     * @return 首页展示卡片配置集合
     */
    List<WorkFirstpageConfig> selectTeamTaskManageList(String userMypost);

    /**
     * 获取团队任务管理数据列表（调用存储过程）
     *
     * @param myDept 部门
     * @param myTeam 组别
     * @param myPost 岗位
     * @param userCode 用户编码
     * @param userName 用户名
     * @return 团队任务管理数据列表（存储过程输出列）
     */
    List<Map<String, Object>> getTeamTaskManageList(String myDept, String myTeam, String myPost, String userCode, String userName);
}
