package cn.wilmar.system.controller;

import cn.wilmar.system.domain.RpaAccountInfo;
import cn.wilmar.system.service.IRpaAccountInfoService;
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
 * 密钥管理Controller
 *
 * @author shijunyi
 * @date 2024-03-21
 */
@Api("密钥管理")
@RestController
@RequestMapping("/RpaAccountInfo")
public class RpaAccountInfoController extends BaseController
{
    @Autowired
    private IRpaAccountInfoService rpaAccountInfoService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:RpaAccountInfo:list")
    @GetMapping("/list")
    public TableDataInfo list(RpaAccountInfo rpaAccountInfo)
    {
        startPage();
        List<RpaAccountInfo> list = rpaAccountInfoService.selectRpaAccountInfoList(rpaAccountInfo);
        return getDataTable(list);
    }


    //写在这里 获取下拉数据
    @GetMapping("listSelect")
    public TableDataInfo listSelect(RpaAccountInfo rpaAccountInfo){
//        return success(rpaAccountInfoService.list());
        List<RpaAccountInfo> list = rpaAccountInfoService.selectRpaAccountInfoList(rpaAccountInfo);
        return getDataTable(list);
    }


    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:RpaAccountInfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(rpaAccountInfoService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:RpaAccountInfo:export")
    @Log(title = "密钥管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RpaAccountInfo rpaAccountInfo)
    {
        List<RpaAccountInfo> list = rpaAccountInfoService.selectRpaAccountInfoList(rpaAccountInfo);
        ExcelUtil<RpaAccountInfo> util = new ExcelUtil<RpaAccountInfo>(RpaAccountInfo.class);
        util.exportExcel(response, list, "密钥管理数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:RpaAccountInfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(rpaAccountInfoService.selectRpaAccountInfoById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:RpaAccountInfo:add")
    @Log(title = "密钥管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RpaAccountInfo rpaAccountInfo)
    {
        rpaAccountInfo.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
        return toAjax(rpaAccountInfoService.insertRpaAccountInfo(rpaAccountInfo));
    }


    @RequiresPermissions("system:RpaAccountInfo:edit")
    @Log(title = "密钥管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RpaAccountInfo rpaAccountInfo)
    {
        rpaAccountInfo.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
       return toAjax(rpaAccountInfoService.updateRpaAccountInfo(rpaAccountInfo));
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:RpaAccountInfo:remove")
    @Log(title = "密钥管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(rpaAccountInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<RpaAccountInfo> util = new ExcelUtil<>(RpaAccountInfo.class);
        util.importTemplateExcel(response, "密钥管理数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "密钥管理", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:RpaAccountInfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<RpaAccountInfo> util = new ExcelUtil<>(RpaAccountInfo.class);
        List<RpaAccountInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = rpaAccountInfoService.importRpaAccountInfo(dataList, updateSupport, operName);
        return success(message);
    }
}
