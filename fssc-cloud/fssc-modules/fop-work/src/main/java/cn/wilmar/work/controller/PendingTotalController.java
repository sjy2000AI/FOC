package cn.wilmar.work.controller;

import cn.wilmar.work.domain.PendingWorklist;
import cn.wilmar.work.service.IPendingWorklistService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.datascope.annotation.FopDataScope;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 工单汇总Controller
 *
 * @author shijunyi
 * @date 2023-12-01
 */
@RestController
@RequestMapping("/total")
public class PendingTotalController extends BaseController
{
    @Autowired
    private IPendingWorklistService pendingWorklistService;

    /**
     * 查询工单汇总列表
     */
    @RequiresPermissions("work:total:list")
    @GetMapping("/list")
    public TableDataInfo list(PendingWorklist pendingWorklist)
    {
        startPage();
        List<PendingWorklist> list = pendingWorklistService.selectPendingWorklistList(pendingWorklist);
        return getDataTable(list);
    }

    /**
     * 导出工单汇总列表
     */
    @RequiresPermissions("work:total:export")
    @FopLog(title = "工单待办-汇总", businessType = BusinessType.EXPORT)
    @FopDataScope(deptAlias = "d", userAlias = "u", model = "work")
    @PostMapping("/export")
    public void export(HttpServletResponse response, PendingWorklist pendingWorklist)
    {
        List<PendingWorklist> list = pendingWorklistService.selectPendingWorklistList(pendingWorklist);
        ExcelUtil<PendingWorklist> util = new ExcelUtil<PendingWorklist>(PendingWorklist.class);
        util.exportExcel(response, list, "工单汇总数据");
    }

    /**
     * 获取工单汇总详细信息
     */
    @RequiresPermissions("work:total:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(pendingWorklistService.selectPendingWorklistById(id));
    }

    /**
     * 新增工单汇总
     */
    @RequiresPermissions("work:total:add")
    @FopLog(title = "工单待办-汇总", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PendingWorklist pendingWorklist)
    {
        return toAjax(pendingWorklistService.insertPendingWorklist(pendingWorklist));
    }

    /**
     * 修改工单汇总
     */
    @RequiresPermissions("work:total:edit")
    @FopLog(title = "工单待办-汇总", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PendingWorklist pendingWorklist)
    {
        pendingWorklist.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(pendingWorklistService.updatePendingWorklist(pendingWorklist));
    }

    /**
     * 删除工单汇总
     */
    @RequiresPermissions("work:total:remove")
    @FopLog(title = "工单待办-汇总", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(pendingWorklistService.deletePendingWorklistByIds(ids));
    }

    /**
     * 一键汇报
     */
//    @RequiresPermissions("work:total:report")
    @FopLog(title = "工单待办-汇总", businessType = BusinessType.UPDATE)
    @PostMapping("/report")
    public AjaxResult oneClickReport()
    {
        return toAjax(pendingWorklistService .updatePendingWorklistByIds());
    }
}

