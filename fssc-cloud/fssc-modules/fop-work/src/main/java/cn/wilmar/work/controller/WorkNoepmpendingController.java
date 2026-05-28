package cn.wilmar.work.controller;

import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.WorkNoepmpending;
import cn.wilmar.work.service.IWorkNoepmpendingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 非作业代办Controller
 * 
 * @author KongJie
 * @date 2023-09-12
 */
@RestController
@RequestMapping("/noepmpending")
public class WorkNoepmpendingController extends BaseController
{
    @Autowired
    private IWorkNoepmpendingService workNoepmpendingService;

    /**
     * 查询非作业代办列表
     */
//    @RequiresPermissions("work:noepmpending:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkNoepmpending workNoepmpending)
    {
        startPage();
        List<WorkNoepmpending> list = workNoepmpendingService.selectWorkNoepmpendingList(workNoepmpending);
        return getDataTable(list);
    }

    /**
     * 导出非作业代办列表
     */
    @RequiresPermissions("work:noepmpending:export")
    @FopLog(title = "非作业待办", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkNoepmpending workNoepmpending)
    {
        List<WorkNoepmpending> list = workNoepmpendingService.selectWorkNoepmpendingList(workNoepmpending);
        ExcelUtil<WorkNoepmpending> util = new ExcelUtil<>(WorkNoepmpending.class);
        util.exportExcel(response, list, "非作业代办数据");
    }

    /**
     * 获取非作业代办详细信息
     */
//    @RequiresPermissions("work:noepmpending:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(workNoepmpendingService.selectWorkNoepmpendingById(id));
    }

    /**
     * 新增非作业代办
     */
    @RequiresPermissions("work:noepmpending:add")
    @FopLog(title = "非作业待办", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkNoepmpending workNoepmpending)
    {
        return toAjax(workNoepmpendingService.insertWorkNoepmpending(workNoepmpending));
    }

    /**
     * 修改非作业代办
     */
    @RequiresPermissions("work:noepmpending:edit")
    @FopLog(title = "非作业待办", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkNoepmpending workNoepmpending)
    {
        return toAjax(workNoepmpendingService.updateWorkNoepmpending(workNoepmpending));
    }

    /**
     * 删除非作业代办
     */
    @RequiresPermissions("work:noepmpending:remove")
    @FopLog(title = "非作业待办", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(workNoepmpendingService.deleteWorkNoepmpendingByIds(ids));
    }
}
