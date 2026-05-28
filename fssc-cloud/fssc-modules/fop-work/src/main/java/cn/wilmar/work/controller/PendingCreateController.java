package cn.wilmar.work.controller;

import cn.wilmar.work.domain.PendingWorklist;
import cn.wilmar.work.domain.PendingWorklistCopy;
import cn.wilmar.work.service.IPendingWorklistService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 我的发起Controller
 *
 * @author shijunyi
 * @date 2023-12-01
 */
@RestController
@RequestMapping("/create")
public class PendingCreateController extends BaseController
{
    @Autowired
    private IPendingWorklistService pendingWorklistService;
    @Resource
    private RemoteFopSystemService remoteFopUserService;

    /**
     * 查询我的发起列表
     */
    @RequiresPermissions("work:create:list")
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
            if (!ObjectUtils.isEmpty(user)){
                user=remoteFopUserService.getUserByUsername(userName,SecurityConstants.INNER).getData();
            }
            if (!"admin".equals(userName)){
                pendingWorklist.setCreateBy(user.getNickName());
            }
        } catch (Exception e) {
            logger.error("错误：",e);
        }
    }
    /**
     *
     * 导出我的发起列表
     */
    @RequiresPermissions("work:create:export")
    @FopLog(title = "工单待办-我的发起", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PendingWorklist pendingWorklist)
    {
        extracted(pendingWorklist);
        List<PendingWorklist> list = pendingWorklistService.selectPendingWorklistListNormal(pendingWorklist);
        ExcelUtil<PendingWorklist> util = new ExcelUtil<PendingWorklist>(PendingWorklist.class);
        util.exportExcel(response, list, "我的发起数据");
    }

    /**
     * 获取我的发起详细信息
     */
    @RequiresPermissions("work:create:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(pendingWorklistService.selectPendingWorklistById(id));
    }

    /**
     * 新增我的发起
     */
    @RequiresPermissions("work:create:add")
    @FopLog(title = "工单待办-我的发起", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PendingWorklist pendingWorklist)
    {
        pendingWorklist.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        pendingWorklist.setUpdateTime(DateUtils.getNowDate());
        return toAjax(pendingWorklistService.insertPendingWorklist(pendingWorklist));
    }

    /**
     * 修改我的发起
     */
    @RequiresPermissions("work:create:edit")
    @FopLog(title = "工单待办-我的发起", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PendingWorklist pendingWorklist)
    {
        pendingWorklist.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(pendingWorklistService.updatePendingWorklist(pendingWorklist));
    }

    /**
     * 删除我的发起
     */
    @RequiresPermissions("work:create:remove")
    @FopLog(title = "工单待办-我的发起", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(pendingWorklistService.deletePendingWorklistByIds(ids));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PendingWorklistCopy> util = new ExcelUtil<>(PendingWorklistCopy.class);
        util.importTemplateExcel(response, "会议待办数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "会议待办", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:create:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PendingWorklist> util = new ExcelUtil<>(PendingWorklist.class);
        List<PendingWorklist> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = pendingWorklistService.importPendingWorklist(dataList, updateSupport, operName);
        return success(message);
    }
}
