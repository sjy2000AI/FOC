package cn.wilmar.train.controller;

import cn.wilmar.train.domain.EmOvertime;
import cn.wilmar.train.service.IEmOvertimeService;
import cn.wilmar.train.util.TimeUtil;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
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
 * 员工加班信息Controller
 *
 * @author shijunyi
 * @date 2024-04-25
 */
@Api("员工加班信息")
@RestController
@RequestMapping("/overtime")
public class EmOvertimeController extends BaseController
{
    @Autowired
    private IEmOvertimeService emOvertimeService;

    @Autowired
    private EmOverController emOverController;


    @ApiOperation("请求数据")
    @GetMapping("/getOver")
    public AjaxResult getOver(String startdate,String createdate)
    {
        emOverController.getOver(startdate,createdate);
        return success("获取完成");
    }

    @GetMapping("/getDataOver")
    public AjaxResult getDataOver()
    {
        String startdate= TimeUtil.getStartTimeForPreviousDay();
        String createdate=TimeUtil.getEndTimeForPreviousDay();
        emOverController.getOver(startdate,createdate);
        return success("获取完成");
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("train:overtime:list")
    @GetMapping("/list")
    public TableDataInfo list(EmOvertime emOvertime)
    {
        startPage();
        List<EmOvertime> list = emOvertimeService.selectEmOvertimeList(emOvertime);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:overtime:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(emOvertimeService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:overtime:export")
    @FopLog(title = "员工加班信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmOvertime emOvertime)
    {
        List<EmOvertime> list = emOvertimeService.selectEmOvertimeList(emOvertime);
        ExcelUtil<EmOvertime> util = new ExcelUtil<EmOvertime>(EmOvertime.class);
        util.exportExcel(response, list, "员工加班信息数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:overtime:query")
    @GetMapping(value = "/{ids}")
    public AjaxResult getInfo(@PathVariable("ids") Long ids)
    {
        return success(emOvertimeService.selectEmOvertimeByIds(ids));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:overtime:add")
    @FopLog(title = "员工加班信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmOvertime emOvertime)
    {
        return toAjax(emOvertimeService.saveOrUpdate(emOvertime));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:overtime:edit")
    @FopLog(title = "员工加班信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmOvertime emOvertime)
    {
        try{
            boolean b = emOvertimeService.updateById(emOvertime);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:overtime:remove")
    @FopLog(title = "员工加班信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{idss}")
    public AjaxResult remove(@PathVariable Long[] idss)
    {
        return toAjax(emOvertimeService.removeBatchByIds(Arrays.asList(idss)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<EmOvertime> util = new ExcelUtil<>(EmOvertime.class);
        util.importTemplateExcel(response, "员工加班信息数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "员工加班信息", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:overtime:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EmOvertime> util = new ExcelUtil<>(EmOvertime.class);
        List<EmOvertime> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = emOvertimeService.importEmOvertime(dataList, updateSupport, operName);
        return success(message);
    }
}
