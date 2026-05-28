package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.system.service.ISysUserService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteFopSystemService;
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
import cn.wilmar.system.domain.RpaMarketInfo;
import cn.wilmar.system.service.IRpaMarketInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 卖场信息Controller
 * 
 * @author shijunyi
 * @date 2024-08-12
 */
@Api("卖场信息")
@RestController
@RequestMapping("/marketinfo")
public class RpaMarketInfoController extends BaseController
{
    @Autowired
    private IRpaMarketInfoService rpaMarketInfoService;

    @Autowired
    private ISysUserService sysUserService;

    @GetMapping("copy/{id}")
    public R sendAlls(@PathVariable String id)     {
       return  rpaMarketInfoService.copy(id);
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("system:marketinfo:list")
    @GetMapping("/list")
    public TableDataInfo list(RpaMarketInfo rpaMarketInfo)
    {
        startPage();
        List<RpaMarketInfo> list = rpaMarketInfoService.selectRpaMarketInfoList(rpaMarketInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:marketinfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(rpaMarketInfoService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:marketinfo:export")
    @Log(title = "卖场信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RpaMarketInfo rpaMarketInfo)
    {
        List<RpaMarketInfo> list = rpaMarketInfoService.selectRpaMarketInfoList(rpaMarketInfo);
        ExcelUtil<RpaMarketInfo> util = new ExcelUtil<RpaMarketInfo>(RpaMarketInfo.class);
        util.exportExcel(response, list, "卖场信息数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:marketinfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(rpaMarketInfoService.selectRpaMarketInfoById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:marketinfo:add")
    @Log(title = "卖场信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RpaMarketInfo rpaMarketInfo)
    {
        FopSysUser wuxSysUser = sysUserService.selectUserByNickName(rpaMarketInfo.getUserName());
        rpaMarketInfo.setDeptName(wuxSysUser.getMyDept());
        return toAjax(rpaMarketInfoService.insertRpaMarketInfo(rpaMarketInfo));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:marketinfo:edits")
    @Log(title = "卖场信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RpaMarketInfo rpaMarketInfo)
    {
            FopSysUser wuxSysUser = sysUserService.selectUserByNickName(rpaMarketInfo.getUserName());
            rpaMarketInfo.setDeptName(wuxSysUser.getMyDept());
            rpaMarketInfo.setKeyValue(rpaMarketInfo.getId());
            return toAjax(rpaMarketInfoService.updateRpaMarketInfo(rpaMarketInfo));
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:marketinfo:remove")
    @Log(title = "卖场信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(rpaMarketInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<RpaMarketInfo> util = new ExcelUtil<>(RpaMarketInfo.class);
        util.importTemplateExcel(response, "卖场信息数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "卖场信息", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:marketinfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<RpaMarketInfo> util = new ExcelUtil<>(RpaMarketInfo.class);
        List<RpaMarketInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = rpaMarketInfoService.importRpaMarketInfo(dataList, updateSupport, operName);
        return success(message);
    }
}
