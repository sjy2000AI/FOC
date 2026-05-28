package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.PerformanceStd;
import cn.wilmar.work.domain.PerformanceTarget;
import cn.wilmar.work.service.IPerformanceStdService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 标准单设置Controller
 * 
 * @author lujunda
 * @date 2026-04-16
 */
@Api("标准单设置")
@RestController
@RequestMapping("/PerformanceStd")
public class PerformanceStdController extends BaseController
{
    @Autowired
    private IPerformanceStdService performanceStdService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private ObjectMapper objectMapper;

    private void fillDeptFromCurrentUser(PerformanceStd performanceStd) {
        if (performanceStd == null) {
            return;
        }
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        FopSysUser user = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        if (user != null && StringUtils.isNotEmpty(user.getMyDept())) {
            performanceStd.setDept(user.getMyDept());
        }
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("work:PerformanceStd:list")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceStd performanceStd)
    {
        startPage();
        List<PerformanceStd> list = performanceStdService.selectPerformanceStdList(performanceStd);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:PerformanceStd:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceStdService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:PerformanceStd:export")
    @Log(title = "标准单设置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceStd performanceStd)
    {
        List<PerformanceStd> list = performanceStdService.selectPerformanceStdList(performanceStd);
        ExcelUtil<PerformanceStd> util = new ExcelUtil<PerformanceStd>(PerformanceStd.class);
        util.exportExcel(response, list, "标准单设置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:PerformanceStd:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceStdService.selectPerformanceStdById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:PerformanceStd:add")
    @Log(title = "标准单设置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceStd performanceStd)
    {
        fillDeptFromCurrentUser(performanceStd);
        return toAjax(performanceStdService.saveOrUpdateWithDateSplit(performanceStd));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:PerformanceStd:edit")
    @Log(title = "标准单设置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceStd performanceStd)
    {
        try{
            fillDeptFromCurrentUser(performanceStd);
            boolean b = performanceStdService.saveOrUpdateWithDateSplit(performanceStd);
            return toAjax(b);
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:PerformanceStd:remove")
    @Log(title = "标准单设置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceStdService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("提交标准单和绩效目标数据")
    @RequiresPermissions("work:PerformanceStd:edit")
    @Log(title = "标准单设置", businessType = BusinessType.UPDATE)
    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody JsonNode request)
    {
        try {
            JsonNode stdNode = request == null ? null : request.get("stdList");
            JsonNode targetNode = request == null ? null : request.get("targetList");

            List<PerformanceStd> stdList = (stdNode == null || stdNode.isNull())
                ? null
                : objectMapper.convertValue(stdNode, new TypeReference<List<PerformanceStd>>() {});

            List<PerformanceTarget> targetList = (targetNode == null || targetNode.isNull())
                ? null
                : objectMapper.convertValue(targetNode, new TypeReference<List<PerformanceTarget>>() {});

            String msg = performanceStdService.submitPerformanceData(stdList, targetList);
            return AjaxResult.success(msg);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PerformanceStd> util = new ExcelUtil<>(PerformanceStd.class);
        util.importTemplateExcel(response, "标准单设置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "标准单设置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:PerformanceStd:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PerformanceStd> util = new ExcelUtil<>(PerformanceStd.class);
        List<PerformanceStd> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = performanceStdService.importPerformanceStd(dataList, updateSupport, operName);
        return success(message);
    }
}
