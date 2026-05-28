package cn.wilmar.system.controller;

import cn.wilmar.system.domain.vo.RemoveLayoutVO;
import cn.wilmar.system.service.impl.LayoutService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.SysDept;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/layout")
public class LayoutController extends BaseController {
    @Autowired
    private LayoutService layoutService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    /**
     * 获取页面布局
     * @author kongjie
     */
    @GetMapping("/{layoutName}")
    public AjaxResult getLayout(@PathVariable("layoutName") String layoutName){
        String username = SecurityContextHolder.getUserName();
        LoginUser loginUser = remoteFopSystemService.getUserInfo(username, SecurityConstants.INNER).getData();
        String sqlStr = null;
        if (loginUser!=null) {
            SysUser sysUser = loginUser.getSysUser();
            if (sysUser!=null) {
                SysDept dept = sysUser.getDept();
                if (dept != null) {
                    sqlStr = "(" + dept.getAncestors() + "," + dept.getDeptId() + ")";
                }
            }
        }
        String layout = layoutService.getLayout(username, sqlStr, layoutName);
        return AjaxResult.success(layout);
    }

    @PostMapping("/personal/{layoutName}")
    public AjaxResult saveLayoutPersonal(@PathVariable("layoutName") String layoutName,@RequestBody String layoutStr){
        String username = SecurityUtils.getUsername();
        try {
            layoutService.saveLayoutPersonal(username,layoutName,layoutStr);
            return AjaxResult.success("布局保存成功");
        } catch (Exception e) {
            return AjaxResult.error("布局保存失败");
        }
    }

    @PostMapping("/dept/{layoutName}/{deptId}")
    public AjaxResult saveLayoutPersonal(@PathVariable("layoutName") String layoutName, @PathVariable("deptId") Long deptId, @RequestBody String layoutStr){
        String username = SecurityUtils.getUsername();
        try {
            layoutService.saveLayoutDept(username,layoutName,layoutStr,deptId);
            return AjaxResult.success("布局保存成功");
        } catch (Exception e) {
            return AjaxResult.error("布局保存失败");
        }
    }

    @ApiOperation("根据userName和layoutName删除数据")
    @PostMapping("/removelayout/{layoutName}")
    public AjaxResult removeByUserNameLayoutName(@PathVariable("layoutName") String layoutName){
        try {
            layoutService.removeByUserNameLayoutName(SecurityContextHolder.getUserName(), layoutName);
            return AjaxResult.success("布局删除成功");
        }catch (Exception e){
            return AjaxResult.error("布局删除失败");
        }
    }

}
