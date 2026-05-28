package cn.wilmar.system.controller;

import cn.wilmar.system.domain.SystemLink;
import cn.wilmar.system.domain.WorkSysteminfo;
import cn.wilmar.system.domain.vo.SystemPostVo;
import cn.wilmar.system.service.IWorkSysteminfoService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * 外联系统信息维护Controller
 * 
 * @author KongJie
 * @date 2023-09-07
 */
@RestController
@RequestMapping("/systeminfo")
public class WorkSysteminfoController extends BaseController
{
    @Autowired
    private IWorkSysteminfoService workSysteminfoService;

    /**
     * 查询外联系统信息维护列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WorkSysteminfo workSysteminfo)
    {
//        startPage();
        List<WorkSysteminfo> list = workSysteminfoService.selectWorkSysteminfoList(workSysteminfo);
        return getDataTable(list);
    }

    /**
     * 导出外联系统信息维护列表
     */
    @RequiresPermissions("work:systeminfo:export")
    @Log(title = "外联系统信息维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkSysteminfo workSysteminfo)
    {
        List<WorkSysteminfo> list = workSysteminfoService.selectWorkSysteminfoList(workSysteminfo);
        ExcelUtil<WorkSysteminfo> util = new ExcelUtil<WorkSysteminfo>(WorkSysteminfo.class);
        util.exportExcel(response, list, "外联系统信息维护数据");
    }

    /**
     * 获取外联系统信息维护详细信息
     */
    @RequiresPermissions("work:systeminfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(workSysteminfoService.selectWorkSysteminfoById(id));
    }

    /**
     * 新增外联系统信息维护
     */
    @RequiresPermissions("work:systeminfo:add")
    @Log(title = "外联系统信息维护", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkSysteminfo workSysteminfo)
    {
        return toAjax(workSysteminfoService.insertWorkSysteminfo(workSysteminfo));
    }

    /**
     * 修改外联系统信息维护
     */
    @RequiresPermissions("work:systeminfo:edit")
    @Log(title = "外联系统信息维护", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkSysteminfo workSysteminfo)
    {
        return toAjax(workSysteminfoService.updateWorkSysteminfo(workSysteminfo));
    }

    /**
     * 删除外联系统信息维护
     */
    @RequiresPermissions("work:systeminfo:remove")
    @Log(title = "外联系统信息维护", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(workSysteminfoService.deleteWorkSysteminfoByIds(ids));
    }

    /**
     * 给外链系统绑定岗位（根据dept查询关联的post）
     */
    @GetMapping("/postbydept")
    public AjaxResult getPostByDeptId(Long deptId){
        return null;
    }


    /**
     * 给外链系统绑定岗位（插入系统-岗位关系表）
     */
    @PutMapping("/bindpost")
    public AjaxResult BindPost(@RequestBody SystemPostVo systemPostVo){
        Long systemId = systemPostVo.getSystemId();
        List<Long> postIdList = systemPostVo.getPostIdList();
        return toAjax(workSysteminfoService.BindPost(systemId, postIdList));
    }

    /**
     * 用户条自定义外链系统的修改
     * @author KongJie
     */
    @PostMapping("/outSystem")
    public AjaxResult commitOutSystem(@RequestBody List<WorkSysteminfo> systeminfoList){
        try{
            String username = FopSecurityUtils.getUsername();
            int i = workSysteminfoService.commitOutSystem(username, systeminfoList);
            return AjaxResult.success("外链系统设置成功");
        }catch(Exception e){
            return AjaxResult.error("外链系统设置失败");
        }
    }

    @GetMapping("/outSystem")
    public AjaxResult getOutSystem(){
        try{
            String username = FopSecurityUtils.getUsername();
            List<SystemLink> linkList = workSysteminfoService.getOutSystem(username);
            List<WorkSysteminfo> systeminfoList = new ArrayList<>(linkList.size()+1);
            for(SystemLink link : linkList){
                systeminfoList.add(workSysteminfoService.selectWorkSysteminfoById(link.getSystemId()));
            }
            return AjaxResult.success(systeminfoList);
        }catch (Exception e){
            return AjaxResult.error("获取用户自定义外链系统失败");
        }
    }
}
