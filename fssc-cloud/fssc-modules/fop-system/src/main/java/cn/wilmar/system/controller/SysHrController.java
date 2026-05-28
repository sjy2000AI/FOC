package cn.wilmar.system.controller;

import cn.wilmar.system.domain.SysHr;
import cn.wilmar.system.service.ISysHrService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 岗位信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/hr")
public class SysHrController extends BaseController
{
    @Autowired
    private ISysHrService hrService;

    /**
     ** 用户下拉选
     */
    @RequiresPermissions("system:hr:dict")
    @GetMapping("/dict")
    public List<SysHr> list()
    {
        List<SysHr> list = hrService.selectPostAll();
        return list;
    }

    /**
     * 获取岗位列表
     */
    @RequiresPermissions("system:hr:list")
    @GetMapping("/list")
    public TableDataInfo list(SysHr hr)
    {
        startPage();
        List<SysHr> list = hrService.selectPostList(hr);
        return getDataTable(list);
    }

    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:hr:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysHr hr)
    {
        List<SysHr> list = hrService.selectPostList(hr);
        ExcelUtil<SysHr> util = new ExcelUtil<SysHr>(SysHr.class);
        util.exportExcel(response, list, "岗位数据");
    }

    /**
     * 根据岗位编号获取详细信息
     */
    @RequiresPermissions("system:hr:query")
    @GetMapping(value = "/{postId}")
    public AjaxResult getInfo(@PathVariable Long postId)
    {
        return success(hrService.selectPostById(postId));
    }

    /**
     * 新增岗位
     */
    @RequiresPermissions("system:hr:add")
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysHr hr)
    {
        if (!hrService.checkPostNameUnique(hr))
        {
            return error("新增岗位'" + hr.getPostName() + "'失败，岗位名称已存在");
        }
        else if (!hrService.checkPostCodeUnique(hr))
        {
            return error("新增岗位'" + hr.getPostName() + "'失败，岗位编码已存在");
        }
        hr.setCreateBy(FopSecurityUtils.getUsername());
        return toAjax(hrService.insertPost(hr));
    }

    /**
     * 修改岗位
     */
    @RequiresPermissions("system:hr:edit")
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysHr hr)
    {
        if (!hrService.checkPostNameUnique(hr))
        {
            return error("修改岗位'" + hr.getPostName() + "'失败，岗位名称已存在");
        }
        else if (!hrService.checkPostCodeUnique(hr))
        {
            return error("修改岗位'" + hr.getPostName() + "'失败，岗位编码已存在");
        }
        hr.setUpdateBy(FopSecurityUtils.getUsername());
        return toAjax(hrService.updatePost(hr));
    }

    /**
     * 删除岗位
     */
    @RequiresPermissions("system:hr:remove")
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{postIds}")
    public AjaxResult remove(@PathVariable Long[] postIds)
    {
        return toAjax(hrService.deletePostByIds(postIds));
    }

    /**
     * 获取岗位选择框列表
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect()
    {
        List<SysHr> posts = hrService.selectPostAll();
        return success(posts);
    }

    /**
     * 根据deptId查询岗位
     */
    @GetMapping("/getPostByDeptId/{deptId}")
    public AjaxResult getPostByDeptId(@PathVariable("deptId") Long deptId){
        return success(hrService.getPostByDeptId(deptId));
    }
}
