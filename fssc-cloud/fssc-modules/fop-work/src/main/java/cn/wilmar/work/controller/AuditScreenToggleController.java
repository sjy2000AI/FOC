package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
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
import cn.wilmar.work.domain.AuditScreenToggle;
import cn.wilmar.work.service.IAuditScreenToggleService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审核结果界面切换Controller
 * 
 * @author kongjie
 * @date 2024-01-29
 */
@Api("审核结果界面切换")
@RestController
@RequestMapping("/auditScreenToggle")
public class AuditScreenToggleController extends BaseController
{
    @Autowired
    private IAuditScreenToggleService auditScreenToggleService;

    @ApiOperation("查询列表")
//    @RequiresPermissions("work:auditScreenToggle:list")
    @GetMapping("/list")
    public TableDataInfo list(AuditScreenToggle auditScreenToggle)
    {
        startPage();
        List<AuditScreenToggle> list = auditScreenToggleService.selectAuditScreenToggleList(auditScreenToggle);
        return getDataTable(list);
    }

    @ApiOperation("导出列表")
    @RequiresPermissions("work:auditScreenToggle:export")
    @FopLog(title = "审核结果界面切换", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AuditScreenToggle auditScreenToggle)
    {
        long count = auditScreenToggleService.selectAuditScreenToggleCount(auditScreenToggle);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<AuditScreenToggle> list = auditScreenToggleService.selectAuditScreenToggleList(auditScreenToggle);
        ExcelUtil<AuditScreenToggle> util = new ExcelUtil<AuditScreenToggle>(AuditScreenToggle.class);
        util.exportExcel(response, list, "审核结果界面切换数据");
    }

    @ApiOperation("获取详细信息")
//    @RequiresPermissions("work:auditScreenToggle:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(auditScreenToggleService.selectAuditScreenToggleById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:auditScreenToggle:add")
    @FopLog(title = "审核结果界面切换", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AuditScreenToggle auditScreenToggle)
    {
        return toAjax(auditScreenToggleService.saveOrUpdate(auditScreenToggle));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:auditScreenToggle:edit")
    @FopLog(title = "审核结果界面切换", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AuditScreenToggle auditScreenToggle)
    {
        boolean b = false;
        String msg = null;
        try{
            b = auditScreenToggleService.saveOrUpdate(auditScreenToggle);
            if (b) {
                msg = "修改成功";
            } else {
                msg = "修改失败, 原因：并发限制";
            }
            return toAjax(b, msg);
        } catch (Exception e) {
            b = false;
            msg = e.getMessage();
            return toAjax(b, msg);
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:auditScreenToggle:remove")
    @FopLog(title = "审核结果界面切换", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(auditScreenToggleService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<AuditScreenToggle> util = new ExcelUtil<>(AuditScreenToggle.class);
        util.importTemplateExcel(response, "审核结果界面切换数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "审核结果界面切换", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:auditScreenToggle:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<AuditScreenToggle> util = new ExcelUtil<>(AuditScreenToggle.class);
        List<AuditScreenToggle> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = auditScreenToggleService.importAuditScreenToggle(dataList, updateSupport, operName);
        return success(message);
    }
}
