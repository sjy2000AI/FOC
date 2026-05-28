package cn.wilmar.work.controller;

import cn.wilmar.work.util.SsoUtil;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.WorkNpending;
import cn.wilmar.work.service.IWorkNpendingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 其他作业代办Controller
 * 
 * @author KongJie
 * @date 2023-09-11
 */
@RestController
@RequestMapping("/npending")
@Api
public class WorkNpendingController extends BaseController
{
    @Autowired
    private IWorkNpendingService workNpendingService;

    /**
     * 查询其他作业代办列表
     */
//    @RequiresPermissions("work:npending:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkNpending workNpending)
    {
        startPage();
        List<WorkNpending> list = workNpendingService.selectWorkNpendingList(workNpending);
        return getDataTable(list);
    }

    /**
     * 导出其他作业代办列表
     */
    @RequiresPermissions("work:npending:export")
    @FopLog(title = "其他作业待办", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkNpending workNpending)
    {
        List<WorkNpending> list = workNpendingService.selectWorkNpendingList(workNpending);
        ExcelUtil<WorkNpending> util = new ExcelUtil<>(WorkNpending.class);
        util.exportExcel(response, list, "其他作业代办数据");
    }

    /**
     * 获取其他作业代办详细信息
     */
//    @RequiresPermissions("work:npending:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(workNpendingService.selectWorkNpendingById(id));
    }

    /**
     * 新增其他作业代办
     */
    @RequiresPermissions("work:npending:add")
    @FopLog(title = "其他作业待办", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkNpending workNpending)
    {
        return toAjax(workNpendingService.insertWorkNpending(workNpending));
    }

    /**
     * 修改其他作业代办
     */
    @RequiresPermissions("work:npending:edit")
    @FopLog(title = "其他作业待办", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkNpending workNpending)
    {
        return toAjax(workNpendingService.updateWorkNpending(workNpending));
    }

    /**
     * 删除其他作业代办
     */
    @RequiresPermissions("work:npending:remove")
    @FopLog(title = "其他作业待办", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(workNpendingService.deleteWorkNpendingByIds(ids));
    }

    /**
     * TODO 根据用户名获取带有token的sso跳转url
     * @author KongJie
     */
    @ApiOperation("根据用户名获取带有token的sso跳转url")
    @GetMapping("/SsoTokenUrl")
    public AjaxResult getSsoTokenUrl(){
        try {
            String ssoUrl = SsoUtil.getSSOUrl("zhanliangliang");
            return AjaxResult.success(ssoUrl);
        } catch (Exception e) {
            return AjaxResult.error("用户认证失败");
        }
    }
}
