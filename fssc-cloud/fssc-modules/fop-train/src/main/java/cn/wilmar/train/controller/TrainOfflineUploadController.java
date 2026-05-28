package cn.wilmar.train.controller;

import cn.wilmar.train.domain.SendDate;
import cn.wilmar.train.domain.TrainOfflineUpload;
import cn.wilmar.train.service.ITrainOfflineUploadService;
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
 * 培训记录Controller
 * 
 * @author shijunyi
 * @date 2024-07-25
 */
@Api("培训记录")
@RestController
@RequestMapping("/upload")
public class TrainOfflineUploadController extends BaseController
{
    @Autowired
    private ITrainOfflineUploadService trainOfflineUploadService;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:upload:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainOfflineUpload trainOfflineUpload)
    {
        startPage();
        List<TrainOfflineUpload> list = trainOfflineUploadService.selectTrainOfflineUploadList(trainOfflineUpload);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:upload:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainOfflineUploadService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:upload:export")
    @Log(title = "培训记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOfflineUpload trainOfflineUpload)
    {
        List<TrainOfflineUpload> list = trainOfflineUploadService.selectTrainOfflineUploadList(trainOfflineUpload);
        ExcelUtil<TrainOfflineUpload> util = new ExcelUtil<TrainOfflineUpload>(TrainOfflineUpload.class);
        util.exportExcel(response, list, "培训记录数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:upload:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(trainOfflineUploadService.selectTrainOfflineUploadById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:upload:add")
    @Log(title = "培训记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOfflineUpload trainOfflineUpload)
    {
        return toAjax(trainOfflineUploadService.saveOrUpdate(trainOfflineUpload));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:upload:edit")
    @Log(title = "培训记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainOfflineUpload trainOfflineUpload)
    {
        try{
            boolean b = trainOfflineUploadService.updateById(trainOfflineUpload);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:upload:remove")
    @Log(title = "培训记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(trainOfflineUploadService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainOfflineUpload> util = new ExcelUtil<>(TrainOfflineUpload.class);
        util.importTemplateExcel(response, "培训记录数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "培训记录", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:upload:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainOfflineUpload> util = new ExcelUtil<>(TrainOfflineUpload.class);
        List<TrainOfflineUpload> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainOfflineUploadService.importTrainOfflineUpload(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 参与培训
     */
    @RequiresPermissions("train:upload:sendDate")
    @PostMapping("sendDate")
    public AjaxResult sendDate(@RequestBody SendDate sendDate) {
        trainOfflineUploadService.sendDate(sendDate);
        return success("message");
    }
}
