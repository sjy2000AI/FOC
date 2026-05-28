package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainEmNonTime;
import cn.wilmar.train.service.ITrainEmNonTimeService;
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
 * 员工非作业信息Controller
 * 
 * @author kongjie
 * @date 2024-04-26
 */
@Api("员工非作业信息接口")
@RestController
@RequestMapping("/nontime")
public class TrainEmNonTimeController extends BaseController
{
    @Autowired
    private ITrainEmNonTimeService trainEmNonTimeService;

    @Autowired
    private EmNonController emNonController;


    @ApiOperation("请求数据")
    @GetMapping("/getNon")
    public AjaxResult getNon(String startdate,String createdate)
    {
        emNonController.getNon(startdate,createdate);
        return success("获取完成");
    }

    @ApiOperation("请求数据")
    @GetMapping("/getDataNon")
    public AjaxResult getDataNon()
    {
        String startdate= TimeUtil.getStartTimeForPreviousDay();
        String createdate=TimeUtil.getEndTimeForPreviousDay();
        emNonController.getNon(startdate,createdate);
        return success("获取完成");
    }


    @ApiOperation("查询列表")
    @RequiresPermissions("train:nontime:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainEmNonTime trainEmNonTime)
    {
        startPage();
        List<TrainEmNonTime> list = trainEmNonTimeService.selectTrainEmNonTimeList(trainEmNonTime);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:nontime:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainEmNonTimeService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:nontime:export")
    @FopLog(title = "员工非作业信息接口", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainEmNonTime trainEmNonTime)
    {
        List<TrainEmNonTime> list = trainEmNonTimeService.selectTrainEmNonTimeList(trainEmNonTime);
        ExcelUtil<TrainEmNonTime> util = new ExcelUtil<TrainEmNonTime>(TrainEmNonTime.class);
        util.exportExcel(response, list, "员工非作业信息接口数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:nontime:query")
    @GetMapping(value = "/{ids}")
    public AjaxResult getInfo(@PathVariable("ids") Long ids)
    {
        return success(trainEmNonTimeService.selectTrainEmNonTimeByIds(ids));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:nontime:add")
    @FopLog(title = "员工非作业信息接口", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainEmNonTime trainEmNonTime)
    {
        return toAjax(trainEmNonTimeService.saveOrUpdate(trainEmNonTime));
    }

    @ApiOperation("修改")
    @FopLog(title = "员工非作业信息接口", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainEmNonTime trainEmNonTime)
    {
        try{
            boolean b = trainEmNonTimeService.updateById(trainEmNonTime);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @FopLog(title = "员工非作业信息接口", businessType = BusinessType.DELETE)
	@DeleteMapping("/{idss}")
    public AjaxResult remove(@PathVariable Long[] idss)
    {
        return toAjax(trainEmNonTimeService.removeBatchByIds(Arrays.asList(idss)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainEmNonTime> util = new ExcelUtil<>(TrainEmNonTime.class);
        util.importTemplateExcel(response, "员工非作业信息接口数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "员工非作业信息接口", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainEmNonTime> util = new ExcelUtil<>(TrainEmNonTime.class);
        List<TrainEmNonTime> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainEmNonTimeService.importTrainEmNonTime(dataList, updateSupport, operName);
        return success(message);
    }
}
