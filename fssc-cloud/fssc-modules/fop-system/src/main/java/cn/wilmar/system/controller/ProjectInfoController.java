package cn.wilmar.system.controller;

import cn.wilmar.system.domain.ProjectInfo;
import cn.wilmar.system.domain.SysUserInfo;
import cn.wilmar.system.domain.vo.UploadFileVo;
import cn.wilmar.system.service.IProjectInfoService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * RPA机器人监控平台Controller
 *
 * @author KongJie
 * @date 2023-09-15
 */
@RestController
@RequestMapping("/RpaMonitor")
public class ProjectInfoController extends BaseController
{
    @Autowired
    private IProjectInfoService projectInfoService;

    /**
     * 查询RPA机器人监控平台列表
     */
    @RequiresPermissions("monitor:RpaMonitor:list")
    @GetMapping("/list")
    public TableDataInfo list(ProjectInfo projectInfo)
    {
        startPage();
        List<ProjectInfo> list = projectInfoService.selectProjectInfoList(projectInfo);
        return getDataTable(list);
    }

    /**
     * 导出RPA机器人监控平台列表
     */
    @RequiresPermissions("monitor:RpaMonitor:export")
    @Log(title = "RPA机器人监控平台", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ProjectInfo projectInfo)
    {
        List<ProjectInfo> list = projectInfoService.selectProjectInfoList(projectInfo);
        ExcelUtil<ProjectInfo> util = new ExcelUtil<ProjectInfo>(ProjectInfo.class);
        util.exportExcel(response, list, "RPA机器人监控平台数据");
    }

    /**
     * 获取RPA机器人监控平台详细信息
     */
    @RequiresPermissions("monitor:RpaMonitor:query")
    @GetMapping(value = "/{projectId}")
    public AjaxResult getInfo(@PathVariable("projectId") Long projectId)
    {
        return success(projectInfoService.selectProjectInfoByProjectId(projectId));
    }

    /**
     * 新增RPA机器人监控平台
     */
    @RequiresPermissions("monitor:RpaMonitor:add")
    @Log(title = "RPA机器人监控平台", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ProjectInfo projectInfo)
    {
        return toAjax(projectInfoService.insertProjectInfo(projectInfo));
    }

    /**
     * 修改RPA机器人监控平台
     */
    @RequiresPermissions("monitor:RpaMonitor:edit")
    @Log(title = "RPA机器人监控平台", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ProjectInfo projectInfo)
    {
        return toAjax(projectInfoService.updateProjectInfo(projectInfo));
    }

    /**
     * 删除RPA机器人监控平台
     */
    @RequiresPermissions("monitor:RpaMonitor:remove")
    @Log(title = "RPA机器人监控平台", businessType = BusinessType.DELETE)
    @DeleteMapping("/{projectIds}")
    public AjaxResult remove(@PathVariable String[] projectIds)
    {
        return toAjax(projectInfoService.deleteProjectInfoByProjectIds(projectIds));
    }

    @Log(title = "RPA机器人监控平台", businessType = BusinessType.DELETE)
    @GetMapping("/run/{projectId}")
    public AjaxResult run(@PathVariable Long projectId)
    {
        return AjaxResult.success("正在开始运行RPA机器人(测试): "+projectId);
    }

    /**
     * 上传文档
     * @author kongjie
     */
    @Log(title = "RPA机器人监控平台", businessType = BusinessType.UPDATE)
    @PostMapping("/uploadDoc")
    public AjaxResult uploadDoc(@RequestBody List<UploadFileVo> uploadFileVoList)
    {
        if (uploadFileVoList.size() > 0){
            projectInfoService.updateFileUrl(uploadFileVoList);
            return AjaxResult.success("文件上传成功");
        }
        else{
            return AjaxResult.error("上传数组不得为空");
        }
    }

    /**
     * TODO 删除一条指定的文档记录（根据文档记录id）
     * @author KongJie
     */
    @Log(title = "RPA机器人监控平台", businessType = BusinessType.DELETE)
    @DeleteMapping("/delFile/{id}")
    public AjaxResult removeFile(@PathVariable Long id)
    {
        return toAjax(projectInfoService.deleteFileById(id));
    }

    /**
     * RPA需求转化为项目
     * @author KongJie
     */
    @PostMapping("/trans/{idList}")
    public AjaxResult transForm(@RequestBody ProjectInfo projectInfo, @PathVariable String idList){
        projectInfoService.transForm(projectInfo, idList);
        return null;
    }

    /**
     * RPA需求转化为项目(正式页面)
     * @author lujunda
     */
    @PostMapping("/tranDemand/{idList}")
    public AjaxResult transFormDemand(@RequestBody ProjectInfo projectInfo, @PathVariable String idList){
        projectInfoService.transFormDemand(projectInfo, idList);
        return null;
    }
}
