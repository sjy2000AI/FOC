package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.vo.JsonLogClearVO;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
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
import cn.wilmar.work.domain.JsonLog;
import cn.wilmar.work.service.IJsonLogService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 接口json日志记录Controller
 * 
 * @author kongjie
 * @date 2024-04-11
 */
@Api("作业中心接口日志")
@RestController
@RequestMapping("/jsonlog")
public class JsonLogController extends BaseController
{
    @Autowired
    private IJsonLogService jsonLogService;

    @ApiOperation("查询列表")
//    @RequiresPermissions("work:jsonlog:list")
    @GetMapping("/list")
    public TableDataInfo list(JsonLog jsonLog)
    {
        startPage();
        List<JsonLog> list = jsonLogService.selectJsonLogList(jsonLog);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
//    @RequiresPermissions("work:jsonlog:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(jsonLogService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:jsonlog:export")
    @FopLog(title = "作业中心接口日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, JsonLog jsonLog)
    {
        long count = jsonLogService.selectJsonLogCount(jsonLog);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<JsonLog> list = jsonLogService.selectJsonLogList(jsonLog);
        ExcelUtil<JsonLog> util = new ExcelUtil<JsonLog>(JsonLog.class);
        util.exportExcel(response, list, "接口json日志记录数据");
    }

    @ApiOperation("获取详细信息")
//    @RequiresPermissions("work:jsonlog:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(jsonLogService.selectJsonLogById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:jsonlog:add")
    @FopLog(title = "作业中心接口日志", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody JsonLog jsonLog)
    {
        return toAjax(jsonLogService.saveOrUpdate(jsonLog));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:jsonlog:edit")
    @FopLog(title = "作业中心接口日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody JsonLog jsonLog)
    {
        try{
            boolean b = jsonLogService.updateById(jsonLog);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:jsonlog:remove")
    @FopLog(title = "作业中心接口日志", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(jsonLogService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<JsonLog> util = new ExcelUtil<>(JsonLog.class);
        util.importTemplateExcel(response, "接口json日志记录数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "作业中心接口日志", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:jsonlog:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<JsonLog> util = new ExcelUtil<>(JsonLog.class);
        List<JsonLog> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = jsonLogService.importJsonLog(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 清理数据
     * @return
     */
    @FopLog(title = "作业中心接口日志-清理日志", businessType = BusinessType.DELETE)
    @PostMapping("/clear")
    public R clearData(@RequestBody JsonLogClearVO jsonLogClearVO){
        try {
            int num = jsonLogService.clearData(jsonLogClearVO);
            return R.ok(null,"清理成功，受影响行数："+num);
        }catch (Exception e){
            return R.fail("清理失败，原因："+e.getMessage());
        }
    }
}
