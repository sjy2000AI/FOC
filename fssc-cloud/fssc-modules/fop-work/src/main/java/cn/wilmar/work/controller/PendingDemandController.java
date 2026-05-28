package cn.wilmar.work.controller;

import cn.wilmar.work.domain.PendingWorklist;
import cn.wilmar.work.service.IPendingWorklistService;
import com.ruoyi.common.core.constant.SecurityConstants;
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
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 我的需求Controller
 *
 * @author shijunyi
 * @date 2023-12-01
 */
@RestController
@RequestMapping("/demand")
public class PendingDemandController extends BaseController
{
    @Autowired
    private IPendingWorklistService pendingWorklistService;
    @Resource
    private RemoteFopSystemService remoteFopUserService;
    /**
     * 查询我的需求列表
     */
    @RequiresPermissions("work:demand:list")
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
        try {
            if (!ObjectUtils.isEmpty(userName)){
                user=remoteFopUserService.getUserByUsername(userName, SecurityConstants.INNER).getData();
            }
            if (!"admin".equals(userName)){
                pendingWorklist.setDemander(user.getNickName());
            }
        } catch (Exception e) {
            logger.error("错误：",e);
        }
    }
    /**
     * 导出我的需求列表
     */
    @RequiresPermissions("work:demand:export")
    @FopLog(title = "工单待办-我的需求", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PendingWorklist pendingWorklist)
    {
        extracted(pendingWorklist);
        List<PendingWorklist> list = pendingWorklistService.selectPendingWorklistListNormal(pendingWorklist);
        ExcelUtil<PendingWorklist> util = new ExcelUtil<PendingWorklist>(PendingWorklist.class);
        util.exportExcel(response, list, "我的需求数据");
    }

    /**
     * 获取我的需求详细信息
     */
    @RequiresPermissions("work:demand:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(pendingWorklistService.selectPendingWorklistById(id));
    }

    /**
     * 新增我的需求
     */
    @RequiresPermissions("work:demand:add")
    @FopLog(title = "工单待办-我的需求", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PendingWorklist pendingWorklist)
    {
        return toAjax(pendingWorklistService.insertPendingWorklist(pendingWorklist));
    }

    /**
     * 修改我的需求
     */
    @RequiresPermissions("work:demand:edit")
    @FopLog(title = "工单待办-我的需求", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PendingWorklist pendingWorklist)
    {
        pendingWorklist.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(pendingWorklistService.updatePendingWorklist(pendingWorklist));
    }

    /**
     * 删除我的需求
     */
    @RequiresPermissions("work:demand:remove")
    @FopLog(title = "工单待办-我的需求", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(pendingWorklistService.deletePendingWorklistByIds(ids));
    }
}
