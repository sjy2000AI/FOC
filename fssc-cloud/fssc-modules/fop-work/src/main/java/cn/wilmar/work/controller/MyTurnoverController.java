package cn.wilmar.work.controller;

import cn.wilmar.work.domain.EpmpendingTurnover;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.IPositionDescService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.RemoteFopSystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
 * EPM作业代办审批记录Controller
 * 作业待办审批记录与我的已办共用同一个新增，删除，修改的后端，所以此为拆出来的我的已办的新增，删除，修改
 *
 * @author lujunda
 * @date 2024-11-24
 */
@RestController
@RequestMapping("/MyTurnover")
public class MyTurnoverController extends BaseController {
    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IPositionDescService positionDescService;

    /**
     * 新增EPM作业代办审批记录
     */
    @RequiresPermissions("work:MyTurnover:add")
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EpmpendingTurnover epmpendingTurnover)
    {
        return toAjax(epmpendingTurnoverService.saveOrUpdate(epmpendingTurnover));
    }

    /**
     * 修改EPM作业代办审批记录
     */
//    @PreAuthorize("@ss.hasPermi('work:EpmpendingTurnover:edit')")
    @RequiresPermissions("work:MyTurnover:edit")
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EpmpendingTurnover epmpendingTurnover)
    {
        return toAjax(epmpendingTurnoverService.saveOrUpdate(epmpendingTurnover));
    }

    /**
     * 删除EPM作业代办审批记录
     */
    @RequiresPermissions("work:MyTurnover:remove")
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(epmpendingTurnoverService.removeBatchByIds(Arrays.asList(ids)));
    }


}
