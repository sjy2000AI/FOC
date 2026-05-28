package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.system.service.ISysUserService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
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
import cn.wilmar.system.domain.SysUserNotice;
import cn.wilmar.system.service.ISysUserNoticeService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 个人公告Controller
 * 
 * @author lujunda
 * @date 2026-04-14
 */
@Api("个人公告")
@RestController
@RequestMapping("/SysUserNotice")
public class SysUserNoticeController extends BaseController
{
    @Autowired
    private ISysUserNoticeService sysUserNoticeService;

    @Autowired
    private ISysUserService userService;
    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(SysUserNotice sysUserNotice)
    {
        startPage();
        List<SysUserNotice> list = sysUserNoticeService.selectSysUserNoticeList(sysUserNotice);
        return getDataTable(list);
    }

    @ApiOperation("新增")
    @Log(title = "个人公告", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysUserNotice sysUserNotice)
    {
        return toAjax(sysUserNoticeService.saveOrUpdate(sysUserNotice));
    }

    @ApiOperation("修改")
    @Log(title = "个人公告", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysUserNotice sysUserNotice)
    {
        try{
            boolean b = sysUserNoticeService.updateById(sysUserNotice);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "个人公告", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(sysUserNoticeService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("标记公告为已读")
    @PutMapping("/markAsRead/{noticeId}")
    public AjaxResult markAsRead(@PathVariable Long noticeId)
    {
        try {
            String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
            FopSysUser fopSysUser = userService.selectUserByUserName(userName);
            if (fopSysUser == null) {
                return error("未找到当前登录用户信息");
            }
            sysUserNoticeService.markAsRead(fopSysUser.getUserCode(), noticeId);
            return success();
        } catch (Exception e) {
            return error("标记已读失败：" + e.getMessage());
        }
    }
}
