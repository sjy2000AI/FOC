package cn.wilmar.train.controller;

import cn.wilmar.train.domain.EmLeave;
import cn.wilmar.train.service.IEmLeaveService;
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
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

/**
 * 员工请休假信息Controller
 * 
 * @author kongjie
 * @date 2024-03-19
 */
@Api("员工请休假信息")
@RestController
@RequestMapping("/leave")
public class EmLeaveController extends BaseController
{
    @Autowired
    private IEmLeaveService emLeaveService;
    @Autowired
    private ApiController apiController;

    @ApiOperation("请求数据")
    @GetMapping("/getData")
    public AjaxResult getData(String startdate,String createdate)
    {
        apiController.getData(startdate,createdate);
        return success("获取完成");
    }

    @GetMapping("/getDataLeave")
    public AjaxResult getDataLeave()
    {
        String startdate= TimeUtil.getStartTimeForPreviousDay();
        String createdate=TimeUtil.getEndTimeForPreviousDay();
        apiController.getData(startdate,createdate);
        return success("获取完成");
    }

    @ApiOperation("获取调休年假数据")
    @GetMapping("/getYear")
    public TableDataInfo getYear(EmLeave emLeave )
    {
        List<EmLeave> list = emLeaveService.getYear(emLeave);
        return getDataTable(list);
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("train:leave:list")
    @GetMapping("/list")
    public TableDataInfo list(EmLeave emLeave)
    {
        startPage();
        List<EmLeave> list = emLeaveService.selectEmLeaveList(emLeave);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:leave:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(emLeaveService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:leave:export")
    @FopLog(title = "员工请休假信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmLeave emLeave)
    {
        List<EmLeave> list = emLeaveService.selectEmLeaveList(emLeave);
        ExcelUtil<EmLeave> util = new ExcelUtil<EmLeave>(EmLeave.class);
        util.exportExcel(response, list, "员工请休假信息数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:leave:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(emLeaveService.selectEmLeaveById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:leave:add")
    @FopLog(title = "员工请休假信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmLeave emLeave)
    {
        return toAjax(emLeaveService.saveOrUpdate(emLeave));
    }

    @ApiOperation("保存（新增或修改）")
    @RequiresPermissions("train:leave:edit")
    @FopLog(title = "员工请休假信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody List<EmLeave> emLeaveList)
    {
        try{
            boolean b = emLeaveService.saveOrUpdateBatch(emLeaveList);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:leave:remove")
    @FopLog(title = "员工请休假信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(emLeaveService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<EmLeave> util = new ExcelUtil<>(EmLeave.class);
        util.importTemplateExcel(response, "员工请休假信息数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "员工请休假信息", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:leave:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EmLeave> util = new ExcelUtil<>(EmLeave.class);
        List<EmLeave> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = emLeaveService.importEmLeave(dataList, updateSupport, operName);
        return success(message);
    }

}
