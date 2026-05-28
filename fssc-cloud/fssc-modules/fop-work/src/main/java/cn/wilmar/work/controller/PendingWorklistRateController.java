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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 工单待办-工单评分-评分Controller
 *
 * @author shijunyi
 * @date 2023-11-28
 */
@RestController
@RequestMapping("/workRate")
public class PendingWorklistRateController extends BaseController
{
    @Autowired
    private IPendingWorklistService pendingWorklistService;
    @Resource
    private RemoteFopSystemService remoteFopUserService;

    /**
     * 工单评分-查询
     */
//    @RequiresPermissions("work:worklist:")
    @GetMapping("/{workId}")
    public AjaxResult seaerch(@PathVariable Long workId)
    {
        return success(pendingWorklistService.selectPendingRateList(workId));
    }

    /**
     * 工单评分-增加
     */
//    @RequiresPermissions("work:worklist:")
    @FopLog(title = "工单待办-工单评分", businessType = BusinessType.INSERT)
    @PostMapping("/{workId}/{score}/{judge}")
    public AjaxResult add(@PathVariable Long workId, @PathVariable Integer score ,@PathVariable String  judge )
    {
        return toAjax(pendingWorklistService.addPendingRate(workId, score, judge));
    }

    /**
     * 工单评分-批量删除
     */
//    @RequiresPermissions("work:worklist:")
    @FopLog(title = "工单待办-工单评分", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(pendingWorklistService.deletePendingRateList(ids));
    }
}
