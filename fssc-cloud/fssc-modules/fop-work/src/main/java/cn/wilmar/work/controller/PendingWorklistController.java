package cn.wilmar.work.controller;

import cn.wilmar.work.domain.PendingWorklist;
import cn.wilmar.work.service.IPendingWorklistService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 我的工单Controller
 *
 * @author shijunyi
 * @date 2023-11-28
 */
@RestController
@RequestMapping("/worklist")
public class PendingWorklistController extends BaseController
{
    @Autowired
    private IPendingWorklistService pendingWorklistService;
    @Resource
    private RemoteFopSystemService remoteFopUserService;
    /**
     * 查询我的工单列表
     */
    @RequiresPermissions("work:worklist:list")
    @GetMapping("/list")
    public TableDataInfo list(PendingWorklist pendingWorklist)
    {
        extracted(pendingWorklist);
        startPage();
        List<PendingWorklist> list = pendingWorklistService.selectPendingWorklistListNormal(pendingWorklist);
        return getDataTable(list);
    }

    public void extracted(PendingWorklist pendingWorklist){
        String userName=SecurityUtils.getUsername();
        FopSysUser user=new FopSysUser();
        if (userName!=null){
            user=remoteFopUserService.getUserByUsername(userName,SecurityConstants.INNER).getData();
        }
        if (!"admin".equals(userName)){
            pendingWorklist.setExecutor(user.getNickName());
            return;
        }
    }

    /**
     * 获取“当前用户的工单待办总数”
     * @author kongjie
     */
    @GetMapping("/totalNum")
    public R<Long> getTotalNum()
    {
        PendingWorklist pendingWorklist = new PendingWorklist();
        extracted(pendingWorklist);
        startPage();
        List<PendingWorklist> list = pendingWorklistService.selectPendingWorklistListNew(pendingWorklist);
        return R.ok(getDataTable(list).getTotal());
    }

    /**
     * 导出我的工单列表
     */
    @RequiresPermissions("work:worklist:export")
    @FopLog(title = "工单待办-我的工单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PendingWorklist pendingWorklist)
    {
        extracted(pendingWorklist);
        List<PendingWorklist> list = pendingWorklistService.selectPendingWorklistListNormal(pendingWorklist);
        ExcelUtil<PendingWorklist> util = new ExcelUtil<PendingWorklist>(PendingWorklist.class);
        util.exportExcel(response, list, "我的工单数据");
    }



    /**
     * 获取我的工单详细信息
     */
    @RequiresPermissions("work:worklist:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(pendingWorklistService.selectPendingWorklistById(id));
    }

    /**
     * 新增我的工单
     */
    @RequiresPermissions("work:worklist:add")
    @FopLog(title = "工单待办-我的工单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PendingWorklist pendingWorklist)
    {
        pendingWorklist.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(pendingWorklistService.insertPendingWorklist(pendingWorklist));
    }

    /**
     * 修改我的工单
     */
    @RequiresPermissions("work:worklist:edit")
    @FopLog(title = "工单待办-我的工单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PendingWorklist pendingWorklist)
    {
        pendingWorklist.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(pendingWorklistService.updatePendingWorklist(pendingWorklist));
    }

    /**
     * 删除我的工单
     */
    @RequiresPermissions("work:worklist:remove")
    @FopLog(title = "工单待办-我的工单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(pendingWorklistService.deletePendingWorklistByIds(ids));
    }


}
