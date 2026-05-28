package cn.wilmar.system.controller;

import cn.wilmar.system.domain.SysUserInfo;
import cn.wilmar.system.service.ISysUserInfoService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 个人电子档案Controller
 * 
 * @author shijunyi
 * @date 2024-06-17
 */
@Api("个人电子档案")
@RestController
@RequestMapping("/userinfo")
public class SysUserInfoController extends BaseController
{
    @Autowired
    private ISysUserInfoService sysUserInfoService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:userinfo:list")
    @GetMapping("/list")
    public TableDataInfo list(SysUserInfo sysUserInfo)
    {
        startPage();
        List<SysUserInfo> list = sysUserInfoService.selectSysUserInfoList(sysUserInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:userinfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(sysUserInfoService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:userinfo:export")
    @Log(title = "个人电子档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysUserInfo sysUserInfo)
    {
        List<SysUserInfo> list = sysUserInfoService.selectSysUserInfoList(sysUserInfo);
        ExcelUtil<SysUserInfo> util = new ExcelUtil<SysUserInfo>(SysUserInfo.class);
        util.exportExcel(response, list, "个人电子档案数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:userinfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(sysUserInfoService.selectSysUserInfoById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:userinfo:add")
    @Log(title = "个人电子档案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysUserInfo sysUserInfo)
    {
        return toAjax(sysUserInfoService.insertSysUserInfo(sysUserInfo));
    }

    @PostMapping("fileAdd")
    public R<?> fileSave (@RequestBody List<SysUserInfo> userInfos) {
        sysUserInfoService.addFile(userInfos);
        return R.ok();
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:userinfo:edit")
    @Log(title = "个人电子档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysUserInfo sysUserInfo)
    {
        try{
            boolean b = sysUserInfoService.updateById(sysUserInfo);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:userinfo:remove")
    @Log(title = "个人电子档案", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(sysUserInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<SysUserInfo> util = new ExcelUtil<>(SysUserInfo.class);
        util.importTemplateExcel(response, "个人电子档案数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "个人电子档案", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:userinfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SysUserInfo> util = new ExcelUtil<>(SysUserInfo.class);
        List<SysUserInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = sysUserInfoService.importSysUserInfo(dataList, updateSupport, operName);
        return success(message);
    }
}
