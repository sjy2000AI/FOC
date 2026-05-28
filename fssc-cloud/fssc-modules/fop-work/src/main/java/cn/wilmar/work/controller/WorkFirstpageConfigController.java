package cn.wilmar.work.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import cn.wilmar.work.domain.WorkFirstpageConfig;
import cn.wilmar.work.service.IWorkFirstpageConfigService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 首页展示卡片配置Controller
 * 
 * @author lujunda
 * @date 2026-04-15
 */
@Api("首页展示卡片配置")
@RestController
@RequestMapping("/firstpageConfig")
public class WorkFirstpageConfigController extends BaseController
{
    @Autowired
    private IWorkFirstpageConfigService workFirstpageConfigService;

    @ApiOperation("获取用户任务列表")
    @GetMapping("/userTasks")
    public TableDataInfo<WorkFirstpageConfig> getUserTaskList(@RequestParam(value = "userMypost", required = false) String userMypost)
    {
        startPage();
        List<WorkFirstpageConfig> list = workFirstpageConfigService.selectUserTaskList(userMypost);
        return getDataTable(list);
    }

    @ApiOperation("获取用户团队表现列表")
    @GetMapping("/teamPer")
    public TableDataInfo<WorkFirstpageConfig> getTeamPerList(@RequestParam(value = "userMypost", required = false) String userMypost)
    {
        startPage();
        List<WorkFirstpageConfig> list = workFirstpageConfigService.selectTeamPerList(userMypost);
        return getDataTable(list);
    }

    @ApiOperation("获取团队任务管理配置列表")
    @GetMapping("/teamTaskManage")
    public TableDataInfo<WorkFirstpageConfig> getTeamTaskManageList(@RequestParam(value = "userMypost", required = false) String userMypost)
    {
        startPage();
        List<WorkFirstpageConfig> list = workFirstpageConfigService.selectTeamTaskManageList(userMypost);
        return getDataTable(list);
    }

    @ApiOperation("获取用户首页展示数据")
    @PostMapping("/getHomeData")
    public AjaxResult getHomeData(@RequestBody Map<String, Object> params)
    {
        try {
            String myDept = (String) params.get("myDept");
            String myTeam = (String) params.get("myTeam");
            String myPost = (String) params.get("myPost");
            String userCode = (String) params.get("userCode");
            String userName = (String) params.get("userName");

            Map<String, Object> result = workFirstpageConfigService.getHomeData(myDept, myTeam, myPost, userCode, userName);
            return success(result);
        } catch (Exception e) {
            return error("获取首页数据失败：" + e.getMessage());
        }
    }

    @ApiOperation("获取团队任务预警数据列表")
    @PostMapping("/getTeamTaskWarnRisk")
    public AjaxResult getTeamTaskWarnRisk(@RequestBody Map<String, Object> params)
    {
        try
        {
            String myDept = (String) params.get("myDept");
            String myTeam = (String) params.get("myTeam");
            String myPost = (String) params.get("myPost");
            String userCode = (String) params.get("userCode");
            String userName = (String) params.get("userName");

            List<Map<String, Object>> list = workFirstpageConfigService.getTeamTaskWarnRiskList(myDept, myTeam, myPost, userCode, userName);
            return success(list);
        }
        catch (Exception e)
        {
            return error("获取团队任务预警数据失败：" + e.getMessage());
        }
    }

    @ApiOperation("获取团队任务管理数据列表")
    @PostMapping("/getTeamTaskManageData")
    public AjaxResult getTeamTaskManageData(@RequestBody Map<String, Object> params)
    {
        try
        {
            String myDept = (String) params.get("myDept");
            String myTeam = (String) params.get("myTeam");
            String myPost = (String) params.get("myPost");
            String userCode = (String) params.get("userCode");
            String userName = (String) params.get("userName");

            List<Map<String, Object>> list = workFirstpageConfigService.getTeamTaskManageList(myDept, myTeam, myPost, userCode, userName);
            return success(list);
        }
        catch (Exception e)
        {
            return error("获取团队任务管理数据失败：" + e.getMessage());
        }
    }
}
