package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.system.domain.SysSerialNumber;
import cn.wilmar.system.service.ISysSerialNumberService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 流水号生成器Controller
 *
 * @author shijunyi
 * @date 2024-06-03
 */
@Api("流水号生成器")
@RestController
@Slf4j
@RequestMapping("/serialNumber")
public class SysSerialNumberController extends BaseController
{
    @Autowired
    private ISysSerialNumberService sysSerialNumberService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:serialNumber:list")
    @GetMapping("/list")
    public TableDataInfo list(SysSerialNumber sysSerialNumber)
    {
        startPage();
        List<SysSerialNumber> list = sysSerialNumberService.selectSysSerialNumberList(sysSerialNumber);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:serialNumber:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(sysSerialNumberService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:serialNumber:export")
    @Log(title = "流水号生成器", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysSerialNumber sysSerialNumber)
    {
        List<SysSerialNumber> list = sysSerialNumberService.selectSysSerialNumberList(sysSerialNumber);
        ExcelUtil<SysSerialNumber> util = new ExcelUtil<SysSerialNumber>(SysSerialNumber.class);
        util.exportExcel(response, list, "流水号生成器数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:serialNumber:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(sysSerialNumberService.selectSysSerialNumberById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:serialNumber:add")
    @Log(title = "流水号生成器", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysSerialNumber sysSerialNumber)
    {
        return toAjax(sysSerialNumberService.saveOrUpdate(sysSerialNumber));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:serialNumber:edit")
    @Log(title = "流水号生成器", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysSerialNumber sysSerialNumber)
    {
        try{
            boolean b = sysSerialNumberService.updateById(sysSerialNumber);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:serialNumber:remove")
    @Log(title = "流水号生成器", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(sysSerialNumberService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<SysSerialNumber> util = new ExcelUtil<>(SysSerialNumber.class);
        util.importTemplateExcel(response, "流水号生成器数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "流水号生成器", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:serialNumber:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SysSerialNumber> util = new ExcelUtil<>(SysSerialNumber.class);
        List<SysSerialNumber> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = sysSerialNumberService.importSysSerialNumber(dataList, updateSupport, operName);
        return success(message);
    }

    @GetMapping("node/{modle}")
    public R<String> getCodeFromNotice( @PathVariable("modle") String modle) {
        try{
            String codes =sysSerialNumberService.getCode(modle);
            if (StringUtils.isEmpty(codes)) {
                return R.fail("流水单号生成失败，请联系系统管理员！");
            }
            return R.ok(codes);
        } catch (Exception e) {
            log.error("流水单号，获取锁失败！", e);
            return R.fail("流水单号生成失败，请联系系统管理员！");
        }
    }

}
