package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.system.domain.ProjectInfoFile;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.annotation.Logical;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.system.domain.ProInfo;
import cn.wilmar.system.service.IProInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 机器人监控平台Controller
 * 
 * @author lujunda
 * @date 2024-12-02
 */
@Api("机器人监控平台")
@RestController
@RequestMapping("/proMonitor")
public class ProInfoController extends BaseController
{
    @Autowired
    private IProInfoService proInfoService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:proMonitor:list")
    @GetMapping("/list")
    public TableDataInfo list(ProInfo proInfo)
    {
        startPage();
        List<ProInfo> list = proInfoService.selectProInfoList(proInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:proMonitor:query")
    @GetMapping(value = "/{projectId}")
    public AjaxResult getInfo(@PathVariable("projectId") String projectId)
    {
        return success(proInfoService.selectProInfoByProjectId(projectId));
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:proMonitor:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(proInfoService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:proMonitor:export")
    @Log(title = "机器人监控平台", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ProInfo proInfo)
    {
        List<ProInfo> list = proInfoService.selectProInfoList(proInfo);
        ExcelUtil<ProInfo> util = new ExcelUtil<ProInfo>(ProInfo.class);
        util.exportExcel(response, list, "机器人监控平台数据");
    }



    @ApiOperation("新增")
    @RequiresPermissions("system:proMonitor:add")
    @Log(title = "机器人监控平台", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ProInfo proInfo)
    {
        return toAjax(proInfoService.insertProInfo(proInfo));
    }

    @ApiOperation("修改")
    //两个权限有其中之一就可以使用
    @RequiresPermissions(value = {"system:proMonitor:scheManage", "system:proMonitor:edit"}, logical = Logical.OR)
    @Log(title = "机器人监控平台", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ProInfo proInfo)
    {
        return toAjax(proInfoService.updateProInfo(proInfo));
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:proMonitor:remove")
    @Log(title = "机器人监控平台", businessType = BusinessType.DELETE)
	@DeleteMapping("/{projectIds}")
    public AjaxResult remove(@PathVariable String[] projectIds)
    {
//        return toAjax(proInfoService.removeBatchByIds(Arrays.asList(projectIds)));
        return toAjax(proInfoService.deleteProInfoByProjectIds(projectIds));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ProInfo> util = new ExcelUtil<>(ProInfo.class);
        util.importTemplateExcel(response, "机器人监控平台数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "机器人监控平台", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:proMonitor:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ProInfo> util = new ExcelUtil<>(ProInfo.class);
        List<ProInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = proInfoService.importProInfo(dataList, updateSupport, operName);
        return success(message);
    }

    // 文件上传接口
    @PostMapping("fileAdd")
    public R<?> fileSave (@RequestBody List<ProjectInfoFile> proInfoFiles) {
        proInfoService.addFile(proInfoFiles);
        return R.ok();
    }

    /**
     * 文件删除
     */
    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
        proInfoService.delFile(id);
        return R.ok();
    }

    /**
     *获取全量项目名称和项目code
     */
    @GetMapping("/getprojects")
    public AjaxResult getProjects() {
        List<ProInfo> proInfos = proInfoService.list();
        List<Map<String, Object>> projectNameCodes = proInfos.stream()
                .map(proInfo -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("projectName", proInfo.getProjectName());
                    map.put("projectCode", proInfo.getProjectCode());
                    return map;
                })
                .collect(Collectors.toList());
        return AjaxResult.success(projectNameCodes);
    }

    /**
     * 动态执行SQL语句，获取项目对应轮次信息
     */
    @GetMapping("/listSelectProInfo")
    public AjaxResult listSelectProInfo(@RequestParam String transactionDtName,
                                        @RequestParam String transactionIdName,
                                        @RequestParam String transactionNumber) {
        List<Map<String, Object>> result = proInfoService.listSelectProInfo(transactionDtName, transactionIdName, transactionNumber);
        if (result == null || result.isEmpty()) {
            return AjaxResult.error("未查询到相关数据");
        }
        return AjaxResult.success(result);
    }

    /**
     * 动态执行SQL语句，获取项目对应轮次信息的详细信息
     */
    @GetMapping("/listSelectNodeDetail")
    public AjaxResult listSelectNodeDetail(@RequestParam String projectName) {
        List<Map<String, Object>> result = proInfoService.listSelectNodeDetail(projectName);
        if (result == null || result.isEmpty()) {
            return AjaxResult.error("未查询到相关数据");
        }
        logger.info("listSelectNodeDetail result:{}", result);
        return AjaxResult.success(result);
    }

    /**
     * 提交用户维护数据
     */
    @ApiOperation("提交用户维护数据")
    @RequiresPermissions("system:proMonitor:UserMaintain")
    @Log(title = "机器人监控平台", businessType = BusinessType.UPDATE)
    @PostMapping("/submitUserMaintain")
    public AjaxResult submitUserMaintain(@RequestBody Map<String, Object> data) {
        String transactionDtName = (String) data.get("transactionDtName");
        String transactionIdName = (String) data.get("transactionIdName");
        String transactionNumber = (String) data.get("transactionNumber");
        List<Map<String, Object>> nodeData = (List<Map<String, Object>>) data.get("nodeData");

        boolean result = proInfoService.submitUserMaintain(transactionDtName, transactionIdName, transactionNumber, nodeData);
        if (result) {
            return AjaxResult.success("更新成功");
        } else {
            return AjaxResult.error("更新失败");
        }
    }

}
